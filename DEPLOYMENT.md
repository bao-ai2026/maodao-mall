# 华为云ECS部署指南

## 一、环境准备

### 1.1 购买华为云服务

**必需服务：**
1. **ECS弹性云服务器**
   - 规格：建议2核4GB及以上
   - 操作系统：CentOS 7.x 或 Ubuntu 18.04+
   - 网络：配置安全组开放8080端口

2. **RDS for MySQL**
   - 版本：MySQL 8.0
   - 规格：根据业务需求选择
   - 记录连接地址、端口、用户名、密码

3. **DCS for Redis**
   - 版本：Redis 6.x
   - 规格：根据业务需求选择
   - 记录连接地址、端口、密码

4. **DMS for RocketMQ**
   - 版本：RocketMQ 4.9.x
   - 规格：根据业务需求选择
   - 记录NameServer地址

### 1.2 本地环境要求

- JDK 1.8+
- Maven 3.6+
- Node.js 16+（前端构建）

## 二、解决Lombok编译问题

### 2.1 方案一：安装Lombok插件（推荐）

**在IDE中安装：**
1. IntelliJ IDEA：Settings → Plugins → 搜索"Lombok" → Install
2. Eclipse：下载lombok.jar，运行安装程序
3. VSCode：扩展市场搜索"Lombok Annotations Support" → Install

**确保IDE已启用Annotation Processing：**
- IntelliJ IDEA：Settings → Build, Execution, Deployment → Compiler → Annotation Processors → Enable annotation processing

### 2.2 方案二：手动添加Getter/Setter

如果Lombok仍有问题，可以手动为所有实体类添加getter/setter方法。已为Product实体类添加示例。

### 2.3 方案三：使用IDE生成

1. 在IDE中打开实体类
2. 使用IDE的"Generate"功能生成Getter和Setter
3. IntelliJ IDEA：Alt+Insert → Getter and Setter
4. Eclipse：Source → Generate Getters and Setters

## 三、配置文件修改

### 3.1 创建生产环境配置

复制配置模板：
```bash
cd ecommerce-backend/src/main/resources
cp application-prod.yml.example application-prod.yml
```

### 3.2 修改配置文件

编辑 `application-prod.yml`，填入华为云服务信息：

```yaml
spring:
  # MySQL配置（RDS）
  datasource:
    url: jdbc:mysql://your-rds-endpoint:3306/ecommerce?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: your-db-username
    password: your-db-password

  # Redis配置（DCS）
  redis:
    host: your-redis-endpoint
    port: 6379
    password: your-redis-password

# RocketMQ配置（DMS）
rocketmq:
  name-server: your-rocketmq-nameserver:9876

# JWT密钥（请修改为强密钥）
jwt:
  secret: your-very-strong-jwt-secret-key-at-least-256-bits
```

## 四、编译打包

### 4.1 后端打包

```bash
cd ecommerce-backend

# 清理并编译
mvn clean compile

# 打包（跳过测试）
mvn clean package -DskipTests

# 生成的JAR包位于
ls -lh target/ecommerce-backend-1.0.0.jar
```

### 4.2 前端打包

```bash
cd ecommerce-frontend

# 安装依赖
npm install

# 生产构建
npm run build

# 生成的静态文件位于dist目录
ls -lh dist/
```

## 五、部署到ECS

### 5.1 上传文件到ECS

**使用SCP上传：**
```bash
# 上传JAR包
scp target/ecommerce-backend-1.0.0.jar root@your-ecs-ip:/opt/ecommerce/

# 上传配置文件
scp src/main/resources/application-prod.yml root@your-ecs-ip:/opt/ecommerce/config/

# 上传前端静态文件
scp -r dist/* root@your-ecs-ip:/var/www/html/
```

**或使用SFTP工具（如FileZilla）上传。**

### 5.2 数据库初始化

```bash
# 连接到RDS MySQL
mysql -h your-rds-endpoint -u your-username -p

# 执行初始化脚本
source /path/to/init.sql
```

### 5.3 启动应用

**方式一：直接启动**
```bash
cd /opt/ecommerce

# 使用生产配置启动
java -jar ecommerce-backend-1.0.0.jar --spring.profiles.active=prod
```

**方式二：指定外部配置文件**
```bash
java -jar ecommerce-backend-1.0.0.jar \
  --spring.config.location=/opt/ecommerce/config/application-prod.yml
```

**方式三：使用环境变量**
```bash
export SPRING_PROFILES_ACTIVE=prod
export SERVER_PORT=8080
java -jar ecommerce-backend-1.0.0.jar
```

**方式四：后台运行（推荐）**
```bash
nohup java -jar ecommerce-backend-1.0.0.jar \
  --spring.profiles.active=prod \
  > /var/log/ecommerce/app.log 2>&1 &
```

### 5.4 使用Systemd管理（推荐）

创建服务文件 `/etc/systemd/system/ecommerce.service`：

```ini
[Unit]
Description=Ecommerce Application
After=syslog.target network.target

[Service]
Type=simple
User=root
WorkingDirectory=/opt/ecommerce
ExecStart=/usr/bin/java -jar /opt/ecommerce/ecommerce-backend-1.0.0.jar --spring.profiles.active=prod
ExecStop=/bin/kill -15 $MAINPID
Restart=on-failure
RestartSec=10

[Install]
WantedBy=multi-user.target
```

