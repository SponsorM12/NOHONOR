package zver.nohonor.client.item;

import net.fabricmc.fabric.api.client.rendering.v1.ExtractItemDecorationsCallback;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import zver.nohonor.NOHONOR;
import zver.nohonor.item.ModDataComponents;

public class ModItemDecorators {
    private static final Identifier LOCK_TEXTURE =
            Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "textures/gui/item_decoration/lock_item.png");

    public static void initialize() {
        ExtractItemDecorationsCallback.EVENT.register((graphics, font, stack, x, y) -> {
            if (stack.has(ModDataComponents.LOCKED)) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, LOCK_TEXTURE, x, y, 0.0f, 0.0f, 16, 16, 16, 16);
            }
        });
    }

}