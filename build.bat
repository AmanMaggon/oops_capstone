@echo off
if not exist lib mkdir lib
if not exist lib\sqlite-jdbc-3.45.1.0.jar (
    echo Downloading sqlite-jdbc...
    powershell -Command "Invoke-WebRequest -Uri https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.45.1.0/sqlite-jdbc-3.45.1.0.jar -OutFile lib\sqlite-jdbc-3.45.1.0.jar"
)
if not exist lib\slf4j-api-1.7.36.jar (
    echo Downloading slf4j-api...
    powershell -Command "Invoke-WebRequest -Uri https://repo1.maven.org/maven2/org/slf4j/slf4j-api/1.7.36/slf4j-api-1.7.36.jar -OutFile lib\slf4j-api-1.7.36.jar"
)
if not exist lib\slf4j-simple-1.7.36.jar (
    echo Downloading slf4j-simple...
    powershell -Command "Invoke-WebRequest -Uri https://repo1.maven.org/maven2/org/slf4j/slf4j-simple/1.7.36/slf4j-simple-1.7.36.jar -OutFile lib\slf4j-simple-1.7.36.jar"
)
if not exist lib\flatlaf-3.4.1.jar (
    echo Downloading FlatLaf...
    powershell -Command "Invoke-WebRequest -Uri https://repo1.maven.org/maven2/com/formdev/flatlaf/3.4.1/flatlaf-3.4.1.jar -OutFile lib\flatlaf-3.4.1.jar"
)

if not exist bin mkdir bin

echo Compiling Java sources...
dir /s /b src\main\java\*.java > sources.txt
javac -cp "lib\sqlite-jdbc-3.45.1.0.jar;lib\slf4j-api-1.7.36.jar;lib\flatlaf-3.4.1.jar" -d bin @sources.txt
echo Compilation complete.
