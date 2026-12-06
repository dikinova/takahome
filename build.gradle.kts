import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("jvm")

    id("org.jooq.jooq-codegen-gradle") version "3.20.10"

    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")

    kotlin("plugin.serialization") version "2.3.10"

//    id("com.github.johnrengelman.shadow") version "8.1.1"  // 添加 shadow 插件


    // 引入 atomicfu 插件
//    id("org.jetbrains.kotlinx.atomicfu") version "0.23.2"

//    id("io.ktor.plugin") version "3.0.0"

//    alias(libs.plugins.kotlinJvm)
//    alias(libs.plugins.ktor)
//    application
}

val kt_version = "2.3.10"

group = "com.takahome"

version = "1.0.20"

// 简洁写法
/*
将kotlin目录也加入到java源码目录中。方便将代码混合放置，简化源代码目录？
 */

//kotlin {
//    jvmToolchain(17) // 或 21, 8, 11 等
//}


kotlin {
//    jvmToolchain(21)
}


sourceSets {
    main {
        java.srcDirs(
            "src/main/java", "src/main/kotlin",
            "src/main/kmp", "src/main/backend"
        )
        kotlin.srcDirs(
            "src/main/java",
            "src/main/kotlin",
            "src/main/kmp",
            "src/main/backend",
            "src/main/common",
            "src/test/kotlin"
        )
    }
    test {
        java.srcDirs("src/test/kotlin", "src/test/kotlin")
        kotlin.srcDirs("src/test/kotlin", "src/test/kotlin")
    }
}

repositories {
    mavenCentral()

    maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")

    maven("https://jitpack.io")

//        maven { url 'https://jitpack.io' }
//    maven("https://dl.bintray.com/lukasjapan/de.cvguy.kotlin")

    google()
}

//allprojects {
//    repositories {
//        maven("https://jitpack.io")
//    }
//}

