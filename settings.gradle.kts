pluginManagement {
    // 모듈이 같이 쓰는 빌드 설정(convention plugin)을 붙인다 (#305)
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "aircheck"
include(":app")
include(":core:config")
include(":core:domain")
include(":core:bjd-api")
include(":core:database")
include(":core:saved-bjd")
include(":core:data")
include(":core:network")
include(":core:system-calendar")
include(":core:location")
include(":core:weather-api")
include(":core:firebase")
include(":core:resource")
include(":core:ui")
include(":core:permission")
include(":core:designsystem")
include(":feature:weather")
