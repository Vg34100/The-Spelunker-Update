package net.vg.spelunkery.entity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** A soft, glowing-eyed moth that flutters through caves like a bat but never roosts (prototype). */
public class LumenMoth extends Bat {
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
}
