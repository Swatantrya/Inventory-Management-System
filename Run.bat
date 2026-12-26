@echo off
cd /d "%~dp0"
if not exist out mkdir out
javac -encoding UTF-8 -d out Main.java DBConnection.java Product.java InventoryManager.java InventoryGUI.java
if errorlevel 1 goto fail
java -cp "out;lib/*" Main %1
if not errorlevel 1 exit /b 0
:fail
echo Check JDK 21 and make sure the entire ZIP was extracted.
pause
exit /b 1
