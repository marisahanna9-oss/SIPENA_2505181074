@echo off
cd /d "%~dp0"
java -jar lib\junit-platform-console-standalone-1.10.3.jar execute ^
  --class-path build\classes;build\test\classes ^
  --scan-class-path build\test\classes ^
  --disable-banner
pause