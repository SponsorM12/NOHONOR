package zver.nohonor.protocol.effect;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;
import java.util.Set;

public interface ProtocolEffect {
    String descriptionKey();

    //null по умолчанию - у эффекта просто нет расширенного описания,
    //существующие DamageBoostProtocolEffect/UndeadProtocolEffect/заглушки
    //трогать не нужно вообще
    default String extendedDescriptionKey() {
        return null;
    }

    //Описание именованных параметров эффекта - всего, что можно писать в params в /give.
    //По нему ProtocolManager ловит опечатки: неизвестное имя параметра попадает в лог как предупреждение.
    //null (по умолчанию) = эффект свои параметры не описывает, проверки нет - так остаются старые эффекты
    default List<ParamSpec> params() {
        return null;
    }

    //Значение, которое берётся, если во флаге не задано value (value == 0, см. ProtocolEffectEntry.CODEC).
    //Им же заполняется стак в креатив-вкладке (ProtocolRegistration.createStack)
    default float defaultValue() {
        return 0.0f;
    }

    //Итоговое value одного флага с учётом значения по умолчанию
    default float valueOf(ProtocolEffectEntry entry) {
        return entry.value() != 0.0f ? entry.value() : defaultValue();
    }

    //ХУК: игрок с этим протоколом наносит урон.
    //Вызывается на сервере из LivingEntityProtocolDamageMixin ДО брони/чар/Стойкости
    //(в самом начале hurtServer), поэтому изменённый урон честно проходит все ваниль-расчёты.
    //  entries - ВСЕ флаги именно этого эффекта у атакующего (по всем 5 слотам, в порядке слотов):
    //            так эффект сам решает, как складывать дубликаты (сумма, максимум, ...)
    //Вернуть нужно новое значение урона (по умолчанию - без изменений).
    default float modifyDealtDamage(ServerPlayer attacker, LivingEntity victim, DamageSource source,
                                    float damage, List<ProtocolEffectEntry> entries) {
        return damage;
    }

    //ХУК (спасение от смерти): игрок с этим протоколом получил смертельный удар. Вызывается на сервере из LivingEntityTotemMixin в самом начале
    //проверки Тотема бессмертия - РАНЬШЕ, чем ваниль заглянет в руки, поэтому такой эффект работает как "тотем без предмета": тотемы остаются целы.
    //Не вызывается, если на игроке висит Блок воскрешения (NO_REVIVE) или удар пробивает неуязвимость (/kill, Пустота) - как и у обычного тотема.
    //Вызывается только в момент смертельного удара (здоровье уже 0 или меньше), а не каждый тик.
    //Вернуть true - эффект сам спас игрока: он обязан сам поставить здоровье выше нуля. Первый же спасший эффект решает, остальные не спрашиваются.
    //Тотемом такое спасение не считается: хук onTotemUsed от него не вызывается (предмета нет).
    //  source  - смертельный удар
    //  entries - ВСЕ флаги именно этого эффекта у игрока
    default boolean preventDeath(ServerPlayer player, DamageSource source, List<ProtocolEffectEntry> entries) {
        return false;
    }

    //ХУК (тотем сработал): Тотем бессмертия СПАС чью-то жизнь. Вызывается на сервере из LivingEntityTotemMixin сразу после того, как ваниль
    //(или протокол Inventory Totem Activation) потратила предмет и применила его эффекты: здоровье уже 1, эффекты тотема уже наложены.
    //Вызывается у ВСЕХ живых игроков измерения (не наблюдателей) с этим протоколом, а не только у владельца тотема:
    //use.user() - тот, чей тотем сработал, owner - игрок, чей протокол слушает. Порядок: сначала сам владелец тотема, потом остальные от ближнего к дальнему.
    //Хук не отменяет и не откладывает сработавший тотем: тот, кто его использовал, уже спасён.
    //  owner   - игрок, чей протокол вызван (может совпадать с use.user())
    //  use     - контекст срабатывания: чей тотем, его копия, смертельный удар, рука (см. TotemUse)
    //  entries - ВСЕ флаги именно этого эффекта у owner
    default void onTotemUsed(ServerPlayer owner, TotemUse use, List<ProtocolEffectEntry> entries) {
    }