管理服务：
```bash
# 重新加载systemd配置
systemctl daemon-reload

# 启动服务
systemctl start ecommerce

# 停止服务
systemctl stop ecommerce

# 重启服务
systemctl restart ecommerce

# 查看状态
systemctl status ecommerce

# 查看日志
journalctl -u ecommerce -f

# 设置开机自启
systemctl enable ecommerce
```

## 六、配置外部访问

### 6.1 安全组配置

在华为云控制台配置ECS安全组：

**入站规则：**
- 端口8080：应用访问端口
- 端口80/443：前端访问端口（如需部署前端）

### 6.2 Nginx反向代理（可选）

安装Nginx：
```bash
yum install nginx  # CentOS
apt install nginx  # Ubuntu
```

配置Nginx `/etc/nginx/conf.d/ecommerce.conf`：

```nginx
upstream backend {
    server 127.0.0.1:8080;
}

server {
    listen 80;
    server_name your-domain.com;

    # 前端静态文件
    location / {
        root /var/www/html;
        index index.html;
        try_files $uri $uri/ /index.html;
    }

    # API代理
    location /api {
        proxy_pass http://backend;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```

重启Nginx：
```bash
systemctl restart nginx
systemctl enable nginx
```

## 七、验证部署

### 7.1 检查应用状态

```bash
# 检查进程
ps aux | grep java

# 检查端口
netstat -tlnp | grep 8080

# 检查日志
tail -f /var/log/ecommerce/app.log
```

### 7.2 测试API

```bash
# 测试健康检查
curl http://localhost:8080/api/actuator/health

# 测试商品列表
curl http://localhost:8080/api/products

# 外部访问测试
curl http://your-ecs-ip:8080/api/products
```

### 7.3 访问Swagger文档

浏览器访问：`http://your-ecs-ip:8080/api/swagger-ui/`

## 八、常见问题排查

### 8.1 应用无法启动

**检查日志：**
```bash
tail -f /var/log/ecommerce/app.log
```

**常见原因：**
1. 数据库连接失败：检查RDS配置和安全组
2. Redis连接失败：检查DCS配置
3. RocketMQ连接失败：检查DMS配置
4. 端口被占用：检查8080端口

### 8.2 数据库连接问题

```bash
# 测试MySQL连接
mysql -h your-rds-endpoint -u your-username -p

# 检查安全组是否允许ECS访问RDS
```

### 8.3 内存不足

调整JVM参数：
```bash
java -Xms512m -Xmx1024m -jar ecommerce-backend-1.0.0.jar
```

### 8.4 防火墙问题

```bash
# 检查防火墙状态
systemctl status firewalld  # CentOS
systemctl status ufw        # Ubuntu

# 开放端口
firewall-cmd --add-port=8080/tcp --permanent  # CentOS
firewall-cmd --reload

ufw allow 8080  # Ubuntu
```

## 九、监控与维护

### 9.1 日志管理

```bash
# 查看应用日志
tail -f /var/log/ecommerce/app.log

# 查看系统日志
journalctl -u ecommerce -f

# 日志轮转配置
# /etc/logrotate.d/ecommerce
/var/log/ecommerce/*.log {
    daily
    rotate 30
    compress
    missingok
    notifempty
}
```

### 9.2 性能监控

```bash
# 查看Java进程
jps -l

# 查看内存使用
jstat -gc <pid>

# 线程dump
jstack <pid> > thread_dump.txt

# 内存dump
jmap -dump:format=b,file=heap.hprof <pid>
```

### 9.3 定期备份

```bash
# 数据库备份脚本
#!/bin/bash
DATE=$(date +%Y%m%d)
mysqldump -h your-rds-endpoint -u your-username -p'your-password' ecommerce > /backup/ecommerce_$DATE.sql

# 添加到crontab
0 2 * * * /opt/ecommerce/backup.sh
```

## 十、更新部署

### 10.1 应用更新

```bash
# 停止服务
systemctl stop ecommerce

# 备份旧版本
cp /opt/ecommerce/ecommerce-backend-1.0.0.jar /opt/ecommerce/ecommerce-backend-1.0.0.jar.bak

# 上传新版本
scp target/ecommerce-backend-1.0.0.jar root@your-ecs-ip:/opt/ecommerce/

# 启动服务
systemctl start ecommerce

# 检查状态
systemctl status ecommerce
```

### 10.2 配置更新

```bash
# 修改配置文件
vim /opt/ecommerce/config/application-prod.yml

# 重启应用使配置生效
systemctl restart ecommerce
```

## 十一、安全建议

1. **修改默认端口**：更改application-prod.yml中的server.port
2. **使用HTTPS**：配置SSL证书
3. **限制访问**：通过安全组限制IP访问
4. **定期更新**：定期更新系统和应用
5. **监控日志**：定期检查异常日志
6. **数据备份**：定期备份数据库

## 十二、性能优化

### 12.1 JVM调优

```bash
java -Xms1g -Xmx2g \
     -XX:+UseG1GC \
     -XX:MaxGCPauseMillis=200 \
     -XX:+HeapDumpOnOutOfMemoryError \
     -jar ecommerce-backend-1.0.0.jar
```

### 12.2 连接池优化

在application-prod.yml中调整：
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 10
      
  redis:
    lettuce:
      pool:
        max-active: 16
        max-idle: 8
```

---

**部署完成后，访问：**
- 应用地址：http://your-ecs-ip:8080/api
- Swagger文档：http://your-ecs-ip:8080/api/swagger-ui/
- 前端地址：http://your-ecs-ip（如配置了Nginx）
