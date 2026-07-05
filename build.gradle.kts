// 项目级构建脚本
buildscript {
    repositories {
        // 国内镜像优先，保留官方源作为 fallback
        maven { url = uri("https://maven.aliyun.com/repository/public") }
        maven { url = uri("https://maven.aliyun.com/repository/google") }
        maven { url = uri("https://maven.aliyun.com/repository/gradle-plugin") }
        maven { url = uri("https://maven.aliyun.com/repository/central") }
        mavenCentral()
        google()
    }
    dependencies {
        classpath("com.android.tools.build:gradle:8.0.2")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:1.9.22")
        classpath("com.google.devtools.ksp:symbol-processing-gradle-plugin:1.9.22-1.0.17")
        classpath("org.jetbrains.kotlin:kotlin-serialization:1.9.22")
    }
}
