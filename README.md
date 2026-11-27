# 用户认证系统 - 期中作业

> 基于 Spring Boot 3 + Vue 3 前后端分离实现的用户注册、登录、个人信息展示完整闭环。

---

## 一、环境要求

| 软件 | 版本 |
| --- | --- |
| JDK | 17+ |
| Maven | 3.6+ |
| Node.js | 18+ |
| npm | 9+ |
| MySQL | 8.x |

---

## 二、项目结构

```
untitled1/
├── pom.xml                  # 后端 Maven 配置
├── sql/
│   └── user_auth.sql        # 数据库建表脚本
├── src/main/                # Spring Boot 后端
│   ├── java/com/example/userauth/
│   │   ├── UserAuthApplication.java
│   │   ├── common/          # 通用类 (Result 统一响应)
│   │   ├── config/          # 配置类 (Web/CORS/密码/自动填充)
│   │   ├── controller/      # 接口层 (UserController)
│   │   ├── dto/             # 请求参数对象
│   │   ├── entity/          # 数据库实体
│   │   ├── exception/       # 异常处理
│   │   ├── mapper/          # 数据访问层 (MyBatis Plus)
│   │   ├── security/        # JWT 工具 + 认证过滤器
│   │   ├── service/         # 业务层
│   │   └── vo/              # 返回视图对象 (不含密码)
│   └── resources/application.yml
└── frontend/                # Vue 3 前端
    ├── package.json
    ├── vite.config.js
    ├── index.html
    └── src/
        ├── main.js
        ├── App.vue
        ├── style.css
        ├── api/             # axios 封装 + 接口
        ├── router/          # 路由 + 守卫
        ├── stores/          # Pinia 用户状态
        └── views/           # 页面 (Login / Register / Profile)
```

---

## 三、启动步骤

### 1. 初始化数据库

```bash
mysql -u root -p < sql/user_auth.sql
```

> 默认用户名为 `root`；密码通过环境变量 `DB_PASSWORD` 注入（`application.yml` 中为 `password: ${DB_PASSWORD:}`），
> 运行前请先设置：Windows `setx DB_PASSWORD 你的密码`，macOS/Linux `export DB_PASSWORD=你的密码`。

### 2. 启动后端（端口 8080）

```bash
# 在项目根目录
mvn spring-boot:run
```

或在 IDE 中直接运行 `UserAuthApplication.main()`。

### 3. 启动前端（端口 5173）

```bash
cd frontend
npm install
npm run dev
```

浏览器访问 `http://localhost:5173` 即可使用。

---

## 四、测试账号

| 登录名 | 密码 | 昵称 |
| --- | --- | --- |
| test | 123456 | 测试用户 |

---

## 五、接口清单

### 基础信息
- Base URL：后端 `http://localhost:8080`
- 前端通过 Vite 代理 `/api` → `http://localhost:8080/api`
- 统一响应结构：`{ "code": 200, "message": "success", "data": ... }`

### 1. 用户注册

- **路径**：`POST /api/register`
- **是否鉴权**：否
- **请求体**：
  ```json
  {
    "username": "string (3-20)",
    "password": "string (6-20)",
    "confirmPassword": "string",
    "nickname": "string",
    "email": "string (可选)"
  }
  ```
- **成功响应**：`{ "code": 200, "message": "注册成功", "data": null }`
- **失败场景**：字段为空 / 长度不符 / 两次密码不一致 / 用户名已存在

### 2. 用户登录

- **路径**：`POST /api/login`
- **是否鉴权**：否
- **请求体**：
  ```json
  {
    "username": "string",
    "password": "string"
  }
  ```
- **成功响应**：
  ```json
  {
    "code": 200,
    "message": "登录成功",
    "data": {
      "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
      "expiresIn": 86400,
      "user": {
        "id": 1,
        "username": "test",
        "nickname": "测试用户",
        "email": "test@example.com",
        "createTime": "2024-11-13T10:00:00"
      }
    }
  }
  ```
- **失败响应**：`{ "code": 400, "message": "登录名或密码错误", "data": null }`
  > 提示语故意不暴露"账号是否存在"。

### 3. 获取当前用户信息

