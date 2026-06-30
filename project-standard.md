# 前后端分离项目标准化开发规范手册

> **版本**：v2.0  
> **适用技术栈**：Spring Boot 3.x + Vue 3 + Vite  
> **适用范围**：所有同类新项目，强制遵循  
> **生成来源**：RentGuard 项目全生命周期踩坑经验沉淀  
> **文件编码**：UTF-8 WITHOUT BOM（本文档自身即以此为基准）

---

# 第一章：强制前置编码规范【最高优先级】

> **原则**：本章规则优先级高于一切其他规则。任何代码提交、文件修改、脚本执行均不得违反本章约定。违反即视为构建失败。

---

## 1.1 统一字符集标准

| 维度 | 强制标准 | 禁止使用 |
|------|----------|----------|
| 源码文件编码 | UTF-8 **WITHOUT** BOM | UTF-8 BOM / GBK / ANSI / Windows-1252 / ISO-8859-1 |
| 数据库字符集 | `utf8mb4` + `utf8mb4_unicode_ci` | `utf8`（MySQL 中为残缺实现）/ `latin1` |
| API 响应编码 | `Content-Type: application/json;charset=UTF-8` | 不含 charset 的 Content-Type |
| 控制台/终端 | 代码页 65001（UTF-8） | 代码页 936（GBK） |
| 换行符 | LF（`\n`） | CRLF（`\r\n`） |
| 文件末尾 | 必须有且仅有一个空行 | 无末尾空行或多于一个 |

---

## 1.2 BOM 处理标准流程

### 1.2.1 何时必须移除 BOM

以下场景检测到 BOM 时必须立即移除，**不得跳过、不得延后**：

1. **任意 `.java` 文件**——javac 编译器将 BOM 视为非法字符，报 `Illegal Character \ufeff`
2. **任意 `.xml`、`.yml`、`.yaml`、`.properties` 文件**——解析器将 BOM 作为内容首字符吞入
3. **任意 `.vue`、`.js`、`.ts`、`.css`、`.html` 文件**——前端构建工具可能解析异常
4. **任意 `.sql` 文件**——MySQL 客户端可能将 BOM 作为 SQL 语句的一部分
5. **任意 `.md` 文件**——部分 Markdown 渲染器将 BOM 显示为 `﻿`

### 1.2.2 何时禁止写入 BOM

以下操作被**绝对禁止**，因为 Windows PowerShell 5.x 会默认附加 BOM：

| 禁止命令 | 原因 | 替代方案 |
|----------|------|----------|
| `Set-Content file.java "..."` | 默认 UTF-8 with BOM | `[System.IO.File]::WriteAllText(...)` |
| `Out-File file.java` | 默认 UTF-8 with BOM | `[System.IO.File]::WriteAllText(...)` |
| `Add-Content file.java "..."` | 默认 UTF-8 with BOM | `[System.IO.File]::AppendAllText(...)` |
| `"text" > file.java` | PowerShell 重定向使用 Out-File | `[System.IO.File]::WriteAllText(...)` |

### 1.2.3 读取文件自动清洗 BOM 的标准流程

**Java 端**：
```java
// 读取文件时，先检查 BOM 再解码
byte[] raw = Files.readAllBytes(path);
int offset = (raw.length >= 3 && raw[0] == (byte)0xEF && raw[1] == (byte)0xBB && raw[2] == (byte)0xBF) ? 3 : 0;
String content = new String(raw, offset, raw.length - offset, StandardCharsets.UTF_8);
```

**Python 端**：
```python
with open(path, 'rb') as f:
    data = f.read()
if data[:3] == b'\xef\xbb\xbf':
    data = data[3:]
content = data.decode('utf-8')
```

**PowerShell 端**：
```powershell
$bytes = [System.IO.File]::ReadAllBytes($path)
if ($bytes[0] -eq 0xEF -and $bytes[1] -eq 0xBB -and $bytes[2] -eq 0xBF) {
    $content = [System.Text.Encoding]::UTF8.GetString($bytes, 3, $bytes.Length - 3)
} else {
    $content = [System.Text.Encoding]::UTF8.GetString($bytes)
}
```

