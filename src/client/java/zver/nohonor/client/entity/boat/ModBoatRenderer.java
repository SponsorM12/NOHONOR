package zver.nohonor.client.entity.boat;

import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.vehicle.boat.ChestBoat;
import zver.nohonor.NOHONOR;
import zver.nohonor.entity.ModEntities;

public class ModBoatRenderer {

    public static void initialize() {
        registerBoats("hesperides", ModEntities.HESPERIDES_BOAT, ModEntities.HESPERIDES_CHEST_BOAT);
        registerBoats("elm", ModEntities.ELM_BOAT, ModEntities.ELM_CHEST_BOAT);
        //Новая порода: 2 строки в ModEntities, 2 в ModItems, 1 в initialize() рендерера.
    }

    private static void registerBoats(String wood, EntityType<Boat> boat, EntityType<ChestBoat> chestBoat) {
        ModelLayerLocation boatLayer = layer("boat/" + wood);
        ModelLayerLocation chestBoatLayer = layer("chest_boat/" + wood);

        ModelLayerRegistry.registerModelLayer(boatLayer, BoatModel::createBoatModel);
        ModelLayerRegistry.registerModelLayer(chestBoatLayer, BoatModel::createChestBoatModel);

        EntityRendererRegistry.register(boat, context -> new BoatRenderer(context, boatLayer));
        EntityRendererRegistry.register(chestBoat, context -> new BoatRenderer(context, chestBoatLayer));
    }

    private static ModelLayerLocation layer(String path) {
        return new ModelLayerLocation(Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, path), "main");
    }

}