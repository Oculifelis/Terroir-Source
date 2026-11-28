package dev.oculifelis.terroir;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * How a hive tastes its surroundings once per production cycle: how many blocks, how far out, how far up and down,
 * and how much of its earlier tasting it keeps (memory 0 forgets every cycle, 0.95 changes very slowly).
 */
public record Sampling(int samples, int radius, int height, float memory) {
    public static final Sampling DEFAULT = new Sampling(8, 4, 2, 0.75f);

    public Sampling(int samples, int radius, int height) {
        this(samples, radius, height, DEFAULT.memory);
    }

    public static final Codec<Sampling> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.intRange(1, 256).optionalFieldOf("samples", DEFAULT.samples).forGetter(Sampling::samples),
            Codec.intRange(0, 16).optionalFieldOf("radius", DEFAULT.radius).forGetter(Sampling::radius),
            Codec.intRange(0, 8).optionalFieldOf("height", DEFAULT.height).forGetter(Sampling::height),
            Codec.floatRange(0, 0.95f).optionalFieldOf("memory", DEFAULT.memory).forGetter(Sampling::memory)
    ).apply(i, Sampling::new));
}