---

## 1.3 全局统一 IO 工具标准模板

> 每个新项目必须在 `src/main/java/{package}/common/utils/EncodingUtils.java` 放置以下工具类。
> 前端项目在 `src/utils/encoding.js` 放置对应 JS 版本。

### 1.3.1 Java 版本（强制内置）

```java
package com.example.common.utils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Arrays;
import java.util.List;

/**
 * 文件编码安全工具类（全局统一 IO 入口）
 *
 * 【强制规则】
 * 项目中所有文件读写必须通过本工具类，禁止直接调用 Files.writeString 等裸 API。
 * 这确保：
 *   1. 100% UTF-8 without BOM 输出
 *   2. 读取时自动跳过 BOM 头（兼容外部文件）
 *   3. 目录自动创建（避免 NoSuchFileException）
 */
public final class EncodingUtils {

    private EncodingUtils() {}

    private static final byte[] BOM = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};

    // ==================== 写入（强制 UTF-8 无 BOM） ====================

    /** 安全写入文本文件（UTF-8 without BOM，自动创建父目录） */
    public static void write(Path path, String content) throws IOException {
        Files.createDirectories(path.getParent());
        Files.writeString(path, content, StandardCharsets.UTF_8);
    }

    /** 安全写入文本文件，字符串方式 */
    public static void write(String path, String content) throws IOException {
        write(Path.of(path), content);
    }

    // ==================== 读取（自动跳过 BOM） ====================

    /** 安全读取文本文件（自动跳过 UTF-8 BOM 头，兼容外部来源文件） */
    public static String read(Path path) throws IOException {
        byte[] raw = Files.readAllBytes(path);
        int offset = (raw.length >= 3 && raw[0] == BOM[0] && raw[1] == BOM[1] && raw[2] == BOM[2]) ? 3 : 0;
        return new String(raw, offset, raw.length - offset, StandardCharsets.UTF_8);
    }

    /** 安全读取文本文件，字符串方式 */
    public static String read(String path) throws IOException {
        return read(Path.of(path));
    }

    // ==================== BOM 检测 ====================

    /** 检查文件是否含 UTF-8 BOM */
    public static boolean hasBom(Path path) throws IOException {
        byte[] raw = Files.readAllBytes(path);
        return raw.length >= 3 && raw[0] == BOM[0] && raw[1] == BOM[1] && raw[2] == BOM[2];
    }

    // ==================== BOM 移除 ====================

    /** 移除单个文件的 BOM（如存在），返回 true 表示确实修改了文件 */
    public static boolean stripBom(Path path) throws IOException {
        byte[] raw = Files.readAllBytes(path);
        if (raw.length >= 3 && raw[0] == BOM[0] && raw[1] == BOM[1] && raw[2] == BOM[2]) {
            Files.write(path, Arrays.copyOfRange(raw, 3, raw.length));
            return true;
        }
        return false;
    }

    /** 批量移除目录树中所有匹配扩展名文件的 BOM */
    public static long stripBomRecursive(Path root, List<String> extensions) throws IOException {
        try (var stream = Files.walk(root)) {
            return stream
                .filter(Files::isRegularFile)
                .filter(p -> extensions.stream().anyMatch(e -> p.toString().toLowerCase().endsWith(e)))
                .filter(p -> { try { return hasBom(p); } catch (IOException ex) { return false; } })
                .peek(p -> { try { stripBom(p); } catch (IOException ignored) {} })
                .count();
        }
    }

    // ==================== 编码验证 ====================

    /** 验证文件为合法 UTF-8 无 BOM，否则抛异常 */
    public static void validate(Path path) throws IOException {
        byte[] raw = Files.readAllBytes(path);
        if (raw.length >= 3 && raw[0] == BOM[0] && raw[1] == BOM[1] && raw[2] == BOM[2]) {
            throw new IOException("[编码违规] 文件含 BOM 头: " + path);
        }
        new String(raw, StandardCharsets.UTF_8); // 触发解码异常检测
    }
}
```

### 1.3.2 JavaScript 版本（前端项目内置）

