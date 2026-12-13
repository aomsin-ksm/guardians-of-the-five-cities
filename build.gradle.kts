// ============== MAIN CONFIG ==============
group = "guardians"
version = "1.0"
// =========================================

application {
    // src/main/java/ui/Main.java -> "ui.Main"
    mainClass.set("ui.Main")
}

plugins {
    java
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    // JUnit dependencies
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

javafx {
    version = "25.0.4"
    modules = listOf("javafx.controls", "javafx.media")
    // สร้าง jar ให้ระบบอื่น: ./gradlew jar -PjfxPlatform=win | mac | mac-aarch64 | linux (ไม่ใส่ = ตามเครื่องที่ build)
    if (project.hasProperty("jfxPlatform")) {
        setPlatform(project.property("jfxPlatform") as String)
    }
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}

tasks.test {
    useJUnitPlatform()

    // this is to force the "test" task to run all tests every time
    // regardless of whether there's any changes,
    // comment out this line if you prefer it otherwise
    outputs.upToDateWhen { false }
}

// jar ที่รันได้เอง: ./gradlew jar แล้ว java -jar build/libs/guardians-of-the-five-cities-1.0.jar
// รวมโค้ดเกม ทรัพยากร และ JavaFX ไว้ในไฟล์เดียว
tasks.jar {
    // Set duplicate handling strategy
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    // Include compiled classes (default behavior) และ JavaFX ที่ต้องใช้
    from(sourceSets.main.get().output)
    // รวมซอร์สโค้ด (.java พร้อมคอมเมนต์) ไว้ใน jar ให้เปิดอ่านได้
    from(sourceSets.main.get().allSource)
    from({
        configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) }
    })
    exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA", "module-info.class")

    // ใช้ ui.Launcher เป็น main ของ jar (ui.Main extends Application จึงเป็น main ของ jar ตรง ๆ ไม่ได้)
    manifest {
        attributes("Main-Class" to "ui.Launcher")
    }
}

// สร้างเอกสาร Javadoc: ./gradlew javadoc (ผลลัพธ์อยู่ที่ build/docs/javadoc/index.html)
tasks.javadoc {
    options.encoding = "UTF-8"
    (options as StandardJavadocDocletOptions).apply {
        docEncoding = "UTF-8"
        charSet = "UTF-8"
        overview = "src/main/javadoc/overview.html"
        windowTitle = "Guardians of the Five Cities"
        docTitle = "Guardians of the Five Cities"
        // ไม่ให้ build ล้มเพราะคำเตือนเรื่องรูปแบบ Javadoc
        addStringOption("Xdoclint:none", "-quiet")
    }
}
