#!/bin/bash

# 医疗云盘系统启动脚本
# 适用于Linux/Mac系统

echo "正在启动医疗云盘系统..."
echo

# 检查Node.js是否安装
if ! command -v node &> /dev/null; then
    echo "❌ 错误：未检测到Node.js，请先安装Node.js"
    exit 1
fi

echo "✅ Node.js已安装"

# 检查npm是否安装
if ! command -v npm &> /dev/null; then
    echo "❌ 错误：未检测到npm，请检查Node.js安装"
    exit 1
fi

echo "✅ npm已安装"

# 检查node_modules是否存在
if [ ! -d "node_modules" ]; then
    echo "📦 检测到首次启动，正在安装依赖..."
    echo
    npm install
    if [ $? -ne 0 ]; then
        echo "❌ 错误：依赖安装失败，请检查网络连接和package.json配置"
        exit 1
    fi
    echo "✅ 依赖安装完成"
else
    echo "✅ 依赖已安装"
fi

echo
echo "🚀 正在启动开发服务器..."
echo "📍 启动完成后将自动打开浏览器访问 http://localhost:8080"
echo
echo "💡 提示："
echo "   - 按 Ctrl+C 可以停止服务器"
echo "   - 启动过程可能需要一些时间，请耐心等待"
echo

# 启动Vue开发服务器
npm run serve

if [ $? -ne 0 ]; then
    echo "❌ 错误：服务器启动失败，请检查端口是否被占用或配置是否正确"
    exit 1
fi