```javascript
// src/utils/encoding.js —— 前端编码安全工具
// 注意：浏览器端 JS 不直接写文件，此模块主要用于：
//   1. 处理从后端接收的文本中可能的 BOM 残留
//   2. 导出文件时确保无 BOM

const UTF8_BOM = '\uFEFF';

/** 从字符串开头移除 BOM（如存在） */
export function stripBom(str) {
  if (str && str.charCodeAt(0) === 0xFEFF) {
    return str.slice(1);
  }
  return str;
}

/** 创建无 BOM 的 UTF-8 Blob，用于前端文件下载 */
export function createUtf8Blob(content, mimeType = 'text/plain') {
  return new Blob([content], { type: `${mimeType};charset=UTF-8` });
}

/** 触发无 BOM 的 UTF-8 文件下载 */
export function downloadUtf8(content, filename) {
  const blob = createUtf8Blob(content);
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  a.click();
  URL.revokeObjectURL(url);
}
```

### 1.3.3 `.editorconfig` 模板（项目根目录强制放置）

```ini
root = true

[*]
charset = utf-8
end_of_line = lf
insert_final_newline = true
trim_trailing_whitespace = true
indent_style = space
indent_size = 4

[*.{yml,yaml}]
indent_size = 2

[*.{js,vue,css,html,json,ts,jsx,tsx}]
indent_size = 2

[*.md]
trim_trailing_whitespace = false
```

---

# 第二章：全局避坑检查清单（新项目初始化逐项核对）

> **用法**：新建项目后，逐项核对以下清单。全部通过后方可开始编码。
> 每项用 `[ ]` / `[x]` 标记状态。

---

## 2.1 编码类检查（6 项，全部必须通过）

| # | 检查项 | 验证方法 | 失败后果 |
|---|--------|----------|----------|
| 1 | **项目根目录存在 `.editorconfig`** 且 `charset=utf-8` | 打开文件确认 | IDE 可能用 GBK 保存，产生乱码 |
| 2 | **IDE 默认编码设为 UTF-8 without BOM** | IntelliJ: `File → Settings → Editor → File Encodings → UTF-8`，取消 "with BOM" | 新建文件可能含 BOM，编译失败 |
| 3 | **PowerShell Profile 已配置 UTF-8 默认编码** | 执行 `$PSDefaultParameterValues['Get-Content:Encoding']` 返回 `utf8` | Get-Content 读取中文文件乱码 |
| 4 | **所有源码文件执行 BOM 扫描，结果为 0** | 运行项目根目录 `check-bom.ps1` | BOM 文件导致 javac/Vite 构建失败 |
| 5 | **Git 配置 `core.autocrlf=input`** | 执行 `git config core.autocrlf` 返回 `input` | Windows 检出时自动转 CRLF，跨平台冲突 |
| 6 | **`.gitattributes` 文件存在且声明编码规则** | 见下方模板 | Git 可能错误识别二进制/文本，合并冲突 |

**`.gitattributes` 模板（项目根目录）**：
```
# 强制 LF 换行，禁用 CRLF 自动转换
* text=auto eol=lf

# 源码文件统一 UTF-8 处理
*.java text diff=java
*.xml text
*.yml text
*.yaml text
*.properties text
*.js text
*.vue text
*.css text
*.html text
*.md text
*.sql text
*.json text

# 二进制文件不进行换行/编码处理
*.jar binary
*.png binary
*.jpg binary
*.ico binary
```

---

## 2.2 配置类检查（8 项）

