# Unpacks the version folders from stardust-ports.zip that are not in the project yet.
# Folders that already exist are never touched, so local changes are kept.
param([Parameter(Mandatory = $true)][string]$Root)

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem

$zipPath = Join-Path $Root 'stardust-ports.zip'
if (-not (Test-Path $zipPath)) { exit 0 }

$zip = [IO.Compression.ZipFile]::OpenRead($zipPath)
try {
	$tops = $zip.Entries | ForEach-Object { ($_.FullName -replace '\\', '/').Split('/')[0] } | Sort-Object -Unique
	foreach ($top in $tops) {
		if (-not $top.StartsWith('stardust-')) { continue }
		if (Test-Path (Join-Path $Root $top)) { continue }
		Write-Host "Unpacking $top"
		foreach ($entry in $zip.Entries) {
			$name = $entry.FullName -replace '\\', '/'
			if (-not $name.StartsWith("$top/") -or $name.EndsWith('/')) { continue }
			$target = Join-Path $Root $name
			New-Item -ItemType Directory -Force -Path (Split-Path $target -Parent) | Out-Null
			[IO.Compression.ZipFileExtensions]::ExtractToFile($entry, $target, $true)
		}
	}
} finally {
	$zip.Dispose()
}
