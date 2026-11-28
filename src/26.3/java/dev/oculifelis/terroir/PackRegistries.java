package dev.oculifelis.terroir;

import com.mojang.serialization.Codec;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.NewDatapackRegistryEvent;

final class PackRegistries {
    static final Codec<HolderSet<Block>> BLOCKS = RegistryCodecs.holderSet(Registries.BLOCK);

    private PackRegistries() {}

    static void register(IEventBus bus) {
        bus.addListener((NewDatapackRegistryEvent event) -> {
            event.worldRegistry(Terroir.NOTES, Note.CODEC, Note.CODEC);
            event.worldRegistry(Terroir.SAMPLING, Sampling.CODEC);
        });
    }
}
