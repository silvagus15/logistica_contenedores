# Script para compilar el proyecto con Java 21
# Uso: .\build.ps1

Write-Host "Configurando Java 21..." -ForegroundColor Cyan
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$env:PATH = "C:\Program Files\Java\jdk-21\bin;$env:PATH"

Write-Host "Verificando version de Java:" -ForegroundColor Yellow
java -version

Write-Host "`nCompilando proyecto..." -ForegroundColor Green
mvn clean install -DskipTests

if ($LASTEXITCODE -eq 0) {
    Write-Host "`nCompilacion exitosa!" -ForegroundColor Green
} else {
    Write-Host "`nError en la compilacion" -ForegroundColor Red
    exit $LASTEXITCODE
}
