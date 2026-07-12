#!/bin/bash
set -e

echo "=== PMS-PLM 启动脚本 ==="

APP_HOME=$(cd "$(dirname "$0")/.." && pwd)
JAVA_HOME=${JAVA_HOME:-/usr/lib/jvm/java-11-openjdk}

echo "1. 检查环境..."
command -v java >/dev/null 2>&1 || { echo "错误: Java 未安装"; exit 1; }
echo "   Java: $(java -version 2>&1 | head -1)"

# MySQL 检查
if command -v mysql >/dev/null 2>&1; then
    mysql -uroot -proot -e "SELECT 1" >/dev/null 2>&1 && echo "   MySQL: OK" || echo "   警告: MySQL 连接失败"
else
    echo "   警告: MySQL 客户端未安装"
fi

# Redis 检查
if command -v redis-cli >/dev/null 2>&1; then
    redis-cli ping >/dev/null 2>&1 && echo "   Redis: OK" || echo "   警告: Redis 连接失败"
else
    echo "   警告: Redis 客户端未安装"
fi

# MinIO 检查
curl -s http://localhost:9000/minio/health/live >/dev/null 2>&1 && echo "   MinIO: OK" || echo "   警告: MinIO 连接失败"

echo "2. 初始化数据库..."
if [ -f "$APP_HOME/deploy/init-data.sh" ]; then
    bash "$APP_HOME/deploy/init-data.sh" || echo "   警告: 数据库初始化失败，继续..."
fi

echo "3. 构建项目..."
cd "$APP_HOME"
if [ -f "pom.xml" ]; then
    mvn clean package -DskipTests -q
    echo "   后端构建完成"
fi

if [ -f "pms-frontend/package.json" ]; then
    bash "$APP_HOME/deploy/build-frontend.sh" || echo "   警告: 前端构建失败"
fi

echo "4. 启动服务..."
JAR_FILE=$(find "$APP_HOME/pms-api/target" -name "*.jar" 2>/dev/null | head -1)
if [ -n "$JAR_FILE" ]; then
    nohup java -jar "$JAR_FILE" --spring.profiles.active=prod > "$APP_HOME/logs/app.log" 2>&1 &
    echo "   后端启动 PID: $!"
else
    echo "   警告: 未找到 jar 文件"
fi

echo "5. 健康检查..."
sleep 10
for i in {1..30}; do
    if curl -s http://localhost:8080/health >/dev/null 2>&1; then
        echo "   服务启动成功!"
        curl -s http://localhost:8080/health | head -c 200
        echo ""
        exit 0
    fi
    sleep 2
done
echo "   警告: 健康检查超时"
