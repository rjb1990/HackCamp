[CmdletBinding()]
param(
    [string]$InstallRoot = (Join-Path $env:LOCALAPPDATA 'HackCampMonitoring'),
    [ValidateRange(1, 65535)][int]$BrokerPort = 8080,
    [ValidateRange(1, 65535)][int]$PrometheusPort = 9090,
    [ValidateRange(1, 65535)][int]$GrafanaPort = 3000
)

$ErrorActionPreference = 'Stop'
$grafanaHome = Join-Path $InstallRoot 'grafana-13.3.2'
$grafanaExe = Join-Path $grafanaHome 'bin\grafana.exe'
$prometheusHome = Join-Path $InstallRoot 'prometheus-3.16.0'
$prometheusExe = Join-Path $prometheusHome 'prometheus.exe'
foreach ($executable in @($grafanaExe, $prometheusExe)) {
    if (-not (Test-Path -LiteralPath $executable)) {
        throw "Monitoring executable not found: $executable. Run .\monitoring\install.ps1 first."
    }
}
if ($BrokerPort -eq $PrometheusPort -or $BrokerPort -eq $GrafanaPort -or $PrometheusPort -eq $GrafanaPort) {
    throw 'The broker, Prometheus, and Grafana ports must be different.'
}

foreach ($port in @($PrometheusPort, $GrafanaPort)) {
    $listener = New-Object System.Net.Sockets.TcpListener([Net.IPAddress]::Parse('127.0.0.1'), $port)
    $listener.ExclusiveAddressUse = $true
    try {
        $listener.Start()
    } catch [System.Net.Sockets.SocketException] {
        throw "Cannot bind 127.0.0.1:$port. Choose an unused port; existing processes were not changed."
    } finally {
        $listener.Stop()
    }
}

$runDir = Join-Path $InstallRoot ('runs\' + [guid]::NewGuid())
$prometheusData = Join-Path $InstallRoot 'data\prometheus'
$grafanaData = Join-Path $InstallRoot 'data\grafana'
foreach ($directory in @($runDir, $prometheusData, $grafanaData)) {
    New-Item -ItemType Directory -Path $directory -Force | Out-Null
}
$prometheusConfig = Join-Path $runDir 'prometheus.yml'
$template = Get-Content -LiteralPath (Join-Path $PSScriptRoot 'prometheus.yml') -Raw
if (-not $template.Contains('127.0.0.1:8080')) {
    throw 'The Prometheus configuration no longer contains the expected broker address.'
}
$template = $template.Replace('127.0.0.1:8080', "127.0.0.1:$BrokerPort")
[IO.File]::WriteAllText($prometheusConfig, $template, (New-Object Text.UTF8Encoding $false))

$environment = @{
    GF_PATHS_DATA = $grafanaData
    GF_PATHS_LOGS = (Join-Path $runDir 'grafana-logs')
    GF_PATHS_PLUGINS = (Join-Path $grafanaData 'plugins')
    GF_PATHS_PROVISIONING = (Join-Path $PSScriptRoot 'grafana\provisioning')
    GF_SERVER_HTTP_PORT = "$GrafanaPort"
    GRAFANA_DASHBOARDS_PATH = (Join-Path $PSScriptRoot 'grafana\dashboards')
    PROMETHEUS_URL = "http://127.0.0.1:$PrometheusPort"
}
$previousEnvironment = @{}
$prometheus = $null
$grafana = $null

function Wait-Ready {
    param($Process, [string]$Name, [string]$Url)
    $lastError = 'no response'
    for ($attempt = 0; $attempt -lt 120; $attempt++) {
        $Process.Refresh()
        if ($Process.HasExited) {
            throw "$Name stopped during startup. Check the logs in $runDir."
        }
        try {
            $response = Invoke-WebRequest -UseBasicParsing -Uri $Url -TimeoutSec 2
            if ($response.StatusCode -eq 200) { return }
            $lastError = "HTTP $($response.StatusCode)"
        } catch [System.Net.WebException] {
            $lastError = $_.Exception.Message
        }
        Start-Sleep -Seconds 1
    }
    throw "$Name did not become ready: $lastError. Check the logs in $runDir."
}

try {
    foreach ($entry in $environment.GetEnumerator()) {
        $previousEnvironment[$entry.Key] = [Environment]::GetEnvironmentVariable($entry.Key, 'Process')
        [Environment]::SetEnvironmentVariable($entry.Key, $entry.Value, 'Process')
    }

    $prometheusArguments = @(
        "--config.file=`"$prometheusConfig`"",
        "--storage.tsdb.path=`"$prometheusData`"",
        "--web.listen-address=127.0.0.1:$PrometheusPort"
    )
    $prometheus = Start-Process -FilePath $prometheusExe -WorkingDirectory $prometheusHome `
        -ArgumentList $prometheusArguments -NoNewWindow -PassThru `
        -RedirectStandardOutput (Join-Path $runDir 'prometheus.out.log') `
        -RedirectStandardError (Join-Path $runDir 'prometheus.err.log')

    $grafanaArguments = @(
        'server',
        "--homepath=`"$grafanaHome`"",
        "--config=`"$(Join-Path $PSScriptRoot 'grafana.ini')`""
    )
    $grafana = Start-Process -FilePath $grafanaExe -WorkingDirectory $grafanaHome `
        -ArgumentList $grafanaArguments -NoNewWindow -PassThru `
        -RedirectStandardOutput (Join-Path $runDir 'grafana.out.log') `
        -RedirectStandardError (Join-Path $runDir 'grafana.err.log')

    Wait-Ready -Process $prometheus -Name 'Prometheus' -Url "http://127.0.0.1:$PrometheusPort/-/ready"
    Wait-Ready -Process $grafana -Name 'Grafana' -Url "http://127.0.0.1:$GrafanaPort/api/health"
    Write-Host "Grafana: http://127.0.0.1:$GrafanaPort"
    Write-Host "Prometheus: http://127.0.0.1:$PrometheusPort"
    Write-Host "Logs: $runDir"
    Write-Host 'Keep this terminal open. Press Ctrl+C to stop the two monitoring processes.'

    while ($true) {
        Start-Sleep -Seconds 2
        $prometheus.Refresh()
        $grafana.Refresh()
        if ($prometheus.HasExited -or $grafana.HasExited) {
            throw "A monitoring process stopped unexpectedly. Check the logs in $runDir."
        }
    }
} finally {
    foreach ($process in @($grafana, $prometheus)) {
        if ($null -ne $process) {
            $process.Refresh()
            if (-not $process.HasExited) {
                try {
                    Stop-Process -Id $process.Id -ErrorAction Stop
                } catch {
                    Write-Warning "Could not stop monitoring process $($process.Id): $($_.Exception.Message)"
                }
            }
        }
    }
    foreach ($entry in $previousEnvironment.GetEnumerator()) {
        [Environment]::SetEnvironmentVariable($entry.Key, $entry.Value, 'Process')
    }
}
