# Chance Picture · 智能协同云图库

基于 [yu-picture 第 3 期](https://github.com/liyupi/yu-picture/tree/f43d24ad77f5c7f67c4fc9b05e1e5b935e61f441) 的学习项目。当前版本支持注册、登录、退出、管理员用户管理和权限校验。

## 本地启动

本地验证环境为 JDK 8、Maven 3.8、MySQL 8、Node.js 22 和 npm 10。

### 后端

1. 在 MySQL 中执行 [建表脚本](chance-picture-backend/sql/create_table.sql)，创建 `chance_picture` 数据库和 `user` 表。
2. 进入 `chance-picture-backend`，将 `src/main/resources/application.example.yml` 复制为同目录的 `application.yml`。如果已有本地配置，请保留原文件。
3. 按实际情况修改数据库地址，设置环境变量 `SPRING_DATASOURCE_USERNAME` 和 `SPRING_DATASOURCE_PASSWORD`，也可直接在本地 `application.yml` 填写。该文件已被 Git 忽略。
4. 运行 `mvn spring-boot:run`，可访问 [健康检查](http://127.0.0.1:8123/api/health) 和 [接口文档](http://127.0.0.1:8123/api/doc.html)。

### 前端

进入 `chance-picture-frontend`，执行以下命令。

```sh
npm ci --legacy-peer-deps
npm run dev
```

访问 [首页](http://127.0.0.1:5173/)。Vite 会将 `/api` 请求转发至本机的 8123 端口。