| # | 检查项 | 关键配置 | 不通过的典型报错 |
|---|--------|----------|------------------|
| 1 | **Spring Boot 版本已锁定** | `<parent><version>X.Y.Z</version>`，不使用 `RELEASE`/`LATEST` | 依赖解析失败，类找不到 |
| 2 | **Java 版本与 pom.xml 一致** | `<java.version>17</java.version>` + IDE Project SDK = 17 | `Unsupported class file major version` |
| 3 | **周边库版本固定，不随 Spring Boot 浮动** | MyBatis-Plus/MinIO/JJWT/EasyExcel 在 `<properties>` 中锁定 | 版本冲突，编译/运行失败 |
| 4 | **Jackson 时区已配置** | `spring.jackson.time-zone: Asia/Shanghai` | 前端时间显示差 8 小时 |
| 5 | **MySQL JDBC URL 含编码参数** | `characterEncoding=utf-8&serverTimezone=Asia/Shanghai` | 中文入库乱码，时间偏移 |
| 6 | **数据库/表字符集为 utf8mb4** | 建库：`DEFAULT CHARSET=utf8mb4`；建表：`CHARSET=utf8mb4` | emoji/生僻字存入失败或乱码 |
| 7 | **CORS 配置已添加且 OPTIONS 放行** | `HttpMethod.OPTIONS, "/**"` + `setAllowedOriginPatterns` | 前端请求被拦截，浏览器 CORS 报错 |
| 8 | **SecurityConfig 放行白名单正确** | 登录、注册、Swagger、WebSocket、文件签名 URL 均在白名单 | 未登录访问公开接口返回 401/403 |

---

## 2.3 代码语法检查（5 项）

| # | 检查项 | 验证方法 | 常见坑 |
|---|--------|----------|--------|
| 1 | **Lombok 注解处理器已启用** | IntelliJ: `Settings → Build → Compiler → Annotation Processors → Enable` | `@Data` 不生成 getter/setter，编译失败 |
| 2 | **`spring-boot-starter-aop` 已添加** | pom.xml 中搜索 `spring-boot-starter-aop` | `@Aspect`/`ProceedingJoinPoint` 类找不到 |
| 3 | **MyBatis-Plus 逻辑删除三要素齐全** | `@TableLogic` + YAML `logic-delete-field` + 数据库字段 | `deleteById()` 执行物理 DELETE 而非 UPDATE |
| 4 | **所有 import 完整、无通配符残留** | IDE 执行 `Optimize Imports` | 编译警告或未使用的导入 |
| 5 | **无 `TODO`/`FIXME`/占位代码/空方法** | 全局搜索 `TODO|FIXME` | 答辩/评审时被判定未完成 |

---

## 2.4 依赖环境检查（6 项）

| # | 检查项 | 验证命令 | 说明 |
|---|--------|----------|------|
| 1 | **Java 17 已安装且为默认** | `java -version` | 必须输出 `17.x.x` |
| 2 | **Maven 可用** | `mvn -version` | 版本 3.8+ |
| 3 | **Node.js 18+ 已安装** | `node -v` | 版本 ≥ 18 |
| 4 | **MySQL 8.0+ 已启动** | `mysql -uroot -p -e "SELECT VERSION()"` | 8.0 以上才支持 utf8mb4 完整实现 |
| 5 | **Redis 已启动** | `redis-cli PING` | 返回 `PONG` |
| 6 | **MinIO 已启动（如需）** | `curl http://localhost:9000/minio/health/live` | 返回 200 |

---

## 2.5 Agent 配置检查（4 项）

| # | 检查项 | 说明 |
|---|--------|------|
| 1 | **AGENTS.md 已放置在项目根目录** | 包含编码约束 + 编译规则 + 版本锁定 + 架构规则 |
| 2 | **AGENTS.md 自身为 UTF-8 without BOM** | 使用 `check-bom.ps1` 验证，禁止 BOM |
| 3 | **AGENTS.md 不包含冗余无效规则** | 已删除泛型审计、MyBatis 表名审计等编译器自动检查项 |
| 4 | **AGENTS.md 编码规则置顶** | 编码/BOM 规则在文件最前面，标记"最高优先级" |

---

# 第三章：通用标准化 AGENTS.md 完整模板

> **说明**：以下模板可直接复制到任何 Spring Boot 3.x + Vue 3 新项目的根目录。
> 模板已删除原 RentGuard 版本中的冗余规则（泛型审计、表名字段审计等编译器自动完成项），
> 新增编码/BOM 专属强制约束，适配所有同类项目。

---

