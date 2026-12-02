@echo off
echo Cleaning and Building All Services...
echo.

cd /d "%~dp0"

echo [1/10] Building Eureka Server...
cd eureka-server
call mvn clean install -DskipTests
cd ..

echo [2/10] Building API Gateway...
cd api-gateway
call mvn clean install -DskipTests
cd ..

echo [3/10] Building User Service...
cd user-service
call mvn clean install -DskipTests
cd ..

echo [4/10] Building Student Service...
cd student-service
call mvn clean install -DskipTests
cd ..

echo [5/10] Building Session Service...
cd session-service
call mvn clean install -DskipTests
cd ..

echo [6/10] Building Mentor Service...
cd mentor-service
call mvn clean install -DskipTests
cd ..

echo [7/10] Building Feedback Service...
cd feedback-service
call mvn clean install -DskipTests
cd ..

echo [8/10] Building Rating Service...
cd rating-service
call mvn clean install -DskipTests
cd ..

echo [9/10] Building Session Notes Service...
cd session-notes-service
call mvn clean install -DskipTests
cd ..

echo [10/10] Building Admin Service...
cd admin-service
call mvn clean install -DskipTests
cd ..

echo.
echo ========================================
echo All services built successfully!
echo ========================================
echo.
pause
