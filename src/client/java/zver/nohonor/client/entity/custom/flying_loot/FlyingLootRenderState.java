package zver.nohonor.client.entity.custom.flying_loot;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;

public class FlyingLootRenderState extends EntityRenderState {

    public final ItemStackRenderState itemStackRenderState = new ItemStackRenderState();
    public int age;

}