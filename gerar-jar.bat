@echo off
rem Gera dist\GerenciadorAlunos.jar a partir do codigo da pasta src (com o driver do MySQL dentro).
rem Rode sempre que mudar o codigo, para o atalho "Abrir Gerenciador" abrir a versao nova.
rem Precisa do JDK 17 ou mais novo (o javac). Feche o sistema antes de rodar.
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
    echo JDK nao encontrado: instale o JDK 17 ou mais novo, por exemplo em https://adoptium.net
    pause
    exit /b 1
)

if exist build rmdir /s /q build
mkdir build\classes

echo Compilando...
javac --release 17 -encoding UTF-8 -cp "lib\*" -sourcepath src -d build\classes src\Main.java
if errorlevel 1 goto erro

echo Colocando o driver do MySQL dentro do .jar...
pushd build\classes
for %%J in (..\..\lib\*.jar) do jar xf "%%J"
if exist META-INF\MANIFEST.MF del META-INF\MANIFEST.MF
popd

echo Gerando dist\GerenciadorAlunos.jar...
jar cfe dist\GerenciadorAlunos.jar Main -C build\classes .
if errorlevel 1 goto erro

rmdir /s /q build
echo.
echo Pronto! O atalho ja abre a versao nova.
pause
exit /b 0

:erro
echo.
echo Deu erro. Se o sistema estiver aberto, feche e rode de novo.
if exist build rmdir /s /q build
pause
exit /b 1
