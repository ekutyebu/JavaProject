$ErrorActionPreference = "Stop"

Write-Host "Checking environment..."

# 1. Check Java
try {
    $javaVer = java -version 2>&1
    Write-Host "Java found."
} catch {
    Write-Error "Java is not installed or not in PATH. Please install JDK 17+ and try again."
    exit 1
}

# 2. Check Maven
try {
    mvn -version | Out-Null
    Write-Host "Maven is already installed globaly."
    exit 0
} catch {
    Write-Host "Maven not found globally. Checking local cache..."
}

$toolsDir = Join-Path $PSScriptRoot ".tools"
$mavenVer = "3.9.6"
$mavenDirName = "apache-maven-$mavenVer"
$mavenHome = Join-Path $toolsDir $mavenDirName
$mavenBin = Join-Path $mavenHome "bin"

if (-not (Test-Path $mavenBin)) {
    Write-Host "Downloading Maven $mavenVer..."
    New-Item -ItemType Directory -Force -Path $toolsDir | Out-Null
    
    $url = "https://dlcdn.apache.org/maven/maven-3/$mavenVer/binaries/apache-maven-$mavenVer-bin.zip"
    $zipPath = Join-Path $toolsDir "maven.zip"
    
    Invoke-WebRequest -Uri $url -OutFile $zipPath
    
    Write-Host "Extracting Maven..."
    Expand-Archive -Path $zipPath -DestinationPath $toolsDir -Force
    Remove-Item $zipPath
} 

Write-Host "Setting up local Maven environment..."
$env:PATH = "$mavenBin;$env:PATH"

Write-Host "Maven setup complete."
mvn -version
