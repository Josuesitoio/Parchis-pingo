plugins {
    java
    id("org.springframework.boot") version "4.1.1"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "mx.edu.itson"
version = "0.0.1-SNAPSHOT"
description = "parchis_pin-go"

// Compila para Java 17 con cualquier JDK 17 o superior instalado (no exige tener el JDK 17).
java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-webservices")
    developmentOnly("org.springframework.boot:spring-boot-devtools")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webservices-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.release = 17
}

tasks.withType<Test> {
    useJUnitPlatform()
}

tasks.register<JavaExec>("runServidor") {
    group = "application"
    description = "Ejecuta el servidor de sockets del Parchís (puerto 5050). Usa --args=\"5050 demo\" para el dado demo."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("mx.edu.itson.parchis_pingo.MainServidor")
    standardInput = System.`in`
}

tasks.register<JavaExec>("runSwing") {
    group = "application"
    description = "Ejecuta la interfaz gráfica de Parchís (Main)"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("mx.edu.itson.parchis_pingo.Main")
}
