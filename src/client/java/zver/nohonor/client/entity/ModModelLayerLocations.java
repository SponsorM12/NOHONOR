package zver.nohonor.client.entity;

import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.Identifier;
import zver.nohonor.NOHONOR;
import zver.nohonor.client.entity.custom.capybara.CapybaraModel;
import zver.nohonor.client.entity.custom.gnome.GnomeModel;

public class ModModelLayerLocations {
    public static final ModelLayerLocation GNOME = createMain("gnome");
    public static final ModelLayerLocation CAPYBARA = createMain("capybara");

    private static ModelLayerLocation createMain(String name) {
        return new ModelLayerLocation(Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, name), "main");
    }

    public static void initialize() {
        ModelLayerRegistry.registerModelLayer(ModModelLayerLocations.GNOME, GnomeModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ModModelLayerLocations.CAPYBARA, CapybaraModel::createBodyLayer);
    }
}
