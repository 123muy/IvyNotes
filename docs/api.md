# 春藤笔记 API 接口文档

> Base URL: `http://localhost:8080`
> 认证方式: JWT (Header: `Authorization: Bearer <token>`)

## 统一响应格式

```json
// 成功
{"code": 200, "message": "success", "data": {...}}

// 失败
{"code": 400, "message": "参数错误", "data": null}
{"code": 401, "message": "未登录或Token已过期", "data": null}
{"code": 403, "message": "权限不足", "data": null}
{"code": 500, "message": "服务器内部错误", "data": null}
```

## 分页响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [...],
    "total": 86,
    "size": 10,
    "current": 1,
    "pages": 9
  }
}
```

---

## 一、认证模块 `/api/auth`

### 1.1 登录
```
POST /api/auth/login
Content-Type: application/json

Request:
{
  "username": "T2022001",
  "password": "123456"
}

Response:
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOi...",
    "user": {
      "id": 2,
      "username": "T2022001",
      "realName": "张老师",
      "avatar": null,
      "roles": ["TEACHER"],
      "permissions": ["user:list", "note:create", ...]
    }
  }
}
```

### 1.2 登出
```
POST /api/auth/logout
Authorization: Bearer <token>

Response: {"code": 200, "message": "登出成功", "data": null}
```

### 1.3 获取验证码
```
GET /api/auth/captcha

Response:
{
  "code": 200,
  "data": {
    "captchaId": "uuid-xxx",
    "imageBase64": "data:image/png;base64,..."
  }
}
```

---

## 二、用户模块 `/api/users`

### 2.1 获取当前用户信息
```
GET /api/users/me
Authorization: Bearer <token>

Response: {"code": 200, "data": {"id":2, "username":"T2022001", "realName":"张老师", ...}}
```

### 2.2 编辑个人资料
```
PUT /api/users/me
Authorization: Bearer <token>
Content-Type: application/json

Request:
{
  "realName": "张老师",
  "phone": "13811111111",
  "email": "zhang@chunteng.com",
  "gender": 1,
  "avatar": "https://oss.example.com/avatar/2.jpg"
}

Response: {"code": 200, "message": "更新成功", "data": {...}}
```

### 2.3 修改密码
```
PUT /api/users/me/password
Authorization: Bearer <token>
Content-Type: application/json

Request:
{
  "oldPassword": "123456",
  "newPassword": "654321"
}

Response: {"code": 200, "message": "密码修改成功", "data": null}
```

### 2.4 用户列表（管理员/教师）
```
GET /api/users?page=1&size=10&keyword=林&roleCode=STUDENT

Response: 分页格式，records 为 sys_user 列表（不含 password）
```

### 2.5 用户详情（公共）
```
GET /api/users/{id}

Response:
{
  "code": 200,
  "data": {
    "id": 5,
    "realName": "林同学",
    "avatar": null,
    "roles": ["STUDENT"],
    "noteCount": 56,
    "starCount": 342,
    "className": "计算机科学与技术1班"
  }
}
```

---

## 三、笔记模块 `/api/notes`

### 3.1 笔记列表（广场）
```
GET /api/notes?page=1&size=10&type=TEACHER&subject=cs&keyword=Java&sort=star

参数:
  page     - 页码(默认1)
  size     - 每页条数(默认10, 可选10/20/50)
  type     - STUDENT/TEACHER (可选)
  subject  - cs/math/eng/other (可选)
  keyword  - 标题搜索(可选)
  sort     - star/time (默认time)

Response: 分页格式
```

### 3.2 笔记详情
```
GET /api/notes/{id}

