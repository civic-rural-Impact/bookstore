package bookvault.app.util;

import java.util.*;

/**
 * Small dependency-free JSON reader/writer for this local training app.
 * Supports objects, arrays, strings, booleans, numbers and null.
 */
public final class Json {
    private Json() {}

    public static Object parse(String source) {
        Parser parser = new Parser(source);
        Object value = parser.value();
        parser.whitespace();
        if (parser.position != source.length()) throw new IllegalArgumentException("Unexpected JSON content");
        return value;
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> object(Object value) {
        if (!(value instanceof Map<?, ?>)) throw new IllegalArgumentException("JSON object required");
        return (Map<String, Object>) value;
    }

    public static List<?> array(Object value) {
        if (!(value instanceof List<?> list)) throw new IllegalArgumentException("JSON array required");
        return list;
    }

    public static String string(Map<String, Object> object, String key) {
        Object value = object.get(key);
        if (!(value instanceof String text)) throw new IllegalArgumentException(key + " must be a string");
        return text;
    }

    public static String write(Object object) {
        if (object == null) return "null";
        if (object instanceof String text) return quote(text);
        if (object instanceof Number || object instanceof Boolean) return object.toString();
        if (object instanceof Map<?, ?> map) {
            StringJoiner joiner = new StringJoiner(",", "{", "}");
            map.forEach((key, value) -> joiner.add(quote(String.valueOf(key)) + ":" + write(value)));
            return joiner.toString();
        }
        if (object instanceof Iterable<?> values) {
            StringJoiner joiner = new StringJoiner(",", "[", "]");
            values.forEach(value -> joiner.add(write(value)));
            return joiner.toString();
        }
        throw new IllegalArgumentException("Unsupported JSON type: " + object.getClass());
    }

    private static String quote(String text) {
        StringBuilder out = new StringBuilder("\"");
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\b' -> out.append("\\b");
                case '\f' -> out.append("\\f");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (c < 32) out.append(String.format("\\u%04x", (int)c));
                    else out.append(c);
                }
            }
        }
        return out.append('"').toString();
    }

    private static final class Parser {
        private final String source;
        private int position;
        private int depth;
        Parser(String source) { this.source = Objects.requireNonNull(source); }
        void whitespace() { while (position < source.length() && Character.isWhitespace(source.charAt(position))) position++; }
        boolean accept(char c) {
            whitespace();
            if (position < source.length() && source.charAt(position) == c) { position++; return true; }
            return false;
        }
        void require(char c) { if (!accept(c)) throw new IllegalArgumentException("Expected " + c); }

        Object value() {
            whitespace();
            if (++depth > 64 || position >= source.length()) throw new IllegalArgumentException("Invalid JSON");
            try {
                return switch (source.charAt(position)) {
                    case '{' -> object();
                    case '[' -> array();
                    case '"' -> string();
                    case 't' -> literal("true", true);
                    case 'f' -> literal("false", false);
                    case 'n' -> literal("null", null);
                    default -> number();
                };
            } finally { depth--; }
        }
        Object literal(String text, Object value) {
            if (!source.startsWith(text, position)) throw new IllegalArgumentException("Invalid JSON literal");
            position += text.length();
            return value;
        }
        Map<String,Object> object() {
            require('{');
            Map<String,Object> values = new LinkedHashMap<>();
            if (accept('}')) return values;
            do { String key = string(); require(':'); values.put(key, value()); } while (accept(','));
            require('}');
            return values;
        }
        List<Object> array() {
            require('[');
            List<Object> values = new ArrayList<>();
            if (accept(']')) return values;
            do { values.add(value()); } while (accept(','));
            require(']');
            return values;
        }
        String string() {
            require('"');
            StringBuilder out = new StringBuilder();
            while (position < source.length()) {
                char c = source.charAt(position++);
                if (c == '"') return out.toString();
                if (c < 32) throw new IllegalArgumentException("Unescaped control character");
                if (c != '\\') { out.append(c); continue; }
                if (position >= source.length()) break;
                switch (source.charAt(position++)) {
                    case '"' -> out.append('"');
                    case '\\' -> out.append('\\');
                    case '/' -> out.append('/');
                    case 'b' -> out.append('\b');
                    case 'f' -> out.append('\f');
                    case 'n' -> out.append('\n');
                    case 'r' -> out.append('\r');
                    case 't' -> out.append('\t');
                    case 'u' -> {
                        if (position + 4 > source.length()) throw new IllegalArgumentException("Incomplete unicode");
                        out.append((char) Integer.parseInt(source.substring(position, position + 4), 16));
                        position += 4;
                    }
                    default -> throw new IllegalArgumentException("Invalid escape");
                }
            }
            throw new IllegalArgumentException("Unclosed string");
        }
        Number number() {
            int start = position;
            while (position < source.length() && "-+0123456789.eE".indexOf(source.charAt(position)) >= 0) position++;
            String value = source.substring(start, position);
            if (!value.matches("-?(0|[1-9][0-9]*)(\\.[0-9]+)?([eE][+-]?[0-9]+)?")) throw new IllegalArgumentException("Invalid number");
            if (value.contains(".") || value.contains("e") || value.contains("E")) {
                double parsed = Double.parseDouble(value);
                if (!Double.isFinite(parsed)) throw new IllegalArgumentException("Non-finite number");
                return parsed;
            }
            return Long.parseLong(value);
        }
    }
}
