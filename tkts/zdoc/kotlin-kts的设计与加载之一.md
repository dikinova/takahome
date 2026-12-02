可以。对于你这个结构，JVM/Javalin 程序里比较典型的做法是使用 **Kotlin Scripting API**。架构可以保持：

```text
Javalin
├── server.jar
└── scripts/
    ├── a.kts
    ├── b.kts
    └── c.kts
```

其中 `server.jar` 负责发现、编译和执行 `.kts`。

### 最简单的调用方式

假设 `a.kts`：

```kotlin
println("Hello from a.kts")

val x = 10
println("x = $x")
```

JVM 端使用 Kotlin scripting：

```kotlin
val file = File("scripts/a.kts")

val result = BasicJvmScriptingHost().eval(
    file.toScriptSource(),
    ScriptCompilationConfiguration {
        jvm {
            dependenciesFromCurrentContext(wholeClasspath = true)
        }
    },
    ScriptEvaluationConfiguration()
)
```

核心就是：

```text
.kts
 ↓
ScriptCompilationConfiguration
 ↓
BasicJvmScriptingHost
 ↓
编译
 ↓
JVM 执行
```

---

## 但实际项目我更推荐“脚本接口”

如果你只是执行：

```kotlin
println("hello")
```

上面的方式就够了。

但你的 Javalin 项目很可能希望 `.kts` **调用服务器提供的 API**，例如：

```text
server.jar
   │
   ├── Javalin
   ├── 数据库
   ├── 文件系统
   └── ScriptContext
          │
          ├── log()
          ├── db()
          ├── file()
          └── config()
```

那么可以给脚本定义一个上下文。

例如：

```kotlin
class ScriptContext(
    val name: String
) {
    fun log(message: String) {
        println("[$name] $message")
    }
}
```

然后 `a.kts`：

```kotlin
log("script started")

println("Hello")
```

JVM：

```kotlin
val context = ScriptContext("a")

BasicJvmScriptingHost().eval(
    file.toScriptSource(),

    ScriptCompilationConfiguration {
        jvm {
            dependenciesFromCurrentContext(wholeClasspath = true)
        }
    },

    ScriptEvaluationConfiguration {
        constructorArgs(context)
    }
)
```

不过这里涉及 **script template / receiver / bindings** 的具体配置，实际项目中最好不要简单地把整个 `server.jar` 的对象直接暴露给脚本。

---

## 如果你希望脚本像“插件”

我反而建议设计成：

```text
scripts/
├── a.kts
├── b.kts
└── c.kts
```

每个脚本有统一 API：

```kotlin
script {
    name = "test"

    onStart {
        log("started")
    }

    onRequest("/hello") {
        "Hello"
    }
}
```

然后 Javalin：

```text
启动 server.jar
       ↓
扫描 scripts/*.kts
       ↓
编译 a.kts / b.kts / c.kts
       ↓
注册脚本
       ↓
启动 Javalin
```

这样以后你可以做到：

```text
新增 scripts/test.kts
       ↓
Javalin 检测文件
       ↓
动态加载
       ↓
无需重新编译 server.jar
```

这实际上就已经接近一个 **Kotlin Script Plugin System**。

### 一个需要特别注意的问题

Kotlin Scripting 并不是“把 `.kts` 文件丢给 JVM 就能执行”这么简单。你的 `server.jar` 需要携带相应的 scripting runtime/compiler 依赖，而且 **Kotlin compiler 与 scripting API 的版本最好严格对应**。

如果你现在的服务器本身就是 **Kotlin + Gradle + Javalin**，我可以直接按照你目前的 Kotlin 2.x 环境，给你一套完整的：

```text
server.jar
scripts/
    a.kts
    b.kts
```

实现，包括 **Gradle 依赖、ScriptHost、脚本访问 Javalin、动态加载/重新加载和异常处理**。
