plugins {
    id("com.android.application") version "8.5.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.24" apply false
}

// Guava 带的两个「纯注解」jar（编译期注解，运行时不需要），
// 在 GitHub runner 上偶尔下载失败会直接卡死 KSP classpath 解析，这里直接排除掉。
// 它们只包含 @CheckReturnValue / @Beta / @Weak 这类注解类，缺失不会影响运行。
allprojects {
    configurations.all {
        exclude(group = "com.google.errorprone", module = "error_prone_annotations")
        exclude(group = "com.google.j2objc", module = "j2objc-annotations")
    }
}
