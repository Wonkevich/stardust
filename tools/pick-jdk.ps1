# Picks the Java that can run the Gradle of one port and writes its folder to -Out.
# Gradle 9.1+ runs on Java 25, Gradle 8.5-9.0 on Java 21, older Gradle on Java 17.
# Looks for an installed Java first; if there is none, downloads Eclipse Temurin into tools\jdk.
param(
	[Parameter(Mandatory = $true)][string]$Port,
	[Parameter(Mandatory = $true)][string]$Out
)

$ErrorActionPreference = 'Stop'
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
$root = Split-Path $PSScriptRoot -Parent

$gradle = [version]'9.7'
$wrapper = Join-Path $Port 'gradle\wrapper\gradle-wrapper.properties'
if (Test-Path $wrapper) {
	$match = Select-String -Path $wrapper -Pattern 'gradle-(\d+(?:\.\d+)+)-'
	if ($match) { $gradle = [version]$match.Matches[0].Groups[1].Value }
}

$need = if ($gradle -ge [version]'9.1') { 25 } elseif ($gradle -ge [version]'8.5') { 21 } else { 17 }
Write-Host "Gradle $gradle needs Java $need"

function Get-Major([string]$dir) {
	$release = Join-Path $dir 'release'
	if (-not (Test-Path (Join-Path $dir 'bin\java.exe')) -or -not (Test-Path $release)) { return 0 }
	$line = Select-String -Path $release -Pattern '^JAVA_VERSION="([^"]+)"' | Select-Object -First 1
	if (-not $line) { return 0 }
	$parts = $line.Matches[0].Groups[1].Value.Split('.')
	if ($parts[0] -eq '1') { return [int]$parts[1] }
	return [int]$parts[0]
}

$candidates = [Collections.Generic.List[string]]::new()
if ($env:JAVA_HOME) { $candidates.Add($env:JAVA_HOME) }
$javaCmd = Get-Command java -ErrorAction SilentlyContinue
if ($javaCmd) { $candidates.Add((Split-Path (Split-Path $javaCmd.Source -Parent) -Parent)) }

$bases = @(
	"$env:ProgramFiles\Java", "$env:ProgramFiles\Eclipse Adoptium", "$env:ProgramFiles\Microsoft",
	"$env:ProgramFiles\Zulu", "$env:ProgramFiles\BellSoft", "$env:ProgramFiles\Amazon Corretto",
	"$env:ProgramFiles\Semeru", "$env:USERPROFILE\.jdks", "$env:USERPROFILE\.gradle\jdks",
	(Join-Path $root 'tools\jdk')
)
foreach ($base in $bases) {
	if (-not (Test-Path $base)) { continue }
	foreach ($dir in Get-ChildItem -Path $base -Directory -ErrorAction SilentlyContinue) {
		$candidates.Add($dir.FullName)
		foreach ($sub in Get-ChildItem -Path $dir.FullName -Directory -ErrorAction SilentlyContinue) {
			$candidates.Add($sub.FullName)
		}
	}
}

$found = $null
foreach ($dir in $candidates) {
	if ((Get-Major $dir) -eq $need) { $found = $dir; break }
}

if (-not $found) {
	$dest = Join-Path $root "tools\jdk\$need"
	$temp = Join-Path ([IO.Path]::GetTempPath()) ("stardust-jdk-" + [Guid]::NewGuid())
	New-Item -ItemType Directory -Path $temp | Out-Null
	try {
		Write-Host "Downloading Eclipse Temurin $need"
		$zip = Join-Path $temp 'jdk.zip'
		Invoke-WebRequest -Uri "https://api.adoptium.net/v3/binary/latest/$need/ga/windows/x64/jdk/hotspot/normal/eclipse" -OutFile $zip -UseBasicParsing
		New-Item -ItemType Directory -Force -Path $dest | Out-Null
		Expand-Archive -Path $zip -DestinationPath $dest -Force
	} finally {
		Remove-Item $temp -Recurse -Force -ErrorAction SilentlyContinue
	}
	foreach ($dir in Get-ChildItem -Path $dest -Directory) {
		if ((Get-Major $dir.FullName) -eq $need) { $found = $dir.FullName; break }
	}
	if (-not $found) { throw "Java $need was downloaded but not found in $dest" }
}

Write-Host "Java $need`: $found"
[IO.File]::WriteAllText($Out, $found, (New-Object Text.UTF8Encoding $false))
