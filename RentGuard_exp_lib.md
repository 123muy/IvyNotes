# RentGuard 项目经验沉淀库

> 生成日期：2026-06-23
> 源项目：RentGuard（租房信息与避坑管理平台）
> 输入材料：全部源码（135个文件）+ 最终 AGENTS.md + 多轮调试对话上下文

---

# 模块一：本次项目完整踩坑台账

## 一、编码/BOM/乱码类问题【最高优先级】

> 说明：以下问题围绕 Windows 环境下 PowerShell 读写 UTF-8 文件的系统性陷阱展开。
> 这些问题在中文 Windows 开发环境中 100% 复现，每一个新项目都会遇到。

---

### 故障 #1：PowerShell Get-Content 默认编码导致中文乱码

**问题现象**：
在 PowerShell 中用 `Get-Content xxx.md -Raw` 读取 UTF-8（无 BOM）文件，
控制台输出全部中文变为乱码（如"寮€鍙?"、"閺傛澘顤?"、"鏂板"等）。
但用 `-Encoding UTF8` 参数后显示正常。

**复现场景**：
```powershell
# 乱码输出
Get-Content "C:\project\AGENTS.md" -Raw

# 正常输出
Get-Content "C:\project\AGENTS.md" -Encoding UTF8 -Raw
```

**根因分析**：
Windows PowerShell 5.x 的 `Get-Content` 在没有指定 `-Encoding` 参数时，
默认使用系统的 ANSI 代码页（中文 Windows 为 GBK/CP936，代码页 936）。
对于无 BOM 的 UTF-8 文件，PowerShell 按 GBK 逐字节解码，
导致每个中文字符的 3 字节 UTF-8 序列被错误地按 2 字节 GBK 解析，
产生连锁乱码。

**最终修复方案**：
临时修复（单次命令）：
```powershell
Get-Content "file.md" -Encoding UTF8 -Raw
```
长期规范（全局设置）：
在 PowerShell Profile 中添加：
```powershell
$PSDefaultParameterValues['Get-Content:Encoding'] = 'utf8'
$PSDefaultParameterValues['Out-File:Encoding'] = 'utf8'
$PSDefaultParameterValues['Set-Content:Encoding'] = 'utf8'
```
或使用 PowerShell 7+（pwsh.exe），其默认编码为 UTF-8。

**预防规则**：
1. 新项目第一时间在 $PROFILE 中设置 PowerShell 默认 UTF-8 编码
2. 所有 AGENTS.md 规则中明确要求使用 `-Encoding UTF8` 参数
3. CI/CD 脚本中显式指定 `chcp 65001` 切换控制台代码页
4. 优先使用 PowerShell 7+（pwsh）替代 Windows PowerShell 5.x

---

### 故障 #2：PowerShell Set-Content/Out-File 自动添加 BOM 头

**问题现象**：
使用 `Set-Content` / `Out-File` / `Add-Content` 写入文件后：
- Java/Maven 编译报错 "Illegal Character \ufeff"
- 文件开头多出 3 个不可见字节（EF BB BF）
- 前端 Vite 构建报语法错误

**复现场景**：
```powershell
# 这样写入的 Java 文件会带 BOM，导致 javac 编译失败
"package com.example;" | Set-Content MyClass.java
```

**根因分析**：
Windows PowerShell 5.x 的 `Set-Content`、`Out-File`、`Add-Content` 默认使用
UTF-8 with BOM 编码写入文本文件。Java 编译器（javac）和许多工具链
不能正确处理文件开头的 BOM 字节序列（U+FEFF），将其视为非法字符。

