package dev.oculifelis.terroir.test;

import com.accbdd.complicated_bees.block.entity.BaseBeeHousing;
import dev.oculifelis.terroir.Notes;
import dev.oculifelis.terroir.Terroir;
import dev.oculifelis.terroir.compat.HiveReadout;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import snownee.jade.impl.BlockAccessorImpl;
import snownee.jade.impl.WailaCommonRegistration;

import java.util.List;

/** Exercises the provider discovered by Jade during dedicated server startup. */
final class JadeChecks {
    private JadeChecks() {}

    static void verify(GameTestHelper h, BaseBeeHousing hive, List<Notes.Share> expected) {
        var pos = hive.getBlockPos();
        var state = hive.getBlockState();
        var data = new CompoundTag();
        var accessor = new BlockAccessorImpl.Builder()
                .level(h.getLevel()).player(h.makeMockPlayer(GameType.SURVIVAL)).blockState(state)
                .hit(new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)).blockEntity(hive)
                .serverData(data).build();
        var provider = WailaCommonRegistration.instance().blockDataProvidersOf(state, hive, false).stream()
                .filter(entry -> entry.getUid().equals(Terroir.id("hive_tasting"))).findFirst().orElseThrow();
        provider.appendServerData(data, accessor);
        h.assertTrue(HiveReadout.read(data).orElseThrow().equals(expected), "Jade serves the remembered notes for this housing");
    }
}
