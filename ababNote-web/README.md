# ababNote Web

项目官网和管理后台，目录分为：

```text
frontend  Vue 3 官网 + 管理后台
backend   Spring Boot API
```

## 数据库

先在 MySQL 执行：

```sql
source backend/src/main/resources/schema.sql;
```

默认数据库名是 `abab_note_web`，连接配置在 `backend/src/main/resources/application.yml`。

## 管理员与密钥配置

后端第一次启动时会按环境变量创建管理员：

```text
ABAB_NOTE_WEB_ADMIN_USERNAME=admin
ABAB_NOTE_WEB_ADMIN_PASSWORD=<set-a-strong-password>
ABAB_NOTE_WEB_TOKEN_SECRET=<set-a-long-random-secret>
```

不要把真实密码或 token secret 写进 Git。需要本地覆盖时，可以使用环境变量或未提交的 `application-local.yml`。

## 下载文件

下载信息默认保存为：

```text
/download/abab-note.zip
/download/app-release.apk
```

服务器文件放在：

```text
/home/static/download/abab-note.zip
/home/static/download/app-release.apk
```

官网部署在 `/ababnote/` 子路径下；API 和下载文件继续保留在根路径 `/api/**`、`/download/**`。前端子路径由 Vite `base: '/ababnote/'` 和 Vue Router `createWebHistory(import.meta.env.BASE_URL)` 共同控制。

Nginx 可以这样映射：

```nginx
location /download/ {
    alias /home/static/download/;
}

location /api/ {
    proxy_pass http://127.0.0.1:8090/api/;
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
}

location = / {
    return 302 /ababnote/;
}

location = /admin {
    return 302 /ababnote/admin;
}

location = /ababnote {
    return 301 /ababnote/;
}

location /ababnote/ {
    alias /home/web/frontend/;
    try_files $uri $uri/ /ababnote/index.html;
}
```

## 本地启动

后端：

```bash
cd backend
mvn -s settings.xml spring-boot:run
```

前端：

```bash
cd frontend
npm install
npm run dev
```

官网访问 `http://localhost:5174/ababnote/`，管理后台访问 `http://localhost:5174/ababnote/admin`。

## 打包部署

后端：

```bash
cd backend
mvn -s settings.xml clean package -DskipTests
java -jar target/ababNote-web-backend-0.0.1.jar
```

前端：

```bash
cd frontend
npm install
npm run build
```

把 `frontend/dist` 上传到服务器，例如 `/home/web/frontend`，并按上面的 Nginx 子路径规则发布到 `/ababnote/`。

`backend/settings.xml` 已经把 Maven 本地仓库固定为 `E:\IDEA\repository`，不会使用 C 盘默认仓库。
