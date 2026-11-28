package dev.oculifelis.terroir;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.block.Block;

import java.util.Optional;

/**
 * One flavour a hive can pick up from the blocks around it. colour tints the tooltip word, blocks says what gives
 * the note, effect is applied when the honey is eaten, clears_harmful removes one harmful effect.
 */
public record Note(int colour, HolderSet<Block> blocks, Optional<Effect> effect, boolean clearsHarmful) {
    public record Effect(Holder<MobEffect> id, int duration, int amplifier) {
        public static final Codec<Effect> CODEC = RecordCodecBuilder.create(i -> i.group(
                BuiltInRegistries.MOB_EFFECT.holderByNameCodec().fieldOf("id").forGetter(Effect::id),
                Codec.intRange(1, 72000).fieldOf("duration").forGetter(Effect::duration),
                Codec.intRange(0, 4).optionalFieldOf("amplifier", 0).forGetter(Effect::amplifier)
        ).apply(i, Effect::new));
    }

    public static final Codec<Note> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.optionalFieldOf("colour", 0xE0A030).forGetter(Note::colour),
            PackRegistries.BLOCKS.fieldOf("blocks").forGetter(Note::blocks),
            Effect.CODEC.optionalFieldOf("effect").forGetter(Note::effect),
            Codec.BOOL.optionalFieldOf("clears_harmful", false).forGetter(Note::clearsHarmful)
    ).apply(i, Note::new));
}
