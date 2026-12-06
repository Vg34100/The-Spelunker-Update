package net.vg.spelunkery.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.sounds.SoundSource;
import net.vg.spelunkery.registry.SpelunkeryItems;
import java.util.EnumSet;
import java.util.List;

/**
 * Magma vault grazer with ember-cracked wing cases. Hit it and it puffs a cloud of ash in your face.
 * Throw it coal or charcoal and it eats it, then after a while drops a long-burning Ember.
 */
public class CinderBeetle extends PathfinderMob {
    /** Coal it can hold at once. */
    private static final int MAX_MEALS = 4;
    /** Ticks to turn one piece of coal into an ember. */
    private static final int DIGEST_TIME = 600;
    private int meals;
    private int digestTime;

    public CinderBeetle(EntityType<? extends CinderBeetle> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0D).add(Attributes.MOVEMENT_SPEED, 0.15D).add(Attributes.ARMOR, 4.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.6D));
        this.goalSelector.addGoal(2, new EatCoalGoal());
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt) {
            level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.4D, this.getZ(), 25, 0.5D, 0.3D, 0.5D, 0.02D);
            level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.4D, this.getZ(), 6, 0.3D, 0.2D, 0.3D, 0.01D);
            if (source.getEntity() instanceof LivingEntity attacker && attacker.distanceToSqr(this) < 16.0D) {
                attacker.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40), this);
            }
        }
        return hurt;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SILVERFISH_AMBIENT;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.6F;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.FIRE_EXTINGUISH;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SILVERFISH_DEATH;
    }

    private static boolean isFood(ItemStack stack) {
        return stack.is(Items.COAL) || stack.is(Items.CHARCOAL);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel level) || this.meals <= 0) return;
        if (this.random.nextInt(8) == 0) {
            level.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.5D, this.getZ(), 1, 0.15D, 0.05D, 0.15D, 0.0D);
        }
        if (++this.digestTime >= DIGEST_TIME) {
            this.digestTime = 0;
            this.meals--;
            this.spawnAtLocation(level, new ItemStack(SpelunkeryItems.EMBER.get()));
            level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.3D, this.getZ(), 8, 0.2D, 0.1D, 0.2D, 0.02D);
            level.playSound(null, this.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.NEUTRAL, 0.5F, 1.4F);
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Meals", this.meals);
        output.putInt("DigestTime", this.digestTime);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.meals = input.getIntOr("Meals", 0);
        this.digestTime = input.getIntOr("DigestTime", 0);
    }

    /** Walks to thrown coal or charcoal and eats one piece at a time. */
    private final class EatCoalGoal extends Goal {
        private ItemEntity food;

        EatCoalGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (CinderBeetle.this.meals >= MAX_MEALS) return false;
            List<ItemEntity> items = CinderBeetle.this.level().getEntitiesOfClass(ItemEntity.class,
                    CinderBeetle.this.getBoundingBox().inflate(8.0D), item -> item.isAlive() && isFood(item.getItem()));
            ItemEntity nearest = null;
            for (ItemEntity item : items) {
                if (nearest == null || item.distanceToSqr(CinderBeetle.this) < nearest.distanceToSqr(CinderBeetle.this)) nearest = item;
            }
            this.food = nearest;
            return nearest != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.food.isAlive() && CinderBeetle.this.meals < MAX_MEALS;
        }

        @Override
        public void start() {
            CinderBeetle.this.getNavigation().moveTo(this.food, 1.3D);
        }

        @Override
        public void tick() {
            CinderBeetle.this.getLookControl().setLookAt(this.food);
            if (CinderBeetle.this.distanceToSqr(this.food) > 1.5D) {
                if (CinderBeetle.this.getNavigation().isDone() && !CinderBeetle.this.getNavigation().moveTo(this.food, 1.3D)) {
                    // no path to a loose item on open ground: walk straight at it
                    CinderBeetle.this.getMoveControl().setWantedPosition(this.food.getX(), this.food.getY(), this.food.getZ(), 1.3D);
                }
                return;
            }
            ItemStack stack = this.food.getItem();
            stack.shrink(1);
            if (stack.isEmpty()) this.food.discard();
            else this.food.setItem(stack);
            CinderBeetle.this.meals++;
            CinderBeetle.this.setPersistenceRequired();
            CinderBeetle.this.playSound(SoundEvents.GENERIC_EAT.value(), 0.6F, 0.8F);
            if (CinderBeetle.this.level() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.LAVA, CinderBeetle.this.getX(), CinderBeetle.this.getY() + 0.4D, CinderBeetle.this.getZ(), 3, 0.1D, 0.1D, 0.1D, 0.0D);
            }
        }
    }
}
