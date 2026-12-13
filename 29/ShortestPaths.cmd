@echo off
setlocal
cd /d "%~dp0"
chcp 65001 >nul
set "JDK="
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\javac.exe" set "JDK=%JAVA_HOME%\bin\"
for /d %%G in ("%USERPROFILE%\.jdks\*") do if exist "%%~fG\bin\javac.exe" set "JDK=%%~fG\bin\"
echo Введите число вершин и матрицу весов.
"%JDK%java.exe" -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 ShortestPaths.java
pause
