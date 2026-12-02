import com.mikepenz.aboutlibraries.plugin.StrictMode

plugins {
    id("com.mikepenz.aboutlibraries.plugin")
}

aboutLibraries {
    license {
        strictMode = StrictMode.FAIL
        allowedLicenses = setOf("Apache-2.0")
    }
}