plugins {
    kotlin("jvm") version "1.9.20"
    application
}

repositories {
        mavenCentral()
}

dependencies {
    // Kotlin
    implementation(kotlin("stdlib"))

    // Apache PDFBox
    implementation("org.apache.pdfbox:pdfbox:2.0.30")

    // XML/XSLT Processing
    implementation("com.fasterxml.woodstox:woodstox-core:6.5.1")
    implementation("org.codehaus.woodstox:stax2-api:4.2.2")

    // Testing
    testImplementation(kotlin("test"))
}

application {
    mainClass.set("entryPoint.XmlToPdfMain")
}

kotlin {
    jvmToolchain {
        this.languageVersion.set(JavaLanguageVersion.of(17))
    }

    tasks.register<Copy>("copyFonts") {
        description = "Copies Liberation Sans TTF fonts into the resources/fonts directory"
        group = "build setup"

        from("fonts")  // a folder named 'fonts' at the project root
        include(
            "LiberationSans-Regular.ttf",
            "LiberationSans-Bold.ttf"
        )

        into("src/main/resources/fonts")
    }

    tasks.named("processResources") {
        dependsOn("copyFonts")
    }


}
