package dev.oculifelis.terroir;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Optional;

/**
 * The flavour written on a comb or honey: the 1-3 strongest notes with their shares, the purity (share of the top
 * note) and the biome it came from. Shares are rounded to tenths so honey from the same place stacks.
 */
public record Notes(List<Share> notes, float purity, Optional<Identifier> biome) {
    public record Share(Identifier note, float share) {
        public static final Codec<Share> CODEC = RecordCodecBuilder.create(i -> i.group(
                Identifier.CODEC.fieldOf("note").forGetter(Share::note),
                Codec.floatRange(0, 1).fieldOf("share").forGetter(Share::share)
        ).apply(i, Share::new));
    }

    public static final Codec<Notes> CODEC = RecordCodecBuilder.create(i -> i.group(
            Share.CODEC.listOf(1, 3).fieldOf("notes").forGetter(Notes::notes),
            Codec.floatRange(0, 1).fieldOf("purity").forGetter(Notes::purity),
            Identifier.CODEC.optionalFieldOf("biome").forGetter(Notes::biome)
    ).apply(i, Notes::new));

    public static final StreamCodec<ByteBuf, Notes> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    public static float round(float f) {
        return Math.round(f * 10) / 10f;
    }
}
