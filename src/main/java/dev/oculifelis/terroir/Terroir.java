package dev.oculifelis.terroir;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

@Mod(Terroir.MODID)
public class Terroir {
    public static final String MODID = "terroir";

    /** Datapack registry of notes, read from data/(namespace)/terroir/notes. */
    public static final ResourceKey<Registry<Note>> NOTES = ResourceKey.createRegistryKey(id("notes"));
    /** Datapack registry of sampling settings; terroir:default is the one in use. */
    public static final ResourceKey<Registry<Sampling>> SAMPLING = ResourceKey.createRegistryKey(id("sampling"));
    /** Items that pick up notes when a hive makes them. */
    public static final TagKey<Item> CARRIES_NOTES = TagKey.create(Registries.ITEM, id("carries_notes"));

    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MODID);
    public static final Supplier<DataComponentType<Notes>> NOTES_COMPONENT = COMPONENTS.registerComponentType("notes",
            b -> b.persistent(Notes.CODEC).networkSynchronized(Notes.STREAM_CODEC));

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MODID);
    /** The remembered note tally on a hive (see Sampler.hiveCycle). */
    public static final Supplier<AttachmentType<HiveTally>> HIVE_TALLY = ATTACHMENTS.register("hive_tally",
            () -> AttachmentType.builder(() -> HiveTally.EMPTY).serialize(HiveTally.CODEC.fieldOf("weights")).build());

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredItem<TastingSpoonItem> TASTING_SPOON = ITEMS.registerItem("tasting_spoon",
            p -> new TastingSpoonItem(p.stacksTo(1)));

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }

    public Terroir(IEventBus bus, Dist dist) {
        COMPONENTS.register(bus);
        ITEMS.register(bus);
        ATTACHMENTS.register(bus);
        PackRegistries.register(bus);
        if (dist.isClient()) dev.oculifelis.terroir.client.TerroirClient.init(bus);
    }
}