    //ХУК (возрождение): игрок с этим протоколом умер и возродился (не возврат из Энда). Вызывается из Fabric-события ServerPlayerEvents.COPY_FROM
    //(см. ProtocolManager.copyProtocols) уже ПОСЛЕ того, как ваниль заполнила нового игрока и протоколы перенесены в его слоты.
    //Здесь эффект переносит на нового игрока то, что должно пережить смерть (инвентарь, опыт).
    //  oldPlayer - прежний игрок (мёртвый, ещё не удалён); newPlayer - новый
    //  entries   - ВСЕ флаги именно этого эффекта у нового игрока
    default void onRespawn(ServerPlayer oldPlayer, ServerPlayer newPlayer, List<ProtocolEffectEntry> entries) {
    }

    //ХУК (атрибуты): модификаторы атрибутов, которые игрок получает, пока протокол надет
    //(как у зелий: Сила, Гигант и т.д.). Добавлять и снимать вручную ничего не нужно:
    //ProtocolManager.syncAttributes раз в тик сам ставит, обновляет и снимает их.
    //  entries - все флаги этого эффекта у игрока (пустой список, если протокол не надет)
    //ВАЖНО: набор модификаторов (атрибут + id) НЕ должен зависеть от entries, иначе менеджер не поймёт,
    //что снимать, когда протокол сняли. От entries и от состояния игрока может зависеть только amount.
    //id должен быть уникален в моде (формат: protocol_<эффект>_<что>)
    default List<ProtocolAttributeModifier> attributeModifiers(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        return List.of();
    }

    default boolean flatDamage() {
        return false;
    }

    //ХУК: игрок с этим протоколом умирает.
    //Вызывается на сервере из ServerPlayerProtocolMixin в самом начале ServerPlayer.die:
    //инвентарь ещё цел, лут ещё не выпал. НЕ вызывается, если смерть отменил Тотем бессмертия.
    default void onDeath(ServerPlayer player, DamageSource source, List<ProtocolEffectEntry> entries) {
    }

    //ХУК: игрок с этим протоколом получает урон.
    //Вызывается на сервере из LivingEntityProtocolDamageMixin в самом начале hurtServer -
    //ДО брони/чар/Стойкости (как и modifyDealtDamage), поэтому изменённый урон проходит все ваниль-расчёты.
    //  entries - ВСЕ флаги именно этого эффекта у жертвы (по слотам, в порядке слотов)
    //Вернуть нужно новое значение урона (по умолчанию - без изменений).
    default float modifyIncomingDamage(ServerPlayer victim, DamageSource source,
                                       float damage, List<ProtocolEffectEntry> entries) {
        return damage;
    }

    //ХУК (тик): раз в серверный тик, пока игрок жив (не наблюдатель) и протокол надет.
    default void onTick(ServerPlayer player, List<ProtocolEffectEntry> entries) {
    }

    //ХУК (после удара): игрок с этим протоколом НАНЁС удар, и удар ПРОШЁЛ (hurtServer вернул true:
    //цель не неуязвима, удар не отбит щитом целиком). Вызывается на сервере из LivingEntityProtocolDamageMixin
    //в самом конце hurtServer - когда урон уже нанесён. Для урона самому себе не вызывается.
    //  damage  - урон удара на входе в ваниль-расчёт: с бонусами протоколов самого бьющего, но ДО срезов протоколов жертвы и ДО брони
    //  dealt   - сколько жертва РЕАЛЬНО потеряла (здоровье + золотые сердца) после брони, чар, Стойкости и окна неуязвимости.
    //            Если удар убил жертву или поднял её на Тотеме бессмертия, число неточное (здоровье упёрлось в 0 или вернулось к 1)
    //  entries - ВСЕ флаги именно этого эффекта у бьющего
    default void afterDamageDealt(ServerPlayer attacker, LivingEntity victim, DamageSource source,
                                  float damage, float dealt, List<ProtocolEffectEntry> entries) {
    }

