#!/bin/bash
set -e
echo "=== 构建前端 ==="
APP_HOME=$(cd "$(dirname "$0")/.." && pwd)
cd "$APP_HOME/pms-frontend"

if [ ! -d "node_modules" ]; then
    echo "安装依赖..."
    npm install --registry=https://registry.npmmirror.com
fi

echo "编译构建..."
npm run build

if [ -d "dist" ]; then
    echo "前端构建成功: $APP_HOME/pms-frontend/dist"
else
    echo "前端构建失败"
    exit 1
fi
