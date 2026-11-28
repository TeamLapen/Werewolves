package de.teamlapen.werewolves.api.client.render;

import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus;

import java.util.List;

/**
 * A set of skin textures for werewolf models. Registered in {@link de.teamlapen.werewolves.api.event.RegisterWerewolfSkinAssetsEvent}.
 * <p>
 * The skins of an asset with the id {@code <namespace>:<name>} are all png files in {@code assets/<namespace>/textures/entity/werewolf/<name>/}.
 * The number of files defines the available skin types. They are sorted alphanumerically and reloaded with the resources.
 * Skin types are wrapped around, so any skin type maps to a texture.
 */
public final class WerewolfSkinAsset {

    private final Identifier id;
    private List<Identifier> textures = List.of();

    @ApiStatus.Internal
    public WerewolfSkinAsset(Identifier id) {
        this.id = id;
    }

    public Identifier getId() {
        return this.id;
    }

    /**
     * @return the resource folder containing the skin textures, relative to the namespace of the asset
     */
    public String getTextureFolder() {
        return "textures/entity/werewolf/" + this.id.getPath();
    }

    /**
     * @return the number of available skins
     */
    public int getSkinCount() {
        return this.textures.size();
    }

    public List<Identifier> getTextures() {
        return this.textures;
    }

    /**
     * @return the texture for the given skin type or the missing texture if the asset has no textures
     */
    public Identifier getTexture(int skinType) {
        if (this.textures.isEmpty()) {
            return MissingTextureAtlasSprite.getLocation();
        }
        return this.textures.get(Math.floorMod(skinType, this.textures.size()));
    }

    @ApiStatus.Internal
    public void setTextures(List<Identifier> textures) {
        this.textures = List.copyOf(textures);
    }

    @Override
    public String toString() {
        return "WerewolfSkinAsset{" + this.id + "}";
    }
}