Response:
{
  "code": 200,
  "data": {
    "id": 1,
    "title": "Java面试八股文总结",
    "content": "<p>涵盖JVM...</p>",
    "summary": "...",
    "type": "TEACHER",
    "subject": "cs",
    "tags": ["复习大纲", "计算机"],
    "author": {"id":2, "realName":"张老师", "avatar":null},
    "starCount": 210,
    "commentCount": 18,
    "viewCount": 1520,
    "isStarred": false,
    "createTime": "2026-06-07 10:00:00"
  }
}
```

### 3.3 发布笔记
```
POST /api/notes
Authorization: Bearer <token>
Content-Type: application/json

Request:
{
  "title": "Spring Boot实战指南",
  "content": "<p>...</p>",
  "summary": "Spring Boot入门到精通",
  "type": "TEACHER",
  "subject": "cs",
  "tags": ["知识拓展", "计算机"],
  "isPublic": true
}

Response: {"code": 200, "message": "发布成功", "data": {"id": 13}}
```

### 3.4 编辑笔记
```
PUT /api/notes/{id}
Authorization: Bearer <token>

Request: 同 3.3
Response: {"code": 200, "message": "更新成功", "data": {...}}
```

### 3.5 删除笔记
```
DELETE /api/notes/{id}
Authorization: Bearer <token>

Response: {"code": 200, "message": "删除成功", "data": null}
```

### 3.6 收藏/取消收藏
```
POST /api/notes/{id}/star
Authorization: Bearer <token>

Response: {"code": 200, "message": "收藏成功", "data": {"starred": true}}
```

### 3.7 我的笔记
```
GET /api/notes/my?page=1&size=10&type=STUDENT
Authorization: Bearer <token>

Response: 分页格式，仅返回当前用户的笔记
```

---

## 四、评论模块 `/api/comments`

### 4.1 评论列表（树形）
```
GET /api/comments?noteId=1&page=1&size=20

Response:
{
  "code": 200,
  "data": {
    "records": [
      {
        "id": 1,
        "content": "老师讲得好清楚！",
        "user": {"id":5, "realName":"林同学", "avatar":null},
        "likeCount": 12,
        "createTime": "2026-06-08 10:30:00",
        "replies": [
          {
            "id": 2,
            "content": "加油！继续努力 💪",
            "user": {"id":2, "realName":"张老师", "avatar":null},
            "replyToUser": {"id":5, "realName":"林同学"},
            "likeCount": 5,
            "createTime": "2026-06-08 11:00:00"
          }
        ]
      }
    ],
    "total": 7
  }
}
```

### 4.2 发表评论
```
POST /api/comments
Authorization: Bearer <token>
Content-Type: application/json

Request:
{
  "noteId": 1,
  "content": "期待下一篇！",
  "parentId": null,       // 回复某条评论时传其ID
  "replyToUserId": null   // 被回复用户ID
}

Response: {"code": 200, "message": "评论成功", "data": {...}}
```

### 4.3 删除评论
```
DELETE /api/comments/{id}
Authorization: Bearer <token>

Response: {"code": 200, "message": "删除成功", "data": null}
```

---

## 五、班级模块 `/api/classes`

### 5.1 班级列表
```
GET /api/classes

Response:
{
  "code": 200,
  "data": [
    {"id":1, "name":"计算机科学与技术1班", "grade":"2022", "studentCount":3, ...}
  ]
}
```

### 5.2 班级详情
```
GET /api/classes/{id}

Response:
{
  "code": 200,
  "data": {
    "id": 1,
    "name": "计算机科学与技术1班",
    "grade": "2022",
    "major": "计算机科学与技术",
    "teacher": {"id":2, "realName":"张老师"},
    "inviteCode": "CS2022-SPRING",
    "studentCount": 32,
    "topStudents": [{...}],
    "subjectStats": {"cs":85, "math":56, "eng":42},
    "weeklyTrend": [8,12,10,18,15,22,19]
  }
}
```

### 5.3 班级学生列表
```
GET /api/classes/{id}/students

Response:
{
  "code": 200,
  "data": [
    {"id":5, "realName":"林同学", "avatar":null, "noteCount":56, "role":"班长"}
  ]
}
```

---

## 六、消息模块 `/api/messages`

### 6.1 消息列表
```
GET /api/messages?page=1&size=20&type=comment

