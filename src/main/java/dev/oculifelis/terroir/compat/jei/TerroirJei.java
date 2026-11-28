package dev.oculifelis.terroir.compat.jei;

import dev.oculifelis.terroir.Terroir;
import dev.oculifelis.terroir.compat.NotePage;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

@JeiPlugin
public final class TerroirJei implements IModPlugin {
    @Override
    public Identifier getPluginUid() {
        return Terroir.id("notes");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new NoteCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        var connection = Minecraft.getInstance().getConnection();
        if (connection != null) {
            registration.addRecipes(NoteCategory.TYPE, NotePage.from(connection.registryAccess()));
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(NoteCategory.TYPE, Terroir.TASTING_SPOON.get());
    }
}