```markdown
# [项目名称] AGENTS.md

---

# 编码规则【最高优先级——最先加载，任何情况下不可违反】

## 通用文件编码规则

所有源码文件必须：
- 编码格式：UTF-8 WITHOUT BOM
- 换行符：LF（\n），禁止 CRLF（\r\n）

禁止使用的编码：UTF-8 BOM / GBK / ANSI / Windows-1252 / ISO-8859-1 / Shift_JIS

## 禁止使用的 PowerShell 命令

禁止使用以下命令写入源码文件（Windows PowerShell 5.x 默认 UTF-8 with BOM）：
- Set-Content
- Out-File
- Add-Content

替代方案：
- [System.IO.File]::WriteAllText(path, content, [System.Text.UTF8Encoding]::new($false))
- Java: Files.writeString(path, content, StandardCharsets.UTF_8)
- Python: open(path, 'w', encoding='utf-8')

## 文件读写规范

读取任何源码文件时，必须显式指定 UTF-8 编码：
- PowerShell: Get-Content -Encoding UTF8
- Python: open(path, 'r', encoding='utf-8')
- Java: Files.readString(path, StandardCharsets.UTF_8)

## 乱码检测关键词

发现以下乱码特征时必须整文件重写（禁止局部替换）：
- ??? / 锟斤拷 / 銆€ / 鍏? / 鏂? / 寮€鍙? / 閺傛澘顤?
- 任何连续 3 个以上无法识别的 Unicode 字符

## BOM 验证脚本（每次修改后必须执行）

```powershell
$exts = @('.java','.xml','.yml','.yaml','.js','.vue','.css','.html','.md','.sql','.properties')
Get-ChildItem -Recurse -File | Where-Object { $_.Extension -in $exts } | ForEach-Object {
    $b = [System.IO.File]::ReadAllBytes($_.FullName)
    if ($b.Length -ge 3 -and $b[0] -eq 0xEF -and $b[1] -eq 0xBB -and $b[2] -eq 0xBF) { Write-Output $_.FullName }
}
```

结果必须为 0 个文件。

---

# 技术栈

## 后端
- Java 17
- Spring Boot 3.x
- Spring Security 6
- JWT（jjwt 0.12.3）
- MyBatis Plus 3.5.5
- MySQL 8.0+
- Redis
- WebSocket
- MinIO 8.5.7（对象存储）
- EasyExcel 3.3.3（Excel 导出）

## 前端
- Vue 3
- Vite
- JavaScript
- Element Plus
- Pinia
- Vue Router
- Axios
- ECharts

---

# 架构规则

- 严格三层架构：Controller → Service → Mapper
- Service 层必须使用接口 + 实现类模式
- 禁止：Controller 直接调 Mapper、Mapper 调 Service、跨层调用

---

# 代码规则

- 所有代码包含中文注释
- 禁止：TODO / FIXME / 伪代码 / 省略实现 / 占位代码 / 空方法
- 输出完整可运行代码

---

# 版本锁定

- 所有依赖版本在 pom.xml 的 `<properties>` 中集中管理
- 禁止私自升级或降级版本
- 修改 pom.xml 后必须执行 `mvn clean compile` 验证兼容性
- 核心框架（Spring Boot Parent）管理生态版本，周边库锁定独立兼容版本

---

# 数据库规则

- 字符集：utf8mb4 + utf8mb4_unicode_ci
- JDBC URL 必须包含 `characterEncoding=utf-8&serverTimezone=Asia/Shanghai`
- 所有表使用逻辑删除（deleted 字段 + @TableLogic + YAML 配置）
- 主键策略：ASSIGN_ID（雪花算法）

---

# API 规则

- RESTful 风格
- 统一响应格式：
```json
{ "code": 200, "message": "success", "data": {} }
```
- 状态码：200 成功 / 400 参数错误 / 401 未认证 / 403 无权限 / 500 服务器错误

---

# 编译与验证规则

- 每次修改后必须执行 `mvn clean compile`
- 出现 BUILD SUCCESS 才能声明编译成功
- 禁止使用"静态分析通过""理论上可运行""应该没问题"
- 前端修改后执行 `npm install && npm run build`

---

# 执行诚信规则

- 禁止宣称执行过编译/测试/启动/构建命令，除非实际执行并提供日志
- 环境缺少依赖时必须明确说明"当前环境未验证"

---

# 错误报告规则

编译/测试/启动/构建失败时必须输出：
1. 完整错误日志
2. 文件路径
3. 行号
4. 原因分析
5. 修复方案

禁止仅输出"已修复""应该可以""理论上正常"

---

# Spring Security 规则

检查项：
- JWT 过滤器已注册
- SecurityFilterChain 配置正确
- CORS 配置已添加（含 `setAllowedOriginPatterns`）
- OPTIONS 预检请求全局放行
- 登录/注册接口放行
- Swagger/Knife4j 文档接口放行
- WebSocket 握手端点放行

禁止出现：403 / 401 / 跨域失败

---

# Git 安全规则

- 批量修改前执行 `git status` 确认工作区状态
- 大规模修改前先 commit
- 修改完成后 `git diff` 检查乱码/BOM/误删代码/误改配置
- 发现异常立即回滚

---

# 最终输出要求

每次完成任务必须输出：
1. 修改文件列表
2. 修改原因
3. 编译结果
4. 未解决问题

禁止只输出"已完成""已修复""应该可以运行"
```

