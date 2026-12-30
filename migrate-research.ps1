param(
    [string]$Database = 'vueworkdb_teach',
    [string]$DbHost = '127.0.0.1',
    [int]$DbPort = 3306,
    [string]$DbUser = 'root',
    [Security.SecureString]$DbPassword,
    [string]$MysqlPath = 'mysql.exe'
)
$ErrorActionPreference = 'Stop'
if (-not $DbPassword) { $DbPassword = Read-Host 'MySQL password' -AsSecureString }
$mysqlCommand = Get-Command $MysqlPath -ErrorAction Stop
$info = New-Object Diagnostics.ProcessStartInfo
$info.FileName = $mysqlCommand.Source
$info.UseShellExecute = $false
$info.CreateNoWindow = $true
$info.RedirectStandardInput = $true
$info.RedirectStandardOutput = $true
$info.RedirectStandardError = $true
$info.StandardOutputEncoding = [Text.Encoding]::UTF8
$info.StandardErrorEncoding = [Text.Encoding]::UTF8
# Password stays in the child environment and never appears in process arguments.
$info.EnvironmentVariables['MYSQL_PWD'] = [Net.NetworkCredential]::new('', $DbPassword).Password
$escapedArgs = @('--no-defaults', '--default-character-set=utf8mb4', '--protocol=TCP', '--host', $DbHost, '--port', "$DbPort", '--user', $DbUser, $Database)
foreach ($arg in $escapedArgs) {
    if ($arg -match '["\r\n]') { throw 'Invalid database connection argument.' }
}
$info.Arguments = ($escapedArgs | ForEach-Object { '"' + $_ + '"' }) -join ' '
$process = New-Object Diagnostics.Process
$process.StartInfo = $info
try {
    [void]$process.Start()
    $outputTask = $process.StandardOutput.ReadToEndAsync()
    $errorTask = $process.StandardError.ReadToEndAsync()
    $sqlBytes = [Text.Encoding]::UTF8.GetBytes([IO.File]::ReadAllText((Join-Path $PSScriptRoot 'java-teach/sql/migrations/20261228_research_acceptance.sql'), [Text.Encoding]::UTF8))
    $process.StandardInput.BaseStream.Write($sqlBytes, 0, $sqlBytes.Length)
    $process.StandardInput.BaseStream.Close()
    $process.WaitForExit()
    $outputText = $outputTask.GetAwaiter().GetResult()
    $errorText = $errorTask.GetAwaiter().GetResult()
    if ($outputText) { Write-Host $outputText }
    if ($process.ExitCode -ne 0) { throw "Research migration failed: $errorText" }
    Write-Host 'Research schema and permissions are up to date.'
} finally { $process.Dispose() }
