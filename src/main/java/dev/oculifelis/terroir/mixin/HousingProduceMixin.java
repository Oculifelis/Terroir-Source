package dev.oculifelis.terroir.mixin;

import com.accbdd.complicated_bees.block.entity.BaseBeeHousing;
import dev.oculifelis.terroir.Sampler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Stack;

/**
 * Complicated Bees fires no event when a hive makes its products, so the products added to the output buffer
 * during one production cycle are flavoured here. Sampling runs once per cycle that produced something.
 */
@Mixin(value = BaseBeeHousing.class, remap = false)
public abstract class HousingProduceMixin {
    @Unique
    private int terroir$before;

    @Inject(method = "generateProduce", at = @At("HEAD"))
    private void terroir$head(ItemStack bee, float partialTicks, CallbackInfo ci) {
        terroir$before = ((BaseBeeHousing) (Object) this).getOutputBuffer().size();
    }

    @Inject(method = "generateProduce", at = @At("RETURN"))
    private void terroir$flavour(ItemStack bee, float partialTicks, CallbackInfo ci) {
        Stack<ItemStack> buffer = ((BaseBeeHousing) (Object) this).getOutputBuffer();
        if (buffer.size() <= terroir$before) return;
        BlockEntity be = (BlockEntity) (Object) this;
        if (!(be.getLevel() instanceof ServerLevel level)) return;
        int from = terroir$before;
        Sampler.hiveCycle(level, be)
                .ifPresent(notes -> Sampler.flavour(buffer, from, notes));
    }
}
