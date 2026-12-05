package net.vg.spelunkery.entity;

import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.vg.spelunkery.registry.SpelunkeryItems;
import org.jetbrains.annotations.Nullable;

/** A zombified miner lost deep underground, still wearing a miner's helmet and carrying a bronze pickaxe (prototype hostile). */
public class LostMiner extends Zombie {
    public LostMiner(EntityType<? extends LostMiner> type, Level level) {
        super(type, level);
        // equipped here too, because summoning with NBT skips finalizeSpawn; saved equipment overrides this on load
        this.populateDefaultEquipmentSlots(this.random, null);
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(SpelunkeryItems.MINERS_HELMET.get()));
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(SpelunkeryItems.BRONZE_PICKAXE.get()));
        this.setDropChance(EquipmentSlot.HEAD, 0.1F);
        this.setDropChance(EquipmentSlot.MAINHAND, 0.05F);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData groupData) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, groupData);
        this.setBaby(false);
        this.populateDefaultEquipmentSlots(level.getRandom(), difficulty);
        return data;
    }

    @Override
    protected boolean convertsInWater() {
        return false;
    }
}
