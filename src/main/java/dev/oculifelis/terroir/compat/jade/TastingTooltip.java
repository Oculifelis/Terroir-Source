package dev.oculifelis.terroir.compat.jade;

import dev.oculifelis.terroir.TerroirEvents;
import dev.oculifelis.terroir.compat.HiveReadout;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

final class TastingTooltip implements IBlockComponentProvider {
    @Override public Identifier getUid() { return TerroirJade.ID; }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        HiveReadout.read(accessor.getServerData()).ifPresent(shares -> {
            if (shares.isEmpty()) {
                tooltip.add(Component.translatable("terroir.jade.untasted"));
            } else {
                tooltip.add(Component.translatable("terroir.jade.tasting"));
                for (var share : shares) {
                    tooltip.add(Component.translatable("terroir.spoon.share", TerroirEvents.noteName(share.note()),
                            Math.round(share.share() * 100)));
                }
            }
        });
    }
}
