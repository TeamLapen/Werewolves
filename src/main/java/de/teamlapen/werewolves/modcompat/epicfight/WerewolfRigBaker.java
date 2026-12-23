package de.teamlapen.werewolves.modcompat.epicfight;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import de.teamlapen.werewolves.client.model.WerewolfBeastModel;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import yesman.epicfight.api.animation.Joint;
import yesman.epicfight.api.animation.Pose;
import yesman.epicfight.api.client.model.MeshPartDefinition;
import yesman.epicfight.api.client.model.SingleGroupVertexBuilder;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.client.model.transformer.VanillaModelTransformer;
import yesman.epicfight.api.model.Armature;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.api.utils.math.Vec2f;
import yesman.epicfight.api.utils.math.Vec3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Bakes the vanilla {@link ModelPart} beast model into an Epic Fight {@link SkinnedMesh}, one rigid joint per cube,
 * weighted to the standard biped armature. Instead of editing the armature, the biped joints are moved onto the
 * werewolf pivots at render time by {@link BeastRigPose}. Arms are baked straight like the biped's; their natural bend is
 * part of the pose, because it has to give way when an animation reaches out.
 */
public final class WerewolfRigBaker {

    public record BakedRig(SkinnedMesh mesh, BeastRigPose pose) {
    }

    private static final float PX = 1F / 16F;
    /** Model space y of the feet, in blocks. Vanilla humanoid layers put the feet at y=24px. */
    private static final float FEET_Y = 1.5F;
    /** Where a handle is held, px in the forearm part's space: past the end of the forearm box, between thumb and fingers. */
    private static final float PALM_Y_PX = 10.5F;
    /** Where the thigh box and the shank box of a leg meet, px in the thigh part's space. */
    private static final float KNEE_Y_PX = 4F;
    private static final float KNEE_Z_PX = 3F;
    /** Sideways offset of a limb pivot inside its part, px (the boxes are 4px wide, pivot at the outer-most column). */
    private static final float LIMB_X_PX = 2F;
    /** Height of the leg attachment above the hip pivot, px. */
    private static final float HIP_LEG_Y_PX = 9F;
    private static final float ANCHOR_TOLERANCE = 1e-3F;

    /** part -> joint that skins its cubes and those of its unmapped descendants. */
    private static final Map<String, String> JOINT_BY_PART = new HashMap<>();

    static {
        JOINT_BY_PART.put(WerewolfBeastModel.HIP, "Torso");
        JOINT_BY_PART.put(WerewolfBeastModel.BODY, "Chest");
        JOINT_BY_PART.put(WerewolfBeastModel.HEAD, "Head");
        JOINT_BY_PART.put(WerewolfBeastModel.ARM_RIGHT, "Arm_L");
        JOINT_BY_PART.put(WerewolfBeastModel.ARM_RIGHT_2, "Hand_L");
        JOINT_BY_PART.put(WerewolfBeastModel.ARM_LEFT, "Arm_R");
        JOINT_BY_PART.put(WerewolfBeastModel.ARM_LEFT_2, "Hand_R");
        JOINT_BY_PART.put(WerewolfBeastModel.LEG_RIGHT, "Thigh_L");
        JOINT_BY_PART.put(WerewolfBeastModel.LEG_RIGHT_2, "Leg_L");
        JOINT_BY_PART.put(WerewolfBeastModel.LEG_LEFT, "Thigh_R");
        JOINT_BY_PART.put(WerewolfBeastModel.LEG_LEFT_2, "Leg_R");
    }

    private record Anchor(String part, Vector3f px) {
    }

    /** joint name -> where the joint pivot should sit. Joints without an entry keep the biped local transform. */
    private static final Map<String, Anchor> ANCHORS = new HashMap<>();

