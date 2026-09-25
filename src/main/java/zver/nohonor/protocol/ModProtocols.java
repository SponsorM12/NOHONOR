package zver.nohonor.protocol;

import zver.nohonor.NOHONOR;
import zver.nohonor.item.ModItems;
import zver.nohonor.protocol.effect.custom.DamageBoostProtocolEffect;
import zver.nohonor.protocol.effect.custom.UndeadProtocolEffect;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ModProtocols {

    private static final Map<String, ProtocolRegistration> REGISTRY = new LinkedHashMap<>();

    //Стихия каждого эффекта здесь - ЗАГЛУШКА для обкатки модели данных,
    //не финальное балансное/тематическое решение
    public static final ProtocolRegistration DAMAGE_BOOST = register(new ProtocolRegistration(
            "damage_boost", 1, () -> ModItems.PROTOCOL_FURY,
            "protocol.nohonor.damage_boost.name", DamageBoostProtocolEffect::new
    ));

    public static final ProtocolRegistration UNDEAD = register(new ProtocolRegistration(
            "undead", 3, () -> ModItems.PROTOCOL_SILENCE,
            "protocol.nohonor.undead.name", UndeadProtocolEffect::new
    ));

    private static ProtocolRegistration register(ProtocolRegistration registration) {
        if (REGISTRY.putIfAbsent(registration.id(), registration) != null) {
            throw new IllegalStateException("Duplicate protocol id: " + registration.id());
        }
        return registration;
    }

    public static ProtocolRegistration get(String id) {
        return REGISTRY.get(id);
    }

    public static Collection<ProtocolRegistration> all() {
        return Collections.unmodifiableCollection(REGISTRY.values());
    }

    public static void initialize() {
        NOHONOR.LOGGER.info("Registering Protocols for " + NOHONOR.MOD_ID);
    }

}