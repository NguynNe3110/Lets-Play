import java.net.URI
import java.net.URISyntaxException

plugins {
    alias(libs.plugins.android.application) //  đánh dấu module này là app, dùng plugin android application để tạo app
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.hilt)
}

// hàm chuẩn hóa định dạng url (input)
fun normalizeApiBaseUrl(rawUrl: String): String {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) return ""
    return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
}

fun validateApiBaseUrl(rawUrl: String, propertyName: String): URI {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) {
        throw GradleException("$propertyName rejected: API base URL must not be blank.")
    }
    val uri = try {
        URI(trimmed)
    } catch (e: URISyntaxException) {
        throw GradleException("$propertyName rejected: '$trimmed' is not a valid URI: ${e.message}", e)
    }

    if (!uri.isAbsolute) {
        throw GradleException("$propertyName rejected: API base URL must be absolute: '$trimmed'.")
    }

    val scheme = uri.scheme?.lowercase()
    if (scheme != "http" && scheme != "https") {
        throw GradleException("$propertyName rejected: scheme must be http or https, but was '$scheme' in '$trimmed'.")
    }

    val host = uri.host ?: uri.authority?.substringAfter('@')?.substringBefore(':')
    if (host.isNullOrBlank()) {
        throw GradleException("$propertyName rejected: missing or blank host in '$trimmed'.")
    }

    return uri
}

fun isDemoApiUrl(url: String): Boolean {
    val trimmed = url.trim()
    val host = try {
        val uri = URI(trimmed)
        uri.host ?: uri.authority?.substringAfter('@')?.substringBefore(':')
    } catch (_: URISyntaxException) {
        null
    }
    return (host != null && host.contains("jsonplaceholder.typicode.com", ignoreCase = true)) ||
        trimmed.contains("jsonplaceholder.typicode.com", ignoreCase = true)
}

fun isExplicitDemoAllowed(project: Project): Boolean {
    val keys = listOf("ALLOW_DEMO_PROD_API", "allowDemoProd", "DEMO_MODE")
    return keys.any { key ->
        val prop = project.findProperty(key)?.toString()?.trim()
        val env = System.getenv(key)?.trim()
        (prop != null && (prop.isEmpty() || prop.equals("true", ignoreCase = true) || prop == "1")) ||
            (env != null && (env.isEmpty() || env.equals("true", ignoreCase = true) || env == "1"))
    }
}

fun escapeBuildConfigString(value: String): String = "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

fun resolveLetsPlayApiBaseUrl(project: Project): String = normalizeApiBaseUrl(
    (project.findProperty("LETS_PLAY_API_BASE_URL") as? String)
        ?: System.getenv("LETS_PLAY_API_BASE_URL")
        ?: "https://letsplay-be.onrender.com/"
)

fun resolveGoogleServerClientId(project: Project): String = (
    (project.findProperty("GOOGLE_SERVER_CLIENT_ID") as? String)
        ?: System.getenv("GOOGLE_SERVER_CLIENT_ID")
        ?: ""
    ).trim()

fun validateProdUrl(rawUrl: String, propertyName: String, demoAuthorized: Boolean) {
    val normalized = normalizeApiBaseUrl(rawUrl)
    val uri = validateApiBaseUrl(normalized, propertyName)
    val scheme = uri.scheme?.lowercase()
    val host = uri.host ?: uri.authority?.substringAfter('@')?.substringBefore(':') ?: ""
    val isLocal = host.equals("localhost", ignoreCase = true) || host == "127.0.0.1" || host == "10.0.2.2"

    if (scheme != "https" && !isLocal && !demoAuthorized) {
        throw GradleException(
            "prodRelease build rejected: $propertyName must use HTTPS scheme in production release ('$normalized'). " +
                "HTTP is only permitted for local testing or with explicit demo authorization."
        )
    }

    if (isDemoApiUrl(normalized) && !demoAuthorized) {
        throw GradleException(
            "prodRelease build rejected: $propertyName is pointing to placeholder/demo URL ('$normalized') " +
                "without explicit demo authorization. Production releases must specify a real production endpoint via " +
                "$propertyName or explicitly authorize demo mode with -PallowDemoProd=true, -PALLOW_DEMO_PROD_API=true, or -PDEMO_MODE=true."
        )
    }
}

