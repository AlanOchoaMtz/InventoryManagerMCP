<#
.SYNOPSIS
  Starts the whole Trupper stack (Java + FastAPI + React) with Docker.
.EXAMPLE
  .\start.ps1          # asks for the API key, builds and starts everything
  .\start.ps1 -Logs    # same, then follows the logs
  .\start.ps1 -Down    # stops and removes the containers (data volume is kept)
#>
param(
    [switch]$Down,
    [switch]$Logs
)

# 'Continue' on purpose: Windows PowerShell 5.1 turns docker's stderr output (build progress)
# into terminating errors under 'Stop'. Failures are detected through $LASTEXITCODE instead.
$ErrorActionPreference = 'Continue'
Set-Location $PSScriptRoot

$envFile    = Join-Path $PSScriptRoot '.env'
$envExample = Join-Path $PSScriptRoot '.env.example'

function Get-EnvValue([string]$Name) {
    if (-not (Test-Path $envFile)) { return '' }
    $line = Get-Content $envFile | Where-Object { $_ -match "^\s*$Name\s*=" } | Select-Object -First 1
    if ($line) { return ($line -replace "^\s*$Name\s*=", '').Trim() }
    return ''
}

function Set-EnvValue([string]$Name, [string]$Value) {
    $lines = @()
    if (Test-Path $envFile) { $lines = @(Get-Content $envFile) }
    $found = $false
    $lines = $lines | ForEach-Object {
        if ($_ -match "^\s*$Name\s*=") { $found = $true; "$Name=$Value" } else { $_ }
    }
    if (-not $found) { $lines += "$Name=$Value" }
    # UTF-8 without BOM so docker compose parses the first line correctly
    [System.IO.File]::WriteAllText($envFile, (($lines -join "`n") + "`n"), (New-Object System.Text.UTF8Encoding($false)))
}

function Read-SecretText([string]$Prompt) {
    $secure = Read-Host -Prompt $Prompt -AsSecureString
    return [System.Net.NetworkCredential]::new('', $secure).Password.Trim()
}

# --- Docker available? ---------------------------------------------------
if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    Write-Host 'Docker was not found. Install Docker Desktop and try again.' -ForegroundColor Red
    exit 1
}
docker info 2>$null | Out-Null
if ($LASTEXITCODE -ne 0) {
    Write-Host 'Docker is installed but not running. Start Docker Desktop and try again.' -ForegroundColor Red
    exit 1
}

if ($Down) {
    docker compose down
    exit $LASTEXITCODE
}

# --- Single .env for Java, Python and React ------------------------------
if (-not (Test-Path $envFile)) {
    Copy-Item $envExample $envFile
    Write-Host 'Created .env from .env.example' -ForegroundColor Yellow
}

# --- API key: asked on every start ---------------------------------------
$current = Get-EnvValue 'ANTHROPIC_API_KEY'
$hasKey  = $current -like 'sk-ant-*'

if ($hasKey) {
    $masked = $current.Substring(0, 10) + '...' + $current.Substring($current.Length - 4)
    $input  = Read-SecretText "ANTHROPIC_API_KEY ($masked) - paste a new key or press Enter to keep it"
    if ($input) { $current = $input }
} else {
    Write-Host 'ANTHROPIC_API_KEY is not set. Add your Anthropic API key (sk-ant-...).' -ForegroundColor Yellow
    $current = Read-SecretText 'ANTHROPIC_API_KEY'
}

if ($current -notlike 'sk-ant-*') {
    Write-Host 'That is not a valid Anthropic API key (it should start with sk-ant-). Nothing was started.' -ForegroundColor Red
    exit 1
}
Set-EnvValue 'ANTHROPIC_API_KEY' $current

# --- Build and start -----------------------------------------------------
docker compose up --build -d
if ($LASTEXITCODE -ne 0) {
    Write-Host 'docker compose failed. See the output above.' -ForegroundColor Red
    exit $LASTEXITCODE
}

$frontendPort = Get-EnvValue 'FRONTEND_PORT'; if (-not $frontendPort) { $frontendPort = '5173' }
$backendPort  = Get-EnvValue 'BACKEND_PORT';  if (-not $backendPort)  { $backendPort  = '8000' }
$javaPort     = Get-EnvValue 'JAVA_PORT';     if (-not $javaPort)     { $javaPort     = '8080' }

Write-Host 'Waiting for the services to be ready...' -NoNewline
$ready = $false
for ($i = 0; $i -lt 60 -and -not $ready; $i++) {
    try {
        $h = Invoke-RestMethod -Uri "http://localhost:$backendPort/api/health" -TimeoutSec 5
        if ($h.mcpConnected) { $ready = $true }
    } catch { }
    if (-not $ready) { Write-Host '.' -NoNewline; Start-Sleep -Seconds 3 }
}
Write-Host ''

if ($ready) {
    Write-Host 'Everything is up:' -ForegroundColor Green
} else {
    Write-Host 'Services did not become healthy in time. Check: docker compose logs' -ForegroundColor Red
}
Write-Host "  Chat (React)  http://localhost:$frontendPort"
Write-Host "  FastAPI       http://localhost:$backendPort/api/health"
Write-Host "  Java API      http://localhost:$javaPort/swagger-ui.html"
Write-Host '  Stop          .\start.ps1 -Down'

if ($Logs) { docker compose logs -f }
