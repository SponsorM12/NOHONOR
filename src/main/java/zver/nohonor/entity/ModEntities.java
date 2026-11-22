package zver.nohonor.entity;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.vehicle.boat.ChestBoat;
import zver.nohonor.NOHONOR;
import zver.nohonor.entity.custom.RisingBlockEntity;
import zver.nohonor.entity.custom.CapybaraEntity;
import zver.nohonor.entity.custom.FlyingLootEntity;
import zver.nohonor.entity.custom.GnomeEntity;
import zver.nohonor.item.ModItems;

public class ModEntities {

    public static ResourceKey<EntityType<?>> getRK(EntityType<?> entityType) {
        return BuiltInRegistries.ENTITY_TYPE.getResourceKey(entityType).get();

    }

    public static final EntityType<RisingBlockEntity> RISING_BLOCK = register(
            "rising_block",
            EntityType.Builder.<RisingBlockEntity>of(RisingBlockEntity::new, MobCategory.MISC)
                    .sized(0.98f, 0.98f));

    public static final EntityType<FlyingLootEntity> FLYING_LOOT = register(
            "flying_loot",
            EntityType.Builder.<FlyingLootEntity>of(FlyingLootEntity::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f));

//=========================================ГНОМ====================================================
    public static final EntityType<GnomeEntity> GNOME = register(
            "gnome",
            EntityType.Builder.<GnomeEntity>of(GnomeEntity::new, MobCategory.MISC)
                    .sized(0.5f, 0.75f));

//=================================КАПИБАРА КАПИБАРА==================================================
    //public static final ResourceKey<EntityType<?>> CAPYBARA_KEY = ResourceKey.create(Registries.ENTITY_TYPE,
    //        Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "capybara"));

    //public static final EntityType<CapybaraEntity> CAPYBARA = Registry.register(BuiltInRegistries.ENTITY_TYPE,
    //        Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "capybara"),
    //        EntityType.Builder.of(CapybaraEntity::new, MobCategory.CREATURE).sized(0.75f, 0.5f).build(CAPYBARA_KEY));

    public static final EntityType<CapybaraEntity> CAPYBARA = register(
            "capybara",
            EntityType.Builder.<CapybaraEntity>of(CapybaraEntity::new, MobCategory.CREATURE)
                    .sized(0.9f, 1.0f));

    //============================================ЛОДКИ=============================================
    public static final EntityType<Boat> HESPERIDES_BOAT = registerBoat("hesperides_boat",
            (type, level) -> new Boat(type, level, () -> ModItems.HESPERIDES_BOAT));

    public static final EntityType<ChestBoat> HESPERIDES_CHEST_BOAT = registerBoat("hesperides_chest_boat",
            (type, level) -> new ChestBoat(type, level, () -> ModItems.HESPERIDES_CHEST_BOAT));

    public static final EntityType<Boat> ELM_BOAT = registerBoat("elm_boat",
            (type, level) -> new Boat(type, level, () -> ModItems.ELM_BOAT));

    public static final EntityType<ChestBoat> ELM_CHEST_BOAT = registerBoat("elm_chest_boat",
            (type, level) -> new ChestBoat(type, level, () -> ModItems.ELM_CHEST_BOAT));

    private static <T extends AbstractBoat> EntityType<T> registerBoat(String name, EntityType.EntityFactory<T> factory) {
        return register(name, EntityType.Builder.of(factory, MobCategory.MISC)
                .noLootTable()
                .sized(1.375F, 0.5625F)
                .eyeHeight(0.5625F)
                .clientTrackingRange(10));
    }

    private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }

    public static void registerModEntityTypes() {
        NOHONOR.LOGGER.info("Registering EntityTypes for " + NOHONOR.MOD_ID);
    }

    public static void registerAttributes() {
        FabricDefaultAttributeRegistry.register(GNOME, GnomeEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(CAPYBARA, CapybaraEntity.createAttributes());
    }

}