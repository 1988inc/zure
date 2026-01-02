@echo off
set BASEDIR=%~dp0..
java -cp "%BASEDIR%\lib\zure.jar;%BASEDIR%\drivers\*" com.zure.Main %*
