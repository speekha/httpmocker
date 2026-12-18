/*
 * Copyright 2019-2026 David Blanc
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

// Convention plugin for the published library modules: Maven Central publishing, signing and POM metadata.

plugins {
    id("com.vanniktech.maven.publish")
}

val logPublishVersion = tasks.register("logPublishVersion") {
    val projectName = project.name
    val projectVersion = project.version.toString()
    doFirst {
        logger.warn("========================================")
        logger.warn("Publishing $projectName version: $projectVersion")
        logger.warn("========================================")
    }
}

// Ensure version is logged before any publish task runs
tasks.withType<PublishToMavenRepository>().configureEach {
    dependsOn(logPublishVersion)
}

fun pomProperty(name: String) = providers.gradleProperty(name)

mavenPublishing {
    publishToMavenCentral()
    signAllPublications()

    pom {
        name.set(pomProperty("POM_NAME"))
        description.set(pomProperty("POM_DESCRIPTION"))
        url.set(pomProperty("POM_URL"))
        inceptionYear.set(pomProperty("POM_INCEPTION_YEAR"))
        licenses {
            license {
                name.set(pomProperty("POM_LICENCE_NAME"))
                url.set(pomProperty("POM_LICENCE_URL"))
                distribution.set(pomProperty("POM_LICENCE_DIST"))
            }
        }
        developers {
            developer {
                id.set(pomProperty("POM_DEVELOPER_ID"))
                name.set(pomProperty("POM_DEVELOPER_NAME"))
                email.set(pomProperty("POM_DEVELOPER_EMAIL"))
                url.set(pomProperty("POM_DEVELOPER_URL"))
            }
        }
        scm {
            url.set(pomProperty("POM_SCM_URL"))
            connection.set(pomProperty("POM_SCM_CONNECTION"))
            developerConnection.set(pomProperty("POM_SCM_DEV_CONNECTION"))
        }
    }
}
