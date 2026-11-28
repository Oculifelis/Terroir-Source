package dev.oculifelis.terroir.compat;

import com.accbdd.complicated_bees.block.entity.BaseBeeHousing;
import com.mojang.serialization.Codec;
import dev.oculifelis.terroir.Notes;
import dev.oculifelis.terroir.Sampler;
import dev.oculifelis.terroir.Terroir;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.List;
import java.util.Optional;

/** Transfers only the remembered top shares. Looking at a hive never samples or changes it. */
public final class HiveReadout {
    private static final String KEY = "terroir:tasting";
    private static final Codec<List<Notes.Share>> SHARES = Notes.Share.CODEC.listOf(0, 3);

    private HiveReadout() {}

    public static void write(BlockEntity entity, CompoundTag data) {
        if (entity instanceof BaseBeeHousing hive) {
            var shares = hive.getExistingData(Terroir.HIVE_TALLY)
                    .map(tally -> Sampler.strongest(tally.weights())).orElseGet(List::of);
            data.store(KEY, SHARES, shares);
        }
    }

    public static Optional<List<Notes.Share>> read(CompoundTag data) {
        return data.read(KEY, SHARES);
    }
}