---

# 第四章：新项目初始化执行流程

> **用途**：每次启动一个新项目时，严格执行以下 11 个步骤。
> 全部通过后项目进入"可安全编码"状态。

---

## 步骤总览

```
┌─────────────────────────────────────────────────────────────────┐
│  新项目初始化 11 步体检流程                                       │
├─────────────────────────────────────────────────────────────────┤
│                                                                   │
│  [1] 创建项目骨架 → [2] 放置 .editorconfig → [3] 放置 .gitattributes │
│          ↓                                                        │
│  [4] 配置 IDE 编码 → [5] 配置 PowerShell Profile                   │
│          ↓                                                        │
│  [6] 导入标准 AGENTS.md → [7] 内置编码工具类                        │
│          ↓                                                        │
│  [8] 锁定 pom.xml / package.json 版本                              │
│          ↓                                                        │
│  [9] 执行首次 BOM 扫描 → [10] 配置数据库字符集                       │
│          ↓                                                        │
│  [11] 执行首次编译验证                                              │
│          ↓                                                        │
│      ✅ 全部通过 → 项目可安全编码                                   │
│                                                                   │
└─────────────────────────────────────────────────────────────────┘
```

---

## 步骤 1：创建项目骨架

**后端**：
```bash
# Spring Initializr 或 Maven 原型生成项目后，确认目录结构
rentguard-backend/
├── pom.xml
├── src/
│   ├── main/java/com/example/
│   │   ├── common/utils/          ← 编码工具类存放位置
│   │   ├── config/                ← Security/CORS/Jackson 配置
│   │   ├── controller/
│   │   ├── service/
│   │   ├── mapper/
│   │   ├── entity/
│   │   └── dto/vo/
│   └── main/resources/
│       ├── application.yml
│       └── mapper/
```

**前端**：
```bash
npm create vite@latest rentguard-frontend -- --template vue
cd rentguard-frontend
npm install
```

---

## 步骤 2：放置 `.editorconfig`

将本手册 **1.3.3 节** 的 `.editorconfig` 完整内容复制到项目根目录，保存为 `.editorconfig`。

验证：
```powershell
Get-Content .editorconfig -Encoding UTF8 | Select-Object -First 3
# 应输出：
# root = true
# [*]
# charset = utf-8
```

---

## 步骤 3：放置 `.gitattributes`

将本手册 **2.1 节** 的 `.gitattributes` 完整内容复制到项目根目录。

验证：
```bash
git config core.autocrlf input   # 提交时 LF，检出时不转换
git add .gitattributes
git commit -m "chore: 添加编码和换行符规范配置"
```

---

## 步骤 4：配置 IDE 编码

