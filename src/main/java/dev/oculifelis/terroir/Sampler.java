package dev.oculifelis.terroir;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

/** Tastes the blocks around a hive. Runs only when a hive finishes a production cycle, never per tick. */
public final class Sampler {
    /** How many production cycles have sampled; a GameTest checks it stays still while nothing is produced. */
    public static final AtomicLong HIVE_RUNS = new AtomicLong();

    private Sampler() {}

    public static Sampling settings(ServerLevel level) {
        return level.registryAccess().lookup(Terroir.SAMPLING)
                .flatMap(r -> r.getOptional(Terroir.id("default")))
                .orElse(Sampling.DEFAULT);
    }

    /** The notes of the ground around pos, or empty when no sampled block gives one. */
    public static Optional<Notes> sample(ServerLevel level, BlockPos pos, RandomSource rng, Sampling s) {
        Map<Identifier, Float> tally = new HashMap<>();
        tally(level, pos, rng, s).forEach((k, v) -> tally.put(k, (float) v));
        return notes(level, pos, tally);
    }

    /** How many sampled blocks around pos gave each note. */
    public static Map<Identifier, Integer> tally(ServerLevel level, BlockPos pos, RandomSource rng, Sampling s) {
        Registry<Note> notes = level.registryAccess().lookupOrThrow(Terroir.NOTES);
        List<Holder.Reference<Note>> all = notes.listElements().toList();
        Map<Identifier, Integer> tally = new HashMap<>();
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int i = 0; i < s.samples(); i++) {
            at.set(pos.getX() + offset(rng, s.radius()), pos.getY() + offset(rng, s.height()), pos.getZ() + offset(rng, s.radius()));
            if (!level.isLoaded(at)) continue;
            BlockState state = level.getBlockState(at);
            if (state.isAir()) continue;
            for (Holder.Reference<Note> note : all) {
                if (state.is(note.value().blocks())) tally.merge(note.key().identifier(), 1, Integer::sum);
            }
        }
        return tally;
    }

    /** Folds a fresh tally into a hive's remembered one: old weights fade by memory, new counts add on. */
    public static Map<Identifier, Float> remember(Map<Identifier, Float> old, Map<Identifier, Integer> fresh, float memory) {
        Map<Identifier, Float> out = new HashMap<>();
        old.forEach((k, v) -> out.put(k, v * memory));
        fresh.forEach((k, v) -> out.merge(k, (float) v, Float::sum));
        out.values().removeIf(v -> v < 0.05f);
        return out;
    }

    /** The 1-3 strongest notes of a tally, with purity and the biome at pos. */
    public static Optional<Notes> notes(ServerLevel level, BlockPos pos, Map<Identifier, Float> tally) {
        List<Notes.Share> top = strongest(tally);
        if (top.isEmpty()) return Optional.empty();
        Optional<Identifier> biome = level.getBiome(pos).unwrapKey().map(ResourceKey::identifier);
        return Optional.of(new Notes(top, top.getFirst().share(), biome));
    }

    /** The shares shown on honey and on a hive's tasting readout. */
    public static List<Notes.Share> strongest(Map<Identifier, Float> tally) {
        if (tally.isEmpty()) return List.of();
        float total = 0;
        for (float v : tally.values()) total += v;
        final float sum = total;
        return tally.entrySet().stream()
                .sorted(Map.Entry.<Identifier, Float>comparingByValue().reversed().thenComparing(e -> e.getKey().toString()))
                .limit(3)
                .map(e -> new Notes.Share(e.getKey(), Notes.round(e.getValue() / sum)))
                .filter(sh -> sh.share() > 0)
                .toList();
    }

    /**
     * Called once per production cycle that made something. The hive keeps a small remembered tally, so its honey
     * settles on the ground around it instead of jumping with each handful of sampled blocks.
     */
    public static Optional<Notes> hiveCycle(ServerLevel level, BlockEntity hive) {
        HIVE_RUNS.incrementAndGet();
        Sampling s = settings(level);
        BlockPos pos = hive.getBlockPos();
        Map<Identifier, Float> tally = remember(hive.getData(Terroir.HIVE_TALLY.get()).weights(),
                tally(level, pos, level.getRandom(), s), s.memory());
        hive.setData(Terroir.HIVE_TALLY.get(), new HiveTally(tally));
        hive.setChanged();
        return notes(level, pos, tally);
    }

    private static int offset(RandomSource rng, int r) {
        return r == 0 ? 0 : rng.nextInt(2 * r + 1) - r;
    }

    /** Writes notes onto every stack from index `from` on that carries notes. */
    public static void flavour(List<ItemStack> stacks, int from, Notes notes) {
        for (int i = Math.max(0, from); i < stacks.size(); i++) {
            ItemStack stack = stacks.get(i);
            if (!stack.isEmpty() && stack.is(Terroir.CARRIES_NOTES)) stack.set(Terroir.NOTES_COMPONENT.get(), notes);
        }
    }
}
