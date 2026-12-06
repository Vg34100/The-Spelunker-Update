package net.vg.spelunkery.entity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;

import net.vg.spelunkery.registry.SpelunkeryItems;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.gameevent.GameEvent;
import java.util.EnumSet;
import java.util.List;

/** Pale, blind cave salamander living in the pools of the marble caves. Peaceful, and can be caught in a water bucket like an axolotl (prototype). */
public class CaveOlm extends WaterAnimal implements Bucketable {
    private static final EntityDataAccessor<Boolean> FROM_BUCKET = SynchedEntityData.defineId(CaveOlm.class, EntityDataSerializers.BOOLEAN);

    /** Light level the olm will not stay in. */
    private static final int BRIGHT = 7;
    /** How far the olm feels a hostile mob moving. */
    private static final double SENSE_RANGE = 16.0D;
    private int senseCooldown;

    public CaveOlm(EntityType<? extends CaveOlm> type, Level level) {
        super(type, level);
        this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.1F, 0.5F, false);
        this.lookControl = new SmoothSwimmingLookControl(this, 10);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 8.0D).add(Attributes.MOVEMENT_SPEED, 0.6D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FleeLightGoal());
        this.goalSelector.addGoal(1, new RandomSwimmingGoal(this, 1.0D, 20) {
            @Override
            protected Vec3 getPosition() {
                // wander, but never into a lit spot
                Vec3 pos = super.getPosition();
                return pos != null && lightAt(BlockPos.containing(pos)) >= BRIGHT ? null : pos;
            }
        });
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WaterBoundPathNavigation(this, level);
    }

    @Override
    public void travel(Vec3 input) {
        if (this.isControlledByLocalInstance() && this.isInWater()) {
            this.moveRelative(this.getSpeed(), input);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9D));
        } else {
            super.travel(input);
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.AXOLOTL_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.AXOLOTL_DEATH;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FROM_BUCKET, false);
    }

    @Override
    public boolean fromBucket() {
        return this.entityData.get(FROM_BUCKET);
    }

    @Override
    public void setFromBucket(boolean fromBucket) {
        this.entityData.set(FROM_BUCKET, fromBucket);
    }

    @Override
    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence() || this.fromBucket();
    }

    @Override
    public boolean removeWhenFarAway(double distSqr) {
        return !this.fromBucket() && !this.hasCustomName();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("FromBucket", this.fromBucket());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag input) {
        super.readAdditionalSaveData(input);
        this.setFromBucket((input.contains("FromBucket") ? input.getBoolean("FromBucket") : false));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        return Bucketable.bucketMobPickup(player, hand, this).orElse(super.mobInteract(player, hand));
    }

    @Override
    public void saveToBucketTag(ItemStack bucket) {
        Bucketable.saveDefaultDataToBucketTag(this, bucket);
    }

    @Override
    public void loadFromBucketTag(CompoundTag tag) {
        Bucketable.loadDefaultDataFromBucketTag(this, tag);
    }

    @Override
    public ItemStack getBucketItemStack() {
        return new ItemStack(SpelunkeryItems.CAVE_OLM_BUCKET.get());
    }

    @Override
    public SoundEvent getPickupSound() {
        return SoundEvents.BUCKET_FILL_AXOLOTL;
    }

    private int lightAt(BlockPos pos) {
        return this.level().getMaxLocalRawBrightness(pos);
    }

    /** Its own swimming never sets off sculk; only its alarm does. */
    @Override
    public boolean dampensVibrations() {
        return true;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level) || !this.isInWater()) return;
        if (this.senseCooldown > 0) {
            this.senseCooldown--;
            return;
        }
        if (this.tickCount % 5 != 0) return;
        List<Mob> moving = level.getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(SENSE_RANGE),
                m -> m instanceof Enemy && m.isAlive() && m.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4D);
        if (moving.isEmpty()) return;
        Mob nearest = moving.get(0);
        for (Mob m : moving) if (m.distanceToSqr(this) < nearest.distanceToSqr(this)) nearest = m;
        this.twitch(level, nearest);
        this.senseCooldown = 40;
    }

    /** Senses a hostile moving nearby: jolts toward it, bubbles, and sends a vibration a sculk sensor can pick up. */
    private void twitch(ServerLevel level, Mob mob) {
        Vec3 dir = mob.position().subtract(this.position()).normalize();
        this.setYRot((float) (Math.atan2(dir.z, dir.x) * (180D / Math.PI)) - 90.0F);
        this.yBodyRot = this.getYRot();
        this.setDeltaMovement(this.getDeltaMovement().add(dir.x * 0.15D, 0.05D, dir.z * 0.15D));
        level.sendParticles(ParticleTypes.BUBBLE, this.getX(), this.getY() + 0.2D, this.getZ(), 12, 0.3D, 0.15D, 0.3D, 0.05D);
        level.sendParticles(ParticleTypes.BUBBLE_POP, this.getX(), this.getY() + 0.3D, this.getZ(), 6, 0.3D, 0.1D, 0.3D, 0.02D);
        level.playSound(null, this.blockPosition(), SoundEvents.AXOLOTL_SPLASH, SoundSource.NEUTRAL, 0.6F, 1.6F);
        // no source entity, so this is not muted by dampensVibrations()
        level.gameEvent(null, GameEvent.SPLASH, this.position());
    }

    /** Swims to the darkest nearby water when standing in light. */
    private final class FleeLightGoal extends Goal {
        private Vec3 target;

        FleeLightGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (CaveOlm.this.random.nextInt(5) != 0) return false;
            int here = lightAt(CaveOlm.this.blockPosition());
            if (here < BRIGHT) return false;
            this.target = this.findDark(here);
            return this.target != null;
        }

        private Vec3 findDark(int here) {
            BlockPos origin = CaveOlm.this.blockPosition();
            BlockPos best = null;
            int bestLight = here - 2;
            for (BlockPos p : BlockPos.betweenClosed(origin.offset(-10, -3, -10), origin.offset(10, 3, 10))) {
                if (!CaveOlm.this.level().getFluidState(p).is(FluidTags.WATER)) continue;
                int l = lightAt(p);
                // darker wins; on a tie, the closer spot
                if (l < bestLight || (l == bestLight && best != null && p.distSqr(origin) < best.distSqr(origin))) {
                    bestLight = l;
                    best = p.immutable();
                }
            }
            return best == null ? null : Vec3.atCenterOf(best);
        }

        private boolean pathed;

        @Override
        public void start() {
            this.pathed = CaveOlm.this.getNavigation().moveTo(this.target.x, this.target.y, this.target.z, 1.8D);
        }

        @Override
        public boolean canContinueToUse() {
            return this.pathed && !CaveOlm.this.getNavigation().isDone();
        }
    }
}
