@echo off
REM Compile the project
if not exist out mkdir out
javac -cp "lib\*" -d out *.java

REM Build classpath string from lib folder
setLocal EnableDelayedExpansion
set CP=out
for %%i in ("lib\*.jar") do set CP=!CP!;"%%i"

REM Run the app silently in the background
start javaw -cp !CP! InventoryDriver
