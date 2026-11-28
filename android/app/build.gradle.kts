plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.chaquo.python")
}

android {
    namespace = "com.openstream.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.openstream.app"   // TODO: your own package id
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"

        ndk { abiFilters += listOf("arm64-v8a", "x86_64") }

        // URL of YOUR version.json (raw GitHub URL). Empty = update check disabled.
        buildConfigField("String", "UPDATE_JSON_URL", "\"\"")
    }

    buildFeatures { buildConfig = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }

    buildTypes {
        release { isMinifyEnabled = false }
    }
}

chaquopy {
    defaultConfig {
        version = "3.8"
        pip {
            // Use fastapi version compatible with Python 3.8
            install("fastapi>=0.103,<0.104")
            install("uvicorn>=0.30,<1")
            install("requests>=2.32,<3")
            install("pydantic>=1.10,<2")
            install("httpx>=0.27,<1")
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
}

// ---- Bundle the untouched upstream backend + the built dashboard ----------
val repoRoot = rootProject.projectDir.parentFile

val syncBackend by tasks.registering(Copy::class) {
    val src = File(repoRoot, "backend/upstream")
    doFirst {
        if (!File(src, "moviebox_api_server.py").exists()) {
            throw GradleException(
                "Upstream backend not found at backend/upstream. " +
                "Run: git submodule add <UPSTREAM_REPO_URL> backend/upstream " +
                "(see docs/UPSTREAM_SYNC.md)")
        }
    }
    from(src) { include("moviebox_api_server.py", "moviebox_api/**") }
    into(layout.projectDirectory.dir("src/main/python"))   // launcher.py lives here too
}

val syncDashboard by tasks.registering(Sync::class) {
    val out = File(repoRoot, "dashboard/out")
    doFirst {
        if (!File(out, "index.html").exists()) {
            throw GradleException(
                "Dashboard build not found at dashboard/out. Run scripts/build_web.sh first.")
        }
    }
    from(out)
    into(layout.projectDirectory.dir("src/main/assets/www"))
}

tasks.matching { it.name == "preBuild" }.configureEach {
    dependsOn(syncBackend, syncDashboard)
}

// Ensure Chaquopy's mergePythonSources task depends on syncBackend
tasks.configureEach {
    if (name == "mergeDebugPythonSources" || name == "mergeReleasePythonSources") {
        dependsOn(syncBackend)
    }
}
