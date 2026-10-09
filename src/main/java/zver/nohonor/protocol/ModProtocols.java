package zver.nohonor.protocol;

import zver.nohonor.NOHONOR;
import zver.nohonor.item.ModItems;
import zver.nohonor.protocol.effect.custom.*;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class ModProtocols {

    private static final Map<String, ProtocolRegistration> REGISTRY = new LinkedHashMap<>();


    public static final ProtocolRegistration AMBIDEXTROUS = register(new ProtocolRegistration(
            "ambidextrous", 1, () -> ModItems.PROTOCOL_NEUTRAL,
            "protocol.nohonor.ambidextrous.name", AmbidextrousProtocolEffect::new
    ));

    public static final ProtocolRegistration DAMAGE_BOOST = register(new ProtocolRegistration(
            "damage_boost", 1, () -> ModItems.PROTOCOL_FURY,
            "protocol.nohonor.damage_boost.name", DamageBoostProtocolEffect::new
    ));

    public static final ProtocolRegistration OGRE = register(new ProtocolRegistration(
            "ogre", 1, () -> ModItems.PROTOCOL_CALM,
            "protocol.nohonor.ogre.name", OgreProtocolEffect::new
    ));

    public static final ProtocolRegistration BULLETPROOF = register(new ProtocolRegistration(
            "bulletproof", 1, () -> ModItems.PROTOCOL_CALM,
            "protocol.nohonor.bulletproof.name", BulletproofProtocolEffect::new
    ));

    public static final ProtocolRegistration COCKROACH = register(new ProtocolRegistration(
            "cockroach", 1, () -> ModItems.PROTOCOL_FREEDOM,
            "protocol.nohonor.bulletproof.name", CockroachProtocolEffect::new
    ));

    public static final ProtocolRegistration INVOKER = register(new ProtocolRegistration(
            "invoker", 1, () -> ModItems.PROTOCOL_VOICE,
            "protocol.nohonor.invoker.name", InvokerProtocolEffect::new
    ));

    public static final ProtocolRegistration UNDEAD = register(new ProtocolRegistration(
            "undead", 3, () -> ModItems.PROTOCOL_SILENCE,
            "protocol.nohonor.undead.name", UndeadProtocolEffect::new
    ));

    public static final ProtocolRegistration VOID_CURSE = register(new ProtocolRegistration(
            "void_curse", 1, () -> ModItems.PROTOCOL_SILENCE,
            "protocol.nohonor.void_curse.name", VoidCurseProtocolEffect::new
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