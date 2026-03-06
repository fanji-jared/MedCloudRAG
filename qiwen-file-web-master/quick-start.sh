#!/bin/bash
# 智能医疗网盘系统 - 快速启动脚本

echo "======================================="
echo "智能医疗网盘系统前端 - 快速启动"
echo "======================================="
echo ""

# 检查Node.js和npm
if ! command -v node &> /dev/null; then
    echo "❌ 错误: 未找到Node.js，请先安装Node.js"
    echo "下载地址: https://nodejs.org/"
    exit 1
fi

echo "✅ Node.js 版本: $(node --version)"
echo "✅ npm 版本: $(npm --version)"
echo ""

# 检查依赖是否已安装
if [ ! -d "node_modules" ]; then
    echo "📦 正在安装依赖..."
    npm install
    echo "✅ 依赖安装完成"
else
    echo "✅ 依赖已存在"
fi

echo ""
echo "🚀 启动开发服务器..."
echo "项目将自动在浏览器中打开: http://localhost:8080"
echo ""
echo "可用的菜单项:"
echo "  • 网盘 - 医疗文件管理"
echo "  • 知识库 - 知识库管理"
echo "  • 智能问答 - AI问答系统"
echo "  • 系统管理 - 管理员功能"
echo "  • 个人中心 - 用户信息管理"
echo ""
echo "提示: 按 Ctrl+C 停止服务器"
echo ""

npm run serve
