import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import com.ivomens.mcheli.datalayout.DataDowngrade
import com.ivomens.mcheli.datalayout.TagConvention

/**
 * A content filter for the Copy tasks that rewrites one JSON file of the resources for the older data layout
 * ({@link DataDowngrade#olderResourceJson}). Gradle sets the properties from the map given to {@code filter}:
 * {@code path} (the file's path in the newer layout, {@code data/mcheli/recipe/fuel.json}), {@code convention}
 * (a {@link TagConvention} name) and {@code packFormat}.
 */
class DataDowngradeFilter extends FilterReader {

    private static final def GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create()

    String path
    String convention
    int packFormat
    private final Reader source
    private Reader rewritten

    DataDowngradeFilter(Reader input) {
        super(input)
        source = input
    }

    private Reader rewritten() {
        if (rewritten == null) {
            var json = JsonParser.parseReader(source)
            var older = DataDowngrade.olderResourceJson(path, json, TagConvention.valueOf(convention), packFormat)
            rewritten = new StringReader(GSON.toJson(older) + '\n')
        }
        return rewritten
    }

    @Override
    int read() throws IOException {
        return rewritten().read()
    }

    @Override
    int read(char[] buffer, int offset, int length) throws IOException {
        return rewritten().read(buffer, offset, length)
    }

    @Override
    long skip(long count) throws IOException {
        return rewritten().skip(count)
    }

    @Override
    boolean ready() throws IOException {
        return rewritten().ready()
    }

    @Override
    boolean markSupported() {
        return false
    }
}