参数: type = comment/collect/system (可选)
Authorization: Bearer <token>

Response: 分页格式
```

### 6.2 未读消息数
```
GET /api/messages/unread-count
Authorization: Bearer <token>

Response: {"code": 200, "data": {"comment":3, "collect":2, "system":0, "total":5}}
```

### 6.3 标记已读
```
PUT /api/messages/{id}/read
Authorization: Bearer <token>

Response: {"code": 200, "message": "已标记", "data": null}
```

---

## 七、文件上传 `/api/upload`

### 7.1 上传图片
```
POST /api/upload/image
Authorization: Bearer <token>
Content-Type: multipart/form-data

Form:
  file: (binary, 限制 jpg/png/gif/webp, ≤5MB)

Response:
{
  "code": 200,
  "data": {
    "url": "https://oss.example.com/images/2026/06/10/abc123.jpg",
    "fileName": "abc123.jpg"
  }
}
```

### 7.2 上传文件
```
POST /api/upload/file
Authorization: Bearer <token>
Content-Type: multipart/form-data

Form:
  file: (binary, 限制 pdf/doc/docx, ≤10MB)

Response: {"code": 200, "data": {"url": "...", "fileName": "..."}}
```

---

## 八、数据统计 `/api/stats`

### 8.1 教师首页统计
```
GET /api/stats/dashboard
Authorization: Bearer <token> (需要TEACHER角色)

Response:
{
  "code": 200,
  "data": {
    "totalStudents": 86,
    "totalNotes": 512,
    "activeToday": 24,
    "avgNotesPerStudent": 18.3
  }
}
```

### 8.2 学科分布
```
GET /api/stats/subject

Response:
{
  "code": 200,
  "data": [
    {"subject":"cs", "name":"计算机", "count":165},
    {"subject":"math", "name":"高数", "count":112},
    {"subject":"eng", "name":"英语", "count":98},
    {"subject":"other", "name":"其他", "count":137}
  ]
}
```

### 8.3 笔记趋势（近7天）
```
GET /api/stats/trend?classId=1

Response:
{
  "code": 200,
  "data": {
    "dates": ["6/3","6/4","6/5","6/6","6/7","6/8","6/9"],
    "counts": [15,22,18,28,25,35,32]
  }
}
```

### 8.4 班级排行
```
GET /api/stats/class-ranking

Response:
{
  "code": 200,
  "data": [
    {"className":"计算机科学与技术1班", "count":210},
    {"className":"计算机科学与技术2班", "count":156},
    {"className":"软件工程1班", "count":145},
    {"className":"英语专业1班", "count":98}
  ]
}
```

---

## 九、操作日志 `/api/logs`

### 9.1 日志列表
```
GET /api/logs?page=1&size=20&username=张老师&operation=DELETE
Authorization: Bearer <token> (需要ADMIN角色)

Response: 分页格式
```

---

## 十、WebSocket `/ws`

### 连接
```
ws://localhost:8080/ws/message?token=<jwt_token>
```

### 消息推送格式
```json
// 新评论通知
{
  "type": "COMMENT",
  "data": {
    "id": 11,
    "noteTitle": "Java面试八股文总结",
    "user": {"realName": "刘同学"},
    "content": "老师写得真好！"
  },
  "timestamp": "2026-06-10 14:30:00"
}

// 收藏通知
{
  "type": "COLLECT",
  "data": {
    "noteTitle": "Java面试八股文总结",
    "user": {"realName": "赵同学"}
  },
  "timestamp": "2026-06-10 14:25:00"
}
```

---

## HTTP 状态码说明

| 状态码 | 含义 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未认证（Token缺失/过期） |
| 403 | 权限不足 |
| 404 | 资源不存在 |
| 429 | 请求频率超限（限流） |
| 500 | 服务器内部错误 |
