@echo off
title Qiwen文件管理系统快速启动
echo 正在启动Qiwen文件管理系统...

if not exist "node_modules" (
    echo 首次启动，正在安装依赖...
    npm install
)

echo 正在启动开发服务器...
npm run serve
pause