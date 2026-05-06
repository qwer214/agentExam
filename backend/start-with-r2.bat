@echo off
chcp 65001
REM Cloudflare R2 存储配置启动脚本（Windows）
REM 在使用前，请将以下环境变量值替换为您的实际配置

REM 是否启用 R2 存储（true/false）
set R2_ENABLED=true

REM R2 Access Key ID（从 Cloudflare R2 控制台获取）
set R2_ACCESS_KEY=your-access-key-here

REM R2 Secret Access Key（从 Cloudflare R2 控制台获取）
set R2_SECRET_KEY=your-secret-key-here

REM R2 端点 URL（格式: https://<account-id>.r2.cloudflarestorage.com）
set R2_ENDPOINT=https://your-account-id.r2.cloudflarestorage.com

REM R2 存储桶名称
set R2_BUCKET_NAME=exam-images

REM R2 公共访问 URL 前缀
REM 若使用自定义域: https://images.your-domain.com
REM 若使用默认 URL: https://<account-id>.r2.dev/<bucket-name>
set R2_PUBLIC_URL=https://your-account-id.r2.dev/exam-images

echo 正在启动在线考试系统后端服务...
echo R2 存储状态: %R2_ENABLED%

REM 启动 Spring Boot 应用
java -jar target/onlineexam-0.0.1-SNAPSHOT.jar

pause
