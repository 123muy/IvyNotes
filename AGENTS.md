# AGENTS.md — IvyNotes（春藤笔记）全栈项目开发指南

## 一、项目概述

"IvyNotes（春藤笔记）"是一个**学习笔记共享平台**，分为学生端和教师端。
- **学生端**：浏览/发布笔记、评论互动、消息通知、个人主页
- **教师端**：班级管理、干货发布、数据统计看板（ECharts）、消息中心

### 实际项目路径

| 端 | 路径 | IDE |
|------|------|------|
| 后端 Spring Boot | `C:\Users\ASUS\Documents\IvyNotes` | IntelliJ IDEA |
| 前端 Vue 3 | `C:\Users\ASUS\Desktop\春藤笔记` | VS Code |
| 数据库脚本 | `C:\Users\ASUS\Desktop\拾光笔记\sql` | SQLyog |
| 文档 | `C:\Users\ASUS\Desktop\拾光笔记\docs` | - |
| HTML 原型参考 | `C:\Users\ASUS\Desktop\拾光笔记\backend`（教师端）`春藤笔记\prototypes`（学生端） | 浏览器 |

### 技术栈（与 pom.xml 完全一致）

| 层级 | 技术 | 版本 |
|------|------|------|
| 前端框架 | Vue 3 (Composition API + `<script setup>`) | 3.5.13 |
| UI 组件库 | Element Plus | 2.9.1 |
| 状态管理 | Pinia | 2.2.6 |
| 路由 | Vue Router | 4.5.0 |
| 构建工具 | Vite | 6.0.5 |
| 图表 | ECharts + vue-echarts | 5.5.1 / 7.0.3 |
| 富文本 | Quill + @vueup/vue-quill | 2.0.2 |
| OCR | Tesseract.js | 5.1.1 |
| HTTP | Axios | 1.7.9 |
| 后端框架 | Spring Boot | **3.5.14** |
| ORM | MyBatis-Plus | **3.5.9** |
| 数据库 | MySQL | 8.0 |
| 缓存 | Redis + commons-pool2 | 7.x |
| 安全 | Spring Security + JWT (jjwt) | **0.12.6** |
| 实时通信 | WebSocket (Spring) | - |
| 文件存储 | MinIO | **8.5.10** |
| 工具类 | Hutool | **5.8.32** |
| Excel 导出 | EasyExcel | **3.3.4** |
| IP 解析 | ip2region | **2.7.0** |
| JSON | Jackson (Spring Boot 内置) | - |
| 文件上传 | commons-fileupload | **1.5** |

### Maven 坐标

```xml
<groupId>org.example</groupId>
<artifactId>IvyNotes</artifactId>
<version>0.0.1-SNAPSHOT</version>
```

**基础包名**: `org.example.ivynotes`

---

## 二、设计系统（Design Tokens）

### 2.1 学生端配色 — 春日薄荷粉

```css
:root {
  --primary: #52C4A0;       /* 薄荷绿 - 主色调 */
  --accent: #FFB7B2;        /* 樱花粉 - 点缀色 */
  --accent-deep: #F5A098;   /* 深粉 - 交互反馈 */
  --bg: #F9FBF9;            /* 全局背景 - 奶油白 */
  --card: #FFFFFF;          /* 卡片背景 */
  --text: #3D4A5C;          /* 主文字 */
  --sub: #9AA5B4;           /* 辅助文字 */
  --shadow: 0 4px 15px rgba(82,196,160,0.08);
}
```

### 2.2 教师端配色 — 青蓝琥珀

```css
.teacher-theme {
  --primary: #3A8F8F;       /* 青蓝 - 主色调 */
  --accent: #F0A050;        /* 琥珀 - 点缀色 */
  --accent-deep: #D4853A;   /* 深琥珀 */
  --bg: #F4F7F9;            /* 背景 */
  --shadow: 0 2px 12px rgba(58,143,143,0.08);
}
```

### 2.3 通用设计规范
- **圆角**：卡片 14-20px，按钮 10-12px，标签 8-10px
- **阴影**：轻柔投影，不透明度 0.08
- **字体**：`-apple-system, "PingFang SC", "Segoe UI", Roboto, sans-serif`
- **移动端适配**：`maximum-scale=1, user-scalable=no`，底部安全区 `env(safe-area-inset-bottom)`

---

## 三、目录结构

