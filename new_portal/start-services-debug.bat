@echo off
echo Starting services with debug logging...

start "Eureka Server" cmd /k "cd eureka-server && mvn spring-boot:run"
timeout /t 10

start "API Gateway" cmd /k "cd api-gateway && mvn spring-boot:run"
timeout /t 5

start "User Service" cmd /k "cd user-service && mvn spring-boot:run"
timeout /t 5

start "Exam Service" cmd /k "cd exam-service && mvn spring-boot:run"
timeout /t 5

start "Question Service" cmd /k "cd question-service && mvn spring-boot:run"
timeout /t 5

start "Notification Service" cmd /k "cd notification-service && mvn spring-boot:run"

echo All services started! Check individual windows for logs.
pause