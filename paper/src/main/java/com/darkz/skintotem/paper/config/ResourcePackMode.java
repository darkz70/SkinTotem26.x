package com.darkz.skintotem.paper.config;

/**
 * Как плагин отправляет ресурспак.
 *
 * <p>Важно: показывать диалог или нет — решает <b>клиент</b> (настройка
 * «Server Resource Packs»: Prompt / Enabled / Disabled). Сервер может лишь
 * выбрать режим запроса:</p>
 * <ul>
 *   <li>{@link #SILENT} — запрос без текста-подсказки и без требования.
 *       Клиенты с настройкой «Enabled» применяют пак молча, остальные увидят
 *       стандартный вопрос. Решение клиент запоминает по {@code id} пака.</li>
 *   <li>{@link #PROMPT} — то же, но со своим текстом-подсказкой.</li>
 *   <li>{@link #REQUIRED} — пак обязателен: отказаться нельзя, при отказе
 *       клиент будет отключён от сервера.</li>
 * </ul>
 */
public enum ResourcePackMode {

    SILENT,
    PROMPT,
    REQUIRED;

    public static ResourcePackMode parse(String raw, boolean legacyForce) {
        if (raw != null && !raw.isBlank()) {
            return switch (raw.trim().toLowerCase(java.util.Locale.ROOT)) {
                case "required", "force", "required-pack", "kick" -> REQUIRED;
                case "prompt", "ask", "question" -> PROMPT;
                case "silent", "quiet", "none", "auto" -> SILENT;
                default -> legacyForce ? REQUIRED : SILENT;
            };
        }
        return legacyForce ? REQUIRED : SILENT;
    }

    public boolean required() {
        return this == REQUIRED;
    }

    public boolean withPromptText() {
        return this != SILENT;
    }
}
