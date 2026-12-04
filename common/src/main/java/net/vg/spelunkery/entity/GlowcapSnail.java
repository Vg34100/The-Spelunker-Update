package net.vg.spelunkery.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.vg.spelunkery.registry.SpelunkeryItems;
import net.vg.spelunkery.registry.SpelunkerySounds;
import org.jspecify.annotations.Nullable;

/**
 * A slow fungal-grotto snail whose shell is a glowing glowcap (prototype).
 * Spawns as one of four shell variants, and every few minutes leaves a glob of glow mucus behind, like a chicken lays eggs.
 */
public class GlowcapSnail extends PathfinderMob {
    public static final int CLASSIC = 0, TIDY = 1, COILED = 2, PEBBLE = 3;
    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(GlowcapSnail.class, EntityDataSerializers.INT);
    private static final float[][] SIZES = {{0.5F, 0.55F}, {0.4F, 0.45F}, {0.4F, 0.6F}, {0.3F, 0.35F}};
    private int mucusTime;

    public GlowcapSnail(EntityType<? extends GlowcapSnail> type, Level level) {
        super(type, level);
        this.mucusTime = this.random.nextInt(6000) + 6000;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.07D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VARIANT, TIDY);
    }

    public int getVariant() {
        return this.entityData.get(VARIANT);
    }

    public void setVariant(int variant) {
        this.entityData.set(VARIANT, Math.floorMod(variant, 4));
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        if (VARIANT.equals(accessor)) {
            this.refreshDimensions();
        }
        super.onSyncedDataUpdated(accessor);
    }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        float[] size = SIZES[Math.floorMod(this.getVariant(), 4)];
        return EntityDimensions.scalable(size[0], size[1]);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData groupData) {
        // the big classic shell is the rare one; the other three are equally common
        int roll = level.getRandom().nextInt(10);
        this.setVariant(roll == 0 ? CLASSIC : 1 + roll % 3);
        return super.finalizeSpawn(level, difficulty, reason, groupData);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Variant", this.getVariant());
        output.putInt("MucusTime", this.mucusTime);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setVariant(input.getIntOr("Variant", TIDY));
        this.mucusTime = input.getIntOr("MucusTime", this.mucusTime);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level() instanceof ServerLevel serverLevel && this.isAlive() && --this.mucusTime <= 0) {
            this.playSound(SpelunkerySounds.GLOWCAP_SNAIL_AMBIENT.get(), 1.0F, 1.2F);
            this.spawnAtLocation(serverLevel, SpelunkeryItems.GLOW_MUCUS.get());
            this.mucusTime = this.random.nextInt(6000) + 6000;
        }
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 5.0F));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }

    @Override
    public int getAmbientSoundInterval() {
        return 200;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SpelunkerySounds.GLOWCAP_SNAIL_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SpelunkerySounds.GLOWCAP_SNAIL_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SpelunkerySounds.GLOWCAP_SNAIL_DEATH.get();
    }
}
