你使用的是 `./gradlew createDistributable` 生成的 Compose Desktop 分發目錄，這種情況下，我建議不要覆蓋 `java.class.path`，而是讓 Kotlin Script 的編譯配置讀取分發目錄中的 JAR 文件。

原因是 `createDistributable` 會建立包含應用程式、依賴和精簡 JRE 的分發映像；它不一定使用一般的 `java -cp ...` 啟動方式。官方也提供了自訂分發內容的配置方式。

[image](https://www.google.com/s2/favicons?domain=https://kotlinlang.org\&sz=32)

Kotlin Multiplatform Documentation



## 1. 在 KTS 編譯配置中加入目錄下所有 JAR

假設分發目錄如下：

```
MyApp/
└── lib/
    └── app/
        ├── MyApp.jar
        ├── kotlin-scripting-jvm-host-2.3.10.jar
        ├── plugin-a.jar
        └── plugin-b.jar
```

你可以在 Kotlin 中掃描目錄，將所有 JAR 明確加入腳本的編譯依賴：

```
import java.io.File
import kotlin.script.experimental.api.*
import kotlin.script.experimental.jvm.*

val jarDir = File("/app/lib/app")

val jars = jarDir.listFiles()
    ?.filter { it.isFile && it.extension == "jar" }
    .orEmpty()

val compilationConfiguration = ScriptCompilationConfiguration {
    jvm {
        dependencies(
            JvmDependency(jars)
        )
    }
}
```

這樣不需要依賴 `java.class.path` 的通配符展開。

注意：這裡的 `/app/lib/app` 只是示例路徑，你需要替換成實際分發目錄。若希望引用的 JAR 中包含宿主的 `ITask`，還應確保腳本編譯與執行時使用的是宿主已載入的那一份接口。

## 2. 建議把目錄設成可配置的 JVM 參數

例如：

```
environment:
  JAVA_TOOL_OPTIONS: >-
    -Dscript.lib.dir=/app/lib/app
    -Dfile.encoding=UTF-8
```

Kotlin 端：

```
val jarDir = File(
    System.getProperty("script.lib.dir")
        ?: error("Missing script.lib.dir")
)
```

如此一來，腳本依賴目錄可以在 Docker Compose 或啟動環境中調整，而不需要重新編譯應用程式。

還要注意一點： 如果這個目錄本身就是 `createDistributable` 生成的 `lib/app`，其中可能已經有應用程式自帶的依賴。把所有 JAR 再加入腳本編譯配置可能會造成重複依賴或版本衝突；實務上最好把額外的插件 JAR 放在獨立的 `plugins/` 目錄，只將那些 JAR 加入腳本編譯依賴。