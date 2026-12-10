$here = $PSScriptRoot
Start-Transcript -Path (Join-Path $here 'run-v2-log.txt') -Force | Out-Null
try {
    $ErrorActionPreference = 'Stop'
    $jdk = Get-ChildItem 'C:\Program Files\Eclipse Adoptium', 'C:\Program Files\Java', 'C:\Program Files\Microsoft' -Directory -ErrorAction SilentlyContinue | Where-Object { $_.Name -match '^jdk-?17' } | Select-Object -First 1
    if ($jdk) { $env:JAVA_HOME = $jdk.FullName; $env:Path = "$($jdk.FullName)\bin;$env:Path" }
    $mvn = Get-ChildItem (Join-Path $env:USERPROFILE 'tools') -Directory -Filter 'apache-maven*' -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($mvn) { $env:Path = "$($mvn.FullName)\bin;$env:Path" }
    Write-Host "JAVA_HOME = $env:JAVA_HOME"
    cmd /c "java -version 2>&1"
    cmd /c "mvn -v 2>&1"
    $work = Join-Path $env:USERPROFILE 'sqat-v2'
    if (Test-Path $work) { Remove-Item $work -Recurse -Force }
    New-Item -ItemType Directory $work | Out-Null
    Set-Location $work
    Write-Host 'Downloading repository...'
    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
    Invoke-WebRequest 'https://github.com/elsezz/SQAT_labs/archive/refs/heads/main.zip' -OutFile repo.zip -UseBasicParsing
    Expand-Archive repo.zip -DestinationPath . -Force
    Set-Location 'SQAT_labs-main'
    Select-String -Path pom.xml -Pattern '<version>2.0.0</version>' | Select-Object -First 1 | ForEach-Object { Write-Host "pom: $($_.Line.Trim())" }
    Write-Host 'Running mvn clean test...'
    cmd /c "mvn -B -Dstyle.color=never clean test > mvn-v2.txt 2>&1"
    $out = Join-Path $here 'surefire-v2'
    if (Test-Path $out) { Remove-Item $out -Recurse -Force }
    New-Item -ItemType Directory $out | Out-Null
    Copy-Item 'target\surefire-reports\TEST-*.xml' $out
    Copy-Item 'target\surefire-reports\*.txt' $out
    Copy-Item mvn-v2.txt $here -Force
    Write-Host ''
    Select-String -Path mvn-v2.txt -Pattern 'Tests run:|BUILD' | Select-Object -Last 10 | ForEach-Object { Write-Host $_.Line }
    Write-Host ''
    Write-Host 'DONE'
}
catch {
    Write-Host ''
    Write-Host "ERROR: $($_.Exception.Message)" -ForegroundColor Red
}
Stop-Transcript | Out-Null
Read-Host 'Press Enter to close'