```
C:\Users\ASUS\Documents\IvyNotes\        ← IDEA 打开此目录
├── pom.xml
├── src/main/java/org/example/ivynotes/
│   ├── IvyNotesApplication.java
│   ├── config/
│   │   ├── SecurityConfig.java
│   │   ├── WebSocketConfig.java
│   │   ├── CorsConfig.java
│   │   └── RedisConfig.java
│   ├── controller/
│   │   ├── AuthController.java
│   │   ├── UserController.java
│   │   ├── NoteController.java
│   │   ├── CommentController.java
│   │   ├── ClassController.java
│   │   ├── MessageController.java
│   │   ├── UploadController.java
│   │   └── StatsController.java
│   ├── service/
│   │   └── impl/
│   ├── mapper/
│   ├── entity/
│   ├── dto/
│   ├── vo/
│   ├── common/
│   │   ├── Result.java
│   │   ├── PageResult.java
│   │   └── GlobalExceptionHandler.java
│   ├── security/
│   │   ├── JwtUtils.java
│   │   ├── JwtAuthFilter.java
│   │   └── UserDetailsServiceImpl.java
│   └── websocket/
│       └── MessageHandler.java
└── src/main/resources/
    └── application.yml（需从 .properties 改为 .yml）

C:\Users\ASUS\Desktop\春藤笔记\  ← VS Code 打开此目录
├── package.json
├── vite.config.ts
├── tsconfig.json
├── index.html
├── src/
│   ├── App.vue
│   ├── main.ts
│   ├── router/index.ts
│   ├── stores/
│   │   ├── user.ts
│   │   └── message.ts
│   ├── api/
│   │   ├── request.ts       # axios 实例 + 拦截器
│   │   ├── auth.ts
│   │   ├── note.ts
│   │   ├── user.ts
│   │   ├── comment.ts
│   │   └── upload.ts
│   ├── views/
│   │   ├── student/         # 学生端 13 个页面
│   │   ├── teacher/         # 教师端 8 个页面
│   │   └── shared/          # 404 等共享页面
│   ├── components/
│   │   └── BottomNav.vue
│   ├── composables/
│   ├── utils/
│   └── assets/styles/
│       ├── variables.css
│       └── global.css
└── prototypes/              # 原始 HTML 原型参考
```

---

## 四、数据库设计（10 张表）

| 表名 | 说明 | 类型 |
|------|------|------|
| `sys_user` | 用户表 | 业务 |
| `sys_role` | 角色表（ADMIN/TEACHER/STUDENT） | 业务 |
| `sys_user_role` | 用户-角色关联 | 关联 |
| `sys_permission` | 权限表 | 业务 |
| `sys_role_permission` | 角色-权限关联 | 关联 |
| `note` | 笔记/干货表（STUDENT/TEACHER） | 业务 |
| `comment` | 评论表（parent_id 自引用树形） | 业务 |
| `class_info` | 班级表 | 业务 |
| `user_class` | 用户-班级关联 | 关联 |
| `operation_log` | 操作日志表 | 日志 |

> 完整 SQL 见 `C:\Users\ASUS\Desktop\拾光笔记\sql\init.sql`（95 条初始数据）

---

## 五、API 设计规范

### 统一响应格式
```json
{"code": 200, "message": "success", "data": {...}}
{"code": 400, "message": "参数错误", "data": null}
{"code": 401, "message": "未登录或Token过期", "data": null}
{"code": 403, "message": "权限不足", "data": null}
```

### 核心接口（详见 `docs/api.md`）

```
POST   /api/auth/login              # 登录
POST   /api/auth/logout             # 登出
GET    /api/notes?page=&size=&type=  # 笔记列表（分页+多条件）
GET    /api/notes/{id}              # 笔记详情
POST   /api/notes                   # 发布笔记
PUT    /api/notes/{id}              # 编辑笔记
DELETE /api/notes/{id}              # 删除笔记
POST   /api/notes/{id}/star         # 收藏
GET    /api/comments?noteId={}      # 评论（树形）
POST   /api/comments                # 发表评论
GET    /api/users/me                # 当前用户
PUT    /api/users/me                # 编辑资料
PUT    /api/users/me/password       # 修改密码
GET    /api/classes/{id}/students   # 班级学生
POST   /api/upload/image            # 上传图片
GET    /api/stats/dashboard         # 统计
GET    /api/messages/unread-count   # 未读消息
GET    /api/logs                    # 操作日志
```

