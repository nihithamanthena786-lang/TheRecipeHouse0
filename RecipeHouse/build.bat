@echo off
REM 1. change this path to YOUR Tomcat folder
set TOMCAT_HOME=C:\apache-tomcat-9.0.90

if not exist WebContent\WEB-INF\classes mkdir WebContent\WEB-INF\classes
javac -encoding UTF-8 -cp "%TOMCAT_HOME%\lib\servlet-api.jar" -d WebContent\WEB-INF\classes src\com\recipehouse\*.java
if errorlevel 1 goto error

xcopy /E /I /Y WebContent "%TOMCAT_HOME%\webapps\RecipeHouse"
echo.
echo Done! Start Tomcat and open http://localhost:8080/RecipeHouse/
goto end
:error
echo Compile error - read the messages above.
:end
pause
