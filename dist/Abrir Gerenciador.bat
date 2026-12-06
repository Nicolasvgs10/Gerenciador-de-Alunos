@echo off
rem Abre o Gerenciador de Alunos.
rem Usa o Java instalado no computador; se nao houver, usa o Java que vem com o VS Code.
rem O banco.properties precisa estar nesta mesma pasta.
cd /d "%~dp0"

where javaw >nul 2>nul
if %errorlevel%==0 (
    start "" javaw -jar "GerenciadorAlunos.jar"
    exit /b
)

for /d %%E in ("%USERPROFILE%\.vscode\extensions\redhat.java-*") do (
    for /d %%J in ("%%E\jre\*") do (
        if exist "%%J\bin\javaw.exe" set "JAVAW=%%J\bin\javaw.exe"
    )
)

if defined JAVAW (
    start "" "%JAVAW%" -jar "GerenciadorAlunos.jar"
    exit /b
)

echo Java nao encontrado.
echo Instale o Java 17 ou mais novo (por exemplo, Eclipse Temurin: https://adoptium.net) e tente de novo.
pause