    //ХУК (отмена урона): можно ли игроку-жертве получить этот урон. false = урон отменяется ЦЕЛИКОМ: нет ни потери здоровья,
    //ни красной вспышки, ни отбрасывания, ни окна неуязвимости - как будто урона не было.
    //Вызывается на сервере из LivingEntityProtocolDamageMixin в самом начале hurtServer. Один запретивший протокол - и урон отменён.
    //  damage  - урон на входе (до протоколов)
    //  entries - ВСЕ флаги именно этого эффекта у жертвы
    default boolean allowIncomingDamage(ServerPlayer victim, DamageSource source,
                                        float damage, List<ProtocolEffectEntry> entries) {
        return true;
    }

    //ХУК (надевание): протокол только что стал активным - в прошлый тик его в слотах не было, а теперь есть.
    //Срабатывает и когда игрок заходит в мир (или возрождается) с уже надетым протоколом - объект игрока при этом новый.
    //Вызывается раньше атрибутов и onTick того же тика.
    //  entries - все флаги этого эффекта у игрока
    default void onEquipped(ServerPlayer player, List<ProtocolEffectEntry> entries) {
    }

    //ХУК (снятие): протокол перестал быть активным (убрали из слота, заменили предметом без этого эффекта).
    //Здесь эффект убирает за собой то, что оставил на игроке: висящие эффекты зелий, своё состояние.
    //НЕ вызывается, когда игрок выходит с сервера или умирает: протоколы при этом остаются надетыми,
    //а объект игрока просто исчезает (после входа или респауна сработает onEquipped).
    //Если заменить один предмет с этим эффектом другим предметом с этим же эффектом, протокол всё время "надет": ни одно событие не сработает.
    default void onUnequipped(ServerPlayer player) {
    }

    //ХУК (после получения урона): игрок с этим протоколом ПОЛУЧИЛ удар, и удар ПРОШЁЛ (hurtServer вернул true) - зеркало afterDamageDealt
    //для жертвы. Вызывается на сервере из LivingEntityProtocolDamageMixin в самом конце hurtServer жертвы-игрока, если она жива,
    //и ПОСЛЕ хука afterDamageDealt бьющего: эффекты, которые удар только что наложил (Хрупкость от крита), можно сразу снять.
    //Вызывается и тогда, когда золотые сердца поглотили весь урон. Контекст удара (AttackContext) в этот момент ещё действует.
    //  entries - ВСЕ флаги именно этого эффекта у жертвы
    default void afterDamageTaken(ServerPlayer victim, DamageSource source, List<ProtocolEffectEntry> entries) {
    }

    //ХУК (потолок урона): верхний предел урона, который игрок-жертва получит за один раз. Вызывается в самом конце расчёта урона:
    //ПОСЛЕ брони, Сопротивления и чар Защиты, но ДО золотых сердец (Поглощения) и Стойкости. Урон, пробивающий неуязвимость
    //(/kill, Пустота), сюда не попадает. Вернуть нужно новое значение урона (по умолчанию - без изменений); больше входного возвращать незачем.
    //  damage  - урон на входе (после брони, Сопротивления и чар Защиты)
    //  entries - ВСЕ флаги именно этого эффекта у жертвы
    default float capIncomingDamage(ServerPlayer victim, DamageSource source,
                                    float damage, List<ProtocolEffectEntry> entries) {
        return damage;
    }

    //ХУК (пробитие брони): какую ДОЛЮ действия брони цели игнорирует эта атака игрока: 0.0 = ничего, 0.25 = 25%, 1.0 = броня не работает.
    //Работает как ванильное зачарование Пролом (Breach): броня считается как обычно, а потом снижение урона бронёй ослабляется
    //на эту долю. Только броня (очки и Твёрдость): чары Защиты и Сопротивление не затрагиваются.
    //Доли ВСЕХ эффектов объединяются по остаткам: 25% и 20% дают 1 - 0.75 * 0.8 = 40%, а не 45%.
    //Вызывается на сервере из LivingEntityProtocolDamageMixin на расчёте брони жертвы. Не вызывается для урона самому себе.
    //  source  - удар: по нему эффект решает, ближний он или снаряд и чем нанесён (CombatUtil)
    //  entries - ВСЕ флаги именно этого эффекта у бьющего
    default float armorPenetration(ServerPlayer attacker, LivingEntity victim, DamageSource source,
                                   List<ProtocolEffectEntry> entries) {
        return 0.0f;
    }

