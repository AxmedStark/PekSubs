plugins {
    alias(libs.plugins.pek.android.library)
    alias(libs.plugins.pek.android.hilt)
    alias(libs.plugins.pek.android.room)
}

android {
    namespace = "az.pekstudios.peksubs.core.database"
}

dependencies {
    api(projects.core.model)

    testImplementation(projects.platform.testing)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
}
