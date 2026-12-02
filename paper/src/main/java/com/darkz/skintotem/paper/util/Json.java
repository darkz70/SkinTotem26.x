package com.darkz.skintotem.paper.util;

/**
 * Крошечный помощник для вытаскивания строковых полей из JSON-ответов
 * Mojang API. Ответы короткие и предсказуемые, поэтому полноценный
 * JSON-парсер (и лишняя зависимость) здесь не нужен.
 */
public final class Json {

    private Json() {
    }

    /**
     * Возвращает значение первого строкового поля с указанным именем,
     * начиная поиск с позиции {@code from} (если она задана).
     */
    public static String string(String json, String key, int from) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        String needle = "\"" + key + "\"";
        int keyIndex = json.indexOf(needle, Math.max(0, from));
        if (keyIndex < 0) {
            return null;
        }
        int colon = json.indexOf(':', keyIndex + needle.length());
        if (colon < 0) {
            return null;
        }
        int quote = json.indexOf('"', colon + 1);
        if (quote < 0) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        for (int i = quote + 1; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '\\' && i + 1 < json.length()) {
                builder.append(json.charAt(++i));
                continue;
            }
            if (c == '"') {
                return builder.toString();
            }
            builder.append(c);
        }
        return null;
    }

    public static String string(String json, String key) {
        return string(json, key, 0);
    }

    /** Индекс первого вхождения строкового поля, либо -1. */
    public static int indexOfKey(String json, String key) {
        if (json == null) {
            return -1;
        }
        return json.indexOf("\"" + key + "\"");
    }
}
