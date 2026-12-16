plugins {
    alias(libs.plugins.kotlin.jvm)
}

kotlin {
    jvmToolchain(libs.versions.jvm.get().toInt())
}

dependencies {
    api(project(":domain"))
    testImplementation(libs.junit)
}

tasks.test {
    systemProperty("fixtures.dir", rootProject.file("fixtures").absolutePath)
}
