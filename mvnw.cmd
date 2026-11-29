@echo off
setlocal
set "DIR=%~dp0"
"%DIR%.mvn_tools\bin\mvn.cmd" -Dmaven.repo.local="%DIR%.m2_repo" %*
