package de.teamlapen.werewolves.client.model;

import de.teamlapen.werewolves.api.client.render.WerewolfSkinAsset;
import de.teamlapen.werewolves.client.renderer.entities.WerewolfRenderState;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;

public record WerewolfModelWrapper(@Nullable WerewolfBaseModel model,
                                   Collection<? extends RenderLayer<WerewolfRenderState, WerewolfBaseModel>> layers,
                                   @Nullable WerewolfSkinAsset skin, float shadow) {

    public static class Builder {
        private WerewolfBaseModel model = null;
        private Collection<? extends RenderLayer<WerewolfRenderState, WerewolfBaseModel>> layers = Collections.emptyList();
        private @Nullable WerewolfSkinAsset skin;
        private float shadow = 0f;

        public Builder model(WerewolfBaseModel model) {
            this.model = model;
            return this;
        }

        public Builder layers(Collection<? extends RenderLayer<WerewolfRenderState, WerewolfBaseModel>> layers) {
            this.layers = layers;
            return this;
        }

        public Builder skin(WerewolfSkinAsset skin) {
            this.skin = skin;
            return this;
        }

        public Builder shadow(float size) {
            this.shadow = size;
            return this;
        }

        public WerewolfModelWrapper build() {
            return new WerewolfModelWrapper(this.model, this.layers, this.skin, this.shadow);
        }

    }
}
