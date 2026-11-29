package com.darkz.skintotem.skin.provider.extended;

import java.util.*;
import java.util.stream.Collectors;
import com.darkz.skintotem.SkinTotem;
import com.darkz.skintotem.api.*;
import com.darkz.skintotem.client.SkinTotemClient;
import com.darkz.skintotem.doll.data.SkinTotemData;
import com.darkz.skintotem.skin.data.ParsedSkinData;
import com.darkz.skintotem.skin.provider.StandardSkinProvider;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public class MojangSkinProvider extends StandardSkinProvider {

	private static final MojangSkinProvider INSTANCE = new MojangSkinProvider();

	private MojangSkinProvider() {
		super(true);
	}

	public static MojangSkinProvider getInstance() {
		return MojangSkinProvider.INSTANCE;
	}

	@Override
	protected Response<ParsedSkinData> loadDollFromAPI(String value) {
		Response<ParsedSkinData> response = MojangAPI.getSkinData(value.toLowerCase());
		if (response.value() != null) {
			return response;
		}
		if (response.statusCode() == 429) {
			// Rate limited — retrying later is cheaper than hammering the fallbacks.
			return response;
		}
		// Offline/cracked accounts and custom launchers have no Mojang profile, so
		// a plain nickname used to resolve to "no skin" and the doll stayed Steve
		// forever. Ask the launcher skin services before giving up.
		Response<ParsedSkinData> tlauncher = TLauncherAPI.getSkinData(value);
		if (tlauncher.value() != null) {
			SkinTotemClient.LOGGER.info("[SkinTotem] Skin for \"{}\" was found on TLauncher (Mojang status {})", value, response.statusCode());
			return tlauncher;
		}
		Response<ParsedSkinData> elyBy = ElyByAPI.getSkinData(value);
		if (elyBy.value() != null) {
			SkinTotemClient.LOGGER.info("[SkinTotem] Skin for \"{}\" was found on Ely.by (Mojang status {})", value, response.statusCode());
			return elyBy;
		}
		// Report the Mojang status: it is the one that explains the failure.
		return response;
	}

	@Override
	public SkinTotemData createNewDoll(String value) {
		return SkinTotemData.create(value);
	}

	@Override
	protected @Nullable SkinTotemData getFromCache(String value) {
		return super.getFromCache(value.toLowerCase());
	}

	@Override
	protected void putToCache(String value, SkinTotemData data) {
		super.putToCache(value.toLowerCase(), data);
	}

	@Override
	public Set<String> getLoadedKeys() {
		return this.getCache().values().stream().map(SkinTotemData::getNickname).filter(Objects::nonNull).collect(Collectors.toSet());
	}

	@Override
	protected Identifier getId(String value, String type) {
		return SkinTotem.getDollTextureId("mojang_api/%s/%s".formatted(type, value.toLowerCase()));
	}

	@Override
	public boolean canProcess(String value) {
		if (value == null) {
			return false;
		}

		int length = value.length();
		if (length < 2 || length > 16) {
			return false;
		}

		for (int i = 0; i < length; i++) {
			char c = value.charAt(i);
			if ((c == '_') || (c >= '0' && c <= '9') || (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')) {
				continue;
			}
			return false;
		}

		return true;
	}
}
