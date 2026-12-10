
plugins {
    id("de.gematik.directory.library-conventions")
    kotlin("plugin.serialization") version "2.2.21"
}

kotlin {
    jvmToolchain(17)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    val logbackVersion: String by project
    val jacksonVersion: String by project
    api(platform("com.fasterxml.jackson:jackson-bom:$jacksonVersion"))
    constraints {
        api("com.google.guava:guava:33.8.0-jre")
        api("com.squareup.okio:okio:3.18.2")
        api("commons-io:commons-io:2.22.0")
        api("org.apache.commons:commons-lang3:3.22.0")
        api("org.apache.commons:commons-text:1.15.0")
        api("org.yaml:snakeyaml:2.7")
        api("ca.uhn.hapi.fhir:org.hl7.fhir.r4:6.10.4")
        api("ca.uhn.hapi.fhir:org.hl7.fhir.utilities:6.10.4")
        api("ca.uhn.hapi.fhir:org.hl7.fhir.convertors:6.10.4")
        api("io.opentelemetry:opentelemetry-api:1.68.0")
    }
    // Proper Dates support
    api("org.jetbrains.kotlinx:kotlinx-datetime:0.8.0")
    // Kotlin logging wrapper
    api("io.github.microutils:kotlin-logging:3.0.4")
    // logback logging backend
    api("ch.qos.logback:logback-classic:${logbackVersion}")
    // Ktor client libraties
    val ktorVersion: String by project
    api("io.ktor:ktor-client-core:$ktorVersion")
    api("io.ktor:ktor-client-cio:$ktorVersion")
    api("io.ktor:ktor-client-logging:$ktorVersion")
    api("io.ktor:ktor-client-auth:$ktorVersion")
    api("io.ktor:ktor-client-content-negotiation:$ktorVersion")
    api("io.ktor:ktor-serialization-kotlinx-json:$ktorVersion")
    // Bouncy castle fpr crypto and certificates processing
    val bcVersion: String by project
    implementation("org.bouncycastle:bcprov-jdk18on:$bcVersion")
    implementation("org.bouncycastle:bcpkix-jdk18on:$bcVersion")
    // HAPI-FHIR Model classes
    val hapiVersion: String by project
    api("ca.uhn.hapi.fhir:hapi-fhir-base:$hapiVersion")
    api("ca.uhn.hapi.fhir:hapi-fhir-structures-r4:$hapiVersion")
    // jose4j for JWT processing
    api("org.bitbucket.b_c:jose4j:0.9.7")
}
