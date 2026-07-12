#!/bin/bash
echo "=== PMS-PLM 停止脚本 ==="

APP_HOME=$(cd "$(dirname "$0")/.." && pwd)
PID_FILE="$APP_HOME/app.pid"

if [ -f "$PID_FILE" ]; then
    PID=$(cat "$PID_FILE")
    if kill -0 "$PID" 2>/dev/null; then
        echo "正在停止 PID: $PID ..."
        kill "$PID"
        sleep 3
        if kill -0 "$PID" 2>/dev/null; then
            echo "强制停止..."
            kill -9 "$PID"
        fi
        echo "已停止"
    else
        echo "PID $PID 不存在"
    fi
    rm -f "$PID_FILE"
fi

# 查找并停止所有 java 进程
PIDS=$(ps aux | grep "pms-plm" | grep -v grep | awk '{print $2}')
if [ -n "$PIDS" ]; then
    echo "清理残留进程: $PIDS"
    echo "$PIDS" | xargs kill 2>/dev/null
fi

echo "停止完成"
