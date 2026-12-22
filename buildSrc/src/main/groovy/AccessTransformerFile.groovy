import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFile
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/**
 * Writes one access transformer from Mojang-named sources (the shared one and a version overlay's) in SRG names, for
 * Minecraft 1.20.1 (docs/PORT_1_20_1.md §2.4): ModDevGradle's legacy setup applies an access transformer to the game
 * before it renames it to Mojang names, and Forge 1.20.1 applies a mod's to the SRG-named game at run time. Every
 * field and method name becomes its SRG name from a TSRG file (ModDevGradle legacy's named-to-SRG mappings); class
 * names are the same in both. The Mojang name stays behind as a comment, and an entry already in SRG names is kept.
 * <p>
 * The shared access transformer serves every Minecraft version, so it may name a member that only another version
 * has. Such an entry is left out (commented, with a warning in the build): it would match nothing, and code that
 * needs it does not compile on this version anyway.
 * <p>
 * {@link #srg} sets the task up with {@code :api}'s mappings: {@code :api} has no access transformer, so its
 * Minecraft setup does not depend on the file written here, which the setups of {@code :common} and {@code :forge}
 * read.
 */
@CacheableTask
abstract class AccessTransformerFile extends DefaultTask {

    @InputFiles
    @PathSensitive(PathSensitivity.NONE)
    abstract ConfigurableFileCollection getSources()

    @InputFile
    @PathSensitive(PathSensitivity.NONE)
    abstract RegularFileProperty getMappings()

    @OutputFile
    abstract RegularFileProperty getOutput()

    /**
     * Registers the task that writes {@code sources} in SRG names into the project's build folder, and returns the
     * file it writes.
     */
    static Provider<RegularFile> srg(Project project, Object sources) {
        project.evaluationDependsOn(':api')
        def apiMappings = project.project(':api').extensions.getByName('obfuscation').namedToSrgMappings
        def task = project.tasks.register('srgAccessTransformer', AccessTransformerFile) {
            it.sources.from(sources)
            it.mappings.set(apiMappings)
            it.dependsOn(':api:createMinecraftArtifacts')
            it.output.set(project.layout.buildDirectory.file('generated/srgAccessTransformer/META-INF/accesstransformer.cfg'))
        }
        return task.flatMap { it.output }
    }

    @TaskAction
    void write() {
        Map<String, String> names = readTsrg(mappings.get().asFile)
        List<String> lines = []
        List<String> unknown = []
        sources.files.each { File file ->
            file.eachLine { String line ->
                lines << translate(line, names, unknown)
            }
        }
        unknown.each { logger.warn("Access transformer: ${it} is not in this Minecraft version, left out") }
        File out = output.get().asFile
        out.parentFile.mkdirs()
        out.text = lines.join('\n') + '\n'
    }

    // The helpers are not private: the closures of write() run on Gradle's generated subclass of this task, which
    // does not see private static methods.

    /** One entry: {@code <access> <class> [<field> | <method>(<descriptor>)<return>]}, comments kept as they are. */
    static String translate(String line, Map<String, String> names, List<String> unknown) {
        int hash = line.indexOf('#')
        String entry = (hash < 0 ? line : line.substring(0, hash)).trim()
        String[] parts = entry.split(/\s+/)
        if (entry.isEmpty() || parts.length < 3) {
            return line
        }
        String owner = parts[1].replace('.', '/')
        String member = parts[2]
        int paren = member.indexOf('(')
        String name = paren < 0 ? member : member.substring(0, paren)
        if (name == '<init>' || name == '<clinit>' || name ==~ /[fm]_\d+_/) {
            return line
        }
        String key = paren < 0 ? "${owner} ${name}" : "${owner} ${name}${member.substring(paren)}"
        String srg = names.get(key.toString())
        if (srg == null) {
            unknown << entry
            return "# not in this Minecraft version: ${line}".toString()
        }
        String translated = paren < 0 ? srg : srg + member.substring(paren)
        return "${parts[0]} ${parts[1]} ${translated} # ${name}".toString()
    }

    /**
     * The field and method names of a TSRG file (v1, or v2 with two namespaces), keyed by
     * {@code "owner name"} for fields and {@code "owner name(descriptor)"} for methods, in the first namespace.
     */
    static Map<String, String> readTsrg(File file) {
        Map<String, String> names = [:]
        String owner = null
        file.eachLine { String line ->
            if (line.startsWith('tsrg2 ') || line.trim().isEmpty() || line.startsWith('\t\t')) {
                return
            }
            String[] parts = line.trim().split(/\s+/)
            if (!line.startsWith('\t')) {
                owner = parts[0]
            } else if (parts.length == 3 && parts[1].startsWith('(')) {
                names.put("${owner} ${parts[0]}${parts[1]}".toString(), parts[2])
            } else if (parts.length >= 2) {
                // a field, with its descriptor between the two names in some TSRG v2 files
                names.put("${owner} ${parts[0]}".toString(), parts[parts.length - 1])
            }
        }
        return names
    }
}
