package zver.nohonor.loot;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import zver.nohonor.NOHONOR;

//Регистрация своих функций лута. Вызывается из NOHONOR.onInitialize() - до загрузки датапаков и таблиц лута
public final class ModLootFunctions {

    //"function": "nohonor:random_protocol"
    public static final MapCodec<RandomProtocolFunction> RANDOM_PROTOCOL = Registry.register(
            BuiltInRegistries.LOOT_FUNCTION_TYPE,
            Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, "random_protocol"),
            RandomProtocolFunction.MAP_CODEC);

    private ModLootFunctions() {
    }

    public static void initialize() {
        NOHONOR.LOGGER.info("Registering Loot Functions for " + NOHONOR.MOD_ID);
    }

}
