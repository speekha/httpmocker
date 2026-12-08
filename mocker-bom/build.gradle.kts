plugins {
    id("java-platform")
}


description = "Bom module of HttpMocker"

javaPlatform {
    allowDependencies()
}

val excludes = arrayOf("mocker-bom", "demo-ios", "demo", "demo-ios", "tests", "tests-ios")

dependencies {
    constraints {
        project.rootProject.subprojects.forEach { subproject ->
            if (subproject.name !in excludes) {
                api(subproject)
            }
        }
    }
}

apply(from = "../gradle/publish.gradle")
