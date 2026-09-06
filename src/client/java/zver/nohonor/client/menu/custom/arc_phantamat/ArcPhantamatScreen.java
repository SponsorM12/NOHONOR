package zver.nohonor.client.menu.custom.arc_phantamat;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import zver.nohonor.NOHONOR;
import zver.nohonor.menu.custom.arc_phantamat.ArcPhantamatMenu;

public class ArcPhantamatScreen extends AbstractContainerScreen<ArcPhantamatMenu> {
    private static final Identifier GUI_TEXTURE =
            Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "textures/gui/arc_phantamat/arc_phantamat_gui.png");
    private static final Identifier ARROW_TEXTURE =
            Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "textures/gui/arc_phantamat/arc_phantamat_arrow_progress.png");

    public ArcPhantamatScreen(ArcPhantamatMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        graphics.blit(RenderPipelines.GUI_TEXTURED, GUI_TEXTURE, x, y, 0, 0,
                imageWidth, imageHeight, 256, 256);

        renderProgressArrow(graphics, x, y);
    }

    private void renderProgressArrow(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (menu.isCrafting()) {
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, ARROW_TEXTURE,
                    x + 44, y + 22,
                    0, 0,
                    menu.getScaledArrowProgress(), 39,
                    70, 39);
        }
    }

}