dependencies {
    // Note, if you develop a library, you should use compose.desktop.common.
    // compose.desktop.currentOs should be used in launcher-sourceSet
    // (in a separate module for demo project and in testMain).
    // With compose.desktop.common you will also lose @Preview functionality
    implementation(compose.desktop.currentOs)

//    implementation("org.jetbrains.kotlin:kotlin-stdlib") // 版本需 ≥ 2.1.0


//    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")
//    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.4")
//    implementation("androidx.compose.runtime:runtime-livedata:1.6.10")

//    implementation("org.jetbrains.androidx.lifecycle:lifecycle-runtime-compose-desktop:2.8.4")
//    implementation("org.jetbrains.androidx.lifecycle:lifecycle-runtime-compose:2.8.4")
//    implementation("org.jetbrains.androidx.lifecycle:lifecycle-runtime-compose-linuxx64:2.8.4")
//    implementation("org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-savedstate-linuxx64:2.8.4")

//    implementation("io.github.microutils:kotlin-logging:3.0.5") // 或 4.x 版本


    implementation("io.github.oshai:kotlin-logging:6.0.3")

    implementation("org.jetbrains.kotlinx:kotlinx-io-core:0.5.4")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.5.0")

    implementation("org.jetbrains.kotlinx:kotlinx-serialization-core:1.9.0") // 请根据实际情况调整版本
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-properties:1.9.0")


    //----------------------------------------------------------
    // Ktor核心
    val ktor_version = "3.4.1"

//    implementation("io.ktor:ktor-client-core:3.3.0")
//    implementation("io.ktor:ktor-client-content-negotiation:3.3.0")
//    implementation("io.ktor:ktor-serialization-kotlinx-json:3.3.0")

    implementation("io.ktor:ktor-client-core:$ktor_version")
    implementation("io.ktor:ktor-client-content-negotiation:${ktor_version}")
    implementation("io.ktor:ktor-serialization-kotlinx-json:${ktor_version}")
    implementation("io.ktor:ktor-serialization-gson:${ktor_version}")
    // 或使用kotlinx-serialization
    implementation("io.ktor:ktor-client-cio:${ktor_version}")
    implementation("io.ktor:ktor-utils:${ktor_version}")

    implementation("io.ktor:ktor-server-core:$ktor_version")
    implementation("io.ktor:ktor-server-netty:$ktor_version")
    implementation("io.ktor:ktor-server-call-logging:${ktor_version}")

    implementation("io.ktor:ktor-server-html-builder:$ktor_version")


    // Content Negotiation和序列化
    implementation("io.ktor:ktor-server-content-negotiation:$ktor_version")


    //-----------------------------------------------------------------------

    /*

    A cryptography library for Kotlin Multiplatform, which wraps well-known future-proof platform-native solutions like OpenSSL, CryptoKit, WebCrypto or JCA with a type-safe uniform API, aligned defaults as well as tested for cross-compatibility between platforms.

    https://github.com/whyoleg/cryptography-kotlin

     */
    implementation("dev.whyoleg.cryptography:cryptography-core:0.6.0")
    implementation("dev.whyoleg.cryptography:cryptography-provider-optimal:0.6.0")


    //-----------------------------------------------------------------------
    val coroutines = "1.10.2"
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:$coroutines")
    //用 ./gradlew dependencies 查看 实际上是 coroutines-core:1.10.1
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:$coroutines")
    //---------------------------------------------------------------------------

    implementation("com.zaxxer:HikariCP:7.0.2")


    // jOOQ
    implementation("org.jooq:jooq:3.20.10")

    // PostgreSQL JDBC
    implementation("org.postgresql:postgresql:42.7.8")

    // jOOQ Code Generator 使用
    jooqCodegen("org.postgresql:postgresql:42.7.8")


    implementation("org.apache.commons:commons-text:1.13.1")


    //--------------------------------


    //groovy脚本引擎
    implementation("org.apache.groovy:groovy:5.0.0")

    //引入kts脚本引擎
    implementation("org.jetbrains.kotlin:kotlin-scripting-jvm-host:$kt_version")
    implementation("org.jetbrains.kotlin:kotlin-scripting-common:$kt_version")
    implementation("org.jetbrains.kotlin:kotlin-scripting-jvm:$kt_version")



    implementation("org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-compose:2.8.4")

    // 1. 首先，导入 Compose BOM (platform 关键字表示这是一个物料清单)
    implementation(platform("androidx.compose:compose-bom:2024.10.00"))

    implementation(compose.materialIconsExtended)
//    implementation("org.jetbrains.androidx.compose.material:material-icons-extended")

    // 使用 JetBrains 的 Compose Material 3
    implementation(compose.material3)


//    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.0")
    implementation("org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-compose:2.8.0")

    //这个会导致编译错误？
    implementation("org.jetbrains.androidx.navigation:navigation-compose:2.8.0-alpha08")
//    implementation("org.jetbrains.androidx.navigation:navigation-compose:2.9.1")

//    implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.5.0")
//    implementation("io.coil-kt.coil3:coil-compose:3.0.0-rc01")
//    implementation("io.coil-kt.coil3:coil-network-okhttp:3.0.0-rc01")


// https://mvnrepository.com/artifact/commons-io/commons-io
    implementation("commons-io:commons-io:2.15.0")

    // https://mvnrepository.com/artifact/com.alibaba.fastjson2/fastjson2
    implementation("com.alibaba.fastjson2:fastjson2:2.0.57")

    implementation("org.apache.commons:commons-math3:3.6.1")

    implementation("commons-codec:commons-codec:1.15")

    /*
    https://github.com/srikanth-lingala/zip4j
     */
    // https://mvnrepository.com/artifact/net.lingala.zip4j/zip4j
    implementation("net.lingala.zip4j:zip4j:2.11.5")

    // https://mvnrepository.com/artifact/org.buildobjects/jproc
    implementation("org.buildobjects:jproc:2.8.2")

    // https://mvnrepository.com/artifact/com.jayway.jsonpath/json-path
    implementation("com.jayway.jsonpath:json-path:2.9.0")




    implementation("ch.qos.logback:logback-classic:1.5.12")

    // 1. Use Guava in your implementation only:
    implementation("com.google.guava:guava:33.3.1-jre")

    /*
    <dependency>
  <groupId>com.google.inject</groupId>
  <artifactId>guice</artifactId>
  <!-- {version} can be 6.0.0, 7.0.0, etc. -->
  <version>{version}</version>
</dependency>
     */
    implementation("com.google.inject:guice:7.0.0")


//    implementation(compose.html.core)

//    val nav_version = "2.8.3"

//    implementation("androidx.navigation:navigation-compose:$nav_version")

//    加上这个后编译不通过？
//    implementation("org.jetbrains.androidx.navigation:navigation-compose:2.8.0-alpha10")

//    implementation("de.cvguy.kotlin:koreander:0.1.0")

//    pkg:maven/io.ktor/ktor-server-html-builder@2.3.12


    implementation("com.fasterxml.jackson.core:jackson-core:2.17.3")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.17.3")

    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.17.+")

    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.tomlj:tomlj:1.1.1")

    implementation("org.quartz-scheduler:quartz:2.3.2")
    implementation("org.quartz-scheduler:quartz-jobs:2.3.2")

    implementation("org.springframework:spring-core:6.1.5")
    implementation("org.springframework:spring-context:6.1.5")

//    下面两个依赖是为了使用spring密码生成器。不属于本app的功能。是临时使用的，今后应该移除。
    implementation("org.springframework.security:spring-security-crypto:5.8.0")
//    implementation("commons-logging:commons-logging:1.2")


//    Hibernate Validator 6.x is the reference implementation Bean Validation 2.0.

    /*


<dependency>
    <groupId>org.hibernate.validator</groupId>
    <artifactId>hibernate-validator</artifactId>
    <version>8.0.1.Final</version>
</dependency>

This transitively pulls in the dependency to the Jakarta Bean Validation API (jakarta.validation:jakarta.validation-api:3.0.2).
     */

//    似乎用不上
    implementation("org.hibernate.validator:hibernate-validator:8.0.0.Final")

    implementation("io.coil-kt.coil3:coil-compose:3.0.3")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.0.3")

//    implementation("io.coil-kt.coil3:coil-compose:3.0.0-rc01")
//    implementation("io.coil-kt.coil3:coil-network-okhttp:3.0.0-rc01")

    implementation("net.sourceforge.argparse4j:argparse4j:0.9.0")


    implementation("com.google.guava:guava:33.2.1-jre")

//    implementation("io.javalin:javalin:6.1.0")
    implementation("io.javalin:javalin:6.7.0")

//    “使用 OkHttp 下载文件 + 上传 JSON + 设置代理 + 异步请求”的综合示例

    implementation("com.squareup.okhttp3:okhttp:4.12.0")

//    implementation("org.msgpack:msgpack-core:0.9.0")

    implementation("org.msgpack:jackson-dataformat-msgpack:0.9.0")

    implementation("com.esotericsoftware:kryo:5.5.0")


//    implementation("com.fasterxml.jackson.dataformat:jackson-dataformat-json5:2.17.2")

//    implementation("com.github.json5:json5-java:2.1.1")

//    implementation("com.github.houbb:opencc4j:1.8.0")

    implementation("com.github.houbb:opencc4j:1.14.0")

    implementation("com.jcraft:jsch:0.1.55")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")

//    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")


    implementation("io.github.reactivecircus.cache4k:cache4k:0.14.0")


    implementation("org.redisson:redisson:3.43.0")

    implementation("com.meilisearch.sdk:meilisearch-java:0.20.0")

    implementation("org.jetbrains.kotlinx:kotlinx-serialization-properties:1.6.0")
    implementation("org.jetbrains.kotlinx:kotlinx-html-jvm:0.12.0")


    implementation("com.auth0:java-jwt:4.5.0")

    implementation("org.apache.lucene:lucene-queryparser:9.10.0")
    implementation("org.apache.lucene:lucene-analysis-common:9.10.0")


    // build.gradle.kts 用来解析一些配置文件
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-hocon:1.6.3")


    implementation("io.javalin:javalin:6.1.3")

    implementation("com.typesafe:config:1.4.3")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.17.3")
    implementation("com.fasterxml.jackson.dataformat:jackson-dataformat-toml:2.17.3")

    implementation("org.apache.solr:solr-solrj:9.11.0")


    implementation("org.spongepowered:configurate-hocon:4.1.2")

    //目前是installer中使用
    implementation("info.picocli:picocli:4.7.7")



    //这个依赖似乎不存在 无法下载
//    implementation("net.jpountz.lz4:lz4-java:1.8.0")

//    implementation("com.google.guava:guava:33.0.0-jre")


//    implementation("com.github.everit-org.json5:json5:1.0.0")
//    implementation("com.typesafe:config:1.4.2")


}



