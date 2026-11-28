package dev.oculifelis.terroir;

import com.mojang.serialization.Codec;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;

final class PackRegistries {
    static final Codec<HolderSet<Block>> BLOCKS = RegistryCodecs.homogeneousList(Registries.BLOCK);

    private PackRegistries() {}

    static void register(IEventBus bus) {
        bus.addListener((DataPackRegistryEvent.NewRegistry event) -> {
            event.dataPackRegistry(Terroir.NOTES, Note.CODEC, Note.CODEC);
            event.dataPackRegistry(Terroir.SAMPLING, Sampling.CODEC);
        });
    }
}
