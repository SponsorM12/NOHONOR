package zver.nohonor.client.menu.custom.protocol;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import zver.nohonor.NOHONOR;
import zver.nohonor.menu.custom.protocol.ProtocolMenu;

public class ProtocolScreen extends AbstractContainerScreen<ProtocolMenu> {

    private static final Identifier GUI_TEXTURE =
            Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "textures/gui/protocol/protocol_gui.png");

    private static final int TITLE_X = 64;
    private static final int TITLE_Y = 8;
    private static final int TITLE_COLOR = 0xFFE0E0E0;

    public ProtocolScreen(ProtocolMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        //Размер окна - ванильные 176x166 (imageWidth/imageHeight), как у protocol_gui.png
        graphics.blit(RenderPipelines.GUI_TEXTURED, GUI_TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F,
                this.imageWidth, this.imageHeight, 256, 256);
    }

    //Ванильные подписи тёмно-серые и на тёмной панели не видны, а надпись "Инвентарь"
    //легла бы на нижние слоты протоколов - поэтому рисуем только заголовок и светлым цветом
    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int xm, int ym) {
        graphics.text(this.font, this.title, TITLE_X, TITLE_Y, TITLE_COLOR, false);
    }

}