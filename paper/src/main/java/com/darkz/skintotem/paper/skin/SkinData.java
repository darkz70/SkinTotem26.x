package com.darkz.skintotem.paper.skin;

import java.util.UUID;

/**
 * Готовый скин игрока: UUID, ник и подписанное свойство {@code textures}.
 */
public record SkinData(UUID uuid, String name, String value, String signature, long fetchedAt) {

    public boolean fresh(long ttlMillis) {
        return System.currentTimeMillis() - this.fetchedAt < ttlMillis;
    }

    public SkinData refreshed() {
        return new SkinData(this.uuid, this.name, this.value, this.signature, System.currentTimeMillis());
    }

    public String key() {
        return this.name == null ? "" : this.name.toLowerCase(java.util.Locale.ROOT);
    }
}
