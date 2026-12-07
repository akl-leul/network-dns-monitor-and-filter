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
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}
