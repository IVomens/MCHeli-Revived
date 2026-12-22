import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/**
 * Writes an access transformer in Mojang names as one in SRG names, which Forge 1.20.1 and ModDevGradle's legacy
 * (MCP) setup match: field and method names become their SRG names ({@code f_85648_ # buffer}); classes, descriptors
 * and constructors keep theirs, because SRG uses Mojang's class names since 1.17. The mappings are ModDevGradle's
 * {@code namedToIntermediate.tsrg} (TSRG v1: a class line, then a tab-indented line per field, {@code name srg}, and
 * per method, {@code name descriptor srg}). An entry whose class or member the mappings do not have fails the build,
 * so the access transformer of a version names only what that version has.
 */
abstract class SrgAccessTransformer extends DefaultTask {

    /** The access transformer in Mojang names. */
    @InputFile
    @PathSensitive(PathSensitivity.NONE)
    abstract RegularFileProperty getSource()

    /** Mojang to SRG names, TSRG v1. */
    @InputFile
    @PathSensitive(PathSensitivity.NONE)
    abstract RegularFileProperty getMappings()

    @OutputFile
    abstract RegularFileProperty getOutput()

    @TaskAction
    void convert() {
        Map<String, Map<String, String>> members = readMappings(getMappings().get().asFile)
        List<String> problems = []
        List<String> out = []
        getSource().get().asFile.readLines('UTF-8').eachWithIndex { String line, int index ->
            String entry = line.contains('#') ? line.substring(0, line.indexOf('#')).trim() : line.trim()
            if (entry.isEmpty()) {
                out << line
                return
            }
            String[] parts = entry.split(/\s+/)
            String className = parts[1].replace('.', '/')
            Map<String, String> classMembers = members[className]
            if (classMembers == null) {
                problems << "line ${index + 1}: no class ${parts[1]}".toString()
                return
            }
            if (parts.length < 3) {
                out << entry
                return
            }
            String member = parts[2]
            String srg = member.startsWith('<init>') ? member : classMembers[member]
            if (srg == null) {
                problems << "line ${index + 1}: no member ${member} in ${parts[1]}".toString()
                return
            }
            out << "${parts[0]} ${parts[1]} ${srg} # ${member.contains('(') ? member.substring(0, member.indexOf('(')) : member}".toString()
        }
        if (!problems.isEmpty()) {
            throw new GradleException("${getSource().get().asFile} names what this Minecraft version does not have:\n  "
                    + problems.join('\n  '))
        }
        File target = getOutput().get().asFile
        target.parentFile.mkdirs()
        target.write(out.join('\n') + '\n', 'UTF-8')
    }

    /**
     * Class name to its members: {@code field} to its SRG name, and {@code method(descriptor)} to the method's SRG
     * name followed by its descriptor, as the access transformer writes a method.
     */
    private static Map<String, Map<String, String>> readMappings(File file) {
        Map<String, Map<String, String>> classes = [:]
        Map<String, String> current = null
        file.eachLine('UTF-8') { String line ->
            if (line.isEmpty() || line.startsWith('tsrg')) {
                return
            }
            if (!line.startsWith('\t')) {
                current = [:]
                classes[line.split(' ')[0]] = current
                return
            }
            String[] parts = line.trim().split(' ')
            if (parts.length == 2) {
                current[parts[0]] = parts[1]
            } else if (parts.length == 3) {
                current[parts[0] + parts[1]] = parts[2] + parts[1]
            }
        }
        return classes
    }
}
