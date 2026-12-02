

如果写
distributionUrl=gradle-9.1.zip
那么这个文件应该放在什么目录下才能被读取？
對於相對 URL，解析基準是 gradle-wrapper.properties 所在的位置。



**可以共享，但前提是两个项目的&#x20;**`distributionUrl`**&#x20;完全相同，而不只是 ZIP 文件内容相同。**

Gradle Wrapper 的缓存目录使用 `distributionUrl` 的 Hash 来区分发行包，而不是根据 ZIP 文件内容的 SHA-256 来识别。

[image](https://www.google.com/s2/favicons?domain=https://docs.gradle.org\&sz=32)

docs.gradle.org+1



例如：

项目 PA：

```
distributionUrl=https\://services.gradle.org/distributions/gradle-9.3-bin.zip
```

项目 PB：

```
distributionUrl=https\://services.gradle.org/distributions/gradle-9.3-bin.zip
```

两者使用相同的：

- `GRADLE_USER_HOME`
- `distributionUrl`
- distribution 类型

那么它们就会共享同一份 Wrapper 缓存，不需要重复下载。

### **如果 URL 不同**

例如：

```
# PA
distributionUrl=file\:///home/user/gradle-9.3-bin.zip

# PB
distributionUrl=https\://services.gradle.org/distributions/gradle-9.3-bin.zip
```

即使两个 ZIP 文件内容完全一致，也可能产生两份独立缓存。

### **对你的项目模板，我的建议**

统一配置：

```
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
```

所有项目统一使用：

```
distributionUrl=https\://services.gradle.org/distributions/gradle-9.3-bin.zip
```

这样就能充分利用 `GRADLE_USER_HOME` 的共享缓存机制。

官方文档：[Gradle Wrapper](https://docs.gradle.org/current/userguide/gradle_wrapper.html?utm_source=chatgpt.com)。