plugins {
    id("com.android.application")
}

android {
    namespace = "com.careflow.mobile"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.careflow.mobile"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        debug {
            // Lets Gradle create a JaCoCo coverage report for the unit tests
            enableUnitTestCoverage = true
        }
        release {
            isMinifyEnabled = false
        }
    }

    testCoverage {
        // JaCoCo 0.8.12 also works when the tests run on JDK 21 (matrix job)
        jacocoVersion = "0.8.12"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        // Lint errors stop the pipeline; warnings are only reported
        abortOnError = true
        warningsAsErrors = false
        htmlReport = true
        xmlReport = true
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
