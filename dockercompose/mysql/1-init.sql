-- 创建用户和授权（关键修复）
CREATE USER IF NOT EXISTS 'seata'@'%' IDENTIFIED BY 'seata';
CREATE USER IF NOT EXISTS 'nacos'@'%' IDENTIFIED BY 'nacos';
CREATE USER IF NOT EXISTS 'canal'@'%' IDENTIFIED BY 'canal';

-- 授予跨数据库权限
GRANT ALL PRIVILEGES ON seata.* TO 'seata'@'%';
GRANT ALL PRIVILEGES ON nacos.* TO 'nacos'@'%';

-- 1. 复制权限
GRANT SELECT, REPLICATION SLAVE, REPLICATION CLIENT ON *.* TO 'canal'@'%';

FLUSH PRIVILEGES;