    static {
        // Werewolves names left/right mirrored (armRight sits at +x, the anatomical left), so *Right parts feed *_L joints.
        ANCHORS.put("Root", new Anchor(WerewolfBeastModel.HIP, new Vector3f(0, HIP_LEG_Y_PX, 0)));
        ANCHORS.put("Chest", new Anchor(WerewolfBeastModel.HIP, new Vector3f()));
        ANCHORS.put("Head", new Anchor(WerewolfBeastModel.HEAD, new Vector3f()));
        ANCHORS.put("Shoulder_L", new Anchor(WerewolfBeastModel.BODY, new Vector3f()));
        ANCHORS.put("Shoulder_R", new Anchor(WerewolfBeastModel.BODY, new Vector3f()));
        ANCHORS.put("Arm_L", new Anchor(WerewolfBeastModel.ARM_RIGHT, new Vector3f(LIMB_X_PX, 0, 0)));
        ANCHORS.put("Hand_L", new Anchor(WerewolfBeastModel.ARM_RIGHT_2, new Vector3f()));
        ANCHORS.put("Tool_L", new Anchor(WerewolfBeastModel.ARM_RIGHT_2, new Vector3f(0, PALM_Y_PX, 0)));
        ANCHORS.put("Arm_R", new Anchor(WerewolfBeastModel.ARM_LEFT, new Vector3f(-LIMB_X_PX, 0, 0)));
        ANCHORS.put("Hand_R", new Anchor(WerewolfBeastModel.ARM_LEFT_2, new Vector3f()));
        ANCHORS.put("Tool_R", new Anchor(WerewolfBeastModel.ARM_LEFT_2, new Vector3f(0, PALM_Y_PX, 0)));
        ANCHORS.put("Thigh_L", new Anchor(WerewolfBeastModel.LEG_RIGHT, new Vector3f(LIMB_X_PX, 0, 0)));
        ANCHORS.put("Leg_L", new Anchor(WerewolfBeastModel.LEG_RIGHT, new Vector3f(LIMB_X_PX, KNEE_Y_PX, KNEE_Z_PX)));
        ANCHORS.put("Thigh_R", new Anchor(WerewolfBeastModel.LEG_LEFT, new Vector3f(-LIMB_X_PX, 0, 0)));
        ANCHORS.put("Leg_R", new Anchor(WerewolfBeastModel.LEG_LEFT, new Vector3f(-LIMB_X_PX, KNEE_Y_PX, KNEE_Z_PX)));
    }

    private WerewolfRigBaker() {
    }

    public static BakedRig bake(ModelPart root, Armature biped) {
        PoseStack poseStack = new PoseStack();
        poseStack.mulPose(Axis.YP.rotationDegrees(180));
        poseStack.mulPose(Axis.XP.rotationDegrees(180));
        poseStack.translate(0, -FEET_Y, 0);

        applyIdlePose(root);
        Map<String, Matrix4f> bentPartPose = partPoses(root, poseStack);
        straightenArms(root);
        Map<String, Matrix4f> partPose = partPoses(root, poseStack);

        Map<String, Vector3f> anchorPos = anchorPositions(partPose);
        Map<String, Vector3f> bentAnchorPos = anchorPositions(bentPartPose);
        Map<String, Vec3f> jointOffsets = new HashMap<>();
        Map<Integer, Vector3f> shift = new HashMap<>();
        Map<String, Integer> jointIds = new HashMap<>();
        Map<String, Quaternionf> jointRotations = new HashMap<>();
        walk(biped.rootJoint, new Matrix4f(), new Matrix4f(), anchorPos, jointOffsets, shift, jointIds, jointRotations);

        Map<String, BeastRigPose.ArmFlex> armFlexes = new HashMap<>();
        for (String joint : new String[]{"Arm_R", "Arm_L", "Hand_R", "Hand_L"}) {
            String part = ANCHORS.get(joint).part();
            Quaternionf toJoint = jointRotations.get(joint).conjugate(new Quaternionf());
            Quaternionf bend = rotation(bentPartPose.get(part)).mul(rotation(partPose.get(part)).conjugate());
            Vector3f pivotShift = toJoint.transform(new Vector3f(bentAnchorPos.get(joint)).sub(anchorPos.get(joint)));
            armFlexes.put(joint, new BeastRigPose.ArmFlex(
                    new Quaternionf(toJoint).mul(bend).mul(jointRotations.get(joint)),
                    new Vec3f(pivotShift.x, pivotShift.y, pivotShift.z)));
        }
        BeastRigPose rigPose = new BeastRigPose(jointOffsets, armFlexes);

        List<SingleGroupVertexBuilder> vertices = new ArrayList<>();
        root.visit(poseStack, (pose, path, index, cube) -> {
            if (isRendered(path)) {
                String joint = jointOf(path);
                Integer id = jointIds.get(joint);
                if (id == null) {
                    throw new IllegalStateException("Biped armature has no joint " + joint);
                }
                cube.compile(pose, new VertexCollector(vertices, id, shift.get(id)), 0, 0, -1);
            }
        });

        Map<MeshPartDefinition, IntList> indices = new HashMap<>();
        IntList list = new IntArrayList();
        indices.put(VanillaModelTransformer.VanillaMeshPartDefinition.of("werewolf"), list);
        for (int base = 0; base < vertices.size(); base += 4) {
            // Same triangulation as EF's PartTransformer.triangluatePolygon: every vertex reference is repeated 3 times.
            for (int corner : new int[]{0, 1, 3, 3, 1, 2}) {
                for (int i = 0; i < 3; i++) {
                    list.add(base + corner);
                }
            }
        }

        verify(biped, rigPose, bentAnchorPos);
        return new BakedRig(SingleGroupVertexBuilder.loadVertexInformation(vertices, indices), rigPose);
    }

