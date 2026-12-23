package de.teamlapen.werewolves.modcompat.epicfight;

import com.mojang.blaze3d.vertex.PoseStack;
import de.teamlapen.werewolves.api.WResourceLocation;
import de.teamlapen.werewolves.client.core.ModModelRender;
import de.teamlapen.werewolves.client.model.WerewolfBeastModel;
import de.teamlapen.werewolves.client.render.layer.BeastItemInHandLayer;
import de.teamlapen.werewolves.client.render.layer.WerewolfFormFaceOverlayLayer;
import de.teamlapen.werewolves.client.render.player.WerewolfPlayerBeastRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ArrowLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Nullable;
import yesman.epicfight.api.animation.JointTransform;
import yesman.epicfight.api.animation.Pose;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.model.Armature;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.api.utils.math.Vec3f;
import yesman.epicfight.client.renderer.patched.entity.PatchedLivingEntityRenderer;
import yesman.epicfight.client.renderer.patched.layer.PatchedArrowLayer;
import yesman.epicfight.client.renderer.patched.layer.PatchedItemInHandLayer;
import yesman.epicfight.client.renderer.patched.layer.PatchedLayer;
import yesman.epicfight.client.world.capabilites.entitypatch.player.AbstractClientPlayerPatch;

import java.util.Map;

/**
 * Draws the werewolf beast form through Epic Fight's armature animation. The mesh is baked from the vanilla model
 * on first use (the baked layer is not available while renderers are still being registered).
 */
public class PatchedBeastRenderer extends PatchedLivingEntityRenderer<AbstractClientPlayer, AbstractClientPlayerPatch<AbstractClientPlayer>, WerewolfBeastModel<AbstractClientPlayer>, WerewolfPlayerBeastRenderer, SkinnedMesh> {

    private static final ResourceLocation REGISTRY_NAME = WResourceLocation.mod("beast_rig");

    @Nullable
    private WerewolfRigBaker.BakedRig rig;
    private final AssetAccessor<SkinnedMesh> meshProvider = new AssetAccessor<>() {
        @Override
        public SkinnedMesh get() {
            return PatchedBeastRenderer.this.baked().mesh();
        }

        @Override
        public ResourceLocation registryName() {
            return REGISTRY_NAME;
        }

        @Override
        public boolean inRegistry() {
            return false;
        }
    };

    public PatchedBeastRenderer(EntityRendererProvider.Context context) {
        super(context, EntityType.PLAYER);
        this.addPatchedLayer(BeastItemInHandLayer.class, new PatchedItemInHandLayer<>());
        this.addPatchedLayer(ArrowLayer.class, new PatchedArrowLayer<>(context));
        this.addPatchedLayer(WerewolfFormFaceOverlayLayer.class, new PatchedEyeLayer());
    }

    /** Bakes against the armature that is used to draw; throws if the model does not fit the biped (see {@link WerewolfRigBaker}). */
    public void bake(Armature armature) {
        if (this.rig == null) {
            this.rig = WerewolfRigBaker.bake(Minecraft.getInstance().getEntityModels().bakeLayer(ModModelRender.WEREWOLF_BEAST), armature);
        }
    }

    private WerewolfRigBaker.BakedRig baked() {
        if (this.rig == null) {
            throw new IllegalStateException("Werewolf rig used before bake(Armature)");
        }
        return this.rig;
    }

    @Override
    public AssetAccessor<SkinnedMesh> getDefaultMesh() {
        return this.meshProvider;
    }

    @Override
    public void setJointTransforms(AbstractClientPlayerPatch<AbstractClientPlayer> patch, Armature armature, Pose pose, float partialTicks) {
        // Copy: the JointTransforms of a pose may be shared with animation data.
        for (Map.Entry<String, Vec3f> offset : this.baked().jointOffsets().entrySet()) {
            JointTransform transform = pose.orElseEmpty(offset.getKey()).copy();
            transform.translation().add(offset.getValue());
            pose.putJointData(offset.getKey(), transform);
        }
    }

    public void close() {
        if (this.rig != null) {
            this.rig.mesh().destroy();
            this.rig = null;
        }
    }

    private class PatchedEyeLayer extends PatchedLayer<AbstractClientPlayer, AbstractClientPlayerPatch<AbstractClientPlayer>, WerewolfBeastModel<AbstractClientPlayer>, WerewolfFormFaceOverlayLayer<AbstractClientPlayer, WerewolfBeastModel<AbstractClientPlayer>>> {
        @Override
        protected void renderLayer(AbstractClientPlayerPatch<AbstractClientPlayer> patch, AbstractClientPlayer player, WerewolfFormFaceOverlayLayer<AbstractClientPlayer, WerewolfBeastModel<AbstractClientPlayer>> vanillaLayer, PoseStack poseStack, MultiBufferSource buffer, int packedLight, OpenMatrix4f[] poses, float bob, float yRot, float xRot, float partialTicks) {
            if (player.isInvisible()) {
                return;
            }
            RenderType type = vanillaLayer.getEyeRenderType(player);
            PatchedBeastRenderer.this.baked().mesh().draw(poseStack, buffer, type, packedLight, 1F, 1F, 1F, 1F, OverlayTexture.NO_OVERLAY, patch.getArmature(), poses);
        }
    }
}
