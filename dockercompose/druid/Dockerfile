#FROM apache/druid:31.0.2
#
#COPY conf /opt/druid/conf

# 直接从包含Druid的原始镜像开始，在其基础上安装工具
FROM apache/druid:31.0.2 AS druid_base

# 阶段二：切换到完整操作系统
FROM debian:12-slim

# 1. 从第一阶段复制 Druid
COPY --from=druid_base /opt/druid /opt/druid
COPY conf /opt/druid/conf

# 2. 设置时区
RUN ln -fs /usr/share/zoneinfo/Asia/Shanghai /etc/localtime && \
    echo 'Asia/Shanghai' >/etc/timezone && \
    dpkg-reconfigure -f noninteractive tzdata

# 2. 安装必要工具：仅保留 Java 和 Perl，移除 curl, procps
# 使用no-install-recommends避免安装非直接依赖的推荐包
# 2. 换国内源（文件不存在就新建一份）
RUN apt-get update && apt-get install -y --no-install-recommends \
    openjdk-17-jre-headless \
    perl \
    && apt-get clean \
    && rm -rf /var/lib/apt/lists/*

# 3. 优化启动脚本：直接内联命令，无需单独脚本文件
# 设置工作目录，避免后续命令中频繁使用 cd
WORKDIR /opt/druid

# 直接使用 CMD 执行启动流程，无需创建额外的脚本文件
CMD ["/bin/bash", "-c", " \
    echo '环境检查：'; \
    which java && java -version; \
    which perl && perl -v | head -2; \
    echo '启动Druid...'; \
    exec ./bin/start-micro-quickstart \
"]