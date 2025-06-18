/*
 * Copyright 2014-2025 JetBrains s.r.o and contributors. Use of this source code is governed by the Apache 2.0 license.
 */

description = "Common extensions for testing Ktor"

plugins {
    id("ktorbuild.project.internal")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.kotlin.test)
            api(project(":ktor-utils"))
            api(project(":ktor-test-dispatcher"))
        }

        jvmMain.dependencies {
            api(libs.kotlin.test.junit5)
            api(libs.junit)
            api(libs.kotlinx.coroutines.debug)

            api("org.junit.platform:junit-platform-engine:1.12.1")
            api("org.junit.jupiter:junit-jupiter-engine:5.12.1")
        }
    }
}
