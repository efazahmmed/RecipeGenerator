@echo off
cd /d "%~dp0"
javac -encoding UTF-8 -d build RecipeGenerator.java RecipeTest.java || goto fail
java -cp build RecipeTest || goto fail
echo Open http://127.0.0.1:8080 in your browser
java -cp "build;mysql-connector-j-9.3.0.jar" RecipeGenerator
:fail
pause
