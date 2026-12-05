package net.vg.spelunkery.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumSet;

/**
 * A wall-climbing centipede of the dark. It hunts down torches and snuffs them out, and bites players
 * who stand in the dark, leaving them in Darkness for a moment (prototype hostile).
 */
public class Gloomcrawler extends Monster {
    private static final EntityDataAccessor<Boolean> CLIMBING = SynchedEntityData.defineId(Gloomcrawler.class, EntityDataSerializers.BOOLEAN);

    public Gloomcrawler(EntityType<? extends Gloomcrawler> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 14.0D).add(Attributes.MOVEMENT_SPEED, 0.28D).add(Attributes.ATTACK_DAMAGE, 3.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1D, true));
        this.goalSelector.addGoal(3, new SnuffTorchGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        // only hunts players standing in the dark
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                (target, level) -> target.getLightLevelDependentMagicValue() < 0.35F));
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WallClimberNavigation(this, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CLIMBING, false);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            this.entityData.set(CLIMBING, this.horizontalCollision);
        }
    }

    @Override
    public boolean onClimbable() {
        return this.entityData.get(CLIMBING);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80), this);
        }
        return hit;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SILVERFISH_AMBIENT;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.5F;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SILVERFISH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SILVERFISH_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.SPIDER_STEP, 0.12F, 1.4F);
    }

    /** Walks to a nearby torch and puts it out. */
    static class SnuffTorchGoal extends Goal {
        private final Gloomcrawler mob;
        private BlockPos torch;
        private int timeout;

        SnuffTorchGoal(Gloomcrawler mob) {
            this.mob = mob;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (this.mob.getTarget() != null || this.mob.getRandom().nextInt(20) != 0) {
                return false;
            }
            BlockPos origin = this.mob.blockPosition();
            BlockPos nearest = null;
            for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-10, -4, -10), origin.offset(10, 4, 10))) {
                if (isTorch(this.mob.level().getBlockState(pos)) && (nearest == null || pos.distSqr(origin) < nearest.distSqr(origin))) {
                    nearest = pos.immutable();
                }
            }
            this.torch = nearest;
            return nearest != null;
        }

        private static boolean isTorch(BlockState state) {
            return state.is(Blocks.TORCH) || state.is(Blocks.WALL_TORCH) || state.is(Blocks.SOUL_TORCH) || state.is(Blocks.SOUL_WALL_TORCH);
        }

        @Override
        public void start() {
            this.timeout = 400;
            this.mob.getNavigation().moveTo(this.torch.getX() + 0.5D, this.torch.getY(), this.torch.getZ() + 0.5D, 1.0D);
        }

        @Override
        public boolean canContinueToUse() {
            return this.torch != null && this.timeout > 0 && this.mob.getTarget() == null && isTorch(this.mob.level().getBlockState(this.torch));
        }

        @Override
        public void tick() {
            this.timeout--;
            if (this.mob.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(this.torch)) < 3.0D) {
                Level level = this.mob.level();
                // breaks it like a player would, so the torch drops
                level.destroyBlock(this.torch, true, this.mob);
                level.playSound(null, this.torch, SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 0.8F, 1.2F);
                if (level instanceof ServerLevel server) {
                    server.sendParticles(ParticleTypes.SMOKE, this.torch.getX() + 0.5D, this.torch.getY() + 0.6D, this.torch.getZ() + 0.5D, 12, 0.1D, 0.1D, 0.1D, 0.01D);
                }
                this.torch = null;
            } else if (this.mob.getNavigation().isDone()) {
                this.mob.getNavigation().moveTo(this.torch.getX() + 0.5D, this.torch.getY(), this.torch.getZ() + 0.5D, 1.0D);
            }
        }

        @Override
        public void stop() {
            this.torch = null;
        }
    }
}
