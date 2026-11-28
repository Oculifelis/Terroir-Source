package dev.oculifelis.terroir.compat.jade;

import com.accbdd.complicated_bees.block.ApiaryBlock;
import com.accbdd.complicated_bees.block.MellariumBlock;
import com.accbdd.complicated_bees.block.entity.BaseBeeHousing;
import dev.oculifelis.terroir.Terroir;
import dev.oculifelis.terroir.compat.HiveReadout;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public final class TerroirJade implements IWailaPlugin {
    static final Identifier ID = Terroir.id("hive_tasting");

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(new TastingData(), BaseBeeHousing.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        var tooltip = new TastingTooltip();
        registration.registerBlockComponent(tooltip, ApiaryBlock.class);
        registration.registerBlockComponent(tooltip, MellariumBlock.class);
    }

    private static final class TastingData implements IServerDataProvider<BlockAccessor> {
        @Override public Identifier getUid() { return ID; }

        @Override
        public void appendServerData(CompoundTag data, BlockAccessor accessor) {
            HiveReadout.write(accessor.getBlockEntity(), data);
        }
    }
}