    /** The layer root comes from PlayerModel.createMesh and also holds vanilla humanoid parts; only the body subtree is ever rendered. */
    private static boolean isRendered(String path) {
        return path.equals("/" + WerewolfBeastModel.BODY) || path.startsWith("/" + WerewolfBeastModel.BODY + "/");
    }

    /** Joint of the innermost mapped part on the path. */
    private static String jointOf(String path) {
        String[] parts = path.split("/");
        for (int i = parts.length - 1; i >= 0; i--) {
            String joint = JOINT_BY_PART.get(parts[i]);
            if (joint != null) {
                return joint;
            }
        }
        throw new IllegalStateException("Werewolf beast part has no Epic Fight joint: " + path);
    }

    private static Map<String, Matrix4f> partPoses(ModelPart root, PoseStack poseStack) {
        Map<String, Matrix4f> poses = new HashMap<>();
        root.visit(poseStack, (pose, path, index, cube) -> {
            if (isRendered(path)) {
                poses.putIfAbsent(path.substring(path.lastIndexOf('/') + 1), new Matrix4f(pose.pose()));
            }
        });
        return poses;
    }

    private static Map<String, Vector3f> anchorPositions(Map<String, Matrix4f> partPose) {
        Map<String, Vector3f> positions = new HashMap<>();
        ANCHORS.forEach((joint, a) -> {
            Matrix4f part = partPose.get(a.part());
            if (part == null) {
                throw new IllegalStateException("Anchor part '" + a.part() + "' of joint " + joint + " was not visited");
            }
            positions.put(joint, part.transformPosition(new Vector3f(a.px()).mul(PX)));
        });
        return positions;
    }

    private static Quaternionf rotation(Matrix4f matrix) {
        return matrix.getUnnormalizedRotation(new Quaternionf());
    }

    /**
     * Idle pose players actually see: the hip stays vertical like in WerewolfBeastModel.setupAnim, everything else keeps
     * its layer pose.
     */
    private static void applyIdlePose(ModelPart root) {
        ModelPart body = root.getChild(WerewolfBeastModel.BODY);
        body.getChild(WerewolfBeastModel.HIP).xRot = -body.xRot;
    }

