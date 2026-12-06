package net.vg.spelunkery.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * A soft, glowing-eyed moth that flutters through caves like a bat but never roosts.
 * It is drawn to light: when a torch, lantern or other bright block is nearby it flies over and circles it (prototype).
 */
public class LumenMoth extends Bat {
    private static final int SEARCH_RADIUS = 8;
    private @Nullable BlockPos light;

    public LumenMoth(EntityType<? extends LumenMoth> type, Level level) {
        super(type, level);
    }

    @Override
    public boolean isResting() {
        return false;
    }

    @Override
    public @Nullable SoundEvent getAmbientSound() {
        return null;
    }

    private static boolean isBright(BlockState state) {
        return state.getLightEmission() >= 12 && state.getFluidState().isEmpty();
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel level = (ServerLevel) this.level();
        if ((this.tickCount + this.getId()) % 40 == 0) {
            if (this.light == null || !isBright(level.getBlockState(this.light))) {
                this.light = findLight(level);
            }
        }
        if (this.light == null) {
            return;
        }
        // circle the light, bobbing a little, each moth on its own phase
        double angle = (this.tickCount + this.getId() * 37) * 0.09D;
        Vec3 target = Vec3.atCenterOf(this.light).add(Math.cos(angle) * 1.4D, 0.7D + Math.sin(angle * 0.7D) * 0.35D, Math.sin(angle) * 1.4D);
        Vec3 to = target.subtract(this.position());
        Vec3 movement = this.getDeltaMovement();
        Vec3 steered = movement.add(to.x * 0.08D - movement.x * 0.25D, to.y * 0.08D - movement.y * 0.25D, to.z * 0.08D - movement.z * 0.25D);
        this.setDeltaMovement(steered);
        this.setYRot((float) (Mth.atan2(steered.z, steered.x) * Mth.RAD_TO_DEG) - 90.0F);
    }

    private @Nullable BlockPos findLight(ServerLevel level) {
        BlockPos origin = this.blockPosition();
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-SEARCH_RADIUS, -SEARCH_RADIUS, -SEARCH_RADIUS), origin.offset(SEARCH_RADIUS, SEARCH_RADIUS, SEARCH_RADIUS))) {
            if (isBright(level.getBlockState(pos))) {
                double dist = pos.distSqr(origin);
                if (dist < bestDist) {
                    bestDist = dist;
                    best = pos.immutable();
                }
            }
        }
        return best;
    }
}
