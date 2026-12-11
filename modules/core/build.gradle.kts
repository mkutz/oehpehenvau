plugins {
  alias(libs.plugins.kotlin.multiplatform)
  alias(libs.plugins.kotlin.serialization)
}

kotlin {
  jvmToolchain(21)

  // The JVM target runs the tests fastest and is for an Android app later.
  jvm { testRuns["test"].executionTask.configure { useJUnitPlatform() } }

  // The iOS app links this framework, see apps/ios/project.yml.
  listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
    target.binaries.framework {
      baseName = "OehpehenvauCore"
      isStatic = true
    }
  }

  sourceSets {
    commonMain.dependencies {
      implementation(libs.kotlinx.coroutines.core)
      implementation(libs.kotlinx.serialization.json)
      implementation(libs.ktor.client.core)
    }
    commonTest.dependencies {
      implementation(libs.kotlin.test)
      implementation(libs.kotlinx.coroutines.test)
      implementation(libs.ktor.client.mock)
    }
    // URLSession on iOS, so system proxy, VPN and App Transport Security apply.
    iosMain.dependencies { implementation(libs.ktor.client.darwin) }
    // OkHttp on the JVM, which an Android app can use too.
    jvmMain.dependencies { implementation(libs.ktor.client.okhttp) }
  }
}
