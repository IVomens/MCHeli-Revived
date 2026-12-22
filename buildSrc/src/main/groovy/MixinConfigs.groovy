import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import org.gradle.api.GradleException

/**
 * Merges the mixin config of a version overlay into the shared one it belongs to (docs/PORT_1_20_1.md §5.2).
 * <p>
 * Next to a shared config {@code <name>.mixins.json}, the selected Minecraft version's overlay may hold
 * {@code <name>.mixins.compat.json}: a {@code package} below the shared config's own (the per-version mixins of
 * {@code mixin.compat}) and its {@code mixins}, {@code client} and {@code server} lists. The jar ships one config,
 * the shared one with those lists appended (prefixed with the sub-package), so the loaders' metadata names the
 * same file on every version.
 */
final class MixinConfigs {

    private static final String COMPAT_SUFFIX = '.mixins.compat.json'
    private static final List<String> LISTS = ['mixins', 'client', 'server']

    private MixinConfigs() {
    }

    /** Merges every overlay config in the processed resources folder {@code dir} into its shared config. */
    static void mergeOverlays(File dir) {
        dir.listFiles({ File f -> f.name.endsWith(COMPAT_SUFFIX) } as FileFilter)?.each { File compat ->
            File shared = new File(dir, compat.name.substring(0, compat.name.length() - COMPAT_SUFFIX.length())
                    + '.mixins.json')
            if (!shared.isFile()) {
                throw new GradleException("${compat.name}: no shared mixin config ${shared.name} to merge into")
            }
            shared.text = JsonOutput.prettyPrint(JsonOutput.toJson(merge(read(shared), read(compat), compat.name))) +
                    '\n'
            compat.delete()
        }
    }

    private static Map read(File file) {
        return new LinkedHashMap(new JsonSlurper().parse(file, 'UTF-8') as Map)
    }

    private static Map merge(Map shared, Map compat, String name) {
        String base = shared.package
        String sub = compat.package
        if (sub == null || !sub.startsWith(base + '.')) {
            throw new GradleException("${name}: package ${sub} is not below the shared config's ${base}")
        }
        def unknown = compat.keySet() - (['package'] + LISTS)
        if (!unknown.isEmpty()) {
            throw new GradleException("${name}: only package and ${LISTS} can be merged, not ${unknown}")
        }
        String prefix = sub.substring(base.length() + 1) + '.'
        Map merged = new LinkedHashMap(shared)
        LISTS.each { String list ->
            if (compat[list]) {
                merged[list] = ((merged[list] ?: []) as List) + compat[list].collect { prefix + it }
            }
        }
        return merged
    }
}
