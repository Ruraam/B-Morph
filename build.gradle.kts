import org.gradle.api.attributes.Bundling

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.cyclonedx) apply false
}

val detektCli = configurations.create("detektCli")
val ktlintCli = configurations.create("ktlintCli") {
    attributes {
        attribute(
            Bundling.BUNDLING_ATTRIBUTE,
            objects.named(Bundling::class.java, Bundling.SHADOWED),
        )
    }
}

dependencies {
    detektCli(libs.detekt.cli)
    ktlintCli(libs.ktlint.cli)
}

tasks.register<JavaExec>("detekt") {
    group = "verification"
    description = "Runs Detekt on the app source sets."
    classpath = detektCli
    mainClass.set("io.gitlab.arturbosch.detekt.cli.Main")
    args(
        "--config", "config/detekt/detekt.yml",
        "--build-upon-default-config",
        "--input", "app/src/main/java,app/src/test/java,app/src/androidTest/java",
        "--report", "xml:build/reports/detekt/detekt.xml",
        "--report", "html:build/reports/detekt/detekt.html",
        "--jvm-target", "17",
        "--parallel",
    )
    inputs.files(fileTree("app/src") { include("**/*.kt", "**/*.java") })
    inputs.file("config/detekt/detekt.yml")
    outputs.file(layout.buildDirectory.file("reports/detekt/detekt.xml"))
    outputs.file(layout.buildDirectory.file("reports/detekt/detekt.html"))
}

tasks.register<JavaExec>("ktlintCheck") {
    group = "verification"
    description = "Runs ktlint on Kotlin sources and Gradle Kotlin DSL files."
    classpath = ktlintCli
    mainClass.set("com.pinterest.ktlint.Main")
    args("app/src/**/*.kt", "*.kts", "app/*.kts")
    inputs.files(fileTree("app/src") { include("**/*.kt") })
    inputs.files(fileTree(".") { include("*.kts", "app/*.kts") })
}

tasks.register<JavaExec>("ktlintFormat") {
    group = "formatting"
    description = "Formats Kotlin sources and Gradle Kotlin DSL files with ktlint."
    classpath = ktlintCli
    mainClass.set("com.pinterest.ktlint.Main")
    args("-F", "app/src/**/*.kt", "*.kts", "app/*.kts")
    inputs.files(fileTree("app/src") { include("**/*.kt") })
    inputs.files(fileTree(".") { include("*.kts", "app/*.kts") })
}

tasks.register<Exec>("verifySbomLicenses") {
    group = "verification"
    description = "Generates the release SBOM and checks dependency licenses."
    dependsOn(":app:cyclonedxDirectBom")
    commandLine("python3", "scripts/check-sbom-licenses.py", "app/build/reports/cyclonedx/bom.json")
}

tasks.register<Exec>("verifyConnectedTests") {
    group = "verification"
    description = "Runs instrumented tests and verifies that tests actually executed."
    dependsOn(":app:connectedDebugAndroidTest")
    commandLine(
        "python3",
        "scripts/check-connected-test-results.py",
        "app/build/outputs/androidTest-results/connected",
    )
}

tasks.register("qualityCheck") {
    group = "verification"
    description = "Runs the complete local Phase 0 quality gate."
    dependsOn(
        ":app:assembleDebug",
        ":app:assembleRelease",
        ":app:assembleDebugAndroidTest",
        ":app:testDebugUnitTest",
        ":app:lintDebug",
        "detekt",
        "ktlintCheck",
        "verifySbomLicenses",
    )
}
