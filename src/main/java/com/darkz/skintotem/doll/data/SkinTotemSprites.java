package com.darkz.skintotem.doll.data;

import lombok.*;
import com.darkz.skintotem.atlas.*;
import com.darkz.skintotem.atlas.manager.*;
import com.darkz.skintotem.client.SkinTotemClient;
import com.darkz.skintotem.config.totem.SkinTotemArmsType;
import net.minecraft.core.ClientAsset.Texture;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.*;
import static com.darkz.skintotem.atlas.manager.SkinTotemAtlasSpriteManager.ELYTRA_SPRITE;
import static com.darkz.skintotem.atlas.manager.SkinTotemAtlasSpriteManager.STEVE_SKIN_SPRITE;


@Getter
@Setter
public class SkinTotemSprites {

	public static final long RETRY_COOLDOWN_MS = 30_000L;

	@NotNull
	private LoadingState state = LoadingState.NOT_DOWNLOADED;

	@Nullable
	private AtlasSprite skinSprite;
	@Nullable
	private AtlasSprite capeSprite;
	@Nullable
	private AtlasSprite elytraSprite;

	private SkinTotemArmsType standardArmsType;
	private SkinTotemArmsType armsType;

	/** When the last download attempt happened, used to throttle retries. */
	private volatile long lastDownloadAttempt;
	private volatile boolean fallbackLogged;

	public SkinTotemSprites(@NotNull LoadingState state, @Nullable AtlasSprite skinSprite, @Nullable AtlasSprite capeSprite, @Nullable AtlasSprite elytraSprite, SkinTotemArmsType standardArmsType, SkinTotemArmsType armsType) {
		this.state           = state;
		this.skinSprite      = skinSprite;
		this.capeSprite      = capeSprite;
		this.elytraSprite    = elytraSprite;
		this.standardArmsType = standardArmsType;
		this.armsType        = armsType;
	}

	public SkinTotemSprites(@Nullable AtlasSprite skinSprite, @Nullable AtlasSprite capeSprite, @Nullable AtlasSprite elytraSprite, SkinTotemArmsType armsType) {
		this.skinSprite   = skinSprite;
		this.capeSprite   = capeSprite;
		this.elytraSprite = elytraSprite;
		this.armsType     = armsType;
	}

	public static SkinTotemSprites create() {
		return new SkinTotemSprites(null, null, null, SkinTotemArmsType.WIDE);
	}

	public static SkinTotemSprites of(net.minecraft.client.player.AbstractClientPlayer player) {
		return of(player.getSkin());
	}

	public static SkinTotemSprites of(net.minecraft.world.entity.player.PlayerSkin skinTextures) {
		Texture cape = skinTextures.cape();
		Texture elytra = skinTextures.elytra();
		return of(skinTextures.body().texturePath(), cape == null ? null : cape.texturePath(), elytra == null ? null : elytra.texturePath(), skinTextures.model() == net.minecraft.world.entity.player.PlayerModelType.SLIM, true);
	}


	public static SkinTotemSprites of(Identifier skinTexture, Identifier capeTexture, Identifier elytraTexture, boolean slim, boolean remapCape) {
		SkinTotemSprites skinTotemSprites = new SkinTotemSprites(null, null, null, SkinTotemArmsType.of(slim));

		if (skinTexture != null) {
			SkinTotemAtlasSpriteManager.registerSpecialSkinSprite(skinTexture, false, skinTotemSprites::onSkinSpriteReady);
		}

		if (capeTexture != null) {
			if (remapCape) {
				RemappedAtlasSprite capeSprite = RemappedAtlasSprite.ofResource(capeTexture);
				SkinTotemAtlasSpriteManager.registerSpecialRemappedSprite(capeSprite);
				skinTotemSprites.setCapeSprite(capeSprite);
			} else {
				SkinTotemAtlasSpriteManager.registerSpecialSkinSprite(capeTexture, false, skinTotemSprites::onCapeSpriteReady);
			}
		}

		if (elytraTexture != null) {
			SkinTotemAtlasSpriteManager.registerSpecialSkinSprite(elytraTexture, false, skinTotemSprites::onElytraSpriteReady);
		}

		SkinTotemAtlasManager.stitchAndUpdate(SkinTotemAtlasSpriteManager.getSprites(), () -> skinTotemSprites.markUploaded());

		return skinTotemSprites;
	}

	public void setStandardArmsType(SkinTotemArmsType standardArmsType) {
		this.armsType         = standardArmsType;
		this.standardArmsType = standardArmsType;
	}

	public SkinTotemArmsType getArmsType() {
		return this.armsType == null ?
				this.standardArmsType == null ?
						SkinTotemArmsType.WIDE
						:
						this.standardArmsType
				:
				this.armsType;
	}

	public AtlasSprite getSkinSprite() {
		return this.skinSprite == null || !this.skinSprite.isUploaded() || this.state != LoadingState.DOWNLOADED ? STEVE_SKIN_SPRITE : this.skinSprite;
	}

