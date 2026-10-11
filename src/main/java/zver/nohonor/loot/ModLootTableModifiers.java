package zver.nohonor.loot;

import net.fabricmc.fabric.api.loot.v3.FabricLootTableBuilder;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableSource;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import zver.nohonor.item.ModItems;

public class ModLootTableModifiers {
//=============================================КЛЮЧИ МОБЫ=========================================================
    private static final ResourceKey<LootTable> WITHER_SKELETON =
            ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace("entities/wither_skeleton"));

    private static final ResourceKey<LootTable> MAGMA_CUBE =
            ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace("entities/magma_cube"));

    private static final ResourceKey<LootTable> PIGLIN_BRUTE =
            ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace("entities/piglin_brute"));

    private static final ResourceKey<LootTable> WARDEN =
            ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace("entities/warden"));

    // private static final ResourceKey<LootTable> ZOMBIE =
    //         ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace("entities/zombie"));

    public static void initialize() {
        LootTableEvents.MODIFY.register(ModLootTableModifiers::apply);
    }

    private static void apply(ResourceKey<LootTable> key, FabricLootTableBuilder builder, LootTableSource source, HolderLookup.Provider provider) {
        //тестовый лут
        //if (key.identifier().equals(Identifier.withDefaultNamespace("blocks/short_grass"))) {
        //    LootPool.Builder poolBuilder = LootPool.lootPool()
        //            .setRolls(ConstantValue.exactly(1f))
        //            .when(LootItemRandomChanceCondition.randomChance(0.5f))
        //            .add(LootItem.lootTableItem(ModItems.MERCURILLIA_SEEDS)
        //                    .apply(SetItemCountFunction.setCount(UniformGenerator.between(0F, 1F))));

         //   builder.pool(poolBuilder.build());
        //}
//==============================================СУНДУКИ==============================================================
        //КЛАД
        if (key.equals(BuiltInLootTables.BURIED_TREASURE)) {
            LootPool.Builder poolBuilder = LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(ModItems.SEA_STONE)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 6))).setQuality(2).setWeight(3))
                    .add(EmptyLootItem.emptyItem().setWeight(1));

            builder.pool(poolBuilder.build());
        }
        //ДЖАНГЛ
        if (key.equals(BuiltInLootTables.JUNGLE_TEMPLE)) {
            LootPool.Builder poolBuilder = LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(ModItems.BLACK_RESIN_CLUMP)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2)))
                            .setQuality(2));

            builder.pool(poolBuilder.build());
        }
        //CОКРОВИЩНИЦА
        if (key.equals(BuiltInLootTables.SIMPLE_DUNGEON)) {
            LootPool.Builder poolBuilder = LootPool.lootPool()
                    .setRolls(UniformGenerator.between(1, 2)) // случайно 1, 2, 3 или 4 броска
                    .add(LootItem.lootTableItem(Items.GOLD_BLOCK).setWeight(1))
                    .add(LootItem.lootTableItem(ModItems.KARELITE_INGOT)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))).setQuality(2).setWeight(1))
                    .add(LootItem.lootTableItem(ModItems.PEARL_GARANT)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))).setQuality(2).setWeight(3));

            builder.pool(poolBuilder.build());
        }
        //ЭНД ГОРОД
        if (key.equals(BuiltInLootTables.END_CITY_TREASURE)) {
            LootPool.Builder poolBuilder = LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(ModItems.RAW_BISMUTH)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))).setQuality(2).setWeight(2))
                    .add(EmptyLootItem.emptyItem().setWeight(1));

            builder.pool(poolBuilder.build());
        }
        //ТРАЙЛ ЧЕМБЕРС
        //BuiltInLootTables.TRIAL_CHAMBERS_REWARD,
        //			LootTable.lootTable()
        //				.withPool(
        //					LootPool.lootPool()
        //						.setRolls(ConstantValue.exactly(1.0F))
        //						.add(NestedLootTable.lootTableReference(BuiltInLootTables.TRIAL_CHAMBERS_REWARD_RARE).setWeight(8))
        //						.add(NestedLootTable.lootTableReference(BuiltInLootTables.TRIAL_CHAMBERS_REWARD_COMMON).setWeight(2))
        //				)
        //				.withPool(
        //					LootPool.lootPool().setRolls(UniformGenerator.between(1.0F, 3.0F)).add(NestedLootTable.lootTableReference(BuiltInLootTables.TRIAL_CHAMBERS_REWARD_COMMON))
        //				)
        //				.withPool(
        //					LootPool.lootPool()
        //						.setRolls(ConstantValue.exactly(1.0F))
        //						.when(LootItemRandomChanceCondition.randomChance(0.25F))
        //						.add(NestedLootTable.lootTableReference(BuiltInLootTables.TRIAL_CHAMBERS_REWARD_UNIQUE))
        //				)

        if (key.equals(BuiltInLootTables.SPAWNER_TRIAL_CHAMBER_CONSUMABLES)) {
            LootPool.Builder poolBuilder = LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(ModItems.PEARL_GARANT)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2)))
                            .setWeight(1))
                    .add(EmptyLootItem.emptyItem().setWeight(19));

            builder.pool(poolBuilder.build());
        }

        //if (key.equals(BuiltInLootTables.SPAWNER_TRIAL_ITEMS_TO_DROP_WHEN_OMINOUS)) {
        //    tableBuilder.withPool(LootPool.lootPool()
        //    );
        //}

        //TRIAL_CHAMBERS_REWARD
        if (key.equals(BuiltInLootTables.TRIAL_CHAMBERS_REWARD_RARE)) {
            LootPool.Builder poolBuilder = LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(ModItems.PEARL_GARANT)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))).setWeight(1))
                    .add(EmptyLootItem.emptyItem().setWeight(19));

            builder.pool(poolBuilder.build());
        }

        if (key.equals(BuiltInLootTables.TRIAL_CHAMBERS_REWARD_OMINOUS_RARE)) {
            LootPool.Builder poolBuilder = LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(ModItems.PEARL_TITAN)
                            .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1))).setWeight(1))
                    .add(EmptyLootItem.emptyItem().setWeight(24));

            builder.pool(poolBuilder.build());
        }

        if (key.equals(ModLootTables.GOLDEN_VAULT_REWARD)) {
            LootPool.Builder mainPool = LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(12))
                    .add(LootItem.lootTableItem(ModItems.PEARL_GARANT)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 4))).setWeight(5).setQuality(1))
                    .add(LootItem.lootTableItem(ModItems.KARELITE_INGOT)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))).setWeight(3).setQuality(2))
                    .add(LootItem.lootTableItem(Items.DIAMOND)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))).setWeight(2).setQuality(1))
                    .add(LootItem.lootTableItem(Items.GOLD_INGOT)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))).setWeight(2).setQuality(1))
                    .add(LootItem.lootTableItem(Items.RAW_GOLD)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))).setWeight(2).setQuality(1))
                    .add(LootItem.lootTableItem(Items.GOLD_BLOCK)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))).setWeight(2).setQuality(1))
                    .add(LootItem.lootTableItem(Items.RAW_GOLD_BLOCK)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))).setWeight(2).setQuality(1));

            LootPool.Builder rarePool = LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(ModItems.PEARL_TITAN)
                            .when(LootItemRandomChanceCondition.randomChance(0.04f)));

            builder.pool(mainPool.build());
            builder.pool(rarePool.build());
        }

        if (key.equals(ModLootTables.VOIDED_VAULT_REWARD)) {
            LootPool.Builder mainPool = LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(5))
                    .add(LootItem.lootTableItem(ModItems.PEARL_GARANT)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(5, 7))).setWeight(4).setQuality(2))
                    .add(LootItem.lootTableItem(ModItems.RESONATING_CRYSTAL)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))).setWeight(2).setQuality(1))
                    .add(LootItem.lootTableItem(ModItems.INERT_CRYSTAL)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))).setWeight(2).setQuality(1))
                    .add(LootItem.lootTableItem(ModItems.SPACE_WATERMELON)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 4))).setWeight(1).setQuality(2))
                    .add(LootItem.lootTableItem(Items.CHORUS_FRUIT)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(6, 12))).setWeight(3).setQuality(1))
                    .add(LootItem.lootTableItem(ModItems.BISMUTHIN)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 8))).setWeight(3).setQuality(1))
                    .add(LootItem.lootTableItem(ModItems.RAW_BISMUTH)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 4))).setWeight(3).setQuality(1))
                    .add(LootItem.lootTableItem(ModItems.BISMUTHIN)
                            .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1))).setWeight(3).setQuality(2));

            LootPool.Builder rarePool = LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(Items.ELYTRA)
                            .setWeight(5).setQuality(5))
                    .add(LootItem.lootTableItem(ModItems.STORM_ELYTRA)
                            .setWeight(5).setQuality(5))
                    .add(LootItem.lootTableItem(ModItems.PEARL_TITAN)
                            .setWeight(40))
                    .add(EmptyLootItem.emptyItem()
                            .setWeight(950));

            builder.pool(mainPool.build());
            builder.pool(rarePool.build());
        }