### WebSocket
```
ws://localhost:8080/ws/message?token=xxx
```

---

## 六、如何使用 Codex 实现本项目

### 6.1 Thread 划分

| Thread | 名称 | 职责 | 依赖 |
|--------|------|------|------|
| T0 | 📋 架构师 | 已完成：AGENTS.md、init.sql、api.md、db-schema.md | - |
| T1 | 🖥️ 后端核心 | Spring Boot 项目骨架、Entity/Mapper/Service/Controller、JWT | T0 |
| T2 | 🎨 前端框架 | ✅ 已完成：Vue 3 项目骨架、路由、Pinia、API 层、页面 stub | - |
| T3 | 📄 前端页面 | 基于原型逐页面完善 Vue 组件（详情见下方） | T2 |
| T4 | 🔧 集成联调 | WebSocket、Redis、MinIO、CORS、测试、部署 | T1+T3 |

### 6.2 前端页面开发顺序（T3 子任务）

按依赖和优先级排序，每个可独立开 Thread：

1. **Login.vue + Register.vue** — 参考 `prototypes/login.html` 和 `prototypes/register.html`
2. **Home.vue** — 参考 `prototypes/index.html`
3. **Plaza.vue** — 参考 `prototypes/plaza.html` + `backend/plaza.html`
4. **BottomNav.vue** — 底部导航栏组件
5. **NoteDetail.vue** — 参考 `backend/detail.html`（评论区树形结构）
6. **NoteEditor.vue** — 参考 `backend/editor.html`（Quill 富文本）
7. **Messages.vue** — 参考 `backend/messages.html`
8. **Profile.vue + EditProfile.vue + ChangePwd.vue** — 参考 `backend/profile.html`
9. **UserProfile.vue** — 参考 `backend/user-profile.html`
10. **Dashboard.vue**（教师端）— 参考 `backend/index.html`（ECharts）
11. **Students.vue + ClassDetail.vue** — 参考 `backend/students.html`
12. **ActiveToday.vue** — 参考 `backend/active-today.html`

### 6.3 开发环境

| 工具 | 用途 |
|------|------|
| VS Code | 打开 `C:\Users\ASUS\Desktop\春藤笔记` |
| IntelliJ IDEA | 打开 `C:\Users\ASUS\Documents\IvyNotes` |
| Postman | 测试 REST API |
| SQLyog | 管理 MySQL 数据库 |
| Docker | 运行 MySQL / Redis / MinIO |

---

## 七、代码规范

### 前端 (Vue 3)
- 使用 `<script setup lang="ts">` 语法
- 组件名 PascalCase，文件名 PascalCase
- API 调用统一放在 `src/api/` 目录
- 页面状态用 Pinia，组件内部状态用 `ref`/`reactive`
- 样式使用 Element Plus 组件 + scoped CSS
- 学生端默认配色，教师端页面加 `teacher-theme` class 覆盖

### 后端 (Spring Boot)
- 基础包：`org.example.ivynotes`
- 类名 PascalCase，方法名 camelCase
- Controller → Service → Mapper 三层调用
- 参数校验：`@Validated` + `@NotBlank` 等
- 统一响应：`Result<T>` 包装
- 日志：`@Slf4j` + `log.info/error`
- application.yml 中配置 MyBatis-Plus 逻辑删除字段为 `status`

---

## 八、注意事项

1. **IDEA 项目不要动**：后端在 `C:\Users\ASUS\Documents\IvyNotes` 中，pom.xml 已配置好
2. **引用原型设计**：`春藤笔记\prototypes/` 和 `backend/*.html` 有完整的静态页面参考
3. **配色严格一致**：学生端 `#52C4A0` + `#FFB7B2`，教师端 `#3A8F8F` + `#F0A050`
4. **移动端优先**：学生端面向手机，教师端面向 PC/平板
5. **安全性**：密码 BCrypt、JWT 24h 过期、MyBatis-Plus 参数化防注入
6. **application.yml**：项目当前是 `application.properties`，需要改为 `.yml` 格式



---

## 十一、Redis 缓存策略

### 11.1 缓存场景