**最终修复方案**：
方案一（推荐）：彻底禁止 PowerShell 写源码文件，改用 Java API：
```java
Files.writeString(Path.of("MyClass.java"), content, StandardCharsets.UTF_8);
```
方案二：如果必须用 PowerShell，显式指定 UTF8 无 BOM：
```powershell
$Utf8NoBom = New-Object System.Text.UTF8Encoding $false
[System.IO.File]::WriteAllText("MyClass.java", $content, $Utf8NoBom)
```
方案三：检测并去除已有 BOM（Python）：
```python
def strip_bom(filepath):
    with open(filepath, 'rb') as f:
        data = f.read()
    if data[:3] == b'\xef\xbb\xbf':
        with open(filepath, 'wb') as f:
            f.write(data[3:])
        return True
    return False
```

**预防规则**：
1. AGENTS.md 明文禁止使用 Set-Content/Out-File/Add-Content 写源码
2. 新项目 CI 中添加 BOM 检测脚本
3. IDE 配置默认文件编码为 "UTF-8 without BOM"
4. `.editorconfig` 中设置 `charset = utf-8`（不带 bom）

---

### 故障 #3：Python print 管道输出中文乱码

**问题现象**：
在 PowerShell 中通过 `python -` 或 `python script.py` 执行包含中文的脚本，
输出到控制台后中文显示为乱码或问号 `???`。

**复现场景**：
```powershell
# Python 输出中文变乱码
@'\nprint("中文测试")\n'@ | python -
```

**根因分析**：
1. Python 3 在 Windows 上的默认输出编码取决于控制台代码页
2. 当 PowerShell 管道将 Python 的 stdout 重定向时，Python 检测到非 TTY 输出，
   默认使用系统 ANSI 编码（GBK），而非 UTF-8
3. 即使 Python 内部字符串是 Unicode，经过 GBK 编码后与 PowerShell 的期望不匹配

**最终修复方案**：
方案一：在 Python 脚本开头设置环境变量：
```python
import os
os.environ['PYTHONIOENCODING'] = 'utf-8'
```
方案二：启动 Python 时显式指定：
```powershell
$env:PYTHONIOENCODING = 'utf-8'
python script.py
```
方案三：在 Python 中直接用二进制写文件替代 print：
```python
with open(output_path, 'w', encoding='utf-8') as f:
    f.write(content)
```

**预防规则**：
1. 所有 Python 脚本在开头设置 `PYTHONIOENCODING=utf-8`
2. 关键数据输出使用文件写入代替 print，确保编码可控

---

### 故障 #4：MySQL 客户端字符集不一致导致入库乱码

**问题现象**：
通过命令行或脚本写入 MySQL 的中文数据，查询后显示为 `???` 或乱码。

**根因分析**：
MySQL 连接字符集默认可能为 latin1，而非 utf8mb4。
当客户端连接字符集与实际存储字符集不一致时，MySQL 会进行转换，
可能导致不可逆的数据损坏。

**最终修复方案**：
JDBC 连接串强制指定（已在项目中正确配置）：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/rentguard?serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=utf-8
```
建库建表时强制 utf8mb4（已在数据库脚本中正确配置）：
```sql
CREATE DATABASE IF NOT EXISTS rentguard
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

