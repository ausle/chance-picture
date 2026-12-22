# Chance Picture · 智能协同云图库

基于 [yu-picture 第 4 期](https://github.com/liyupi/yu-picture/tree/60923d67cd78614670f8281b8539084bc40a54c2) 的学习项目。在用户模块基础上，新增图片搜索、分类与标签筛选、上传、编辑、详情、下载和后台管理。

## 本地启动

本地验证环境为 JDK 8、Maven 3.8、MySQL 8、Node.js 22 和 npm 10。

### 后端

1. 在 MySQL 中执行 [建表脚本](chance-picture-backend/sql/create_table.sql)，创建 `chance_picture` 数据库以及 `user` 和 `picture` 表。如果已完成第 3 期，只需在该库执行脚本中“图片表”部分。
2. 进入 `chance-picture-backend`，将 `src/main/resources/application.example.yml` 复制为同目录的 `application.yml`。如果已有本地配置，请保留原文件。
3. 按实际情况修改数据库地址，设置环境变量 `SPRING_DATASOURCE_USERNAME` 和 `SPRING_DATASOURCE_PASSWORD`，也可直接在本地 `application.yml` 填写。该文件已被 Git 忽略。
4. 运行 `mvn spring-boot:run`，可访问 [健康检查](http://127.0.0.1:8123/api/health) 和 [接口文档](http://127.0.0.1:8123/api/doc.html)。

### 图片存储

图片列表、筛选和详情查询可以在没有腾讯云 COS 密钥的情况下运行，启动前请确认已创建 `picture` 表。

上传图片需要管理员账号。请在本地 `application.yml` 末尾取消 `cos.client` 配置块的注释，填写存储桶访问域名 `host`（含 https 前缀）、`secretId`、`secretKey`、地域 `region` 和存储桶全名 `bucket`，再重启后端。请勿将真实密钥写入示例配置或提交到 Git。

### 前端

进入 `chance-picture-frontend`，执行以下命令。

```sh
npm ci --legacy-peer-deps
npm run dev
```

访问 [首页](http://127.0.0.1:5173/)。Vite 会将 `/api` 请求转发至本机的 8123 端口。