//===============================================МОБЫ=====================================================
        //ВИЗЕР СКЕЛЕТ
        if (key.equals(WITHER_SKELETON)) {
            LootPool.Builder poolBuilder = LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(ModItems.BLACK_BONE)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 3))).setWeight(1))
                    .add(EmptyLootItem.emptyItem().setWeight(2));

            builder.pool(poolBuilder.build());
        }
        //МАГМА КУБ
        if (key.equals(MAGMA_CUBE)) {
            LootPool.Builder poolBuilder = LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(ModItems.CHARRED_STONE)
                            .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1))).setWeight(1))
                    .add(EmptyLootItem.emptyItem().setWeight(8));

            builder.pool(poolBuilder.build());
        }
        //И ТЫ, БРУТ?
        if (key.equals(PIGLIN_BRUTE)) {
            LootPool.Builder poolBuilder = LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(2))
                    .add(LootItem.lootTableItem(ModItems.GOLDEN_KEY)
                            .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1))).setWeight(2))
                    .add(EmptyLootItem.emptyItem().setWeight(18));

            builder.pool(poolBuilder.build());
        }
        //ВАРДЕН
        if (key.equals(WARDEN)) {
            LootPool.Builder poolBuilder = LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .add(LootItem.lootTableItem(Items.ECHO_SHARD)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2))).setWeight(1))
                    .add(EmptyLootItem.emptyItem().setWeight(1));

            builder.pool(poolBuilder.build());
        }
    }

}