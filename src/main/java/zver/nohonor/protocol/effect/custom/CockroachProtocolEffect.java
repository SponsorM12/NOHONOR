package zver.nohonor.protocol.effect.custom;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import zver.nohonor.NOHONOR;
import zver.nohonor.protocol.effect.ParamSpec;
import zver.nohonor.protocol.effect.ProtocolAttributeModifier;
import zver.nohonor.protocol.effect.ProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;
import java.util.Set;

//Cockroach: ползком игрок движется со скоростью бега (спринта), а игра считает его членистоногим.
//Скорость: ваниль замедляет ползущего на КЛИЕНТЕ - ввод умножается на атрибут SNEAKING_SPEED (0.3).
//Сервер лишь выставляет атрибуты, клиент получает их штатной синхронизацией:
//  1) SNEAKING_SPEED +0.7 -> 1.0 (потолок): ввод ползущего больше не режется;
//  2) MOVEMENT_SPEED +30% (ADD_MULTIPLIED_TOTAL) - тот же бонус, что ваниль даёт за спринт
//     (если спринт уже включён - не добавляем, чтобы не удвоить);
//  3) необязательная добавка crawl_speed_bonus_percent (по умолчанию 0) - сверх скорости бега.
//Модификаторы живут ТОЛЬКО пока игрок ползёт: обычный присед не затрагивается.
//Реакция запаздывает на 1-2 тика из-за синхронизации - это нормально.
//Параметры:
//  crawl_speed_bonus_percent - ещё +N% к скорости ПОЛЗКОМ поверх скорости бега (ADD_MULTIPLIED_TOTAL). По умолчанию 0
//Пример (ползёт на 50% быстрее бега): /give @s nohonor:protocol_freedom[nohonor:protocol_data={effects:[{effect:"cockroach",params:{crawl_speed_bonus_percent:50f}}]}]
public class CockroachProtocolEffect implements ProtocolEffect {

    public static final ParamSpec CRAWL_SPEED_BONUS_PERCENT =
            ParamSpec.number("crawl_speed_bonus_percent", 0.0f, -100.0f, 1000.0f);

    private static final double CRAWL_INPUT_BONUS = 0.7;   // 0.3 + 0.7 = 1.0
    private static final double SPRINT_SPEED_BONUS = 0.3;  // как у ванильного спринта

    private static final Identifier CRAWL_INPUT_ID = id("protocol_cockroach_crawl_input");
    private static final Identifier CRAWL_SPRINT_ID = id("protocol_cockroach_crawl_sprint");
    private static final Identifier CRAWL_BONUS_ID = id("protocol_cockroach_crawl_bonus");

    //#minecraft:arthropod - на него смотрит #sensitive_to_bane_of_arthropods
    private static final TagKey<EntityType<?>> ARTHROPOD =
            TagKey.create(Registries.ENTITY_TYPE, Identifier.withDefaultNamespace("arthropod"));

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.cockroach.desc";
    }

    @Override
    public List<ParamSpec> params() {
        return List.of(CRAWL_SPEED_BONUS_PERCENT);
    }

    @Override
    public List<ProtocolAttributeModifier> attributeModifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        //Если isVisuallyCrawling недоступен (protected), замени на: player.hasPose(Pose.SWIMMING) && !player.isInWater()
        boolean crawling = player.isVisuallyCrawling();
        boolean needSprintBonus = crawling && !player.isSprinting();
        double extra = 0.0;
        if (crawling) {
            for (ProtocolEffectEntry entry : entries) {
                extra += entry.number(CRAWL_SPEED_BONUS_PERCENT) / 100.0;
            }
        }
        return List.of(
                new ProtocolAttributeModifier(Attributes.SNEAKING_SPEED, CRAWL_INPUT_ID,
                        crawling ? CRAWL_INPUT_BONUS : 0.0, AttributeModifier.Operation.ADD_VALUE),
                new ProtocolAttributeModifier(Attributes.MOVEMENT_SPEED, CRAWL_SPRINT_ID,
                        needSprintBonus ? SPRINT_SPEED_BONUS : 0.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL),
                new ProtocolAttributeModifier(Attributes.MOVEMENT_SPEED, CRAWL_BONUS_ID,
                        extra, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    @Override
    public Set<TagKey<EntityType<?>>> treatedAsTags() {
        return Set.of(ARTHROPOD);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(NOHONOR.MOD_ID, path);
    }

}
