// Top-level build file where you can add configuration options common to all sub-projects/modules.
buildscript {
    // AGP 9.5 uses built-in Kotlin; pin a KGP version compatible with JDK 25.
    dependencies {
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.21")
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
}