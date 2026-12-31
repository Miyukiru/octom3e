import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// 版本号格式 1.YYMMDD.HH，按 Asia/Shanghai 构建时间自动生成（不带括号）。
val buildStamp: String = LocalDateTime.now(ZoneId.of("Asia/Shanghai"))
    .format(DateTimeFormatter.ofPattern("yyMMddHH"))
val versionLabel = "1.${buildStamp.take(6)}.${buildStamp.takeLast(2)}"

android {
    namespace = "io.github.miyukiru.octonya"
    compileSdk = 34

    defaultConfig {
        applicationId = "io.github.miyukiru.octonya" // io.github.<用户名小写>.<项目名小写>
        minSdk = 26
        targetSdk = 34
        versionCode = buildStamp.toInt()
        versionName = versionLabel
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true; buildConfig = true }
    // Compose Compiler 1.5.14 与 Kotlin 1.9.24 配套
    composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }
    packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.06.00")
    implementation(composeBom)

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    // 全量 Material Symbols 矢量图标（ImageVector），彻底替代子集图标字体
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.2")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.2")
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // GitHub REST v3
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("io.coil-kt:coil-compose:2.6.0")
    implementation("io.coil-kt:coil-svg:2.6.0") // README 徽章多为 SVG
    implementation("io.coil-kt:coil-gif:2.6.0") // README 动图（GIF / 动画 WebP）

    // 方案 B：CommonMark AST 解析，渲染仍走 Compose 原生（0.24.0 支持 Android API 19+）
    implementation("org.commonmark:commonmark:0.24.0")
    implementation("org.commonmark:commonmark-ext-gfm-tables:0.24.0")
    implementation("org.commonmark:commonmark-ext-gfm-strikethrough:0.24.0")
    implementation("org.commonmark:commonmark-ext-autolink:0.24.0")
    implementation("org.commonmark:commonmark-ext-task-list-items:0.24.0")
    // 方案 C：可切换的第二套 Compose 引擎（0.15.0 与 Kotlin 1.9 / Compose 1.6 对齐）
    implementation("com.mikepenz:multiplatform-markdown-renderer-m3:0.15.0")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
