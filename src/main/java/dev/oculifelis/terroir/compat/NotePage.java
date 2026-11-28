package dev.oculifelis.terroir.compat;

import dev.oculifelis.terroir.Notes;
import dev.oculifelis.terroir.Terroir;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** A page for one note in the world's synced registry, including sources that have no block item. */
public record NotePage(Identifier id, List<Block> sources, List<Item> carriers) {
    public static List<NotePage> from(HolderLookup.Provider registries) {
        List<Item> carriers = registries.lookupOrThrow(Registries.ITEM).get(Terroir.CARRIES_NOTES)
                .stream().flatMap(tag -> tag.stream()).map(Holder::value)
                .filter(item -> item != Items.AIR)
                .sorted(Comparator.comparing(BuiltInRegistries.ITEM::getKey)).toList();
        return registries.lookupOrThrow(Terroir.NOTES).listElements()
                .map(entry -> new NotePage(entry.key().identifier(), entry.value().blocks().stream()
                        .map(Holder::value).distinct().sorted(Comparator.comparing(BuiltInRegistries.BLOCK::getKey))
                        .toList(), carriers))
                .sorted(Comparator.comparing(NotePage::id)).toList();
    }

    public List<ItemStack> sourceItems() {
        return sources.stream().map(Block::asItem).filter(item -> item != Items.AIR)
                .distinct().map(ItemStack::new).toList();
    }

    public List<ItemStack> flavouredItems() {
        Notes notes = new Notes(List.of(new Notes.Share(id, 1)), 1, Optional.empty());
        return carriers.stream().map(item -> {
            ItemStack stack = new ItemStack(item);
            stack.set(Terroir.NOTES_COMPONENT.get(), notes);
            return stack;
        }).toList();
    }
}
