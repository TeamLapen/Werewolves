package de.teamlapen.werewolves.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import de.teamlapen.werewolves.client.renderer.entities.layer.WerewolfItemInMouthLayer;
import net.minecraft.world.entity.HumanoidArm;
import org.jetbrains.annotations.NotNull;

/**
 * A werewolf model that holds items in its mouth instead of its hands. Used by {@link WerewolfItemInMouthLayer}
 */
public interface IMouthItemModel {

    /**
     * Transforms the pose stack to the mouth (jaw) of the model
     */
    void translateToMouth(@NotNull HumanoidArm arm, @NotNull PoseStack stack);
}
