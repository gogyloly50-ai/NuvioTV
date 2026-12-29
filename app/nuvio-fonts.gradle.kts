import com.android.build.api.dsl.ApplicationExtension
import java.security.MessageDigest
import java.util.zip.ZipFile

val nuvioSfFontOutput = layout.buildDirectory.dir("generated/res/nuvioSfFonts")
val downloadNuvioSfFonts = tasks.register("downloadNuvioSfFonts") {
    outputs.dir(nuvioSfFontOutput)
    doLast {
        val outputDir = nuvioSfFontOutput.get().asFile
        val proFile = outputDir.resolve("font/sf_pro_regular.ttf")
        val arabicFile = outputDir.resolve("font/sf_arabic_regular.ttf")
        if (proFile.isFile && arabicFile.isFile) return@doLast

        outputDir.deleteRecursively()
        proFile.parentFile.mkdirs()
        val archive = layout.buildDirectory.file("downloads/nuvio-mobile-source-v1.zip").get().asFile
        if (!archive.isFile) {
            archive.parentFile.mkdirs()
 java.net.URL("https://github.com/gogyloly50-ai/Nuvio-Tv/releases/download/Source-v1/Build.zip")
                .openStream().use { input -> archive.outputStream().use(input::copyTo) }
        }
        val expectedSha256 = "7da45a5106226d9151211e1893bb7e9bcdbe6f060ff759ee3bb1aeec176cc070"
        val actualSha256 = MessageDigest.getInstance("SHA-256")
 .digest(archive.readBytes()).joinToString("") { "%02x".format(it) }
 check(actualSha256 == expectedSha256) { "Nuvio mobile source archive checksum mismatch" }

        ZipFile(archive).use { zip ->
            val wanted = mapOf(
                "sf_pro_regular.ttf" to proFile,
                "sf_arabic_regular.ttf" to arabicFile
            )
            wanted.forEach { (fileName, destination) ->
                val entry = zip.entries().asSequence().firstOrNull {
 !it.isDirectory && it.name.endsWith("/composeResources/font/$fileName")
 } ?: error("Missing required font in Nuvio source archive: $fileName")
                zip.getInputStream(entry).use { input -> destination.outputStream().use(input::copyTo) }
            }
        }
    }
}

extensions.configure<ApplicationExtension>("android") {
 sourceSets.getByName("main").res.srcDir(nuvioSfFontOutput)
}
tasks.matching { it.name == "preBuild" }.configureEach {
    dependsOn(downloadNuvioSfFonts)
}
