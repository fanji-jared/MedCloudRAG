@echo off
title 医疗云盘系统
echo 正在启动医疗云盘系统...
echo.

REM ���Node.js�Ƿ�װ
node --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ? ����δ��⵽Node.js�����Ȱ�װNode.js
    pause
    exit /b 1
)

echo ? Node.js�Ѱ�װ

REM ���npm�Ƿ�װ
npm --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ? ����δ��⵽npm������Node.js��װ
    pause
    exit /b 1
)

echo ? npm�Ѱ�װ

REM ���node_modules�Ƿ����
if not exist "node_modules" (
    echo ?? ��⵽�״����������ڰ�װ����...
    echo.
    npm install
    if %errorlevel% neq 0 (
        echo ? ����������װʧ�ܣ������������Ӻ�package.json����
        pause
        exit /b 1
    )
    echo ? ������װ���
) else (
    echo ? �����Ѱ�װ
)

echo.
echo ?? ������������������...
echo ?? ������ɺ��Զ������������ http://localhost:8080
echo.
echo ?? ��ʾ��
echo   - �� Ctrl+C ����ֹͣ������
echo   - �������̿�����ҪһЩʱ�䣬�����ĵȴ�
echo.

REM ����Vue����������
npm run serve

if %errorlevel% neq 0 (
    echo ? ���󣺷���������ʧ�ܣ�����˿��Ƿ�ռ�û������Ƿ���ȷ
    pause
)

echo.
echo ��������˳�...
pause >nul