# Create lib directory
New-Item -ItemType Directory -Force -Path "lib"

# Download SQLite JDBC if it doesn't exist
$sqliteUrl = "https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.1.0/sqlite-jdbc-3.45.1.0.jar"
$sqliteFile = "lib\sqlite-jdbc-3.45.1.0.jar"

if (-not (Test-Path $sqliteFile)) {
    Write-Host "Downloading sqlite-jdbc..."
    Invoke-WebRequest -Uri $sqliteUrl -OutFile $sqliteFile
}

# Compile all Java files
Write-Host "Compiling Java sources..."
$javaFiles = Get-ChildItem -Path "src\main\java" -Filter "*.java" -Recurse | Select-Object -ExpandProperty FullName
$fileList = "sources.txt"
$javaFiles | Out-File -FilePath $fileList -Encoding ascii

# Compile using javac
cmd.exe /c "javac -cp ""lib\sqlite-jdbc-3.45.1.0.jar"" -d bin @sources.txt"

Write-Host "Compilation complete."
