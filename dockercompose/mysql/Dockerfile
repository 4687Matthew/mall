FROM mysql:8.0

# 设置环境变量
ENV TZ=Asia/Shanghai

# 复制初始化脚本
COPY 1-init.sql /docker-entrypoint-initdb.d/
COPY 2-mysql-schema.sql /docker-entrypoint-initdb.d/
COPY 3-seata.sql /docker-entrypoint-initdb.d/
COPY 4-mall.sql /docker-entrypoint-initdb.d/

# 创建自定义配置文件
RUN echo "[mysqld]" > /etc/mysql/conf.d/custom.cnf && \
    echo "character-set-server=utf8mb4" >> /etc/mysql/conf.d/custom.cnf && \
    echo "collation-server=utf8mb4_unicode_ci" >> /etc/mysql/conf.d/custom.cnf && \
    echo "default-authentication-plugin=mysql_native_password" >> /etc/mysql/conf.d/custom.cnf && \
    echo "port=23306" >> /etc/mysql/conf.d/custom.cnf && \
    echo "# ====== binlog ======" >> /etc/mysql/conf.d/custom.cnf && \
    echo "server-id= 1"      >> /etc/mysql/conf.d/custom.cnf && \
    echo "log_bin= mysql-bin" >> /etc/mysql/conf.d/custom.cnf && \
    echo "binlog_format= ROW"     >> /etc/mysql/conf.d/custom.cnf \