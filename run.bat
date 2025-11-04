@echo off
echo Starting ServiceNest Platform...
echo.
echo Make sure PostgreSQL is running and database is configured!
echo Default database: servicenest
echo Default user: servicenest_user
echo Default password: servicenest_pass
echo.
echo Starting application...
mvn spring-boot:run
pause