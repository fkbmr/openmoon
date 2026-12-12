import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

plugins {
    java
    application
}

application {
    mainClass.set("Start")
}

val isParity = project.hasProperty("parity")
val javaRelease = project.findProperty("javaRelease")?.toString()?.toIntOrNull() ?: 27
val lwjglVersion = project.findProperty("lwjglVersion")?.toString() ?: "3.4.3"

dependencies {
    // Moon subproject libraries
    implementation(project(":libs:commons"))
    implementation(project(":libs:events"))
    implementation(project(":libs:scripting-api"))
    implementation(project(":libs:scripting-annotations"))

    // Pinned modified third-party jars
    implementation(files(
        "libs/patched-authlib.jar",
        "libs/ViaBackwards.jar",
        "libs/ViaRewind.jar"
    ))

    annotationProcessor("org.projectlombok:lombok:1.18.48")

    // Third-party Maven dependencies
    implementation("com.viaversion:viaversion:4.4.2@jar")
    implementation("org.yaml:snakeyaml:1.27@jar")
    implementation("org.luaj:luaj-jse:3.0.1@jar")
    implementation("com.github.Vatuu:discord-rpc:1.6.2@jar")
    implementation("org.codehaus.mojo:animal-sniffer-annotations:1.29.1@jar")
    implementation("com.google.guava:guava:33.8.0-jre@jar")
    implementation("net.kyori:adventure-text-minimessage:5.2.0@jar")
    implementation("net.kyori:adventure-text-serializer-legacy:5.2.0@jar")
    implementation("net.kyori:adventure-text-serializer-json:5.2.0@jar")
    implementation("net.kyori:adventure-api:5.2.0@jar")
    implementation("net.kyori:adventure-key:5.2.0@jar")
    implementation("net.kyori:adventure-text-serializer-commons:5.2.0@jar")
    implementation("net.kyori:adventure-text-serializer-gson:5.2.0@jar")
    implementation("com.thealtening.auth:auth:3.0.2@jar")
    implementation("com.thealtening.api:api:4.1.0@jar")
    implementation("com.google.code.gson:gson:2.15.0@jar")
    implementation("com.google.errorprone:error_prone_annotations:2.53.0@jar")
    implementation("io.github.spair:imgui-java-app:1.92.7.1@jar")
    implementation("io.github.spair:imgui-java-lwjgl3:1.92.7.1@jar")
    implementation("org.lwjgl:lwjgl-glfw:${lwjglVersion}@jar")
    implementation("org.lwjgl:lwjgl-glfw:${lwjglVersion}:natives-windows@jar")
    implementation("org.lwjgl:lwjgl-glfw:${lwjglVersion}:natives-linux@jar")
    implementation("org.lwjgl:lwjgl-glfw:${lwjglVersion}:natives-macos@jar")
    implementation("org.lwjgl:lwjgl-glfw:${lwjglVersion}:natives-macos-arm64@jar")
    implementation("org.lwjgl:lwjgl-harfbuzz:${lwjglVersion}@jar")
    implementation("org.lwjgl:lwjgl-harfbuzz:${lwjglVersion}:natives-windows@jar")
    implementation("org.lwjgl:lwjgl-harfbuzz:${lwjglVersion}:natives-linux@jar")
    implementation("org.lwjgl:lwjgl-freetype:${lwjglVersion}@jar")
    implementation("org.lwjgl:lwjgl-openal:${lwjglVersion}@jar")
    implementation("org.lwjgl:lwjgl-openal:${lwjglVersion}:natives-windows@jar")
    implementation("org.lwjgl:lwjgl-openal:${lwjglVersion}:natives-linux@jar")
    implementation("org.lwjgl:lwjgl-opengl:${lwjglVersion}@jar")
    implementation("org.lwjgl:lwjgl-opengl:${lwjglVersion}:natives-windows@jar")
    implementation("org.lwjgl:lwjgl-opengl:${lwjglVersion}:natives-linux@jar")
    implementation("org.lwjgl:lwjgl-opengl:${lwjglVersion}:natives-macos@jar")
    implementation("org.lwjgl:lwjgl-opengl:${lwjglVersion}:natives-macos-arm64@jar")
    if (lwjglVersion == "3.4.3") {
        implementation("org.lwjgl:lwjgl-sdl:${lwjglVersion}@jar")
        implementation("org.lwjgl:lwjgl-sdl:${lwjglVersion}:natives-linux@jar")
        implementation("org.lwjgl:lwjgl-sdl:${lwjglVersion}:natives-windows@jar")
        implementation("org.lwjgl:lwjgl-sdl:${lwjglVersion}:natives-macos@jar")
        implementation("org.lwjgl:lwjgl-sdl:${lwjglVersion}:natives-macos-arm64@jar")
    }
    implementation("org.lwjgl:lwjgl-stb:${lwjglVersion}@jar")
    implementation("org.lwjgl:lwjgl-stb:${lwjglVersion}:natives-windows@jar")
    implementation("org.lwjgl:lwjgl-stb:${lwjglVersion}:natives-linux@jar")
    implementation("org.lwjgl:lwjgl:${lwjglVersion}@jar")
    implementation("org.lwjgl:lwjgl:${lwjglVersion}:natives-windows@jar")
    implementation("org.lwjgl:lwjgl:${lwjglVersion}:natives-linux@jar")
    implementation("org.lwjgl:lwjgl:${lwjglVersion}:natives-macos@jar")
    implementation("org.lwjgl:lwjgl:${lwjglVersion}:natives-macos-arm64@jar")
    implementation("io.github.spair:imgui-java-natives-windows:1.92.7.1@jar")
    implementation("io.github.spair:imgui-java-natives-linux:1.92.7.1@jar")
    implementation("oshi-project:oshi-core:1.1@jar")
    implementation("net.java.dev.jna:platform:3.5.2@jar")
    implementation("net.java.dev.jna:jna:5.19.1@jar")
    implementation("com.ibm.icu:icu4j:79.1@jar")
    implementation("net.sf.jopt-simple:jopt-simple:5.0.4@jar")
    implementation("com.paulscode:codecjorbis:20101023@jar")
    implementation("com.paulscode:codecwav:20101023@jar")
    implementation("com.paulscode:libraryjavasound:20101123@jar")
    implementation("com.paulscode:soundsystem:20120107@jar")
    implementation("io.netty:netty-all:4.1.68.Final@jar")
    implementation("org.apache.commons:commons-text:1.15.0@jar")
    implementation("org.apache.commons:commons-compress:1.28.0@jar")
    implementation("org.htmlunit:htmlunit:5.8.0@jar")
    implementation("org.apache.commons:commons-lang3:3.22.0@jar")
    implementation("commons-io:commons-io:2.22.0@jar")
    implementation("org.apache.httpcomponents:httpmime:4.5.14@jar")
    implementation("org.apache.httpcomponents:httpclient:4.5.14@jar")
    implementation("commons-codec:commons-codec:1.23.0@jar")
    implementation("net.java.jinput:jinput:2.0.9@jar")
    implementation("net.java.jutils:jutils:1.0.0@jar")
    implementation("commons-logging:commons-logging:1.4.0@jar")
    implementation("org.apache.httpcomponents:httpcore:4.4.16@jar")
    implementation("org.apache.logging.log4j:log4j-core:2.26.1@jar")
    implementation("org.apache.logging.log4j:log4j-api:2.26.1@jar")
    implementation("org.jetbrains:annotations:26.1.0@jar")
    implementation("com.google.code.findbugs:jsr305:3.0.2@jar")
    implementation("org.tinylog:tinylog-impl:2.8.1@jar")
    implementation("org.tinylog:tinylog-api:2.8.1@jar")
    implementation("org.projectlombok:lombok:1.18.48@jar")
    implementation("me.xdrop:fuzzywuzzy:1.4.0@jar")
    implementation("net.hypixel:hypixel-data:0.2.0@jar")
    implementation("io.github.spair:imgui-java-binding:1.92.7.1@jar")
    implementation("com.google.guava:failureaccess:1.0.3@jar")
    implementation("com.google.guava:listenablefuture:9999.0-empty-to-avoid-conflict-with-guava@jar")
    implementation("org.jspecify:jspecify:1.0.1@jar")
    implementation("com.google.j2objc:j2objc-annotations:3.1@jar")
    implementation("org.htmlunit:htmlunit-core-js:5.8.0@jar")
    implementation("org.htmlunit:neko-htmlunit:5.8.0@jar")
    implementation("org.htmlunit:htmlunit-cssparser:5.8.0@jar")
    implementation("org.htmlunit:htmlunit-xpath:5.8.0@jar")
    implementation("org.htmlunit:htmlunit-csp:5.8.0@jar")
    implementation("org.htmlunit:htmlunit-websocket-client:5.8.0@jar")
    implementation("net.kyori:option:1.1.0@jar")

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testImplementation("org.ow2.asm:asm:9.11.1")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(javaRelease)
    options.encoding = "UTF-8"
    if (isParity) {
        options.compilerArgs.add("-g:none")
    }
    val maxErrs = project.findProperty("maxerrs")?.toString()
    if (maxErrs != null) {
        options.compilerArgs.addAll(listOf("-Xmaxerrs", maxErrs))
    }
    options.isFork = true
    options.forkOptions.memoryMaximumSize = "4g"
}