| 场景 | Key 示例 | 过期时间 |
|------|---------|----------|
| 首页统计 | `stats:dashboard` | 30 min |
| 学科分布 | `stats:subject` | 1 hour |
| 热门笔记 Top10 | `notes:hot:top10` | 10 min |
| 字典数据 | `dict:subjects` | 1 day |
| Token 黑名单 | `jwt:blacklist:<token>` | Token 剩余有效时间 |
| 登录失败计数 | `login:fail:<username>` | 5 min |

### 11.2 缓存穿透防护

```java
// 空值缓存：查询不存在的 ID 也缓存 null，过期时间较短
String key = "note:" + id;
Note note = redisTemplate.opsForValue().get(key);
if (note == null) {
    note = noteMapper.selectById(id);
    if (note == null) {
        redisTemplate.opsForValue().set(key, "NULL", 60, TimeUnit.SECONDS);
    } else {
        redisTemplate.opsForValue().set(key, note, 30, TimeUnit.MINUTES);
    }
}
```

### 11.3 缓存击穿防护（互斥锁）

```java
public Note getNoteWithLock(Long id) {
    String key = "note:" + id;
    Note note = redisTemplate.opsForValue().get(key);
    if (note != null) return note;
    // 互斥锁查 DB
    String lockKey = "lock:note:" + id;
    if (redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 10, TimeUnit.SECONDS)) {
        try {
            note = noteMapper.selectById(id);
            redisTemplate.opsForValue().set(key, note, 30, TimeUnit.MINUTES);
        } finally {
            redisTemplate.delete(lockKey);
        }
    } else {
        Thread.sleep(50);
        return getNoteWithLock(id);
    }
    return note;
}
```

---

## 十二、操作日志 AOP

```java
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OperationLog {
    String value(); // 操作描述
}

@Aspect
@Component
@Slf4j
public class OperationLogAspect {
    @Autowired
    private OperationLogMapper logMapper;

    @AfterReturning("@annotation(opLog)")
    public void after(JoinPoint point, OperationLog opLog) {
        OperationLogEntity log = new OperationLogEntity();
        log.setOperation(opLog.value());
        log.setMethod(point.getSignature().toLongString());
        log.setParams(JSON.toJSONString(point.getArgs()));
        // 从 SecurityContext 获取当前用户
        log.setUserId(SecurityUtils.getCurrentUserId());
        log.setUsername(SecurityUtils.getCurrentUsername());
        log.setIp(ServletUtils.getClientIP());
        log.setStatus(1);
        logMapper.insert(log);
    }
}

// 使用示例
@OperationLog("删除笔记")
@DeleteMapping("/{id}")
public Result<Void> delete(@PathVariable Long id) { ... }
```

---

## 十三、接口限流

```java
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {
    int maxCount() default 5;    // 最大请求数
    int seconds() default 60;    // 时间窗口(秒)
    String key() default "";     // 自定义 key
}

@Aspect
@Component
public class RateLimitAspect {
    @Autowired
    private StringRedisTemplate redisTemplate;

    @Around("@annotation(rateLimit)")
    public Object around(ProceedingJoinPoint point, RateLimit rateLimit) throws Throwable {
        String key = "rate:" + rateLimit.key() + ":" + SecurityUtils.getCurrentUserId();
        Long count = redisTemplate.opsForValue().increment(key);
        if (count == 1) {
            redisTemplate.expire(key, rateLimit.seconds(), TimeUnit.SECONDS);
        }
        if (count > rateLimit.maxCount()) {
            throw new BusinessException(429, "请求过于频繁，请稍后再试");
        }
        return point.proceed();
    }
}

// 使用示例：登录接口每分钟最多 5 次
@RateLimit(maxCount = 5, seconds = 60, key = "login")
@PostMapping("/login")
public Result<LoginResult> login(@RequestBody LoginParams params) { ... }
```

---

## 十四、前端路由守卫

```typescript
// router/index.ts 中追加
import { useUserStore } from '@/stores/user'

const whiteList = ['/login', '/register', '/teacher/login']

router.beforeEach(async (to, _from, next) => {
  const userStore = useUserStore()

  if (userStore.token) {
    if (to.path === '/login' || to.path === '/teacher/login') {
      next(userStore.isTeacher ? '/teacher/dashboard' : '/')
    } else {
      // 拉取用户信息（如果还没拉取过）
      if (!userStore.userInfo) {
        try { await userStore.fetchUserInfo() } catch { userStore.logout(); next('/login'); return }
      }
      // 教师路由权限检查
      if (to.path.startsWith('/teacher') && !userStore.isTeacher) {
        next('/'); return
      }
      next()
    }
  } else {
    whiteList.includes(to.path) ? next() : next('/login')
  }
})
```

