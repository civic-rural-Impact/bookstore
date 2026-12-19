package bookvault.app.util;

import java.io.*;
import java.nio.charset.StandardCharsets;

public final class Resources {
    private Resources() {}

    public static byte[] read(String path) throws IOException {
        try (InputStream stream = Resources.class.getResourceAsStream(path)) {
            if (stream == null) throw new FileNotFoundException(path);
            return stream.readAllBytes();
        }
    }

    public static String text(String path) throws IOException {
        return new String(read(path), StandardCharsets.UTF_8);
    }
}
