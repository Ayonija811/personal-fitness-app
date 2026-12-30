// Personal-machine SSL fix: Android Studio forwards -Djavax.net.ssl.trustStoreType=KeychainStore to Gradle,
// which lacks public roots. Use a local truststore if present (no effect on other machines).
file(System.getProperty("user.home") + "/.gradle-fitmat/fitmat-truststore.jks").takeIf { it.exists() }?.let {
    System.setProperty("javax.net.ssl.trustStore", it.absolutePath)
    System.setProperty("javax.net.ssl.trustStorePassword", "changeit")
    System.setProperty("javax.net.ssl.trustStoreType", "JKS")
}

rootProject.name = "FitMate"

pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

include(":androidApp")
include(":shared")