    //ХУК (лечение): множит каждое лечение игрока, которое ваниль делает через LivingEntity.heal (Регенерация, Мгновенное исцеление,
    //сытость, золотые яблоки, Регенерация Тотема, лечение других протоколов). Прямая установка здоровья (setHealth, воскрешение
    //Тотемом на 1 здоровье) и золотые сердца сюда не попадают. Вернуть нужно новое значение лечения. Эффекты применяются по очереди,
    //каждый получает результат предыдущего (множители перемножаются).
    //  entries - ВСЕ флаги именно этого эффекта у игрока
    default float modifyHealing(ServerPlayer player, float amount, List<ProtocolEffectEntry> entries) {
        return amount;
    }

    //ХУК ("исцеление вредит"): превращает игрока в "нежить для зелий" - Мгновенное исцеление вредит ему, Мгновенный урон лечит
    //(ваниль для нежити спрашивает об этом isInvertedHealAndHarm). Хоть один протокол сказал true - значит, так и есть.
    //  entries - ВСЕ флаги именно этого эффекта у игрока
    default boolean invertsHealAndHarm(List<ProtocolEffectEntry> entries) {
        return false;
    }

    //ХУК (критический удар - решение): за или против критического удара игрока. Спрашивается из PlayerAttackChargeMixin при каждом
    //ближнем ударе игрока с зарядом атаки больше 90% - сразу после ванильной проверки "это крит?" (Player.canCriticalAttack).
    //  FORCE - сделать удар критическим, даже если ваниль так не считает; DENY - запретить критический удар.
    //DENY сильнее всего: один запретивший протокол - и крита нет, даже ванильного. FORCE работает, только если нет DENY.
    //  target  - цель удара; entries - ВСЕ флаги именно этого эффекта у бьющего
    default CritVote criticalVote(ServerPlayer attacker, Entity target, List<ProtocolEffectEntry> entries) {
        return CritVote.NONE;
    }

    //ХУК (критический удар - множитель): во сколько раз этот эффект усиливает КРИТ-множитель ванили (x1.5 в Player.attack).
    //Спрашивается, когда удар уже решено считать критическим. Множители всех эффектов ПЕРЕМНОЖАЮТСЯ: бонусы +50% и +100% дают
    //x1.5 x x2.0 = x3.0 к ванильным x1.5, то есть x4.5 к урону оружия. 1.0 (по умолчанию) = без изменений
    //  target  - цель удара; entries - ВСЕ флаги именно этого эффекта у бьющего
    default float criticalMultiplier(ServerPlayer attacker, Entity target, List<ProtocolEffectEntry> entries) {
        return 1.0f;
    }

    //ХУК (критический удар - отбрасывание): ДОПОЛНИТЕЛЬНОЕ отбрасывание цели при критическом ударе - в тех же единицах, что считает
    //ваниль по чарам (Отбрасывание I = 0.5, II = 1.0). Добавка складывается с ванильным отбрасыванием удара: цель отлетает по взгляду
    //бьющего, как от чара. 0.0 (по умолчанию) = без добавки
    //  target  - цель удара; entries - ВСЕ флаги именно этого эффекта у бьющего
    default float criticalKnockback(ServerPlayer attacker, Entity target, List<ProtocolEffectEntry> entries) {
        return 0.0f;
    }


    //ХУК (эффекты зелий): можно ли наложить на игрока этот эффект. false = иммунитет.
    //Вызывается из Fabric-события ServerMobEffectEvents.ALLOW_ADD. Уже висящие эффекты не снимает - для этого onTick.
    default boolean allowEffect(ServerPlayer player, MobEffectInstance effect, List<ProtocolEffectEntry> entries) {
        return true;
    }

    //ХУК ("игра считает игрока кем-то"): теги типов сущностей, к которым игрок относится, пока протокол надет.
    //Действует на data-driven проверки типа сущности (EntityTypePredicate), в первую очередь на чары.
    default Set<TagKey<EntityType<?>>> treatedAsTags() {
        return Set.of();
    }

    default Set<TagKey<EntityType<?>>> treatedAsTags(List<ProtocolEffectEntry> entries) {
        return treatedAsTags();
    }

}