package net.vg.spelunkery.item;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.AnimalArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.vg.spelunkery.Spelunkery;

/** Horse armor that borrows a vanilla body-armor value and points at the mod's own texture. */
public class SpelunkeryHorseArmorItem extends AnimalArmorItem {
    private final ResourceLocation texture;

    private SpelunkeryHorseArmorItem(Holder<ArmorMaterial> base, String metal, Item.Properties properties) {
        super(base, AnimalArmorItem.BodyType.EQUESTRIAN, false, properties.stacksTo(1));
        this.texture = ResourceLocation.fromNamespaceAndPath(Spelunkery.MOD_ID, "textures/entity/equipment/horse_body/" + metal + ".png");
    }

    /** protection 5 borrows iron's body value, 7 borrows gold's. */
    public static Item create(String metal, int protection, Item.Properties properties) {
        return new SpelunkeryHorseArmorItem(protection >= 7 ? ArmorMaterials.GOLD : ArmorMaterials.IRON, metal, properties);
    }

    @Override
    public ResourceLocation getTexture() {
        return texture;
    }
}
