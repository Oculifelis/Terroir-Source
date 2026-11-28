package dev.oculifelis.terroir;

import com.mojang.serialization.Codec;
import net.minecraft.resources.Identifier;

import java.util.Map;

/** The note weights a hive remembers from its earlier production cycles. Stored on the hive, nothing else is. */
public record HiveTally(Map<Identifier, Float> weights) {
    public static final HiveTally EMPTY = new HiveTally(Map.of());
    public static final Codec<HiveTally> CODEC = Codec.unboundedMap(Identifier.CODEC, Codec.FLOAT)
            .xmap(HiveTally::new, HiveTally::weights);
}
