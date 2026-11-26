@echo off
echo ========================================
echo 资源预约管理系统 - 前端启动脚本
echo ========================================
echo.

cd frontend

if not exist node_modules (
    echo 检测到未安装依赖，正在安装...
    call npm install
    echo.
)

echo 正在启动前端开发服务器...
echo 访问地址: http://localhost:5173
echo.

call npm run dev
