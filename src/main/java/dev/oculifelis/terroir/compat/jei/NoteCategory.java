package dev.oculifelis.terroir.compat.jei;

import dev.oculifelis.terroir.Terroir;
import dev.oculifelis.terroir.TerroirEvents;
import dev.oculifelis.terroir.compat.NotePage;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

import java.util.List;

final class NoteCategory implements IRecipeCategory<NotePage> {
    static final IRecipeType<NotePage> TYPE = IRecipeType.create(Terroir.id("notes"), NotePage.class);
    private final IDrawable icon;

    NoteCategory(IGuiHelper gui) {
        icon = gui.createDrawableItemLike(Terroir.TASTING_SPOON.get());
    }

    @Override public IRecipeType<NotePage> getRecipeType() { return TYPE; }
    @Override public Component getTitle() { return Component.translatable("terroir.jei.tasting_notes"); }
    @Override public IDrawable getIcon() { return icon; }
    @Override public int getWidth() { return 152; }
    @Override public int getHeight() { return 92; }
    @Override public Identifier getIdentifier(NotePage page) { return page.id(); }

    @Override
    public void setRecipe(IRecipeLayoutBuilder layout, NotePage page, IFocusGroup focuses) {
        var inputs = page.sourceItems();
        if (!inputs.isEmpty()) layout.addInputSlot(2, 1).addItemStacks(inputs);
        var outputs = page.flavouredItems();
        if (!outputs.isEmpty()) layout.addOutputSlot(132, 1).addItemStacks(outputs);
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder extras, NotePage page, IFocusGroup focuses) {
        extras.addText(TerroirEvents.noteName(page.id()), 106, 18).setPosition(22, 2);
        extras.addText(Component.translatable("terroir.jei.sources"), 144, 12).setPosition(2, 22);
        List<FormattedText> names = page.sources().stream().<FormattedText>map(Block::getName).toList();
        if (names.isEmpty()) names = List.of(Component.translatable("terroir.jei.no_sources"));
        extras.addScrollBoxWidget(148, 56, 2, 35).setContents(names);
    }
}
