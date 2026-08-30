plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.org.jetbrains.kotlin.android) apply false
    alias(libs.plugins.compose.compiler) apply false
    id("com.google.devtools.ksp") version "2.3.11" apply false
    id("com.google.dagger.hilt.android") version "2.60.1" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.4.10" apply false
}
// Strong skipping is enabled by default since Kotlin 2.0.20 and the
// `experimentalStrongSkipping` compiler option is an error as of Kotlin 2.4,
// so no extra compiler args are needed.