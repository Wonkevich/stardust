# Prepares one Stardust port folder before its first build:
#  - Forge 1.21.1+ ports carry only sources and forge.properties; the build files come from the official Forge MDK.
#    Merged source sets are off: classes and resources sharing one folder left the release jar without classes.
#  - A NeoForge port with loader_version=auto gets the newest NeoForge version for its prefix.
param([Parameter(Mandatory = $true)][string]$Port)

$ErrorActionPreference = 'Stop'
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
$utf8 = New-Object Text.UTF8Encoding $false

function Read-Props([string]$path) {
	$props = @{}
	foreach ($line in [IO.File]::ReadAllLines($path)) {
		if ($line -match '^\s*([^#=\s][^=]*?)\s*=\s*(.*)$') {
			$props[$Matches[1]] = $Matches[2].Trim()
		}
	}
	return $props
}

function Set-Props([string]$path, [hashtable]$values) {
	$lines = [Collections.Generic.List[string]]::new([IO.File]::ReadAllLines($path))
	foreach ($key in $values.Keys) {
		$index = -1
		for ($i = 0; $i -lt $lines.Count; $i++) {
			if ($lines[$i] -match "^\s*$([Regex]::Escape($key))\s*=") { $index = $i; break }
		}
		$entry = "$key=$($values[$key])"
		if ($index -ge 0) { $lines[$index] = $entry } else { $lines.Add($entry) }
	}
	[IO.File]::WriteAllLines($path, $lines, $utf8)
}

$forgeProps = Join-Path $Port 'forge.properties'
if ((Test-Path $forgeProps) -and -not (Test-Path (Join-Path $Port 'build.gradle'))) {
	$own = Read-Props $forgeProps
	$version = $own['forge_version']
	$url = "https://maven.minecraftforge.net/net/minecraftforge/forge/$version/forge-$version-mdk.zip"
	$temp = Join-Path ([IO.Path]::GetTempPath()) ("stardust-mdk-" + [Guid]::NewGuid())
	New-Item -ItemType Directory -Path $temp | Out-Null
	try {
		Write-Host "   Forge MDK $version..."
		$zip = Join-Path $temp 'mdk.zip'
		Invoke-WebRequest -Uri $url -OutFile $zip -UseBasicParsing
		Expand-Archive -Path $zip -DestinationPath (Join-Path $temp 'mdk')
		$build = Get-ChildItem -Path (Join-Path $temp 'mdk') -Recurse -Filter 'build.gradle' | Sort-Object { $_.FullName.Length } | Select-Object -First 1
		if (-not $build) { throw "build.gradle not found in $url" }
		$mdk = $build.DirectoryName

		foreach ($name in 'build.gradle', 'settings.gradle', 'gradle.properties', 'gradlew', 'gradlew.bat') {
			if (Test-Path (Join-Path $mdk $name)) { Copy-Item (Join-Path $mdk $name) $Port -Force }
		}
		Copy-Item (Join-Path $mdk 'gradle') $Port -Recurse -Force

		Set-Props (Join-Path $Port 'gradle.properties') @{
			'mod_id' = 'stardust'
			'mod_name' = 'Stardust - Better Experience'
			'mod_license' = 'LGPL-3.0-only'
			'mod_version' = $own['mod_version']
			'mod_group_id' = 'dev.wonkevich.stardust'
			'mod_authors' = 'Wonkevich'
			'mod_description' = 'Experience flies into your experience bar - classic orbs or glowing comets, in any color.'
			'net.minecraftforge.gradle.merge-source-sets' = 'false'
			'org.gradle.configuration-cache' = 'false'
		}
		[IO.File]::AppendAllText((Join-Path $Port 'build.gradle'), "`r`napply from: 'stardust.gradle'`r`n", $utf8)
	} finally {
		Remove-Item $temp -Recurse -Force -ErrorAction SilentlyContinue
	}
}

$gradleProps = Join-Path $Port 'gradle.properties'
if (Test-Path $gradleProps) {
	$props = Read-Props $gradleProps
	if ($props['loader_version'] -eq 'auto') {
		$prefix = $props['loader_prefix']
		$meta = [xml](Invoke-WebRequest -Uri 'https://maven.neoforged.net/releases/net/neoforged/neoforge/maven-metadata.xml' -UseBasicParsing).Content
		$all = @($meta.metadata.versioning.versions.version | Where-Object { $_.StartsWith($prefix) })
		$stable = @($all | Where-Object { $_ -notmatch '-' })
		$pool = if ($stable.Count -gt 0) { $stable } else { $all }
		if ($pool.Count -eq 0) { throw "No NeoForge version starting with $prefix" }
		$latest = $pool | Sort-Object { [version](($_ -split '-')[0]) } | Select-Object -Last 1
		Write-Host "   NeoForge $latest"
		Set-Props $gradleProps @{ 'loader_version' = $latest }
	}
}