jooq {
    configuration {
        jdbc {
            driver = "org.postgresql.Driver"
            if (false) {
                url = "jdbc:postgresql://localhost:5432/takahome_app_dev"
                user = "postgres"
                password = "postgres"
            }
            if (true) {
                url = "jdbc:postgresql://192.168.0.142:5432/takahome_app_prod"
                user = "takahome"
                password = "helloharry123"
            }

        }

        generator {
            name = "org.jooq.codegen.KotlinGenerator"

            database {
                name = "org.jooq.meta.postgres.PostgresDatabase"

                inputSchema = "public"
            }

            generate {
                isDaos = true
                isPojos = true
                isFluentSetters = true
            }

            target {
                packageName = "generated.jooq"
                directory = "src/main/backend"
            }
        }
    }
}



compose.desktop {


    application {
        mainClass = "com.takahome.server.main.MainKt"

        // 开启assert
        jvmArgs("-ea", "-Xms200M")

        jvmArgs(
            "-Duser.timezone=Asia/Shanghai",//临时强制指定java应用的时区
            "-Dlogback.debug=true",
            //写classpath是不对的 此处是resource目录 不是classpath之下的
//                "-Dlogback.configurationFile=classpath:logback-dev.xml",

            //dev模式可以用这个
//                "-Dlogback.configurationFile=logback-dev.xml",

            //或者用一个通用的配置
            "-Dlogback.configurationFile=logback.xml",
        )

//        jvmArgs.add("-XX:MaxRAMPercentage=80.0")
        jvmArgs.add("-Dfile.encoding=UTF-8")
        //停止使用ZGC 没有必要。UseG1GC方便观察GC过程和调试内存占用。

        val VER = 3
        when (VER) {
            3 -> {
                /*
                - JAVA_TOOL_OPTIONS:>-
                -XX:+UseG1GC
                -Xms400m
                -Xmx1600m
                -Xlog:gc*,safepoint:file=/takahome/file/gc/gc.log:time,uptime,level,tags:filecount=10,filesize=100M

                -XX:+UseG1GC
                -XX:-ExplicitGCInvokesConcurrent

                 */
                jvmArgs.add("-XX:+UseG1GC")
                jvmArgs.add("-XX:-ExplicitGCInvokesConcurrent")
                jvmArgs.add("-Xlog:gc*,safepoint:file=/takahome/gc.log:time,uptime,level,tags:filecount=10,filesize=100M")
//                jvmArgs.add("-Xmx800M")
            }

            2 -> {
                // dev模式 笔记本本地测试运行 关闭parser
                jvmArgs.add("-Xmx500M")

            }

            1 -> {

            }

            else -> check(false)
        }


//        ./gradlew clean  run  -Dlogback.debug=true  -Dlogback.configurationFile=classpath:logback-dev.xml --info   --  --args="--demo --dev "

        // 添加 GC 日志方便调试
//        jvmArgs += listOf("-XX:+PrintGCDetails", "-XX:+PrintGCTimeStamps")

//        -opt-in=kotlin.concurrent.atomics.ExperimentalAtomicApi

        /*

        //        给java 应用提供缺省参数。
        也可以在命令行覆盖
        ./gradlew run --args="arg1 arg2 arg3"
         */

        if (false) {
            args("--dev", "--gui")
        }

        if (true) {
            args("--dev", "parser")
//            args("--dev","download")
        }

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "takahome"
            packageVersion = "1.0.3"

            includeAllModules = true

            // 为所有平台设置 JVM 参数 在前面已经设置-ea
//            jvmArgs.add("-ea")
//            jvmArgs.add("-Xmx4g")
//            jvmArgs.add("-XX:MaxRAMPercentage=80.0")
            jvmArgs.add("-Dfile.encoding=UTF-8")

            /*
-XX:MaxRAMPercentage=70.0

             */


            // 或者添加多个参数
//            jvmArgs(listOf("-ea", "-Xmx2g", "-Dfile.encoding=UTF-8"))

            // 针对特定平台配置
//            windows {
//                jvmArgs.add("-ea")
//            }
//            linux {
//                jvmArgs.add("-ea")
//            }
//            macOS {
//                jvmArgs.add("-ea")
//            }

        }

//        application {
//            nativeDistributions {
//                // 包含特定模块，例如 java.sql
//                modules("java.sql")
//                // 如果不在乎包体积，可以包含所有模块，但会增加镜像大小
//                // includeAllModules = true
//            }
//        }


        /*

可以自建任务。

tasks.register<JavaExec>("runWithDevConfig") {
    dependsOn("clean")

    // 设置主类
    mainClass.set("com.yourpackage.MainClass") // 替换为你的实际主类

    // 设置 classpath
    classpath = sourceSets.main.get().runtimeClasspath

    // 系统属性（对应 -D 参数）
    systemProperty("logback.configurationFile", "classpath:logback-dev.xml")

    // 应用程序参数（对应 --args）
    args("--demo", "--dev")

    // 启用 info 级别的日志
    logging.level = org.gradle.api.logging.LogLevel.INFO

    // 工作目录（可选）
    workingDir = rootProject.projectDir

    description = "使用开发配置运行应用"
}


         */


    }

    tasks.withType<JavaCompile> {
        options.encoding = "UTF-8"
    }

    //如果没有发现test 不报错
    tasks.withType<Test>().configureEach {
        failOnNoDiscoveredTests.set(false)
    }


    tasks.withType<JavaExec> {
        /*
        如果希望能在命令行临时指定（例如 ./gradlew run -PappJvmArgs="-Xmx3g -Xms1g"），可以这样写：

        后来测试并没有配置成功。此处功能处于故障状态。
         */
        systemProperty("file.encoding", "UTF-8")

        val appJvmArgs: String? by project
        when {
            false && appJvmArgs != null && !appJvmArgs.isNullOrBlank() -> {
                println("bad")
                jvmArgs = appJvmArgs!!.split("\\s+".toRegex())
            }

            else -> {
                //            jvmArgs = listOf("-ea", "-Xms4g", "-Xmx4g")
                //            jvmArgs("-ea", "-Xms4g", "-Xmx4g")
                //                jvmArgs("-ea")
            }
        }
    }

}


// 在根项目的 build.gradle.kts 或 shared/build.gradle.kts 中添加
tasks.register("printKotlinVersion") {
    doLast {
        println("项目使用的 Kotlin 版本: ${project.libs.versions.kotlin.get()}")
    }
}


/*

如果你在 build.gradle.kts 中已经应用了 Compose Multiplatform Gradle 插件，最简单的方式是：

// 在 commonMain 的 dependencies 中
sourceSets {
    val commonMain by getting {
        dependencies {
            // 使用插件提供的快捷方式（无需指定版本号）
            implementation(compose.materialIconsExtended)
        }
    }
}


方案3：使用 Compose Multiplatform BOM
如果你使用 Compose Multiplatform BOM 来管理版本：
kotlin
// 首先导入 BOM
implementation(platform("org.jetbrains.compose:compose-bom:2024.10.00"))
// 然后无需版本号
implementation("org.jetbrains.compose.material:material-icons-extended")

命名空间区别：
androidx.compose.material:* → Android 原生
org.jetbrains.compose.material:* → Compose Multiplatform (跨平台)
体积警告：图标扩展库体积较大（40M+），生产环境记得开启代码压缩（minifyEnabled true）




 */