plugins {

    kotlin("multiplatform")
    kotlin("plugin.serialization")

}


kotlin {
    js(IR) {
        browser()
        binaries.library()

        useEsModules()

        generateTypeScriptDefinitions()
    }

    sourceSets {


        commonMain {
            //因为进行代码复制 所以此处不再引用原始目录。
            //kotlin.srcDir("../../src/main/common")
        }


        val ktor_version = "3.4.1"


        commonMain.dependencies {

            val coroutines = "1.10.2"
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:$coroutines")


            implementation("io.github.oshai:kotlin-logging:6.0.3")

            implementation("org.jetbrains.kotlinx:kotlinx-io-core:0.5.4")
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
            implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.5.0")

            implementation("org.jetbrains.kotlinx:kotlinx-serialization-core:1.9.0") // 请根据实际情况调整版本
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-properties:1.9.0")


//            val ktor_version = "3.4.1"

//    implementation("io.ktor:ktor-client-core:3.3.0")
//    implementation("io.ktor:ktor-client-content-negotiation:3.3.0")
//    implementation("io.ktor:ktor-serialization-kotlinx-json:3.3.0")

            implementation("io.ktor:ktor-client-core:$ktor_version")
            implementation("io.ktor:ktor-client-content-negotiation:${ktor_version}")
            implementation("io.ktor:ktor-serialization-kotlinx-json:${ktor_version}")
//            implementation("io.ktor:ktor-serialization-gson:${ktor_version}")
            // 或使用kotlinx-serialization
            implementation("io.ktor:ktor-client-cio:${ktor_version}")
            implementation("io.ktor:ktor-utils:${ktor_version}")


            //----------------------------------------------------

            /*

A cryptography library for Kotlin Multiplatform, which wraps well-known future-proof platform-native solutions like OpenSSL, CryptoKit, WebCrypto or JCA with a type-safe uniform API, aligned defaults as well as tested for cross-compatibility between platforms.

https://github.com/whyoleg/cryptography-kotlin

 */
            implementation("dev.whyoleg.cryptography:cryptography-core:0.6.0")
            implementation("dev.whyoleg.cryptography:cryptography-provider-optimal:0.6.0")


        }

        jsMain.dependencies {
            implementation("io.ktor:ktor-client-js:${ktor_version}")
        }


    }
}



