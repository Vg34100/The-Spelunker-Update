package net.vg.spelunkery.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.vg.spelunkery.Spelunkery;

public final class SpelunkerySounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Spelunkery.MOD_ID, Registries.SOUND_EVENT);

    public static final RegistrySupplier<SoundEvent> FUNGAL_GROTTOS_ADDITIONS = sound("ambient.fungal_grottos.additions");
    public static final RegistrySupplier<SoundEvent> MAGMA_VAULTS_ADDITIONS = sound("ambient.magma_vaults.additions");
    public static final RegistrySupplier<SoundEvent> CRYSTAL_CAVERNS_ADDITIONS = sound("ambient.crystal_caverns.additions");
    public static final RegistrySupplier<SoundEvent> MARBLE_CAVES_ADDITIONS = sound("ambient.marble_caves.additions");
    public static final RegistrySupplier<SoundEvent> TORCH_LAUNCHER_SHOOT = sound("item.torch_launcher.shoot");
    public static final RegistrySupplier<SoundEvent> GLOWCAP_SNAIL_AMBIENT = sound("entity.glowcap_snail.ambient");
    public static final RegistrySupplier<SoundEvent> GLOWCAP_SNAIL_HURT = sound("entity.glowcap_snail.hurt");
    public static final RegistrySupplier<SoundEvent> GLOWCAP_SNAIL_DEATH = sound("entity.glowcap_snail.death");
    public static final RegistrySupplier<SoundEvent> FOUNDRY_POUR = sound("block.foundry.pour");
    public static final RegistrySupplier<SoundEvent> FOUNDRY_CLINK = sound("block.foundry.clink");
    public static final RegistrySupplier<SoundEvent> FOUNDRY_BUBBLE = sound("block.foundry.bubble");
    public static final RegistrySupplier<SoundEvent> CRUCIBLE_FILL = sound("block.crucible.fill");
    public static final RegistrySupplier<SoundEvent> CRUCIBLE_EMBER = sound("block.crucible.ember");
    public static final RegistrySupplier<SoundEvent> GEM_CLUSTER_RING = sound("block.gem_cluster.ring");
    public static final RegistrySupplier<SoundEvent> PROSPECTOR_LENS_SCAN = sound("item.prospector_lens.scan");
    public static final RegistrySupplier<SoundEvent> MINERS_HELMET_LAMP = sound("item.miners_helmet.lamp");

    private SpelunkerySounds() {
    }

    private static RegistrySupplier<SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(Spelunkery.id(name)));
    }

    public static void init() {
        SOUNDS.register();
    }
}
