package com.deathmotion.antihealthindicator.settings;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

public final class YamlValues {
    private final Map<String, String> values;

    private YamlValues(Map<String, String> values) {
        this.values = values;
    }

    public static YamlValues parse(List<String> lines) {
        Map<String, String> values = new HashMap<>();
        Deque<Section> sections = new ArrayDeque<>();
        for (String line : lines) {
            String content = withoutComment(line);
            int colon = content.indexOf(':');
            if (content.isBlank() || colon < 0) {
                continue;
            }
            int indent = indentOf(content);
            while (!sections.isEmpty() && sections.peek().indent() >= indent) {
                sections.pop();
            }
            String key = unquote(content.substring(indent, colon).trim());
            String path = sections.isEmpty() ? key : sections.peek().path() + "." + key;
            String value = unquote(content.substring(colon + 1).trim());
            if (value.isEmpty()) {
                sections.push(new Section(indent, path));
            } else {
                values.put(path, value);
            }
        }
        return new YamlValues(values);
    }

    public @Nullable String get(String path) {
        return values.get(path);
    }

    private static String withoutComment(String line) {
        char quote = 0;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (quote != 0) {
                quote = c == quote ? 0 : quote;
            } else if (c == '\'' || c == '"') {
                quote = c;
            } else if (c == '#' && (i == 0 || Character.isWhitespace(line.charAt(i - 1)))) {
                return line.substring(0, i);
            }
        }
        return line;
    }

    private static int indentOf(String line) {
        int indent = 0;
        while (indent < line.length() && line.charAt(indent) == ' ') {
            indent++;
        }
        return indent;
    }

    private static String unquote(String text) {
        boolean quoted = text.length() >= 2
                && (text.charAt(0) == '"' || text.charAt(0) == '\'')
                && text.charAt(text.length() - 1) == text.charAt(0);
        return quoted ? text.substring(1, text.length() - 1) : text;
    }

    private record Section(int indent, String path) {}
}
