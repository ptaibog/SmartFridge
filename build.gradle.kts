// Top-level build file where you can add configuration options common to all sub-projects/modules.
buildscript {
    dependencies {
        // La librería de Supabase necesita un Kotlin más nuevo que el que trae Android Gradle Plugin 9.4.
        classpath(libs.kotlin.gradle.plugin)
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
}
