@echo off
echo ===================================================
echo COMPILATION DU PROJET SUPERMARCHE...
echo ===================================================
javac -encoding UTF-8 -cp . *.java
if %errorlevel% neq 0 (
    echo.
    echo [ERREUR] La compilation a echoue !
    pause
    exit /b %errorlevel%
)
echo Compilation reussie !
echo.
echo ===================================================
echo LANCEMENT DU SERVEUR...
echo ===================================================
echo Ouvrez votre navigateur a l'adresse : http://localhost:8080/
echo (Appuyez sur Ctrl+C pour arreter le serveur)
echo.
java -cp . Main
pause
