// AGP 9 trae Kotlin integrado; estas lineas fijan Kotlin 2.3.20 y los plugins de KSP, Google Services y Hilt.
buildscript {
    dependencies {
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.3.20")
        classpath("com.google.devtools.ksp:symbol-processing-gradle-plugin:2.3.14")
        classpath("com.google.gms:google-services:4.6.0")
        classpath("com.google.dagger:hilt-android-gradle-plugin:2.61")
    }
}

plugins {
    id("com.android.application") version "9.0.1" apply false
}