- **路径**：`GET /api/user/info`
- **是否鉴权**：**是**（请求头须带 `Authorization: Bearer <token>`）
- **成功响应**：
  ```json
  {
    "code": 200,
    "message": "success",
    "data": {
      "id": 1,
      "username": "test",
      "nickname": "测试用户",
      "email": "test@example.com",
      "createTime": "2024-11-13T10:00:00"
    }
  }
  ```
  > 响应中 **不包含 password 字段**。
- **未登录响应**：`{ "code": 401, "message": "未登录或登录已过期", "data": null }`

### 4. 退出登录

- **路径**：`POST /api/logout`
- **是否鉴权**：是
- **说明**：JWT 为无状态方案，服务端返回成功后由前端清除本地 token。
  如需服务端强制失效，可配合 Redis 做令牌黑名单（本次未实现，作为加分项参考）。

---

## 六、技术选型说明

| 层次 | 技术 | 说明 |
| --- | --- | --- |
| 后端框架 | Spring Boot 3.2 | 快速构建 RESTful 服务 |
| ORM | MyBatis Plus 3.5 | 简化 CRUD + 自动填充 |
| 数据库 | MySQL 8.x | 关系型数据库 |
| 密码安全 | BCrypt (spring-security-crypto) | 自带随机盐，单向哈希 |
| 身份令牌 | JWT (jjwt 0.12) | 无状态，支持跨服务 |
| 接口校验 | spring-boot-starter-validation | `@Valid` 注解驱动 |
| 前端框架 | Vue 3 + Composition API | 响应式、组件化 |
| 构建工具 | Vite 5 | 极速热更新 |
| 路由 | Vue Router 4 | 含路由守卫实现前端拦截 |
| 状态管理 | Pinia | 替代 Vuex，更简洁 |
| HTTP 客户端 | Axios | 含请求/响应拦截器 |

---

## 七、安全设计要点

1. **密码存储**：使用 BCrypt 算法（每次加密自动生成 10 位随机盐），数据库中存储的是不可逆的哈希值。
2. **登录提示统一**：登录失败时统一返回"登录名或密码错误"，避免枚举用户名。
3. **敏感字段脱敏**：返回前端的 `UserVO` 类不包含 `password` 字段。
4. **服务端鉴权**：JWT 过滤器 `JwtAuthenticationFilter` 在请求进入 Controller 之前校验令牌，`/api/user/**` 受保护。
5. **CORS 限制**：`WebConfig` 中配置跨域，生产环境应收紧 `allowedOriginPattern`。
6. **密钥外置**：数据库密码通过环境变量 `DB_PASSWORD` 注入，提交代码时不会泄露；JWT 密钥保存在 `application.yml`，生产环境建议同样使用环境变量或加密配置中心。

---

## 八、使用 AI 工具说明

开发过程中参考了 AI 编程助手生成的样板代码，并在此基础上进行了以下调整与完善：
- 按课程作业要求补充了密码确认校验、前端路由守卫、统一异常处理等业务细节；
- 手工编写了 README 文档与数据库脚本的约束与索引部分；
- 所有关键逻辑（注册密码校验、BCrypt 加密、JWT 生成/解析、过滤器放行路径配置等）均已理解并可独立讲解。

---

## 九、常见运行问题

**Q：启动后端报 "Communications link failure"？**
A：检查 MySQL 是否已启动、`application.yml` 中数据库连接信息是否正确。

**Q：前端登录接口 404？**
A：确认后端已启动在 8080 端口，或修改 `vite.config.js` 中 `proxy.target`。

**Q：登录后访问个人页返回 401？**
A：确认前端请求已带 `Authorization: Bearer xxx`，刷新页面检查 localStorage 中 token 是否存在。

---

## 十、加分项实现参考（可选扩展）

| 扩展 | 实现思路 |
| --- | --- |
| 图形验证码 | 后端生成图片存入 Redis，前端展示并提交 |
| 记住我 | 延长 JWT 过期时间 + localStorage 持久化 |
| 修改密码 | 新接口校验旧密码后重新 BCrypt 加密覆盖 |
| 单元测试 | `@SpringBootTest` + MockMvc 测 Controller |
| 接口文档 | 接入 SpringDoc OpenAPI (Swagger UI) |
| 退出登录服务端失效 | Redis 维护 token 黑名单 |