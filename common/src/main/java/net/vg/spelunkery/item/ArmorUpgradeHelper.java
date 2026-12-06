package net.vg.spelunkery.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemLore;
import net.vg.spelunkery.Spelunkery;

public final class ArmorUpgradeHelper {
    public static final int ENCHANTABILITY_BONUS = 8;
    private static final String UPGRADE_KEY = "spelunkery_armor_upgrade";
    private static final Identifier NICKEL_TOUGHNESS_ID = Spelunkery.id("nickel_plating_toughness");
    private static final Identifier ROSE_GOLD_LUCK_ID = Spelunkery.id("rose_gold_filigree_luck");

    private ArmorUpgradeHelper() {
    }

    public static boolean isUpgradeableArmor(ItemStack stack) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null) return false;
        EquipmentSlot slot = equippable.slot();
        return slot == EquipmentSlot.HEAD || slot == EquipmentSlot.CHEST || slot == EquipmentSlot.LEGS || slot == EquipmentSlot.FEET;
    }

    public static ArmorUpgrade getUpgrade(ItemStack stack) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        if (customData.isEmpty()) {
            return null;
        }

        CompoundTag tag = customData.copyTag();
        return tag.getString(UPGRADE_KEY).map(ArmorUpgrade::byId).orElse(null);
    }

    public static boolean hasUpgrade(ItemStack stack, ArmorUpgrade upgrade) {
        return getUpgrade(stack) == upgrade;
    }

    public static ItemStack applyUpgrade(ItemStack original, ArmorUpgrade upgrade) {
        ItemStack result = original.copy();

        CustomData.update(DataComponents.CUSTOM_DATA, result, tag -> tag.putString(UPGRADE_KEY, upgrade.id()));
        if (isUpgradeableArmor(result) && isIronArmor(result)) {
            result.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(java.util.List.of((float) upgrade.modelData()), java.util.List.of(), java.util.List.of(), java.util.List.of()));
            Equippable worn = result.get(DataComponents.EQUIPPABLE);
            if (worn != null) {
                // Worn look follows the upgrade: assets/spelunkery/equipment/<upgrade>_iron.json
                result.set(DataComponents.EQUIPPABLE, Equippable.builder(worn.slot()).setEquipSound(worn.equipSound())
                        .setAsset(net.minecraft.resources.ResourceKey.create(net.minecraft.world.item.equipment.EquipmentAssets.ROOT_ID, Spelunkery.id(upgrade.equipmentAsset())))
                        .build());
            }
        }

        result.set(DataComponents.LORE, new ItemLore(java.util.List.of(
                Component.literal("Equipped: " + upgrade.title()).withStyle(ChatFormatting.GRAY),
                Component.literal(upgrade.effectText()).withStyle(ChatFormatting.BLUE)
        )));

        if (upgrade == ArmorUpgrade.NICKEL) {
            applyNickelDurability(result, original);
            result.set(DataComponents.ATTRIBUTE_MODIFIERS, buildAttributeModifiers(result, Attributes.ARMOR_TOUGHNESS, NICKEL_TOUGHNESS_ID, 1.0D));
        } else if (upgrade == ArmorUpgrade.ROSE_GOLD) {
            result.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
            // filigree makes the piece take enchantments better
            net.minecraft.world.item.enchantment.Enchantable enchantable = result.get(DataComponents.ENCHANTABLE);
            result.set(DataComponents.ENCHANTABLE, new net.minecraft.world.item.enchantment.Enchantable((enchantable == null ? 0 : enchantable.value()) + ENCHANTABILITY_BONUS));
        }

        return result;
    }

    public static void updateEquippedArmorEffects(Player player) {
        if (player.hasEffect(MobEffects.WITHER) && countPieces(player, ArmorUpgrade.SILVER) > 0) {
            player.removeEffect(MobEffects.WITHER);
        }
    }

    public static int countPieces(Player player, ArmorUpgrade upgrade) {
        int count = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (hasUpgrade(player.getItemBySlot(slot), upgrade)) {
                count++;
            }
        }
        return count;
    }

    private static ItemAttributeModifiers buildAttributeModifiers(ItemStack stack, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> extraAttribute, Identifier extraId, double amount) {
        ItemAttributeModifiers defaults = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        for (ItemAttributeModifiers.Entry entry : defaults.modifiers()) {
            builder.add(entry.attribute(), entry.modifier(), entry.slot());
        }
        builder.add(extraAttribute, new AttributeModifier(extraId, amount, Operation.ADD_VALUE), getSlotGroup(stack));
        return builder.build();
    }

    private static void applyNickelDurability(ItemStack result, ItemStack original) {
        int oldMaxDamage = original.getMaxDamage();
        if (oldMaxDamage <= 0) {
            return;
        }

        int newMaxDamage = (int) Math.ceil(oldMaxDamage * 1.2D);
        int oldDamage = original.getDamageValue();
        double remainingRatio = (oldMaxDamage - oldDamage) / (double) oldMaxDamage;
        int newDamage = Math.max(0, newMaxDamage - (int) Math.round(newMaxDamage * remainingRatio));

        result.set(DataComponents.MAX_DAMAGE, newMaxDamage);
        result.set(DataComponents.DAMAGE, Math.min(newDamage, newMaxDamage - 1));
    }

    private static boolean isIronArmor(ItemStack stack) {
        return stack.is(Items.IRON_HELMET)
                || stack.is(Items.IRON_CHESTPLATE)
                || stack.is(Items.IRON_LEGGINGS)
                || stack.is(Items.IRON_BOOTS);
    }

    private static EquipmentSlotGroup getSlotGroup(ItemStack stack) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable != null) {
            return EquipmentSlotGroup.bySlot(equippable.slot());
        }
        return EquipmentSlotGroup.ARMOR;
    }
}
