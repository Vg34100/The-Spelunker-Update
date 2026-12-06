package net.vg.spelunkery.entity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Crystal cavern crab with crystals growing on its back. It sits still like a cluster, then scuttles off sideways
 * when a player gets close; the model is built side-on so walking forward reads as a sideways scuttle (prototype).
 */
public class PrismCrab extends PathfinderMob {
    public PrismCrab(EntityType<? extends PrismCrab> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 8.0D).add(Attributes.MOVEMENT_SPEED, 0.12D).add(Attributes.ARMOR, 6.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 2.5D));
        this.goalSelector.addGoal(2, new ScuttleAwayGoal(this));
        // rarely wanders: it mostly holds still among the crystals
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 1.0D, 0.0005F));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.AMETHYST_BLOCK_CHIME;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 240;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.AMETHYST_BLOCK_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.AMETHYST_BLOCK_BREAK;
    }

    /** Runs straight away from a nearby survival player, a few blocks at a time. */
    static class ScuttleAwayGoal extends Goal {
        private final PrismCrab crab;
        private Player player;

        ScuttleAwayGoal(PrismCrab crab) {
            this.crab = crab;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            this.player = this.crab.level().getNearestPlayer(this.crab.getX(), this.crab.getY(), this.crab.getZ(), 5.0D,
                    entity -> EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity));
            return this.player != null;
        }

        @Override
        public void start() {
            Vec3 away = this.crab.position().subtract(this.player.position()).multiply(1.0D, 0.0D, 1.0D);
            if (away.lengthSqr() < 1.0E-4D) {
                away = new Vec3(1.0D, 0.0D, 0.0D);
            }
            Vec3 target = this.crab.position().add(away.normalize().scale(6.0D));
            this.crab.getNavigation().moveTo(target.x, target.y, target.z, 2.4D);
        }

        @Override
        public boolean canContinueToUse() {
            return !this.crab.getNavigation().isDone();
        }
    }
}
