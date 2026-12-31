package net.vg.spelunkery.item;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.HorseArmorItem;
import net.minecraft.world.item.Item;
import net.vg.spelunkery.Spelunkery;

/** Horse armor with the mod's own texture. */
public class SpelunkeryHorseArmorItem extends HorseArmorItem {
    private final ResourceLocation texture;

    private SpelunkeryHorseArmorItem(int protection, String metal, Item.Properties properties) {
        super(protection, metal, properties.stacksTo(1));
        this.texture = new ResourceLocation(Spelunkery.MOD_ID, "textures/entity/equipment/horse_body/" + metal + ".png");
    }

    public static Item create(String metal, int protection, Item.Properties properties) {
        return new SpelunkeryHorseArmorItem(protection, metal, properties);
    }

    @Override
    public ResourceLocation getTexture() {
        return texture;
    }
}