android {
    namespace = "com.uzuu.letplay"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.uzuu.letplay"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    flavorDimensions += listOf("environment") // nhóm của project
    productFlavors {
        // 2 product flavor
        create("dev") {
            dimension = "environment" // cái này hình như có liên quan đến cái trên, (kiểu khai báo nso thuộc nhóm nào)
            applicationIdSuffix = ".dev"
            val devApiBaseUrl = normalizeApiBaseUrl(
                (project.findProperty("DEV_API_BASE_URL") as? String)
                    ?: System.getenv("DEV_API_BASE_URL")
                    ?: "https://jsonplaceholder.typicode.com/"
            )
            val isDemo = isDemoApiUrl(devApiBaseUrl)
            val letsPlayApiBaseUrl = resolveLetsPlayApiBaseUrl(project)
            val googleServerClientId = resolveGoogleServerClientId(project)
            // yêu cầu sinh field cho class BuildConfig (nó sẽ tự động tạo thuộc tính)
            // việc build sẽ được tự động khi được setup buildConfig = true (ở buildFeature)
            // tham số 3 là biểu thức giá trị được đưa vào file sinh ra nên cần trong dấu ""
            buildConfigField("String", "ENVIRONMENT", "\"dev\"")
            buildConfigField("String", "API_BASE_URL", escapeBuildConfigString(devApiBaseUrl))
            buildConfigField("String", "LETS_PLAY_API_BASE_URL", escapeBuildConfigString(letsPlayApiBaseUrl))
            buildConfigField("String", "GOOGLE_SERVER_CLIENT_ID", escapeBuildConfigString(googleServerClientId))
            buildConfigField("Boolean", "DEMO_MODE", "$isDemo")
        }
        create("prod") {
            dimension = "environment"
            val prodApiBaseUrl = normalizeApiBaseUrl(
                (project.findProperty("PROD_API_BASE_URL") as? String)
                    ?: System.getenv("PROD_API_BASE_URL")
                    ?: "https://jsonplaceholder.typicode.com/"
            )
            val isDemo = isDemoApiUrl(prodApiBaseUrl) || isExplicitDemoAllowed(project)
            val letsPlayApiBaseUrl = resolveLetsPlayApiBaseUrl(project)
            val googleServerClientId = resolveGoogleServerClientId(project)
            buildConfigField("String", "ENVIRONMENT", "\"prod\"")
            buildConfigField("String", "API_BASE_URL", escapeBuildConfigString(prodApiBaseUrl))
            buildConfigField("String", "LETS_PLAY_API_BASE_URL", escapeBuildConfigString(letsPlayApiBaseUrl))
            buildConfigField("String", "GOOGLE_SERVER_CLIENT_ID", escapeBuildConfigString(googleServerClientId))
            buildConfigField("Boolean", "DEMO_MODE", "$isDemo")
        }
    }

    // android sẽ kết hợp flavor + type (như vậy sẽ có 4 loại, nó sẽ tạo ra id app khác nhau)
    // variant: devĐebug, environment: dev, DEBUG: true -> id app: com.uzuu.letplay.dev.debug

    buildTypes {
        // 2 loại build type (cấu hình loại app - sẽ build app dạng nào)
        debug {
            applicationIdSuffix = ".debug"
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true // bật build config với các hàm đã được setup trên kia
        // ngày truowsck hia báo ở đây
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    coreLibraryDesugaring(libs.desugar.jdk.libs)
    implementation(project(":domain"))
    implementation(project(":composition"))
    implementation(project(":resources"))
    implementation(project(":shared"))
    implementation(libs.androidx.datastore.preferences)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.coil.compose)
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.google.identity.googleid)
    implementation(libs.zxing.core)

    // Hilt entry points live here; reusable wiring is owned by :composition.
    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    // Coroutines
    implementation(libs.kotlinx.coroutines.android)
    testImplementation(kotlin("test"))
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
}

kapt {
    correctErrorTypes = true
}

hilt {
    // Aggregate bindings behind :composition implementation dependencies.
    enableAggregatingTask = true
}

val checkProdReleaseConfig by tasks.registering {
    group = "verification"
    description =
        "Validates prodRelease configuration ensuring production release does not point to placeholder/demo API without explicit authorization."
    doLast {
        val rawProdApiBaseUrl = (project.findProperty("PROD_API_BASE_URL") as? String)
            ?: System.getenv("PROD_API_BASE_URL")
            ?: "https://jsonplaceholder.typicode.com/"
        val demoAuthorized = isExplicitDemoAllowed(project)
        validateProdUrl(rawProdApiBaseUrl, "PROD_API_BASE_URL", demoAuthorized)
        validateProdUrl(resolveLetsPlayApiBaseUrl(project), "LETS_PLAY_API_BASE_URL", demoAuthorized)
    }
}

tasks.matching {
    it.name == "assembleProdRelease" || it.name == "bundleProdRelease"
}.configureEach {
    dependsOn(checkProdReleaseConfig)
}