**IntelliJ IDEA**：
```
File → Settings → Editor → File Encodings
  Global Encoding: UTF-8
  Project Encoding: UTF-8
  Default encoding for properties files: UTF-8
  ☐ Transparent native-to-ascii conversion

  BOM for new UTF-8 files:      ← 选择 "Create UTF-8 files: with NO BOM"
```

**VS Code**：
```json
// .vscode/settings.json
{
  "files.encoding": "utf8",
  "files.autoGuessEncoding": false,
  "files.eol": "\n"
}
```

---

## 步骤 5：配置 PowerShell Profile

在终端执行：
```powershell
# 打开 Profile
notepad $PROFILE

# 如果文件不存在，先创建
if (!(Test-Path $PROFILE)) { New-Item -ItemType File -Path $PROFILE -Force }

# 添加以下内容并保存：
$PSDefaultParameterValues['Get-Content:Encoding'] = 'utf8'
$PSDefaultParameterValues['Out-File:Encoding'] = 'utf8'
$PSDefaultParameterValues['Set-Content:Encoding'] = 'utf8'
$env:PYTHONIOENCODING = 'utf-8'
$env:JAVA_TOOL_OPTIONS = '-Dfile.encoding=UTF-8'
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
[Console]::InputEncoding = [System.Text.Encoding]::UTF8
```

验证（**重新打开**终端后生效）：
```powershell
$PSDefaultParameterValues['Get-Content:Encoding']   # 应输出 utf8
```

---

## 步骤 6：导入标准 AGENTS.md

将本手册 **第三章** 的 AGENTS.md 完整模板复制到项目根目录，替换 `[项目名称]` 为实际项目名。

验证：
```powershell
# 确认 AGENTS.md 自身无 BOM
$b = [System.IO.File]::ReadAllBytes("AGENTS.md")
if ($b[0] -eq 0xEF) { Write-Error "AGENTS.md 自身含 BOM！" } else { Write-Output "OK" }
```

---

## 步骤 7：内置编码工具类

**后端**：将本手册 **1.3.1 节** 的 `EncodingUtils.java` 复制到 `src/main/java/com/example/common/utils/EncodingUtils.java`，修改 package 为项目实际包名。

**前端**：将本手册 **1.3.2 节** 的 `encoding.js` 复制到 `src/utils/encoding.js`。

---

## 步骤 8：锁定版本号

**后端 pom.xml**：在 `<properties>` 中明确锁定所有非 Spring Boot 管理的依赖版本：
```xml
<properties>
    <java.version>17</java.version>
    <mybatis-plus.version>3.5.5</mybatis-plus.version>
    <minio.version>8.5.7</minio.version>
    <easyexcel.version>3.3.3</easyexcel.version>
    <hutool.version>5.8.24</hutool.version>
    <knife4j.version>4.5.0</knife4j.version>
    <jjwt.version>0.12.3</jjwt.version>
</properties>
```

**前端 package.json**：固定主依赖版本号（移除 `^` 前缀）：
```json
{
  "dependencies": {
    "vue": "3.4.0",
    "element-plus": "2.5.0",
    "pinia": "2.1.0",
    "vue-router": "4.3.0",
    "axios": "1.6.0",
    "echarts": "5.5.0"
  }
}
```

---

## 步骤 9：执行首次 BOM 扫描

将以下脚本保存为 `check-bom.ps1`，放入项目根目录：

```powershell
param([string]$Path = (Get-Location))
$exts = @('.java','.xml','.yml','.yaml','.js','.vue','.css','.html','.md','.sql','.properties')
$bomFiles = @()
Get-ChildItem -Path $Path -Recurse -File | Where-Object {
    $_.Extension -in $exts -and $_.FullName -notmatch '\\(node_modules|target|dist|\.idea|\.git)\\'
} | ForEach-Object {
    $b = [System.IO.File]::ReadAllBytes($_.FullName)
    if ($b.Length -ge 3 -and $b[0] -eq 0xEF -and $b[1] -eq 0xBB -and $b[2] -eq 0xBF) {
        $bomFiles += $_.FullName
    }
}
if ($bomFiles.Count -eq 0) {
    Write-Host "[PASS] 未检测到 BOM 文件" -ForegroundColor Green
    exit 0
} else {
    Write-Host "[FAIL] 检测到 $($bomFiles.Count) 个含 BOM 文件：" -ForegroundColor Red
    $bomFiles | ForEach-Object { Write-Host "  $_" -ForegroundColor Yellow }
    exit 1
}
```

