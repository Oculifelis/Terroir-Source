package dev.oculifelis.terroir;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Used with a flavoured honey or comb in the other hand: reads every note, the purity and where it came from. */
public class TastingSpoonItem extends Item {
    public TastingSpoonItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack other = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        Notes notes = other.get(Terroir.NOTES_COMPONENT.get());
        if (notes == null) {
            player.sendSystemMessage(Component.translatable("terroir.spoon.nothing").withStyle(ChatFormatting.GRAY));
            return InteractionResult.SUCCESS;
        }
        player.sendSystemMessage(TerroirEvents.describe(notes).copy().withStyle(ChatFormatting.GOLD));
        for (Notes.Share s : notes.notes()) {
            player.sendSystemMessage(Component.translatable("terroir.spoon.share", TerroirEvents.noteName(s.note()), Math.round(s.share() * 100)));
        }
        player.sendSystemMessage(Component.translatable("terroir.tooltip.purity", Math.round(notes.purity() * 100)));
        notes.biome().ifPresent(b -> player.sendSystemMessage(Component.translatable("terroir.spoon.origin",
                Component.translatable("biome." + b.getNamespace() + "." + b.getPath()))));
        return InteractionResult.SUCCESS;
    }
}
