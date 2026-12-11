plugins { alias(libs.plugins.kotlin.multiplatform) }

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

  sourceSets { commonTest.dependencies { implementation(libs.kotlin.test) } }
}
