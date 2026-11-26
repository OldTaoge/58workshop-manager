@echo off
echo ========================================
echo 资源预约管理系统 - 后端启动脚本
echo ========================================
echo.

cd backend

echo 正在启动后端服务...
echo 服务地址: http://localhost:8080/api
echo H2控制台: http://localhost:8080/api/h2-console
echo.

call mvn spring-boot:run
