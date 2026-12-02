


 SVAR React File Manager is a lightweight and fast React UI component for easy and efficient file navigation and management with full TypeScript support. Free & open-source. 

 





有，而且对你这种**几十万文件**的场景，后端过滤非常重要。

简单来说：

> **前端过滤 = 把文件数据全部拿到浏览器，再由 JavaScript 筛选。**
>
> **后端过滤 = 浏览器只告诉 Java/Kotlin“我要找什么”，由服务器筛选后，只返回匹配结果。**

---

## 1. 最直观的区别

假设你的 NAS 有：

```text
500,000 个文件
```

用户搜索：

```text
Alice
```

### 前端过滤

```text
ZFS
 │
 ▼
Javalin
 │
 ▼
500,000 个文件
 │
 ▼
浏览器
 │
 ▼
JavaScript filter()
 │
 ▼
1,237 个匹配文件
```

也就是说，你需要把大量数据传给浏览器。

这会造成：

* 网络流量大
* JSON 很大
* 浏览器内存占用高
* React 处理数据慢
* 初始加载慢

---

## 2. 后端过滤

变成：

```text
浏览器
 │
 │ GET /api/files?search=Alice
 ▼
Javalin
 │
 ▼
数据库 / 文件系统
 │
 │ 只找到匹配项目
 ▼
1,237 个文件
 │
 ▼
浏览器
```

甚至进一步分页：

```text
500,000 文件
       │
       ▼
搜索 Alice
       │
       ▼
1,237 个结果
       │
       ▼
只取前 100 个
       │
       ▼
浏览器
```

例如：

```http
GET /api/files?path=/movies&search=Alice&limit=100
```

服务器返回：

```json
{
  "items": [
    {
      "name": "Alice.mp4",
      "path": "/movies/Alice.mp4",
      "size": 123456789
    }
  ],
  "total": 1237,
  "nextCursor": "..."
}
```

---

# 3. 后端过滤的真正价值

关键不是「过滤」两个字，而是：

> **把大量数据的计算和传输从浏览器转移到服务器。**

尤其你的情况：

```text
ZFS
 ↓
几十万 / 几百万文件
 ↓
Javalin
 ↓
React/SVAR
```

非常适合。

---

# 4. 甚至不一定需要数据库

例如你的文件系统：

```text
/media/
    movie/
       A.mp4
       B.mp4
       C.mp4
```

用户请求：

```http
GET /api/files?path=/media/movie&search=Alice
```

Java 可以直接：

```java
Files.list(path)
    .filter(p -> p.getFileName().toString().contains("Alice"))
```

然后返回结果。

但是这里有一个问题：

**如果目录本身有 500,000 个文件，你还是得扫描这 500,000 个目录项。**

所以：

```text
后端过滤 ≠ 自动变快
```

它主要解决的是：

```text
不要把 500,000 个结果发送给浏览器
```

但服务器自己仍然可能需要扫描。

---

# 5. 如果你要真正高速搜索，就需要索引

这时候可以：

```text
ZFS
 │
 │ 文件
 ▼
Java 扫描
 │
 ▼
SQLite / PostgreSQL
 │
 ├── path
 ├── filename
 ├── size
 ├── mtime
 ├── mime
 ├── title
 ├── artist
 └── tags
```

然后：

```text
用户搜索 Alice
       │
       ▼
Javalin
       │
       ▼
数据库
       │
       ▼
WHERE title LIKE ...
   OR artist LIKE ...
       │
       ▼
只返回 100 条
```

这才是真正适合：

```text
100,000
1,000,000
10,000,000
```

文件的方案。

---

# 6. 对 SVAR 来说怎么工作？

你可以把 SVAR 当成一个**纯 UI**：

```text
              SVAR
               │
       用户打开 /movies
               │
               ▼
       GET /api/files
               │
               ▼
          Javalin
               │
               ▼
       返回当前目录
```

用户搜索：

```text
Alice
```

SVAR：

```text
GET /api/files?path=/movies&search=Alice
```

然后你的 Kotlin：

```kotlin
get("/api/files") {
    val search = ctx.queryParam("search")

    // 查询数据库
    // 或扫描文件系统

    ctx.json(result)
}
```

SVAR 只负责把结果显示出来。

---

# 7. 这对你的「自定义字段搜索」尤其有用

例如你之前说：

```json
{
    "name": "video001.mp4",
    "title": "Alice in Wonderland",
    "artist": "Alice",
    "category": "movie",
    "year": 2026
}
```

用户搜索：

```text
Alice
```

后端可以：

```sql
WHERE
    name   LIKE '%Alice%'
 OR title  LIKE '%Alice%'
 OR artist LIKE '%Alice%'
```

甚至：

```text
category:movie
artist:Alice
year:2026
```

然后数据库负责查询。

---

## 8. 对你这个项目，我会建议最终做成这样

```text
                   React + SVAR
                         │
                  ┌──────┴──────┐
                  │             │
               浏览目录       搜索
                  │             │
                  └──────┬──────┘
                         ▼
                    Javalin API
                         │
             ┌───────────┴───────────┐
             │                       │
        文件操作 API              搜索 API
             │                       │
             ▼                       ▼
          ZFS 文件系统          SQLite/PostgreSQL
```

其中：

**目录浏览**可以直接读取文件系统：

```text
GET /api/files?path=/movie
```

**搜索**走数据库：

```text
GET /api/search?q=Alice
```

**打开文件**直接走：

```text
GET /files/movie/Alice.mp4
GET /files/web/index.html
```

这样职责非常清楚。

而且这套设计还有一个很大的好处：**SVAR 并不需要知道你的文件究竟来自 ZFS、SMB、数据库还是其他存储。** 它只需要得到统一的文件对象即可。

对你这种 **Java/Kotlin 后端 + ZFS + 大量文件 + 自定义 metadata + HTML/视频预览** 的需求，我认为这比把 elFinder 的整个后端模型硬套进去要合适得多。