tasks.jar {
    archiveBaseName.set("client")
    manifest {
        attributes["Main-Class"] = "Start"
    }
    // Use LF line endings in META-INF/MANIFEST.MF
    doLast {
        val jarFile = archiveFile.get().asFile
        val tmp = File(jarFile.parentFile, jarFile.name + ".tmp")
        ZipFile(jarFile).use { zin ->
            ZipOutputStream(tmp.outputStream().buffered()).use { zout ->
                val entries = zin.entries()
                while (entries.hasMoreElements()) {
                    val e = entries.nextElement()
                    val ne = ZipEntry(e.name)
                    ne.time = e.time
                    zout.putNextEntry(ne)
                    if (e.name == "META-INF/MANIFEST.MF") {
                        zout.write("Manifest-Version: 1.0\nMain-Class: Start\n\n".toByteArray(Charsets.UTF_8))
                    } else {
                        zin.getInputStream(e).copyTo(zout)
                    }
                    zout.closeEntry()
                }
            }
        }
        if (!jarFile.delete() || !tmp.renameTo(jarFile)) {
            tmp.copyTo(jarFile, overwrite = true)
            tmp.delete()
        }
    }
}

tasks.test {
    useJUnitPlatform()
    dependsOn(
        tasks.named("classes"),
        ":libs:commons:jar",
        ":libs:events:jar",
        ":libs:scripting-api:jar",
        ":libs:scripting-annotations:jar"
    )
    doFirst {
        val scanPaths = listOf(
            layout.buildDirectory.dir("classes/java/main").get().asFile.absolutePath,
            project(":libs:commons").tasks.named<Jar>("jar").get().archiveFile.get().asFile.absolutePath,
            project(":libs:events").tasks.named<Jar>("jar").get().archiveFile.get().asFile.absolutePath,
            project(":libs:scripting-api").tasks.named<Jar>("jar").get().archiveFile.get().asFile.absolutePath,
            project(":libs:scripting-annotations").tasks.named<Jar>("jar").get().archiveFile.get().asFile.absolutePath
        ).joinToString(File.pathSeparator)
        systemProperty("moon.isolation.scanPaths", scanPaths)
    }
}
