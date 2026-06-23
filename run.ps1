param(
    [string]$JavaFxLib = $env:JAVAFX_LIB
)

if ([string]::IsNullOrWhiteSpace($JavaFxLib)) {
    Write-Host "Informe o caminho da pasta lib do JavaFX com -JavaFxLib ou defina JAVAFX_LIB."
    Write-Host "Exemplo: .\run.ps1 -JavaFxLib C:\javafx-sdk-21\lib"
    exit 1
}

if (!(Test-Path $JavaFxLib)) {
    Write-Host "Pasta JavaFX nao encontrada: $JavaFxLib"
    exit 1
}

New-Item -ItemType Directory -Force -Path out | Out-Null
$sources = Get-ChildItem -Recurse -Path src -Filter *.java | ForEach-Object { $_.FullName }

javac --module-path $JavaFxLib --add-modules javafx.controls -d out $sources
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

java --module-path $JavaFxLib --add-modules javafx.controls -cp out Main
