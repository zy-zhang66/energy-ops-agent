@echo off
REM D7/D9/D10: run the offline evaluation set and write results to data/eval/results/.
REM Usage: scripts\evaluate.bat baseline
set ROUND=%1
if "%ROUND%"=="" set ROUND=baseline
echo [energy-ops-agent] Evaluating round: %ROUND%
echo Implement EvalRunner (src/test/java) then call it here, e.g.:
echo   mvn -Dtest=EvalRunner test -Dround=%ROUND%
