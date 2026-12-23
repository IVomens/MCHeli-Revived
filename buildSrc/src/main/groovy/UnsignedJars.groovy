import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

/**
 * Copies of signed jars without their signature files, for test runs that put transformed classes next to a signed
 * jar's (forge/build.gradle). The manifest is kept: its digests are only checked when a signature file is present.
 */
final class UnsignedJars {

    private static final String SIGNATURE = /(?i)META-INF\/[^\/]+\.(SF|RSA|DSA|EC)/

    private UnsignedJars() {
    }

    /** {@code file} itself unless it is a signed jar; then a copy of it in {@code dir} without the signature files. */
    static File unsigned(File file, File dir) {
        if (!file.isFile() || !file.name.endsWith('.jar') || !isSigned(file)) {
            return file
        }
        File copy = new File(dir, "${file.name.replaceFirst(/\.jar$/, '')}-${Integer.toHexString(file.absolutePath.hashCode())}-${file.length()}-${file.lastModified()}.jar")
        if (!copy.isFile()) {
            dir.mkdirs()
            File partial = new File(dir, copy.name + '.part')
            new ZipFile(file).withCloseable { zip ->
                new ZipOutputStream(new FileOutputStream(partial)).withCloseable { out ->
                    zip.entries().each { ZipEntry entry ->
                        if (entry.name ==~ SIGNATURE) {
                            return
                        }
                        out.putNextEntry(new ZipEntry(entry.name))
                        if (!entry.directory) {
                            zip.getInputStream(entry).withCloseable { out << it }
                        }
                        out.closeEntry()
                    }
                }
            }
            partial.renameTo(copy)
        }
        return copy
    }

    private static boolean isSigned(File jar) {
        new ZipFile(jar).withCloseable { zip -> zip.entries().any { ZipEntry e -> e.name ==~ SIGNATURE } }
    }
}
