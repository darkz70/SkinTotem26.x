package com.darkz.skintotem.utils;

import com.darkz.skintotem.client.SkinTotemClient;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Временная диагностика рендера превью: логирует каждое ключевое место
 * не чаще раза в секунду, чтобы не засорять лог кадровым выводом.
 */
public final class DiagLog {
	private static final ConcurrentHashMap<String, Long> LAST = new ConcurrentHashMap<>();

	private DiagLog() {
	}

	public static void log(String key, String message) {
		long now = System.currentTimeMillis();
		Long last = LAST.get(key);
		if (last != null && now - last < 1000L) {
			return;
		}
		LAST.put(key, now);
		SkinTotemClient.LOGGER.info("[DIAG:{}] {}", key, message);
	}
}
