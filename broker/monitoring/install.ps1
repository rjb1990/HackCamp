[CmdletBinding()]
param(
    [string]$InstallRoot = (Join-Path $env:LOCALAPPDATA 'HackCampMonitoring'),
    [string]$GrafanaArchive,
    [string]$PrometheusArchive
)

$ErrorActionPreference = 'Stop'

if (-not [Environment]::Is64BitOperatingSystem) {
    throw 'The bundled download instructions require 64-bit Windows.'
}
if (-not (Get-Command curl.exe -ErrorAction SilentlyContinue) -or
    -not (Get-Command tar.exe -ErrorAction SilentlyContinue)) {
    throw 'Windows curl.exe and tar.exe are required.'
}

New-Item -ItemType Directory -Path $InstallRoot -Force | Out-Null

function Install-Archive {
    param(
        [string]$Name,
        [string]$Directory,
        [string]$Executable,
        [string]$Url,
        [string]$Sha256,
        [string]$Archive
    )

    $destination = Join-Path $InstallRoot $Directory
    if (Test-Path -LiteralPath $destination) {
        if (-not (Test-Path -LiteralPath (Join-Path $destination $Executable))) {
            throw "$destination already exists but is incomplete; inspect it before trying again."
        }
        Write-Host "$Name is already installed in $destination"
        return
    }

    $downloaded = [string]::IsNullOrWhiteSpace($Archive)
    if ($downloaded) {
        $Archive = Join-Path ([IO.Path]::GetTempPath()) ("hackcamp-" + [guid]::NewGuid() + '.tar.gz')
    }

    try {
        if ($downloaded) {
            Write-Host "Downloading $Name from its official release site..."
            & curl.exe --fail --location --show-error --output $Archive $Url
            if ($LASTEXITCODE -ne 0) {
                throw "$Name download failed with exit code $LASTEXITCODE."
            }
        }
        $actual = (Get-FileHash -LiteralPath $Archive -Algorithm SHA256).Hash
        if ($actual -ne $Sha256) {
            throw "$Name archive failed SHA-256 verification."
        }

        $staging = Join-Path $InstallRoot ('.install-' + [guid]::NewGuid())
        New-Item -ItemType Directory -Path $staging | Out-Null
        & tar.exe -xzf $Archive -C $staging --strip-components=1
        if ($LASTEXITCODE -ne 0 -or -not (Test-Path -LiteralPath (Join-Path $staging $Executable))) {
            throw "$Name extraction failed. Inspect the incomplete directory: $staging"
        }
        Move-Item -LiteralPath $staging -Destination $destination
        Write-Host "Installed $Name in $destination"
    } finally {
        if ($downloaded -and (Test-Path -LiteralPath $Archive)) {
            Remove-Item -LiteralPath $Archive
        }
    }
}

Install-Archive -Name 'Grafana 13.3.2' -Directory 'grafana-13.3.2' -Executable 'bin\grafana.exe' `
    -Url 'https://dl.grafana.com/grafana/release/13.3.2/grafana_13.3.2_44555861735_windows_amd64.tar.gz' `
    -Sha256 '8545e8702b219220dddf687053ddfc0503f3acd5bb80a4a401daa2d5faae1056' -Archive $GrafanaArchive
Install-Archive -Name 'Prometheus 3.16.0' -Directory 'prometheus-3.16.0' -Executable 'prometheus.exe' `
    -Url 'https://github.com/prometheus/prometheus/releases/download/v3.16.0/prometheus-3.16.0.windows-amd64.tar.gz' `
    -Sha256 '9e46350ae75dfa766e64d4abbc00f45a327bb4198915b3fe4d74baa809a83223' -Archive $PrometheusArchive

Write-Host 'Installation complete. Start monitoring with .\monitoring\start.ps1'
