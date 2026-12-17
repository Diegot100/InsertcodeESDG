
@echo off
if "%JAVA_HOME%"=="" if exist "C:\Program Files\Android\Android Studio\jbr\bin\java.exe" set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"
start "eventos-service 8081" cmd /k "cd /d %~dp0eventos-service && gradlew.bat bootRun"
start "camaras-service 8082" cmd /k "cd /d %~dp0camaras-service && gradlew.bat bootRun"
