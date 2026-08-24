@echo off
setlocal enabledelayedexpansion

if not exist ".\byt3_out" mkdir ".\byt3_out"
del /Q ".\byt3_out\*"

call gradlew.bat clean
call gradlew.bat chiseledBuild

for /D %%d in (.\versions\*) do (
    set "ver=%%~nxd"
    for %%f in ("%%d\build\libs\byt3plugin-*.jar") do (
        set "filename=%%~nf"
        echo copying byt3 plugin !ver! to byt3_out!
        copy "%%f" ".\byt3_out\!filename!-!ver!.jar"
    )
)

endlocal
