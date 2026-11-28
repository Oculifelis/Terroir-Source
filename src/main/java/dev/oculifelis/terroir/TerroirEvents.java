package dev.oculifelis.terroir;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.Locale;

@EventBusSubscriber(modid = Terroir.MODID)
public final class TerroirEvents {
    private TerroirEvents() {}

    public static Component noteName(Identifier note) {
        return Component.translatableWithFallback("terroir.note." + note.getNamespace() + "." + note.getPath(), note.toString());
    }

    /** "Floral, light fruit, faint smoke": the top note plain, weaker notes with how strong they are. */
    public static Component describe(Notes notes) {
        MutableComponent line = Component.empty();
        for (int i = 0; i < notes.notes().size(); i++) {
            Notes.Share s = notes.notes().get(i);
            String name = noteName(s.note()).getString();
            if (i == 0) {
                line.append(name);
            } else {
                line.append(", ");
                String strength = s.share() < 0.25f ? "faint" : s.share() < 0.5f ? "light" : null;
                if (strength != null) line.append(Component.translatable("terroir.strength." + strength)).append(" ");
                line.append(name.toLowerCase(Locale.ROOT));
            }
        }
        return line;
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        Notes notes = event.getItemStack().get(Terroir.NOTES_COMPONENT.get());
        if (notes == null) return;
        event.getToolTip().add(describe(notes).copy().withStyle(ChatFormatting.GOLD));
        event.getToolTip().add(Component.translatable("terroir.tooltip.purity", Math.round(notes.purity() * 100)).withStyle(ChatFormatting.GRAY));
    }

    /** Honey with notes gives each note's effect, shorter for weaker notes. */
    @SubscribeEvent
    public static void onEaten(LivingEntityUseItemEvent.Finish event) {
        Notes notes = event.getItem().get(Terroir.NOTES_COMPONENT.get());
        LivingEntity e = event.getEntity();
        if (notes == null || e.level().isClientSide()) return;
        Registry<Note> registry = e.level().registryAccess().lookupOrThrow(Terroir.NOTES);
        for (Notes.Share s : notes.notes()) {
            Note note = registry.getValue(s.note());
            if (note == null) continue;
            note.effect().ifPresent(fx -> e.addEffect(new MobEffectInstance(fx.id(), Math.max(20, Math.round(fx.duration() * s.share())), fx.amplifier())));
            if (note.clearsHarmful()) {
                e.getActiveEffects().stream()
                        .map(MobEffectInstance::getEffect)
                        .filter(h -> h.value().getCategory() == MobEffectCategory.HARMFUL)
                        .findFirst()
                        .ifPresent(e::removeEffect);
            }
        }
    }

}
