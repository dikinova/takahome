plugins {
    kotlin("jvm") //version "2.2.0"
    id("com.gradleup.shadow") version "9.2.2"

}

repositories {
    mavenCentral()
}

dependencies {
    implementation(kotlin("stdlib"))

    implementation("info.picocli:picocli:4.7.7")
}


kotlin {
    sourceSets {
        main {
            kotlin.srcDir("../src/main/java")
        }
    }
}


tasks.jar {
    //    這只會修改普通 jar 任務的輸出文件名，不會修改 shadowJar 的輸出文件名。
    archiveFileName.set("takahome-installer.jar")

    manifest {
        attributes["Main-Class"] = "com.takahome.installer.InstallerKt"
    }

    //將項目根目錄下的 resources 文件夾中的內容複製到 JAR 文件內。
    from("resources")
}

tasks.shadowJar {
    archiveFileName.set("installer-all.jar")

    manifest {
        attributes["Main-Class"] = "com.takahome.installer.InstallerKt"
    }

    from("resources")
}


tasks.build {
    dependsOn(tasks.jar)
}