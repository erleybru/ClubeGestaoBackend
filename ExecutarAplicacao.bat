@ECHO OFF
REM Script corrigido para compilar e executar a aplicacao
REM Data: 24 de fevereiro de 2026
REM Objetivo: Compilar JAR e executar aplicacao Spring Boot

SETLOCAL ENABLEDELAYEDEXPANSION

ECHO.
ECHO ╔═══════════════════════════════════════════════════════════════════╗
ECHO ║  Executando Aplicacao Spring Boot - ASSUNEB                       ║
ECHO ╚═══════════════════════════════════════════════════════════════════╝
ECHO.

REM Definir diretorio do projeto
SET PROJECT_DIR=c:\Desenv\JavaProjects\ASSUNEB\associacao_spring_boot_20251208
SET JAVA_HOME=%PROJECT_DIR%\openJdk-25\bin\java.exe

ECHO [1/5] Navegando para diretorio do projeto...
cd /d "%PROJECT_DIR%"
IF ERRORLEVEL 1 (
    ECHO ERRO: Nao foi possivel navegar para %PROJECT_DIR%
    PAUSE
    EXIT /B 1
)
ECHO OK: %PROJECT_DIR%
ECHO.

ECHO [2/5] Limpando compilacoes anteriores...
ECHO Removendo pasta target/...
IF EXIST target (
    RD /S /Q target
)
ECHO OK: Limpeza concluida
ECHO.

ECHO [3/5] Compilando projeto com Maven...
ECHO Executando: mvnw.cmd clean package -DskipTests
call .\mvnw.cmd clean package -DskipTests
IF ERRORLEVEL 1 (
    ECHO.
    ECHO ERRO: Compilacao falhou!
    ECHO Por favor, verifique os logs acima.
    PAUSE
    EXIT /B 1
)
ECHO OK: Compilacao concluida
ECHO.

ECHO [4/5] Localizando JAR gerado...
IF EXIST target\associacao-0.0.1-SNAPSHOT.jar (
    ECHO OK: JAR encontrado em target\associacao-0.0.1-SNAPSHOT.jar
) ELSE (
    ECHO ERRO: JAR nao encontrado!
    PAUSE
    EXIT /B 1
)
ECHO.

ECHO [5/5] Iniciando aplicacao...
ECHO.
ECHO ═══════════════════════════════════════════════════════════════════
ECHO  Aplicacao iniciando em porta 8080
ECHO  Logs serão exibidos abaixo:
ECHO ═══════════════════════════════════════════════════════════════════
ECHO.

REM Executar com Java 25 do projeto
"%JAVA_HOME%" -jar target\associacao-0.0.1-SNAPSHOT.jar

ECHO.
ECHO ═══════════════════════════════════════════════════════════════════
ECHO  Aplicacao finalizada
ECHO ═══════════════════════════════════════════════════════════════════
ECHO.

PAUSE
