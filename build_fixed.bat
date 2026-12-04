
@echo off
setlocal

REM ===== Always run from the project root =====
cd /d "%~dp0"

REM ===== Configure Tomcat =====
set "TOMCAT_HOME=C:\Users\nihit\Downloads\WebProgramming\apache-tomcat-9.0.124-windows-x64\apache-tomcat-9.0.124"

set "SERVLET_API=%TOMCAT_HOME%\lib\servlet-api.jar"
set "CLASSES=WebContent\WEB-INF\classes"
set "DEPLOY=%TOMCAT_HOME%\webapps\RecipeHouse"

REM ===== Check Tomcat =====
if not exist "%SERVLET_API%" (
    echo ERROR: servlet-api.jar not found.
    echo Check your TOMCAT_HOME path.
    goto error
)

REM ===== Create classes directory =====
if not exist "%CLASSES%" mkdir "%CLASSES%"

REM ===== Compile Java files =====
echo Compiling RecipeHouse Java files...

javac -encoding UTF-8 -cp "%SERVLET_API%" -d "%CLASSES%" src\com\recipehouse\*.java

if errorlevel 1 goto error

REM ===== Check deployment directory =====
if not exist "%TOMCAT_HOME%\webapps" (
    echo ERROR: Tomcat webapps folder not found.
    goto error
)

REM ===== Deploy application =====
if exist "%DEPLOY%" rmdir /S /Q "%DEPLOY%"

xcopy /E /I /Y "WebContent" "%DEPLOY%" >nul

if errorlevel 1 goto error

echo.
echo BUILD SUCCESSFUL!
echo Deployed to: %DEPLOY%
echo Open: http://localhost:8080/RecipeHouse/

goto end

:error
echo.
echo BUILD FAILED. Check the error messages above.

:end
pause
endlocal
