plugins {
    `java-library`
    application
}

application {
    mainClass.set("com.sit.ipmanager.application.NetworkMonitorApplication")
}

dependencies {
    api(project(":ipmanager-core"))
    implementation(project(":ipmanager-infrastructure"))
}
