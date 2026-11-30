// Настройки сборки: откуда брать плагины и библиотеки, какие модули входят в проект.
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    // Запрещаем модулям объявлять свои репозитории — всё берётся отсюда.
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "ChitaikaABC"
include(":app")