    /** Lets both arms hang straight down like the biped's: the upper arm cancels the body lean, the forearm is reset. */
    private static void straightenArms(ModelPart root) {
        ModelPart body = root.getChild(WerewolfBeastModel.BODY);
        ModelPart armRight = body.getChild(WerewolfBeastModel.ARM_RIGHT);
        ModelPart armLeft = body.getChild(WerewolfBeastModel.ARM_LEFT);
        armRight.setRotation(-body.xRot, 0, 0);
        armLeft.setRotation(-body.xRot, 0, 0);
        armRight.getChild(WerewolfBeastModel.ARM_RIGHT_2).setRotation(0, 0, 0);
        armLeft.getChild(WerewolfBeastModel.ARM_LEFT_2).setRotation(0, 0, 0);
    }

    private static void walk(Joint joint, Matrix4f parentB, Matrix4f parentRig, Map<String, Vector3f> anchorPos,
                             Map<String, Vec3f> jointOffsets, Map<Integer, Vector3f> shift, Map<String, Integer> jointIds,
                             Map<String, Quaternionf> jointRotations) {
        Matrix4f local = OpenMatrix4f.exportToMojangMatrix(joint.getLocalTransform());
        Matrix4f bind = new Matrix4f(parentB).mul(local);
        Matrix4f rigLocal = new Matrix4f(local);
        Vector3f anchor = anchorPos.get(joint.getName());
        if (anchor != null) {
            Vector3f wanted = new Matrix4f(parentRig).invert().transformPosition(new Vector3f(anchor));
            Vector3f d = new Matrix3f(local).transpose().transform(wanted.sub(local.getTranslation(new Vector3f()), new Vector3f()));
            jointOffsets.put(joint.getName(), new Vec3f(d.x, d.y, d.z));
            rigLocal.setTranslation(wanted);
        }
        Matrix4f rig = new Matrix4f(parentRig).mul(rigLocal);
        shift.put(joint.getId(), bind.getTranslation(new Vector3f()).sub(rig.getTranslation(new Vector3f())));
        jointIds.put(joint.getName(), joint.getId());
        jointRotations.put(joint.getName(), rotation(rig));
        for (Joint sub : joint.getSubJoints()) {
            walk(sub, bind, rig, anchorPos, jointOffsets, shift, jointIds, jointRotations);
        }
    }

    /** Runs EF's own pose composition on the rest pose; proves the offset and arm bend math and the left/right mapping. */
    private static void verify(Armature biped, BeastRigPose rigPose, Map<String, Vector3f> anchorPos) {
        Pose pose = new Pose();
        rigPose.applyTo(pose, biped);
        OpenMatrix4f[] rest = biped.getPoseAsTransformMatrix(pose, false);
        anchorPos.forEach((name, want) -> {
            Vector3f held = name.startsWith("Tool") ? new Vector3f(BeastRigPose.GRIP) : new Vector3f();
            Vector3f got = OpenMatrix4f.exportToMojangMatrix(rest[biped.searchJointByName(name).getId()]).transformPosition(held);
            if (got.distance(want) > ANCHOR_TOLERANCE) {
                throw new IllegalStateException("Joint " + name + " lands at " + got + " instead of " + want);
            }
        });
        for (String joint : new String[]{"Arm", "Hand", "Tool", "Thigh", "Leg"}) {
            if (anchorPos.get(joint + "_R").x <= 0 || anchorPos.get(joint + "_L").x >= 0) {
                throw new IllegalStateException("Left/right mapping of " + joint + " is mirrored");
            }
        }
    }

    /** Turns the vertices of a cube into mesh vertices that follow a single joint. */
    private record VertexCollector(List<SingleGroupVertexBuilder> vertices, int jointId, Vector3f shift) implements VertexConsumer {
        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            this.vertices.add(new SingleGroupVertexBuilder()
                    .setPosition(new Vec3f(x + this.shift.x, y + this.shift.y, z + this.shift.z))
                    .setEffectiveJointIDs(new Vec3f(this.jointId, 0, 0))
                    .setEffectiveJointWeights(new Vec3f(1, 0, 0))
                    .setEffectiveJointNumber(1));
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            this.vertices.getLast().setTextureCoordinate(new Vec2f(u, v));
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            this.vertices.getLast().setNormal(new Vec3f(x, y, z));
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }
    }
}
