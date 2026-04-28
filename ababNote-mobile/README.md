# ababNote-mobile

这是一个先行版移动网页，直接调用本机 Spring Boot 后端接口。

## 当前接口地址

前端默认请求：

```text
http://192.168.43.11:8080/note
```

如果电脑换了网络，记得同步修改 [app.js](E:\IDEA\ababNote\ababNote-mobile\app.js) 里的 `API_BASE_URL`。

## 本地打开方式

最简单的方式是直接双击打开 [index.html](E:\IDEA\ababNote\ababNote-mobile\index.html)。

更稳的方式是起一个本地静态服务，例如在当前目录执行：

```powershell
python -m http.server 5500
```

然后手机浏览器访问：

```text
http://你的电脑IP:5500
```

## 功能

- 打开页面自动读取便签
- 点击保存写回后端
- 点击刷新重新拉取最新内容
- 当前适配的后端约定：
  - `GET /note` 返回纯文本
  - `PUT /note` 接收 `{ "note": "..." }`
