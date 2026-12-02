@echo off
set BASE=%~dp0
set MVN=C:\Users\91839\.m2\wrapper\dists\apache-maven-3.9.16-bin\5grr65jo27hi51sujmtcldfovl\apache-maven-3.9.16\bin\mvn.cmd

echo =============================================
echo  STEP 1: Setting environment variables
echo =============================================
set DB_PASSWORD=root
set DB_USERNAME=root
set AWS_ACCESS_KEY_ID=dummy
set AWS_SECRET_ACCESS_KEY=dummy
set AWS_REGION=us-east-1
set MAIL_USERNAME=mentorconnect.notify@gmail.com
set MAIL_PASSWORD=dummy

echo =============================================
echo  STEP 2: Rebuilding all services...
echo  (This will take 3-5 minutes)
echo =============================================
cd /d "%BASE%"
call "%MVN%" clean package -DskipTests
if %errorlevel% neq 0 (
    echo BUILD FAILED! Check errors above.
    pause
    exit /b 1
)
echo BUILD SUCCESS!

echo =============================================
echo  STEP 3: Starting Eureka Server (port 8761)
echo =============================================
start "Eureka Server" cmd /k "set DB_PASSWORD=root && java -jar "%BASE%eureka-server\target\eureka-server-1.0.0.jar""
echo Waiting 25 seconds for Eureka to start...
timeout /t 25 /nobreak >nul

echo =============================================
echo  STEP 4: Starting all microservices...
echo =============================================
start "User Service"         cmd /k "set DB_PASSWORD=root && java -jar "%BASE%user-service\target\user-service-1.0.0.jar""
timeout /t 15 /nobreak >nul

start "Student Service"      cmd /k "set DB_PASSWORD=root && java -jar "%BASE%student-service\target\student-service-1.0.0.jar""
timeout /t 10 /nobreak >nul

start "Mentor Service"       cmd /k "set DB_PASSWORD=root && java -jar "%BASE%mentor-service\target\mentor-service-1.0.0.jar""
timeout /t 10 /nobreak >nul

start "Session Service"      cmd /k "set DB_PASSWORD=root && java -jar "%BASE%session-service\target\session-service-1.0.0.jar""
timeout /t 10 /nobreak >nul

start "Feedback Service"     cmd /k "set DB_PASSWORD=root && java -jar "%BASE%feedback-service\target\feedback-service-1.0.0.jar""
timeout /t 10 /nobreak >nul

start "Rating Service"       cmd /k "set DB_PASSWORD=root && java -jar "%BASE%rating-service\target\rating-service-1.0.0.jar""
timeout /t 10 /nobreak >nul

start "Session Notes Service" cmd /k "set DB_PASSWORD=root && java -jar "%BASE%session-notes-service\target\session-notes-service-1.0.0.jar""
timeout /t 10 /nobreak >nul

start "Admin Service"        cmd /k "set DB_PASSWORD=root && java -jar "%BASE%admin-service\target\admin-service-1.0.0.jar""
timeout /t 10 /nobreak >nul

start "Report Service"       cmd /k "set DB_PASSWORD=root && java -jar "%BASE%report-service\target\report-service-1.0.0.jar""
timeout /t 10 /nobreak >nul

start "Notification Service" cmd /k "set DB_PASSWORD=root && set MAIL_PASSWORD=dummy && java -jar "%BASE%notification-service\target\notification-service-1.0.0.jar""
timeout /t 10 /nobreak >nul

start "API Gateway"          cmd /k "set DB_PASSWORD=root && java -jar "%BASE%api-gateway\target\api-gateway-1.0.0.jar""

echo.
echo =============================================
echo  ALL SERVICES STARTED!
echo  Wait 2-3 more minutes for all to be UP
echo =============================================
echo  Eureka Dashboard : http://localhost:8761
echo  API Gateway      : http://localhost:8090
echo  UI               : Open ui\index.html
echo  Login            : admin / admin123
echo =============================================
echo.
pause
