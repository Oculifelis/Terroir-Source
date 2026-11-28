package dev.oculifelis.terroir.client;

import com.mojang.serialization.MapCodec;
import dev.oculifelis.terroir.Note;
import dev.oculifelis.terroir.Notes;
import dev.oculifelis.terroir.Terroir;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import org.jspecify.annotations.Nullable;

public final class TerroirClient {
    private TerroirClient() {}

    public static void init(IEventBus bus) {
        bus.addListener((RegisterColorHandlersEvent.ItemTintSources e) -> e.register(Terroir.id("note"), NoteTint.MAP_CODEC));
    }

    /**
     * The top note's colour at 80% opacity (terroir-art-r1, B with "more tint"). The honey layer it tints is a grey
     * ramp laid over the vanilla bottle, so the amber moves 80% of the way to the note colour. Packs' new notes tint
     * by their own colour field.
     */
    public record NoteTint() implements ItemTintSource {
        public static final MapCodec<NoteTint> MAP_CODEC = MapCodec.unit(new NoteTint());
        static final int ALPHA = 0xCC;

        @Override
        public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
            Notes notes = stack.get(Terroir.NOTES_COMPONENT.get());
            if (notes == null || level == null || notes.notes().isEmpty()) return 0;
            int rgb = level.registryAccess().lookup(Terroir.NOTES)
                    .flatMap(r -> r.getOptional(notes.notes().getFirst().note()))
                    .map(Note::colour).orElse(0xE0A030);
            return ARGB.color(ALPHA, rgb);
        }

        @Override
        public MapCodec<NoteTint> type() {
            return MAP_CODEC;
        }
    }
}
