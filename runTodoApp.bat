@echo off
setlocal

set "CP=%CD%"

rem Optional: If you have sqlite-jdbc jar, put it in this folder.
rem Example jar name: sqlite-jdbc-3.46.1.3.jar
for %%F in (sqlite-jdbc*.jar) do (
  set "CP=%CD%;%%F"
)

javac -cp "%CP%" TodoApp.java
java  -cp "%CP%" TodoApp
endlocal

