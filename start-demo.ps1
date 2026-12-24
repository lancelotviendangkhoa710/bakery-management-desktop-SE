$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

$jdkPath = Get-ChildItem 'C:/Program Files/Eclipse Adoptium' -Directory -Filter 'jdk-21*' -ErrorAction SilentlyContinue |
    Sort-Object Name -Descending | Select-Object -First 1
if ($jdkPath) {
    $env:JAVA_HOME = $jdkPath.FullName
    $env:PATH = "$env:JAVA_HOME/bin;$env:PATH"
}

$mavenCommand = Get-Command mvn.cmd -ErrorAction SilentlyContinue
$mavenPath = if ($mavenCommand) { $mavenCommand.Source } else {
    Join-Path $env:USERPROFILE '.codex/tools/apache-maven-3.9.9/bin/mvn.cmd'
}
if (-not (Test-Path -LiteralPath $mavenPath)) {
    throw 'Không tìm thấy Maven. Hãy cài Maven và thêm vào PATH.'
}

$oracleContainer = docker ps -a --filter 'name=^bakery-oracle$' --format '{{.Names}}'
if ($LASTEXITCODE -ne 0) {
    throw 'Hãy mở Docker Desktop, chờ Docker sẵn sàng rồi chạy lại.'
}
if ($oracleContainer -eq 'bakery-oracle') {
    docker start bakery-oracle | Out-Null
    if ($LASTEXITCODE -ne 0) { throw 'Không khởi động được Oracle demo.' }
    Write-Host 'Đang chờ Oracle sẵn sàng...'
    $oracleReady = $false
    for ($attempt = 0; $attempt -lt 60; $attempt++) {
        $health = docker inspect --format '{{.State.Health.Status}}' bakery-oracle
        if ($health -eq 'healthy') { $oracleReady = $true; break }
        Start-Sleep -Seconds 2
    }
    if (-not $oracleReady) { throw 'Oracle chưa sẵn sàng. Kiểm tra docker logs bakery-oracle.' }
} else {
    throw 'Chưa có container bakery-oracle. Xem docs/deployment.md để cài đặt CSDL.'
}

& $mavenPath javafx:run
if ($LASTEXITCODE -ne 0) { throw 'Ứng dụng chưa khởi chạy được; xem lỗi ở phía trên.' }
