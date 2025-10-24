# 使用官方的 JDK 17 基础镜像
FROM openjdk:17-jdk-slim

# 设置工作目录
WORKDIR /app

# 将 sentinel-dashboard-1.8.8.jar 文件复制到容器中
COPY sentinel-dashboard.jar /app/

EXPOSE 8718 8719

# 设置启动命令
CMD ["java", "-jar", "/app/sentinel-dashboard.jar"]