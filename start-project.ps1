param(
    [string]$Database = 'vueworkdb_teach',
    [string]$DbUser = 'root',
    [int]$DbPort = 3306,
    [Security.SecureString]$DbPassword,
    [string]$JavaHome = 'D:\JDK8',
    [switch]$Rebuild,
    [switch]$Migrate
)

$ErrorActionPreference = 'Stop'
$projectRoot = $PSScriptRoot
$backendDir = Join-Path $projectRoot 'java-teach'
$frontendDir = Join-Path $projectRoot 'vue3-teach'
$runtimeDir = Join-Path $projectRoot '.runtime'
$jarPath = Join-Path $backendDir 'ruoyi-admin\target-local\ruoyi-admin.jar'
New-Item -ItemType Directory -Force -Path $runtimeDir | Out-Null

function Test-LocalPort([int]$Port) {
    $client = New-Object Net.Sockets.TcpClient
    try { $client.Connect('127.0.0.1', $Port); return $true }
    catch { return $false }
    finally { $client.Dispose() }
}

if (-not (Test-Path (Join-Path $JavaHome 'bin\java.exe'))) {
    throw 'Set -JavaHome to a JDK 8 or JDK 11 installation.'
}

if ($Migrate -and (Test-LocalPort 8880)) {
    throw 'Stop the running backend before applying the database migration.'
}

if ($Rebuild -or -not (Test-Path $jarPath)) {
    $oldJavaHome = $env:JAVA_HOME
    $oldPath = $env:Path
    Push-Location $backendDir
    try {
        $env:JAVA_HOME = $JavaHome
        $env:Path = "$JavaHome\bin;$env:Path"
        & mvn.cmd -Plocal-run -pl ruoyi-admin -am package -DskipTests '-Dmaven.jar.forceCreation=true' -B -ntp
        if ($LASTEXITCODE -ne 0) { throw 'Backend build failed.' }
    }
    finally {
        Pop-Location
        $env:JAVA_HOME = $oldJavaHome
        $env:Path = $oldPath
    }
}

if (-not (Test-LocalPort 8880)) {
    if (-not $DbPassword) { $DbPassword = Read-Host 'MySQL password' -AsSecureString }
    if ($Migrate) {
        & (Join-Path $projectRoot 'migrate-research.ps1') -Database $Database -DbUser $DbUser -DbPort $DbPort -DbPassword $DbPassword
    }
    $environmentNames = @('GCAL_DB_URL', 'GCAL_DB_USER', 'GCAL_DB_PASSWORD', 'GCAL_TOKEN_SECRET', 'GCAL_LOG_PATH')
    $savedEnvironment = @{}
    foreach ($name in $environmentNames) {
        $savedEnvironment[$name] = [Environment]::GetEnvironmentVariable($name, 'Process')
    }
    try {
        $env:GCAL_DB_URL = "jdbc:mysql://127.0.0.1:$DbPort/${Database}?useUnicode=true&characterEncoding=utf8&serverTimezone=GMT%2B8"
        $env:GCAL_DB_USER = $DbUser
        $env:GCAL_DB_PASSWORD = [Net.NetworkCredential]::new('', $DbPassword).Password
        $secretBytes = New-Object byte[] 64
        $rng = [Security.Cryptography.RandomNumberGenerator]::Create()
        try { $rng.GetBytes($secretBytes) } finally { $rng.Dispose() }
        $env:GCAL_TOKEN_SECRET = [Convert]::ToBase64String($secretBytes)
        $env:GCAL_LOG_PATH = (Join-Path $runtimeDir 'logs').Replace('\', '/')
        $uploadDir = (Join-Path $runtimeDir 'uploads').Replace('\', '/')
        $backend = Start-Process -FilePath (Join-Path $JavaHome 'bin\java.exe') `
            -ArgumentList @('-jar', ('"' + $jarPath + '"'), '--server.address=127.0.0.1', ('"--ruoyi.profile=' + $uploadDir + '"')) `
            -WorkingDirectory $backendDir -WindowStyle Hidden -PassThru `
            -RedirectStandardOutput (Join-Path $runtimeDir 'backend.out.log') `
            -RedirectStandardError (Join-Path $runtimeDir 'backend.err.log')
    }
    finally {
        foreach ($name in $environmentNames) {
            [Environment]::SetEnvironmentVariable($name, $savedEnvironment[$name], 'Process')
        }
    }
    $ready = $false
    for ($attempt = 0; $attempt -lt 90; $attempt++) {
        if ($backend.HasExited) { throw "Backend exited. Check $runtimeDir\backend.out.log and backend.err.log" }
        try {
            $response = Invoke-RestMethod 'http://127.0.0.1:8880/api/v1/system/user/getCaptcha' -TimeoutSec 2
            if ($response.code -eq 200) { $ready = $true; break }
        } catch { }
        Start-Sleep -Seconds 1
    }
    if (-not $ready) { throw "Backend is not ready. Check $runtimeDir\backend.out.log" }
    Write-Host "Backend started (PID $($backend.Id))."
}

if (-not (Test-LocalPort 7789)) {
    if (-not (Test-Path (Join-Path $frontendDir 'node_modules\vite\bin\vite.js'))) {
        Push-Location $frontendDir
        try {
            & npm.cmd ci --no-audit --no-fund
            if ($LASTEXITCODE -ne 0) { throw 'Frontend dependency installation failed.' }
        } finally { Pop-Location }
    }
    $oldBrowser = $env:BROWSER
    try {
        $env:BROWSER = 'none'
        $frontend = Start-Process -FilePath (Get-Command node.exe).Source `
            -ArgumentList @('node_modules/vite/bin/vite.js', '--host', '127.0.0.1', '--strictPort') `
            -WorkingDirectory $frontendDir -WindowStyle Hidden -PassThru `
            -RedirectStandardOutput (Join-Path $runtimeDir 'frontend.out.log') `
            -RedirectStandardError (Join-Path $runtimeDir 'frontend.err.log')
        $frontendReady = $false
        for ($attempt = 0; $attempt -lt 30; $attempt++) {
            if ($frontend.HasExited) { throw "Frontend exited. Check $runtimeDir\frontend.err.log" }
            if (Test-LocalPort 7789) { $frontendReady = $true; break }
            Start-Sleep -Seconds 1
        }
        if (-not $frontendReady) { throw 'Frontend did not become ready.' }
        Write-Host "Frontend started (PID $($frontend.Id))."
    } finally { $env:BROWSER = $oldBrowser }
}

Write-Host 'Open http://127.0.0.1:7789/'
