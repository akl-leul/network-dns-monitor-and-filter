plugins {
    `java-library`
    application
}

application {
    mainClass.set("com.sit.ipmanager.application.NetworkMonitorApplication")
    applicationDefaultJvmArgs = listOf("--enable-native-access=ALL-UNNAMED")
}

dependencies {
    api(project(":ipmanager-core"))
    implementation(project(":ipmanager-infrastructure"))
    runtimeOnly("org.slf4j:slf4j-nop:2.0.16")
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}
