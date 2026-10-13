import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import java.io.File
import java.util.zip.Deflater
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * acacus: packs the Acacus CLI of every platform found in [dist] into one archive.
 *
 * [dist] holds one `cli-<os>-<arch>/` folder per platform (the layout that
 * `packages/opencode/script/build.ts` writes to `dist/@kilocode/`, the same folders the VS Code
 * build packs). Every folder must contain `bin/kilo` (`bin/kilo.exe` on Windows), and its files are
 * written as `<os>-<arch>/bin/...`. The plugin extracts only the entry for the running platform.
 */
abstract class StageRepoCliTask : DefaultTask() {
    @get:Internal
    abstract val dist: Property<String>

    @get:OutputFile
    abstract val archive: RegularFileProperty

    @TaskAction
    fun run() {
        val root = File(dist.get())
        val platforms = root.listFiles { f -> f.isDirectory && f.name.startsWith("cli-") }
            ?.sortedBy { it.name }
            .orEmpty()
        if (platforms.isEmpty()) {
            throw GradleException(
                "No cli-<os>-<arch> folders in ${root.absolutePath}. Build the Acacus CLI first " +
                    "(bun run script/build.ts --target=<platform> --skip-install in packages/opencode) " +
                    "or pass -Pacacus.cli.dist=<folder>."
            )
        }
        val out = archive.get().asFile
        out.parentFile.mkdirs()
        ZipOutputStream(out.outputStream().buffered()).use { zip ->
            zip.setLevel(Deflater.BEST_COMPRESSION)
            for (dir in platforms) {
                val platform = dir.name.removePrefix("cli-")
                val bin = File(dir, "bin")
                val exe = File(bin, if (platform.startsWith("windows")) "kilo.exe" else "kilo")
                if (!exe.isFile) throw GradleException("CLI binary not found at ${exe.absolutePath}")
                logger.lifecycle("Packing Acacus CLI for $platform (${exe.length() / 1_000_000} MB)")
                bin.walkTopDown()
                    .filter { it.isFile }
                    .forEach { file ->
                        val name = "$platform/bin/${file.relativeTo(bin).invariantSeparatorsPath}"
                        zip.putNextEntry(ZipEntry(name))
                        file.inputStream().use { it.copyTo(zip) }
                        zip.closeEntry()
                    }
            }
        }
    }
}
