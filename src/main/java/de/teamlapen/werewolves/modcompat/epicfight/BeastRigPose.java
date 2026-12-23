package de.teamlapen.werewolves.modcompat.epicfight;

import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import yesman.epicfight.api.animation.Joint;
import yesman.epicfight.api.animation.JointTransform;
import yesman.epicfight.api.animation.Pose;
import yesman.epicfight.api.model.Armature;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.api.utils.math.Vec3f;

import java.util.Map;

/**
 * Moves the biped joints of an animated pose onto the werewolf beast rig.
 *
 * @param jointOffsets joint name -> constant translation that puts the biped joint onto the werewolf pivot
 * @param armFlexes    arm joint name -> how the naturally bent werewolf arm differs from the straight biped arm
 */
public record BeastRigPose(Map<String, Vec3f> jointOffsets, Map<String, ArmFlex> armFlexes) {

    /** Rotation in the joint's own space, and the pivot shift that comes with it. */
    public record ArmFlex(Quaternionf rotation, Vec3f shift) {
    }

    /**
     * Forearm angle from hanging straight down, in degrees. Up to the first value (standing, walking) the arm keeps its
     * full natural bend; from the second on (punches, swings) it follows the animation alone. With a fixed bend, the
     * claws would end up above the head whenever an animation reaches forward.
     */
    private static final float FULL_FLEX_DEGREES = 25F;
    private static final float NO_FLEX_DEGREES = 90F;
    /**
     * A held item rises with the bent forearm while standing and walking. From this forearm angle on it points exactly
     * where the animation intends, so that weapon swings still match their trail.
     */
    private static final float NO_ITEM_RISE_DEGREES = 38F;

    /**
     * Middle of a held item's handle in the space of the Tool joints, in blocks: EF's item transform applied to the
     * vanilla handheld model. This point sits in the palm, so an item turning in the hand does not slide up the forearm.
     */
    static final Vector3f GRIP = new Vector3f(0F, 0.0965F, -0.01F);

    private static final String[] SIDES = {"_R", "_L"};

    public void applyTo(Pose pose, Armature armature) {
        // Measured on the untouched animation, before any joint moves.
        float[] forearmDegrees = new float[SIDES.length];
        for (int i = 0; i < SIDES.length; i++) {
            forearmDegrees[i] = forearmDegrees(pose, armature, SIDES[i]);
        }
        this.jointOffsets.forEach((joint, offset) -> {
            // Copy: the JointTransforms of a pose may be shared with animation data.
            JointTransform transform = pose.orElseEmpty(joint).copy();
            transform.translation().add(offset);
            pose.putJointData(joint, transform);
        });
        for (int i = 0; i < SIDES.length; i++) {
            this.flexArm(pose, armature, SIDES[i], fade(forearmDegrees[i], NO_FLEX_DEGREES),
                    fade(forearmDegrees[i], NO_ITEM_RISE_DEGREES));
        }
    }

    private static float forearmDegrees(Pose pose, Armature armature, String side) {
        Matrix4f chest = OpenMatrix4f.exportToMojangMatrix(armature.getBoundTransformFor(pose, armature.searchJointByName("Chest")));
        Matrix4f hand = OpenMatrix4f.exportToMojangMatrix(armature.getBoundTransformFor(pose, armature.searchJointByName("Hand" + side)));
        Vector3f forearm = localTransform(armature, "Tool" + side).getTranslation(new Vector3f());
        chest.invert().transformDirection(hand.transformDirection(forearm)).normalize();
        return (float) Math.toDegrees(Math.acos(Mth.clamp(-forearm.y, -1F, 1F)));
    }

    private static float fade(float degrees, float end) {
        return 1F - Mth.clamp((degrees - FULL_FLEX_DEGREES) / (end - FULL_FLEX_DEGREES), 0F, 1F);
    }

    /** Bends the upper arm and the forearm. The forearm undoes the bend of the upper arm, which only changes its position, not its direction. */
    private void flexArm(Pose pose, Armature armature, String side, float amount, float itemRise) {
        ArmFlex upper = this.armFlexes.get("Arm" + side);
        Quaternionf upperBend = new Quaternionf().slerp(upper.rotation(), amount);
        Quaternionf fullForearmBend = this.armFlexes.get("Hand" + side).rotation();
        Quaternionf forearmBend = new Quaternionf().slerp(fullForearmBend, amount);

        JointTransform arm = pose.get("Arm" + side);
        arm.translation().add(upper.shift().copy().scale(amount));
        rotate(arm, new Quaternionf(), upperBend);
        rotate(pose.get("Hand" + side), undoParentBend(armature, "Hand" + side, upperBend), forearmBend);
        JointTransform tool = pose.get("Tool" + side);
        Quaternionf unwantedBend = new Quaternionf().slerp(fullForearmBend, amount - itemRise);
        rotate(tool, undoParentBend(armature, "Tool" + side, unwantedBend), new Quaternionf());
        // The offset brought the joint itself to the palm; pull it back so that the handle is there instead.
        Vector3f grip = tool.rotation().conjugate(new Quaternionf()).transform(new Vector3f(GRIP));
        tool.translation().add(new Vec3f(-grip.x, -grip.y, -grip.z));
    }

    /** Composes {@code before * animation * after}. EF reads quaternions as the inverse of what JOML does, hence the conjugates. */
    private static void rotate(JointTransform transform, Quaternionf before, Quaternionf after) {
        transform.rotation().conjugate().premul(before).mul(after).conjugate();
    }

    private static Quaternionf undoParentBend(Armature armature, String joint, Quaternionf parentBend) {
        Quaternionf local = localTransform(armature, joint).getUnnormalizedRotation(new Quaternionf());
        return new Quaternionf(local).conjugate().mul(new Quaternionf(parentBend).conjugate()).mul(local);
    }

    private static Matrix4f localTransform(Armature armature, String name) {
        Joint joint = armature.searchJointByName(name);
        return OpenMatrix4f.exportToMojangMatrix(joint.getLocalTransform());
    }
}
