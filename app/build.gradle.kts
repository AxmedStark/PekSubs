plugins {
    alias(libs.plugins.pek.android.application)
    alias(libs.plugins.pek.android.application.compose)
    alias(libs.plugins.pek.android.hilt)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "az.pekstudios.peksubs"
    defaultConfig.applicationId = "az.pekstudios.peksubs"

    // The test starts the real app, with its manifest.
    testOptions.unitTests.isIncludeAndroidResources = true
}

// The saved pictures the test compares with. After a change that is meant to be
// seen: ./gradlew :app:recordRoborazziDevDebug, then look at them in the diff.
roborazzi {
    outputDir.set(layout.projectDirectory.dir("src/test/pictures"))
}

dependencies {
    implementation(projects.platform.ui)

    implementation(libs.androidx.activity.compose)

    testImplementation(projects.platform.testing)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
}