---

## 十五、错误码枚举

```java
public enum ErrorCode {
    SUCCESS(200, "success"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或Token已过期"),
    FORBIDDEN(403, "权限不足"),
    NOT_FOUND(404, "资源不存在"),
    TOO_MANY_REQUESTS(429, "请求过于频繁"),
    INTERNAL_ERROR(500, "服务器内部错误"),

    // 业务错误码 (1xxx)
    USERNAME_EXISTS(1001, "用户名已存在"),
    USER_NOT_FOUND(1002, "用户不存在"),
    PASSWORD_ERROR(1003, "密码错误"),
    OLD_PASSWORD_ERROR(1004, "原密码错误"),
    NOTE_NOT_FOUND(1101, "笔记不存在"),
    COMMENT_NOT_FOUND(1201, "评论不存在"),
    CLASS_NOT_FOUND(1301, "班级不存在"),
    FILE_TOO_LARGE(1401, "文件大小超出限制"),
    FILE_TYPE_ERROR(1402, "文件类型不支持"),
    CAPTCHA_ERROR(1501, "验证码错误");

    private final int code;
    private final String message;
}
```

---

## 十六、OCR 使用场景

Tesseract.js 在前端笔记编辑器中使用，支持：

1. **拍照识别**：学生拍摄板书/PPT，自动提取文字插入笔记
2. **图片上传识别**：上传截图自动转文字

```typescript
// composables/useOCR.ts
import { createWorker } from 'tesseract.js'

export function useOCR() {
  const worker = ref<any>(null)
  const progress = ref(0)

  async function init() {
    worker.value = await createWorker('chi_sim+eng')
  }

  async function recognize(imageFile: File): Promise<string> {
    const { data: { text } } = await worker.value.recognize(imageFile)
    return text
  }

  onUnmounted(() => { worker.value?.terminate() })
  return { init, recognize, progress }
}
```

---

## 十七、Git 分支策略

```
main           ← 生产分支（只接受 merge）
├── develop    ← 开发分支
│   ├── feature/backend-init
│   ├── feature/auth-jwt
│   ├── feature/note-crud
│   ├── feature/frontend-pages
│   └── feature/deploy
└── release/1.0
```

---

## 十八、修正路径引用

> 学生端 HTML 原型位于 `C:\Users\ASUS\Desktop\春藤笔记\prototypes\`
> 教师端 HTML 原型位于 `C:\Users\ASUS\Desktop\拾光笔记\backend\`

---

## 十九、开发任务优先级（Roadmap v2）

| 优先级 | 任务 | 产出 | 预估 |
|--------|------|------|------|
| P0 | Docker 环境搭建 | docker-compose.yml | 15 min |
| P0 | IDEA 配置 application.yml | 数据库/Redis/JWT 配置 | 10 min |
| P0 | 后端基础类：Result + GlobalException + CorsConfig | 3 个 Java 文件 | 20 min |
| P0 | JWT 认证：SecurityConfig + JwtUtils + AuthController | 登录/登出可用 | 1 hr |
| P1 | 用户模块：Entity/Mapper/Service/Controller | 用户 CRUD | 1 hr |
| P1 | 笔记模块：Entity/Mapper/Service/Controller | 笔记 CRUD + 分页 | 1.5 hr |
| P1 | 前端 Login 对接真实 API | 登录页可用 | 30 min |
| P1 | 前端 Home + Plaza + Detail 页面 | 核心页面 | 3 hr |
| P2 | 评论模块（树形）+ 消息 + WebSocket | 互动功能 | 2 hr |
| P2 | 班级模块 + 教师 Dashboard（ECharts） | 教师端核心 | 2 hr |
| P2 | 文件上传（MinIO） | 图片上传 | 1 hr |
| P3 | Redis 缓存 + 操作日志 AOP + 限流 | 性能/监控 | 2 hr |
| P3 | EasyExcel 导出 | 数据导出 | 30 min |
| P3 | Tesseract.js OCR | 编辑器集成 | 1 hr |
| P4 | 阿里云部署 | 上线 | 2 hr |