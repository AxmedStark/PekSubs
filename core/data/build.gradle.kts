plugins {
    alias(libs.plugins.pek.android.library)
    alias(libs.plugins.pek.android.hilt)
}

android {
    namespace = "az.pekstudios.peksubs.core.data"
}

dependencies {
    api(projects.core.domain)
    implementation(projects.core.database)

    testImplementation(projects.platform.testing)
}
