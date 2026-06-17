@echo off
setlocal

rem Runs the file-based DB version (no sqlite-jdbc jar required)

set "CP=%CD%"

javac -cp "%CP%" TodoAppFileDB.java
java  -cp "%CP%" TodoAppFileDB

endlocal

