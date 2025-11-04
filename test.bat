@echo off
echo Running ServiceNest Tests...
echo.
mvn test
echo.
echo Generating Code Coverage Report...
mvn jacoco:report
echo.
echo Coverage report available at: target/site/jacoco/index.html
pause