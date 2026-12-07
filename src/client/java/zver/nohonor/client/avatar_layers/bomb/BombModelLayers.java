package zver.nohonor.client.avatar_layers.bomb;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.Identifier;
import zver.nohonor.NOHONOR;

public class BombModelLayers {

    public static final ModelLayerLocation BOMB =
            new ModelLayerLocation(Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "bomb/body"), "main");

    private BombModelLayers() {}

}