	/**
	 * Called once the atlas containing this doll's sprites has been uploaded.
	 * Falls back to the "no skin yet" state instead of pretending a skin that
	 * never reached the atlas is ready (which used to show Steve anyway, but
	 * blocked the doll from ever retrying the download).
	 */
	public void markUploaded() {
		if (this.skinSprite == null) {
			// Nothing registered yet (the download is still running); the sprite
			// callback takes care of the state once an image is available.
			return;
		}
		if (this.skinSprite.isUploaded()) {
			this.setState(LoadingState.DOWNLOADED);
			return;
		}
		// The sprite exists but the atlas that was just uploaded does not contain
		// it (a newer stitch started before this sprite was registered). Mark the
		// doll as retryable instead of leaving it stuck in REGISTERING, where it
		// would silently render Steve for the rest of the session.
		SkinTotemClient.LOGGER.warn("[SkinTotem] Sprite \"{}\" was not part of the uploaded atlas, retrying later", this.skinSprite.getSpriteId());
		this.setState(LoadingState.ERROR);
	}

	/**
	 * Stores a ready skin sprite and only then flags the doll as downloaded —
	 * the atlas upload callback can fire before the sprite registration callback,
	 * and a doll that claims DOWNLOADED without an uploaded sprite silently
	 * renders Steve forever.
	 */
	public void onSkinSpriteReady(@Nullable AtlasSprite sprite) {
		if (sprite == null) {
			return;
		}
		this.skinSprite = sprite;
		if (sprite.isUploaded()) {
			this.setState(LoadingState.DOWNLOADED);
		}
	}

	public void onCapeSpriteReady(@Nullable AtlasSprite sprite) {
		if (sprite == null) {
			return;
		}
		this.capeSprite = sprite;
	}

	public void onElytraSpriteReady(@Nullable AtlasSprite sprite) {
		if (sprite == null) {
			return;
		}
		this.elytraSprite = sprite;
	}

	public AtlasSprite getElytraSprite() {
		AtlasSprite capeSprite = this.getCapeSprite();
		if (capeSprite != null && capeSprite.isUploaded()) {
			return capeSprite;
		}
		AtlasSprite elytraSprite = this.elytraSprite;
		if (elytraSprite != null && elytraSprite.isUploaded()) {
			return elytraSprite;
		}
		return ELYTRA_SPRITE;
	}

	public void destroy() {
		this.setState(LoadingState.DESTROYED);

		AtlasSprite skinSprite = this.skinSprite;
		AtlasSprite capeSprite = this.capeSprite;
		AtlasSprite elytraSprite = this.elytraSprite;

		this.skinSprite   = null;
		this.capeSprite   = null;
		this.elytraSprite = null;

		if (skinSprite != null) {
			skinSprite.closeAndUnregisterAnyway();
		}

		if (capeSprite != null) {
			capeSprite.close();
		}

		if (elytraSprite != null) {
			elytraSprite.close();
		}
	}

	/**
	 * Whether a download may (re)start. Failed lookups are retried after a
	 * cooldown: previously {@code NOT_FOUND} and {@code CRITICAL_ERROR} were
	 * terminal, so a doll that failed once (a hiccup in the skin API, a
	 * temporarily missing profile) stayed Steve until the game was restarted.
	 */
	public boolean canStartDownloading() {
		if (this.state == LoadingState.DOWNLOADED || this.state == LoadingState.WAITING_DOWNLOADING || this.state == LoadingState.DOWNLOADING || this.state == LoadingState.REGISTERING || this.state == LoadingState.DESTROYED) {
			return false;
		}
		if (this.state == LoadingState.ERROR || this.state == LoadingState.NOT_DOWNLOADED) {
			return true;
		}
		// NOT_FOUND / CRITICAL_ERROR
		return System.currentTimeMillis() - this.lastDownloadAttempt > RETRY_COOLDOWN_MS;
	}

	public void markDownloadAttempt() {
		this.lastDownloadAttempt = System.currentTimeMillis();
	}

	public SkinTotemSprites copy() {
		SkinTotemSprites copy = new SkinTotemSprites(this.state, this.skinSprite, this.capeSprite, this.elytraSprite, this.standardArmsType, this.armsType);
		copy.lastDownloadAttempt = this.lastDownloadAttempt;
		copy.fallbackLogged      = this.fallbackLogged;
		return copy;
	}

	/**
	 * Logs once (and only in a useful form) that the doll has no skin yet, so
	 * players can tell "still loading" apart from "will never load".
	 */
	public void logFallbackOnce(@Nullable String nickname) {
		if (this.fallbackLogged) {
			return;
		}
		this.fallbackLogged = true;
		SkinTotemClient.LOGGER.info("[SkinTotem] No skin loaded for \"{}\" (state: {}), rendering the default doll for now", nickname, this.state);
	}

	/** Allows {@link #logFallbackOnce} to log again after a state change. */
	public void resetFallbackLog() {
		this.fallbackLogged = false;
	}
}