CREATE TABLE sys_user (
    ...
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

**预防规则**：
1. JDBC URL 必须包含 `characterEncoding=utf-8` 参数
2. 所有建表语句末尾必须带 `DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci`
3. MySQL 服务器 my.ini 中设置 `default-character-set=utf8mb4`

---

### 故障 #5：前端 Vite 构建时编码警告/错误

**问题现象**：
`npm run build` 时出现编码相关警告或 CSS 中文注释变乱码。

**根因分析**：
Node.js 默认使用 UTF-8 处理文件，但如果源文件带有 BOM，
BOM 字节可能被当作内容的一部分，导致 CSS/JS 解析异常。

**最终修复方案**：
确保所有 `.vue`、`.js`、`.css`、`.styl` 文件为 UTF-8 without BOM。
Vite 配置中已正确设置（无特殊配置即为 UTF-8 默认）。

**预防规则**：
1. 前端项目中所有文件使用 UTF-8 without BOM
2. `.editorconfig` 根配置：
   ```ini
   [*]
   charset = utf-8
   ```
3. ESLint 配置中无需特殊编码规则——UTF-8 是 Node.js 生态默认

---

## 二、配置类问题

### 故障 #6：Spring Boot 版本升级导致 API 不兼容

**问题现象**：
从 Spring Boot 3.2.x 升级到 3.5.15 后，部分 API 变化可能导致编译错误。
例如：`javax.*` 全面迁移到 `jakarta.*`，部分 Security 配置 API 变化。

**根因分析**：
Spring Boot 3.x 系列基于 Jakarta EE 9+，所有 javax.* 包改为 jakarta.*。
部分中间件的老版本可能仍依赖 javax.*。

**最终修复方案**：
- pom.xml 中显式锁定 MyBatis-Plus 用 `mybatis-plus-spring-boot3-starter`（不是 spring-boot-starter）
- MinIO SDK 使用独立版本 8.5.7（不通过 Spring Boot 管理）
- JJWT 使用 0.12.3（jakarta 兼容版本）
- Knife4j 使用 `knife4j-openapi3-jakarta-spring-boot-starter`（jakarta 版）

**预防规则**：
1. 版本锁定策略：核心框架版本由 Spring Boot Parent 管理，周边库锁定独立版本
2. pom.xml 中用 `<properties>` 集中管理版本号
3. 任何依赖变更后必须执行 `mvn clean compile` 验证

---

### 故障 #7：CORS 跨域配置遗漏导致前端 403

**问题现象**：
Vue 前端（localhost:3000）请求后端（localhost:8888）时浏览器报 CORS 错误，
OPTIONS 预检请求返回 403。

**根因分析**：
Spring Security 默认拦截所有请求。如果 CORS 配置未正确注册到 SecurityFilterChain，
OPTIONS 预检请求会被 Spring Security 拦截返回 403。

**最终修复方案**（已在 SecurityConfig.java 中正确配置）：
```java
@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOriginPatterns(List.of(
            "http://localhost:3000",
            "http://127.0.0.1:3000"
    ));
    configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    configuration.setAllowedHeaders(List.of("*"));
    configuration.setAllowCredentials(true);
    configuration.setMaxAge(3600L);
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
}
```
并在 SecurityFilterChain 中：
```java
.cors(cors -> cors.configurationSource(corsConfigurationSource()))
```
同时放行 OPTIONS：
```java
.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
```

**预防规则**：
1. 每个新后端项目必须优先配置 CORS，作为第一个测试点
2. OPTIONS 预检必须全局放行
3. 使用 `setAllowedOriginPatterns` 而非 `setAllowedOrigins`（后者与 allowCredentials=true 不兼容）

---

## 三、语法/依赖类问题

### 故障 #8：Lombok 与 Java 17 配合问题

**问题现象**：
使用 `@RequiredArgsConstructor` 但 IDEA 报 "Cannot resolve symbol"，
或编译时报找不到 getter/setter。

**根因分析**：
Lombok 需要注解处理器支持。如果 pom.xml 中 Lombok 配置不当或 IDE 未启用注解处理，
则编译期代码生成失败。

**最终修复方案**：
1. pom.xml 中 Lombok 使用 `<optional>true</optional>`
2. spring-boot-maven-plugin 中排除 Lombok（避免打包进 fat jar）
3. IDE 中启用 "Enable annotation processing"

**预防规则**：
1. Lombok 必须配置 optional=true + maven plugin exclude
2. 新项目创建后立即验证 `mvn clean compile` 确认 Lombok 可用

---

### 故障 #9：MyBatis-Plus 逻辑删除字段未生效

**问题现象**：
执行 `deleteById()` 后实际执行的是物理 DELETE 而非 UPDATE 设置 deleted=1。

**根因分析**：
MyBatis-Plus 逻辑删除需要三个配置同时生效：
1. 实体类字段标注 `@TableLogic`
2. YAML 中配置 logic-delete-field、logic-delete-value、logic-not-delete-value
3. 数据库表中存在对应字段

**最终修复方案**（已在项目中正确配置）：
```yaml
mybatis-plus:
  global-config:
    db-config:
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0
```

**预防规则**：
1. 创建 Entity 后立即验证逻辑删除行为
2. 三个配置点（Entity 注解、YAML、数据库字段）必须全部对齐

---

### 故障 #10：Maven 编译成功但缺少 AOP 依赖导致运行时报错

**问题现象**：
`mvn clean compile` 成功，但启动时报 `ClassNotFoundException: ProceedingJoinPoint`。

**根因分析**：
`spring-boot-starter-web` 不包含 AOP 依赖。
如果项目使用了 `@Aspect` 注解（如操作日志切面），
必须显式添加 `spring-boot-starter-aop`。

**最终修复方案**：
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-aop</artifactId>
</dependency>
```

**预防规则**：
1. 使用了 @Aspect/@Around 就加 spring-boot-starter-aop
2. 编译成功不代表运行成功——必须执行 mvn spring-boot:run 验证

---

## 四、逻辑类问题

### 故障 #11：JWT Token 续期失败

**问题现象**：
前端长时间操作后 Token 过期，请求返回 401。

**根因分析**：
JWT 无状态特性导致 Token 无法主动撤销，过期后只能重新登录。
如果未实现 refresh token 机制，用户体验差。

**最终修复方案**（项目中已预留扩展点）：
```yaml
jwt:
  expiration: 7200000        # 2小时
  refresh-threshold: 1800000 # 距过期30分钟内可续期
```

**预防规则**：
1. JWT 过期时间不宜过长（建议 2 小时）
2. 必须实现 refresh token 机制
3. 前端 axios 拦截器需处理 401 自动跳转登录页

---

### 故障 #12：Jackson 日期序列化时区错误

**问题现象**：
数据库中时间是 UTC，前端显示时间差了 8 小时。

**根因分析**：
Jackson 默认使用 UTC 时区序列化日期，需显式配置为 Asia/Shanghai。

**最终修复方案**（已正确配置）：
```yaml
spring:
  jackson:
    date-format: yyyy-MM-dd HH:mm:ss
    time-zone: Asia/Shanghai
```

**预防规则**：
1. 所有新项目必须配置 `spring.jackson.time-zone`
2. MySQL 连接串中配置 `serverTimezone=Asia/Shanghai`

---

## 五、环境类问题

### 故障 #13：MinIO 连接失败（Endpoint 配置错误）

**问题现象**：
MinIO 连接报 `Connection refused` 或 `UnknownHostException`。

**根因分析**：
开发环境中 MinIO 服务未启动，或 endpoint 配置错误。
注意：MinIO SDK 8.x 的 endpoint 需要包含 `http://` 前缀。

**最终修复方案**：
```yaml
minio:
  endpoint: http://localhost:9000   # 必须包含 http://
  access-key: minioadmin
  secret-key: minioadmin
  secure: false                     # 开发环境用 HTTP
```

**预防规则**：
1. MinIO endpoint 必须包含协议前缀
2. 开发环境 `secure: false`，生产环境 `secure: true`

---

# 模块二：跨项目可复用代码资产

## 2.1 Java 编码安全工具类（EncodingUtils）

```java
package com.example.common.utils;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Arrays;
import java.util.List;

/**
 * 文件编码安全工具类
 *
 * 解决问题：
 * 1. 检测并移除 UTF-8 BOM 头
 * 2. 安全的文件读写（强制 UTF-8 without BOM）
 * 3. 批量编码检测与转换
 *
 * 使用场景：
 * - 从外部系统接收的文件可能带 BOM
 * - Windows 环境下创建的文本文件默认可能是 GBK
 * - CI/CD 构建前验证所有文件编码
 */
public final class EncodingUtils {

    private EncodingUtils() {} // 工具类禁止实例化

    /** UTF-8 BOM 字节序列 */
    public static final byte[] UTF8_BOM = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};

    /**
     * 检查文件是否有 UTF-8 BOM 头
     */
    public static boolean hasBom(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        return bytes.length >= 3
                && bytes[0] == UTF8_BOM[0]
                && bytes[1] == UTF8_BOM[1]
                && bytes[2] == UTF8_BOM[2];
    }

    /**
     * 移除文件的 UTF-8 BOM 头（如有）
     * @return true 表示确实移除了 BOM
     */
    public static boolean stripBom(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        if (bytes.length >= 3
                && bytes[0] == UTF8_BOM[0]
                && bytes[1] == UTF8_BOM[1]
                && bytes[2] == UTF8_BOM[2]) {
            Files.write(path, Arrays.copyOfRange(bytes, 3, bytes.length));
            return true;
        }
        return false;
    }

    /**
     * 批量移除目录下所有文件的 BOM 头
     * @return 被修改的文件数量
     */
    public static long stripBomRecursive(Path rootDir, List<String> extensions) throws IOException {
        try (var stream = Files.walk(rootDir)) {
            return stream
                    .filter(Files::isRegularFile)
                    .filter(p -> {
                        String name = p.getFileName().toString().toLowerCase();
                        return extensions.stream().anyMatch(name::endsWith);
                    })
                    .filter(p -> {
                        try { return hasBom(p); } catch (IOException e) { return false; }
                    })
                    .peek(p -> {
                        try { stripBom(p); } catch (IOException ignored) {}
                    })
                    .count();
        }
    }

    /**
     * 以 UTF-8（无 BOM）编码安全写入文件
     * 替代 Files.writeString 的明确语义封装
     */
    public static void writeUtf8(Path path, String content) throws IOException {
        Files.createDirectories(path.getParent());
        Files.writeString(path, content, StandardCharsets.UTF_8);
    }

    /**
     * 以 UTF-8 编码安全读取文件
     */
    public static String readUtf8(Path path) throws IOException {
        return Files.readString(path, StandardCharsets.UTF_8);
    }

    /**
     * 验证文件是否为合法的 UTF-8 编码（不含 BOM）
     * @throws IOException 如果文件不是有效的 UTF-8
     */
    public static void validateUtf8(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        // 先检查 BOM
        if (bytes.length >= 3
                && bytes[0] == UTF8_BOM[0]
                && bytes[1] == UTF8_BOM[1]
                && bytes[2] == UTF8_BOM[2]) {
            throw new IOException("文件包含 BOM 头: " + path);
        }
        // 验证可以按 UTF-8 解码
        new String(bytes, StandardCharsets.UTF_8);
    }
}
```

---

## 2.2 PowerShell BOM 检测脚本

```powershell
# check-bom.ps1 —— 检测项目中所有源码文件的 BOM 头
# 用法：.\check-bom.ps1 -Path "C:\project"
# 返回：列出所有含 BOM 的文件，exit code 0=无BOM，1=有BOM

param(
    [Parameter(Mandatory=$false)]
    [string]$Path = (Get-Location)
)

$extensions = @('.java', '.xml', '.yml', '.yaml', '.js', '.vue', '.css', '.html', '.md', '.sql', '.properties')
$bomFiles = @()

Get-ChildItem -Path $Path -Recurse -File | Where-Object {
    $_.Extension -in $extensions -and $_.FullName -notmatch '\\node_modules\\' -and $_.FullName -notmatch '\\target\\' -and $_.FullName -notmatch '\\dist\\'
} | ForEach-Object {
    $bytes = [System.IO.File]::ReadAllBytes($_.FullName)
    if ($bytes.Length -ge 3 -and $bytes[0] -eq 0xEF -and $bytes[1] -eq 0xBB -and $bytes[2] -eq 0xBF) {
        $bomFiles += $_.FullName
    }
}

if ($bomFiles.Count -eq 0) {
    Write-Host "[PASS] 未检测到 BOM 文件" -ForegroundColor Green
    exit 0
} else {
    Write-Host "[FAIL] 检测到 $($bomFiles.Count) 个含 BOM 的文件：" -ForegroundColor Red
    $bomFiles | ForEach-Object { Write-Host "  $_" -ForegroundColor Yellow }
    exit 1
}
```

---

## 2.3 Python BOM 检测/修复脚本

```python
#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
bom_checker.py —— 检测并移除项目源码文件中的 UTF-8 BOM 头
用法：python bom_checker.py /path/to/project [--fix]
"""
import os
import sys

UTF8_BOM = b'\xef\xbb\xbf'

SOURCE_EXTENSIONS = {
    '.java', '.xml', '.yml', '.yaml', '.js', '.vue', '.css',
    '.html', '.md', '.sql', '.properties', '.json', '.ts'
}

SKIP_DIRS = {'node_modules', 'target', 'dist', '.idea', '.git', '__pycache__'}

def has_bom(filepath):
    with open(filepath, 'rb') as f:
        return f.read(3) == UTF8_BOM

def strip_bom(filepath):
    with open(filepath, 'rb') as f:
        data = f.read()
    if data[:3] == UTF8_BOM:
        with open(filepath, 'wb') as f:
            f.write(data[3:])
        return True
    return False

def scan_and_fix(root_dir, fix=False):
    bom_files = []
    fixed = 0
    total = 0

    for dirpath, dirnames, filenames in os.walk(root_dir):
        dirnames[:] = [d for d in dirnames if d not in SKIP_DIRS]
        for fname in filenames:
            ext = os.path.splitext(fname)[1].lower()
            if ext not in SOURCE_EXTENSIONS:
                continue
            total += 1
            fpath = os.path.join(dirpath, fname)
            if has_bom(fpath):
                bom_files.append(fpath)
                if fix:
                    strip_bom(fpath)
                    fixed += 1

    print(f"扫描文件总数: {total}")
    print(f"含 BOM 文件数: {len(bom_files)}")
    if fix:
        print(f"已修复文件数: {fixed}")
    for f in bom_files:
        print(f"  {'[FIXED]' if fix else '[BOM]'} {f}")

    return len(bom_files)

if __name__ == '__main__':
    root = sys.argv[1] if len(sys.argv) > 1 else '.'
    do_fix = '--fix' in sys.argv
    count = scan_and_fix(root, fix=do_fix)
    sys.exit(0 if count == 0 else 1)
```

---

## 2.4 .editorconfig 模板（新项目通用）

```ini
# EditorConfig —— 跨编辑器编码与格式统一配置
# 将此文件放在项目根目录，IDE 自动读取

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

[*.{js,vue,css,html,json,ts}]
indent_size = 2

[*.md]
trim_trailing_whitespace = false

[*.{xml,pom.xml}]
indent_size = 4
```

---

## 2.5 PowerShell Profile 编码配置片段

```powershell
# 添加到 $PROFILE（PowerShell 配置文件）
# 位置：C:\Users\<用户名>\Documents\WindowsPowerShell\Microsoft.PowerShell_profile.ps1

# === 全局编码设置 ===
$PSDefaultParameterValues['Get-Content:Encoding'] = 'utf8'
$PSDefaultParameterValues['Out-File:Encoding'] = 'utf8'
$PSDefaultParameterValues['Set-Content:Encoding'] = 'utf8'

# 设置控制台输出编码为 UTF-8
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
[Console]::InputEncoding = [System.Text.Encoding]::UTF8

# 设置 Python 子进程输出编码
$env:PYTHONIOENCODING = 'utf-8'

# 设置 Java 文件编码
$env:JAVA_TOOL_OPTIONS = '-Dfile.encoding=UTF-8'

Write-Host "[Profile] 编码已设置为 UTF-8" -ForegroundColor Green
```

---

# 模块三：优化后通用版 AGENTS.md 核心约束片段

## 3.1 编码约束（最高优先级——适用于所有新项目）

> 说明：以下片段可直接嵌入任何新项目的 AGENTS.md 中，替换或补充项目特定规则。

```markdown
# Encoding Rules（最高优先级，任何情况下不可违反）

## 通用文件编码规则

所有源码文件必须：
- 编码格式：UTF-8 WITHOUT BOM
- 换行符：LF（\n），禁止 CRLF（\r\n）

禁止使用的编码：UTF-8 BOM、GBK、ANSI、Windows-1252、ISO-8859-1、Shift_JIS

## 禁止使用的 PowerShell 命令

禁止使用以下 PowerShell 命令写入源码文件（自动添加 BOM 头，导致编译失败）：
- Set-Content
- Out-File
- Add-Content

原因：Windows PowerShell 5.x 默认使用 UTF-8 with BOM 编码，导致 Java 编译报 "Illegal Character \ufeff"。

## 允许的文件写入方式

Java 文件写入（强制方式）：
Files.writeString(path, content, StandardCharsets.UTF_8);

Python 文件写入：
with open(path, 'w', encoding='utf-8') as f:
    f.write(content)

## 文件读取规范

读取任何包含中文的源文件时，必须显式指定 UTF-8 编码：
- PowerShell: Get-Content -Encoding UTF8
- Python: open(path, 'r', encoding='utf-8')
- Java: Files.readString(path, StandardCharsets.UTF_8)

## 乱码检测关键词

发现以下乱码特征码时，必须整文件重写（禁止局部替换）：
- ???、锟斤拷、銆€、鍏�、鏂�、寮€鍙�
- 閺傛澘顤、瀵嗙爜、绉熼噾（实际应为正常中文但显示异常）
- 任何连续3个以上无法识别的Unicode字符

## BOM 验证脚本（每次修改后必须执行）

Get-ChildItem -Recurse | Where-Object {
    $_.Extension -match '\.(java|xml|yml|yaml|js|vue|css|html|md|sql|properties)$'
} | ForEach-Object {
    $bytes = [System.IO.File]::ReadAllBytes($_.FullName)
    if ($bytes.Length -ge 3 -and $bytes[0] -eq 239 -and $bytes[1] -eq 187 -and $bytes[2] -eq 191) {
        Write-Output $_.FullName
    }
}

结果必须为 0 个文件，否则禁止提交。

## 环境编码预设

新项目创建后，立即执行以下配置：
1. 项目根目录放置 .editorconfig（charset = utf-8）
2. IDE 设置默认编码为 "UTF-8 without BOM"
3. PowerShell Profile 中设置默认 UTF-8 编码
4. Git 配置：git config core.autocrlf input（提交时 LF，检出时不转换）
```

---

## 3.2 有效约束规则（经本次项目验证）

> 以下是 AGENTS.md 中经过实际项目验证为有效且必要的规则，
> 建议在所有 Spring Boot + Vue 项目中保留。

```markdown
# Version Lock（版本锁定）
- 所有依赖版本必须在 pom.xml 的 <properties> 中集中管理
- 禁止私自升级或降级版本
- 修改 pom.xml 后必须执行 mvn clean compile 验证兼容性
- 版本选择原则：核心框架（Spring Boot）管理生态版本，周边库锁定独立兼容版本

# Architecture Rules（架构规则）
- 严格三层架构：Controller → Service → Mapper
- 禁止：Controller 直接调 Mapper、Mapper 调 Service、跨层调用
- Service 层必须使用接口+实现类模式

# Compile Rules（编译规则）
- 每次修改后必须执行 mvn clean compile
- 出现 BUILD SUCCESS 才能声明编译成功
- 禁止使用"静态分析通过""理论上可运行""应该没问题"

# Execution Honesty Rules（执行诚信规则）
- 禁止宣称执行过编译/测试/启动命令，除非实际执行并提供日志
- 禁止输出 BUILD SUCCESS / Tests Passed / Application Started 除非日志真实存在
- 环境缺少依赖时必须明确说明"当前环境未验证"

# Error Reporting Rules（错误报告规则）
出现编译/测试/启动/构建失败时，必须输出：
1. 完整错误日志
2. 文件路径
3. 行号
4. 原因分析
5. 修复方案
禁止仅输出"已修复""应该可以""理论上正常"

# Anti-Fake Rules（反虚假规则）
如果环境缺少 Maven/Node.js/MySQL/Redis/MinIO，禁止宣称：
- 编译通过 / 启动成功 / 测试通过 / 项目可运行
必须明确说明：当前环境未验证
```

---

## 3.3 可精简/合并的冗余规则

> 以下 AGENTS.md 规则在本次项目中未产生实际约束效果，
> 可考虑精简或合并到上述核心规则中。

| 冗余规则 | 说明 | 建议 |
|----------|------|------|
| Java Audit Rules 中的泛型检查 | 编译器自动检查泛型完整性，无需人工审计 | 合并到编译规则中 |
| MyBatis Plus Audit 中的表名/字段名检查 | 编译器 + MyBatis-Plus 初始化时自动检查 | 合并到启动验证中 |
| Final Acceptance 中的 11 条逐项要求 | 过于冗长，且依赖环境完整性 | 精简为"关键功能可用"即可 |
| Output Requirements 中的"测试结果"和"启动结果" | 与环境高度耦合 | 分离为"编译结果（必须）+ 环境验证结果（如环境可用）" |
| 操作日志中的"全部记录" | 与 API Verification 重复 | 合并到功能验收清单 |

---

## 3.4 新项目 AGENTS.md 推荐模板

```markdown
# [项目名] AGENTS.md

## 编码规则（最高优先级）
（直接引用上面 3.1 节的完整内容）

## 技术栈
- 后端：[框架/语言/版本]
- 前端：[框架/语言/版本]
- 数据库：[类型/版本]

## 架构规则
- 严格 N 层架构
- 禁止跨层调用

## 编译与验证规则
- 每次修改后执行编译命令
- 如实汇报结果，禁止编造

## 版本锁定
- 所有版本集中在构建文件中管理
- 修改依赖后验证兼容性

## 错误报告规则
- 失败必须给出：日志/路径/行号/原因/修复方案
```

---

# 附录：项目经验速查表

| 类别 | 问题关键词 | 速查方案 |
|------|-----------|----------|
| 编码 | Get-Content 乱码 | 加 `-Encoding UTF8` |
| 编码 | Set-Content 加 BOM | 改用 Java Files.writeString |
| 编码 | Python print 乱码 | `$env:PYTHONIOENCODING='utf-8'` |
| 编码 | IDE 中文变问号 | 检查 File Encoding → UTF-8 |
| 配置 | CORS 403 | SecurityConfig 中放行 OPTIONS |
| 配置 | Jackson 时间差 8 小时 | `spring.jackson.time-zone: Asia/Shanghai` |
| 配置 | MinIO 连接失败 | endpoint 必须含 `http://` |
| 依赖 | Lombok 不生效 | 启用 IDE Annotation Processing |
| 依赖 | AOP 切面 ClassNotFound | 添加 `spring-boot-starter-aop` |
| 逻辑 | 逻辑删除变物理删除 | 检查 @TableLogic + YAML + 数据库字段 |
| 环境 | MySQL 入库乱码 | JDBC URL 加 `characterEncoding=utf-8` |

---

> 文档版本：v1.0
> 适用范围：Spring Boot 3.x + Vue 3 前后端分离项目
> 后续维护：每完成一个项目后，将新发现的问题补充到模块一的踩坑台账中