执行：
```powershell
.\check-bom.ps1
# 必须输出 [PASS] 未检测到 BOM 文件
```

---

## 步骤 10：配置数据库字符集

新建数据库时执行：
```sql
CREATE DATABASE IF NOT EXISTS [项目数据库名]
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;
```

application.yml 中：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/[数据库名]?characterEncoding=utf-8&serverTimezone=Asia/Shanghai&useSSL=false
```

建表语句末尾强制：
```sql
ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='表注释';
```

---

## 步骤 11：执行首次编译验证

**后端**：
```bash
cd rentguard-backend
mvn clean compile
# 必须看到: BUILD SUCCESS
```

**前端**：
```bash
cd rentguard-frontend
npm install
npm run build
# 必须看到: ✓ built in ... (无报错)
```

---

## ✅ 11 步全部通过后，项目进入"可安全编码"状态

此时可以开始：
- 编写 Controller / Service / Mapper 代码
- 编写 Vue 组件和路由
- 配置 Spring Security JWT 过滤器
- 接入 Redis / MinIO / WebSocket

**后续每次提交前**：
1. 执行 `.\check-bom.ps1`
2. 执行 `mvn clean compile`

---

# 附录 A：乱码急救脚本

> 当项目中已出现编码问题时，按以下顺序急救：

```python
#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
emergency_fix.py —— 项目编码急救脚本
用法：python emergency_fix.py /path/to/project
功能：扫描所有源码文件 → 检测 BOM → 检测非法编码 → 自动修复
"""
import os, sys

UTF8_BOM = b'\xef\xbb\xbf'
EXTS = {'.java','.xml','.yml','.yaml','.js','.vue','.css','.html','.md','.sql','.properties'}
SKIP = {'node_modules','target','dist','.idea','.git','__pycache__'}

def fix_file(filepath):
    with open(filepath, 'rb') as f:
        data = f.read()
    changed = False

    # 1. 去除 BOM
    if data[:3] == UTF8_BOM:
        data = data[3:]
        changed = True
        print(f"  [BOM REMOVED] {filepath}")

    # 2. 尝试 UTF-8 解码
    try:
        text = data.decode('utf-8')
    except UnicodeDecodeError:
        # 尝试 GBK → UTF-8 转换
        try:
            text = data.decode('gbk')
            data = text.encode('utf-8')
            changed = True
            print(f"  [GBK→UTF8] {filepath}")
        except:
            print(f"  [SKIP: unknown encoding] {filepath}")
            return

    if changed:
        with open(filepath, 'wb') as f:
            f.write(data)

def main():
    root = sys.argv[1] if len(sys.argv) > 1 else '.'
    for dirpath, dirnames, filenames in os.walk(root):
        dirnames[:] = [d for d in dirnames if d not in SKIP]
        for fn in filenames:
            ext = os.path.splitext(fn)[1].lower()
            if ext in EXTS:
                fix_file(os.path.join(dirpath, fn))
    print("急救完成。请执行 check-bom.ps1 验证。")

if __name__ == '__main__':
    main()
```

---

# 附录 B：环境快速部署命令

```bash
# === MySQL 8.0 ===
# Windows: 下载 MySQL Installer → 安装时选择 utf8mb4 默认字符集

# === Redis ===
# Windows: 下载 Redis for Windows 或使用 WSL
redis-server

# === MinIO ===
# Windows:
minio.exe server C:\minio-data --console-address :9001

# === 验证全部服务 ===
mysql -uroot -p -e "SELECT VERSION()"
redis-cli PING
curl http://localhost:9000/minio/health/live
```

---

> **手册版本**：v2.0  
> **维护策略**：每完成一个项目后，将新发现的坑点补充到第二章检查清单中。  
> **配套文件**：本手册应随每个新项目复制到 `docs/project-standard.md`，作为团队规范基线。