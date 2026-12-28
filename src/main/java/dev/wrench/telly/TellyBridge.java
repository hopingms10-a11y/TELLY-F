package dev.wrench.telly;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Telly bridge: hold W, the module sprint-jumps, and while airborne it places the block under
 * the predicted feet position. Rotation is silent (packet-only), so the camera and movement
 * direction are untouched. START tick sets rotation (sent by the mixin during the player tick),
 * END tick places once the sent rotation is within tolerance.
 */
public final class TellyBridge {
    private record Plan(BlockPos support, Direction face, Vec3 hit, float yaw, float pitch) {}

    private Plan plan;
    private int airTicks;

    public void startTick(Minecraft mc) {
        plan = null;
        LocalPlayer p = mc.player;
        if (!usable(mc, p)) { release(mc); return; }

        if (!mc.options.keyUp.isDown()) { release(mc); return; }
        mc.options.keySprint.setDown(true);

        if (p.onGround()) {
            airTicks = 0;
            SilentRotation.clear();
            mc.options.keyJump.setDown(true);
            return;
        }
        mc.options.keyJump.setDown(false);
        airTicks++;
        if (airTicks <= TellyConfig.airDelayTicks) { SilentRotation.clear(); return; }
        if (!(p.getMainHandItem().getItem() instanceof BlockItem)) { SilentRotation.clear(); return; }

        plan = findPlan(mc, p);
        if (plan == null) { SilentRotation.clear(); return; }

        float curYaw = SilentRotation.active() ? SilentRotation.yaw() : p.getYRot();
        float curPitch = SilentRotation.active() ? SilentRotation.pitch() : p.getXRot();
        float yaw = RotationMath.approach(curYaw, plan.yaw(), TellyConfig.rotationSpeed);
        float pitch = RotationMath.approach(curPitch, plan.pitch(), TellyConfig.rotationSpeed);
        SilentRotation.set(yaw, Math.max(-90.0f, Math.min(90.0f, pitch)));
    }

    public void endTick(Minecraft mc) {
        LocalPlayer p = mc.player;
        Plan pl = plan;
        plan = null;
        if (pl == null || !usable(mc, p) || mc.gameMode == null || !SilentRotation.active()) return;
        if (!(p.getMainHandItem().getItem() instanceof BlockItem)) return;

        float yawErr = Math.abs(RotationMath.wrapDegrees(pl.yaw() - SilentRotation.yaw()));
        float pitchErr = Math.abs(pl.pitch() - SilentRotation.pitch());
        if (yawErr > TellyConfig.tolerance || pitchErr > TellyConfig.tolerance) return;

        BlockHitResult hit = new BlockHitResult(pl.hit(), pl.face(), pl.support(), false);
        InteractionResult r = mc.gameMode.useItemOn(p, InteractionHand.MAIN_HAND, hit);
        if (r.consumesAction()) p.swing(InteractionHand.MAIN_HAND);
    }

    public void release(Minecraft mc) {
        plan = null;
        airTicks = 0;
        SilentRotation.clear();
        if (mc != null && mc.options != null) {
            mc.options.keyJump.setDown(false);
            mc.options.keySprint.setDown(false);
        }
    }

    private static boolean usable(Minecraft mc, LocalPlayer p) {
        return TellyConfig.enabled && p != null && mc.level != null && mc.screen == null && !p.isSpectator();
    }

    private static Plan findPlan(Minecraft mc, LocalPlayer p) {
        Vec3 next = p.position().add(p.getDeltaMovement());
        if (!RotationMath.isFinite(next.x, next.y, next.z)) return null;
        BlockPos target = BlockPos.containing(next).below();
        if (!mc.level.getBlockState(target).canBeReplaced()) return null;

        Vec3 eye = p.getEyePosition();
        Plan best = null;
        double bestDist = Double.MAX_VALUE;
        for (Direction d : Direction.values()) {
            if (d == Direction.UP) continue;
            BlockPos n = target.relative(d);
            BlockState s = mc.level.getBlockState(n);
            if (s.isAir() || s.canBeReplaced()) continue;
            Direction face = d.getOpposite();
            Vec3 hit = new Vec3(
                n.getX() + 0.5 + 0.5 * face.getStepX(),
                n.getY() + 0.5 + 0.5 * face.getStepY(),
                n.getZ() + 0.5 + 0.5 * face.getStepZ());
            double dx = hit.x - eye.x, dy = hit.y - eye.y, dz = hit.z - eye.z;
            double dist = dx * dx + dy * dy + dz * dz;
            if (dist > 4.5 * 4.5 || dist >= bestDist) continue;
            bestDist = dist;
            best = new Plan(n, face, hit, RotationMath.yawTo(dx, dz), RotationMath.pitchTo(dx, dy, dz));
        }
        return best;
    }
}
