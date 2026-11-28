package dev.oculifelis.terroir.test;

import com.accbdd.complicated_bees.block.entity.BaseBeeHousing;
import com.accbdd.complicated_bees.registry.BlocksRegistration;
import dev.oculifelis.terroir.compat.HiveReadout;
import dev.oculifelis.terroir.compat.NotePage;
import dev.oculifelis.terroir.HiveTally;
import dev.oculifelis.terroir.Notes;
import dev.oculifelis.terroir.Sampler;
import dev.oculifelis.terroir.Sampling;
import dev.oculifelis.terroir.Terroir;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

/** Notes load from data, sampling writes notes, stacking rules hold, and nothing samples per tick. */
@Mod("terroir_checks")
public final class TerroirGameTests {
    private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS = DeferredRegister.create(Registries.TEST_FUNCTION, Terroir.MODID);
    private static final String[] TESTS = {"notes_load", "sampling_writes_notes", "stacking_rules", "no_per_tick_work", "hive_remembers",
            "note_pages_follow_packs", "hive_tasting_readout"};

    public TerroirGameTests(IEventBus bus) {
        FUNCTIONS.register("notes_load", () -> TerroirGameTests::notesLoad);
        FUNCTIONS.register("sampling_writes_notes", () -> TerroirGameTests::samplingWritesNotes);
        FUNCTIONS.register("stacking_rules", () -> TerroirGameTests::stackingRules);
        FUNCTIONS.register("no_per_tick_work", () -> TerroirGameTests::noPerTickWork);
        FUNCTIONS.register("hive_remembers", () -> TerroirGameTests::hiveRemembers);
        FUNCTIONS.register("note_pages_follow_packs", () -> TerroirGameTests::notePagesFollowPacks);
        FUNCTIONS.register("hive_tasting_readout", () -> TerroirGameTests::hiveTastingReadout);
        FUNCTIONS.register(bus);
        bus.addListener((RegisterGameTestsEvent event) -> {
            Holder<TestEnvironmentDefinition<?>> env = event.registerEnvironment(Terroir.id("default"), new TestEnvironmentDefinition.AllOf(List.of()));
            for (String t : TESTS) {
                event.registerTest(Terroir.id(t), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, Terroir.id(t)),
                        new TestData<>(env, Terroir.id("empty7"), 200, 0, true)));
            }
        });
    }

    private static Notes notes(String note, float share) {
        return new Notes(List.of(new Notes.Share(Terroir.id(note), share)), share, Optional.empty());
    }

    public static void notesLoad(GameTestHelper h) {
        var registry = h.getLevel().registryAccess().lookupOrThrow(Terroir.NOTES);
        for (String n : new String[] {"floral", "fruit", "resin", "smoke", "mineral", "salt", "bitter", "spice", "ember", "frost"}) {
            h.assertTrue(registry.containsKey(Terroir.id(n)), "note " + n + " loaded from data");
        }
        h.succeed();
    }

    public static void samplingWritesNotes(GameTestHelper h) {
        for (int x = 1; x <= 5; x++) {
            for (int z = 1; z <= 5; z++) {
                h.setBlock(new BlockPos(x, 1, z), Blocks.GRASS_BLOCK);
                h.setBlock(new BlockPos(x, 2, z), Blocks.POPPY);
            }
        }
        BlockPos centre = h.absolutePos(new BlockPos(3, 2, 3));
        Optional<Notes> sampled = Sampler.sample(h.getLevel(), centre, RandomSource.create(1), new Sampling(32, 2, 0));
        h.assertTrue(sampled.isPresent(), "a poppy field gives notes");
        Notes n = sampled.get();
        h.assertTrue(n.notes().getFirst().note().equals(Terroir.id("floral")), "top note is floral, got " + n.notes().getFirst().note());
        h.assertTrue(n.purity() == 1.0f, "a pure poppy field is fully pure, got " + n.purity());
        h.assertTrue(n.biome().isPresent(), "origin biome recorded");

        List<ItemStack> out = new ArrayList<>(List.of(new ItemStack(Items.STICK), new ItemStack(Items.HONEY_BOTTLE), new ItemStack(Items.STICK)));
        Sampler.flavour(out, 1, n);
        h.assertTrue(out.get(0).get(Terroir.NOTES_COMPONENT.get()) == null, "stacks before the cycle are left alone");
        h.assertTrue(n.equals(out.get(1).get(Terroir.NOTES_COMPONENT.get())), "honey made this cycle carries the notes");
        h.assertTrue(out.get(2).get(Terroir.NOTES_COMPONENT.get()) == null, "items outside terroir:carries_notes stay plain");
        h.succeed();
    }

    public static void stackingRules(GameTestHelper h) {
        ItemStack a = new ItemStack(Items.HONEY_BOTTLE);
        ItemStack b = new ItemStack(Items.HONEY_BOTTLE);
        ItemStack c = new ItemStack(Items.HONEY_BOTTLE);
        a.set(Terroir.NOTES_COMPONENT.get(), notes("floral", 1.0f));
        b.set(Terroir.NOTES_COMPONENT.get(), notes("floral", 1.0f));
        c.set(Terroir.NOTES_COMPONENT.get(), notes("smoke", 1.0f));
        h.assertTrue(ItemStack.isSameItemSameComponents(a, b), "honey with the same notes stacks");
        h.assertTrue(!ItemStack.isSameItemSameComponents(a, c), "honey with different notes stays apart");
        h.assertTrue(ItemStack.isSameItemSameComponents(new ItemStack(Items.HONEY_BOTTLE), new ItemStack(Items.HONEY_BOTTLE)),
                "plain honey stays vanilla");
        h.assertTrue(Notes.round(0.333f) == Notes.round(0.31f), "shares round to tenths so nearby honey stacks");
        h.succeed();
    }

    public static void noPerTickWork(GameTestHelper h) {
        h.setBlock(new BlockPos(3, 1, 3), Blocks.POPPY);
        long before = Sampler.HIVE_RUNS.get();
        h.runAfterDelay(100, () -> {
            h.assertTrue(Sampler.HIVE_RUNS.get() == before, "no sampling while nothing is produced, ran " + (Sampler.HIVE_RUNS.get() - before));
            h.succeed();
        });
    }

    public static void hiveRemembers(GameTestHelper h) {
        Identifier floral = Terroir.id("floral"), smoke = Terroir.id("smoke");
        Map<Identifier, Float> t = Sampler.remember(Map.of(), Map.of(floral, 8), 0.75f);
        for (int i = 0; i < 2; i++) t = Sampler.remember(t, Map.of(smoke, 1), 0.75f);
        h.assertTrue(t.get(floral) > t.get(smoke), "two smoky samples don't wipe out a floral history: " + t);
        for (int i = 0; i < 20; i++) t = Sampler.remember(t, Map.of(smoke, 8), 0.75f);
        h.assertTrue(!t.containsKey(floral), "a long-gone note fades out: " + t);
        Map<Identifier, Float> forget = Sampler.remember(Map.of(floral, 8f), Map.of(smoke, 1), 0f);
        h.assertTrue(forget.keySet().equals(java.util.Set.of(smoke)), "memory 0 keeps only the fresh tally: " + forget);
        // the attachment round-trips through save data
        HiveTally tally = new HiveTally(Map.of(floral, 2.5f));
        var enc = HiveTally.CODEC.encodeStart(com.mojang.serialization.JsonOps.INSTANCE, tally).getOrThrow();
        h.assertTrue(HiveTally.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, enc).getOrThrow().equals(tally), "hive tally saves and loads");
        h.succeed();
    }

    private static void notePagesFollowPacks(GameTestHelper h) {
        var access = h.getLevel().registryAccess();
        var pages = NotePage.from(access);
        var keys = access.lookupOrThrow(Terroir.NOTES).registryKeySet();
        h.assertTrue(pages.size() == keys.size(), "one page per registered note");
        var tea = Identifier.fromNamespaceAndPath("terroir_checks", "tea");
        var page = pages.stream().filter(p -> p.id().equals(tea)).findFirst().orElseThrow();
        h.assertTrue(page.sources().equals(List.of(Blocks.LAVA, Blocks.OAK_LOG)), "pack note includes its fluid and tree");
        var inputs = page.sourceItems();
        h.assertTrue(inputs.size() == 1 && inputs.getFirst().is(Items.OAK_LOG), "itemless fluid is not an empty JEI slot");
        var outputs = page.flavouredItems();
        h.assertTrue(outputs.stream().anyMatch(stack -> stack.is(Items.HONEY_BOTTLE)), "flavoured honey is an output");
        h.assertTrue(outputs.stream().anyMatch(stack -> stack.is(Items.APPLE)), "pack-added flavour carrier is an output");
        for (var stack : outputs) {
            h.assertTrue(stack.is(Terroir.CARRIES_NOTES), "output is a current carrier");
            h.assertTrue(stack.get(Terroir.NOTES_COMPONENT.get()).notes().equals(List.of(new Notes.Share(tea, 1))),
                    "output shows the exact note on this page");
        }
        h.succeed();
    }

    private static void hiveTastingReadout(GameTestHelper h) {
        boolean jade = ModList.get().isLoaded("jade");
        h.assertTrue(!Boolean.getBoolean("terroir.checkJade") || jade, "requested Jade is loaded on the dedicated server");
        var floral = Terroir.id("floral");
        var ember = Terroir.id("ember");
        var smoke = Terroir.id("smoke");
        var tally = new HiveTally(Map.of(floral, 7f, ember, 2f, smoke, 1f));
        var expected = List.of(new Notes.Share(floral, .7f), new Notes.Share(ember, .2f), new Notes.Share(smoke, .1f));
        long before = Sampler.HIVE_RUNS.get();
        int x = 1;
        for (var block : List.of(BlocksRegistration.APIARY.get(), BlocksRegistration.MELLARIUM_CONTROLLER.get())) {
            var pos = new BlockPos(x++, 1, 2);
            h.setBlock(pos, block);
            var hive = h.getBlockEntity(pos, BaseBeeHousing.class);
            h.assertTrue(!hive.hasData(Terroir.HIVE_TALLY), "fresh housing starts without a tasting");
            CompoundTag fresh = new CompoundTag();
            HiveReadout.write(hive, fresh);
            h.assertTrue(HiveReadout.read(fresh).orElseThrow().isEmpty(), "fresh housing reports an empty tasting");
            h.assertTrue(!hive.hasData(Terroir.HIVE_TALLY), "reading a fresh hive creates no attachment");
            hive.setData(Terroir.HIVE_TALLY, tally);
            CompoundTag data = new CompoundTag();
            HiveReadout.write(hive, data);
            h.assertTrue(HiveReadout.read(data).orElseThrow().equals(expected), "readout preserves order and rounded shares");
            if (jade) JadeChecks.verify(h, hive, expected);
            h.assertTrue(hive.getData(Terroir.HIVE_TALLY).equals(tally), "inspection keeps stored weights");
        }
        h.setBlock(new BlockPos(4, 1, 2), Blocks.CHEST);
        var chest = h.getLevel().getBlockEntity(h.absolutePos(new BlockPos(4, 1, 2)));
        var data = new CompoundTag();
        HiveReadout.write(chest, data);
        h.assertTrue(HiveReadout.read(data).isEmpty(), "ordinary blocks have no tasting field");
        h.assertTrue(Sampler.HIVE_RUNS.get() == before, "looking at either housing never starts sampling");
        h.succeed();
    }
}
