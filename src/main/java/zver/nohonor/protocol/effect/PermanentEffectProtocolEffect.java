package zver.nohonor.protocol.effect;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import zver.nohonor.protocol.effect.util.EffectUtil;
import zver.nohonor.protocol.effect.util.PlayerState;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

//База для протоколов "постоянный эффект зелья": пока протокол надет, на игроке висит эффект (Сила, Скорость, ...),
//как только протокол сняли - эффект пропадает.
//
//Как писать новый (5-10 строк):
//  public class PermanentXProtocolEffect extends PermanentEffectProtocolEffect {
//      public static final ParamSpec AMPLIFIER = ParamSpec.number("amplifier", 1.0f, 0.0f, 255.0f);
//      public PermanentXProtocolEffect() { super(() -> MobEffects.X, AMPLIFIER); }
//      @Override public String descriptionKey() { return "protocol.nohonor.permanent_x.desc"; }
//  }
//Если уровень настраивать не нужно (у эффекта нет уровней), вместо AMPLIFIER передай null: уровень всегда 0.
//
//Как это работает:
//  - эффект накладывается БЕССРОЧНО (длительность -1, в интерфейсе вместо таймера значок бесконечности) и больше не обновляется;
//  - каждый тик проверяется, что эффект на месте и не слабее нужного: если его сняли (молоко, смерть, /effect clear),
//    он вернётся в течение тика;
//  - своё зелье того же эффекта работает по ванильным правилам: сильнее и короче - перекрывает наш на время действия
//    (наш прячется под ним и возвращается после), слабее - наш остаётся;
//  - снятие протокола: бессрочный эффект снимается сразу (onUnequipped).
//Общие параметры (в /give в params):
//  amplifier      - уровень эффекта с нуля, как в ванили (1 = второй уровень). Только если эффект его допускает
//  show_particles - показывать частицы (по умолчанию да)
//  show_icon      - показывать значок эффекта в интерфейсе (по умолчанию да)
//Несколько флагов одного протокола: берётся наибольший уровень, частицы и значок - если включены у любого.
public abstract class PermanentEffectProtocolEffect implements ProtocolEffect {

    public static final ParamSpec SHOW_PARTICLES = ParamSpec.toggle("show_particles", true);
    public static final ParamSpec SHOW_ICON = ParamSpec.toggle("show_icon", true);

    //Игроки, за которыми надо присмотреть (см. onUnequipped / sweepOrphans).
    //Привязано к объекту игрока: после выхода или смерти старая запись не переходит на нового игрока (см. PlayerState)
    private static final PlayerState<Set<Holder<MobEffect>>> ORPHAN_WATCH = new PlayerState<>(HashSet::new);

    private final Supplier<Holder<MobEffect>> effect;
    private final ParamSpec amplifierSpec;

    //effect - поставщик, а не сам эффект: так модовые эффекты читаются только в момент использования
    //amplifierSpec - параметр уровня (null = у эффекта нет уровней, всегда 0)
    protected PermanentEffectProtocolEffect(Supplier<Holder<MobEffect>> effect, ParamSpec amplifierSpec) {
        this.effect = effect;
        this.amplifierSpec = amplifierSpec;
    }

    //Параметры конкретного эффекта сверх общих (например, refresh_cooldown у Поглощения)
    protected List<ParamSpec> extraParams() {
        return List.of();
    }

    //Вызывается, когда эффект только что наложен или поднят до нужного уровня. Нужные уровню действия - здесь
    protected void onApplied(ServerPlayer player, int amplifier) {
    }

    @Override
    public final List<ParamSpec> params() {
        List<ParamSpec> all = new ArrayList<>();
        if (this.amplifierSpec != null) {
            all.add(this.amplifierSpec);
        }
        all.add(SHOW_PARTICLES);
        all.add(SHOW_ICON);
        all.addAll(extraParams());
        return all;
    }

    //Нужный уровень: наибольший по всем флагам (не меньше 0)
    protected final int wantedAmplifier(List<ProtocolEffectEntry> entries) {
        if (this.amplifierSpec == null) {
            return 0;
        }
        int best = 0;
        for (ProtocolEffectEntry entry : entries) {
            best = Math.max(best, Math.round(entry.number(this.amplifierSpec)));
        }
        return best;
    }

    private static MobEffectInstance create(Holder<MobEffect> effect, int amplifier, boolean particles, boolean icon) {
        return new MobEffectInstance(effect, EffectUtil.INFINITE_DURATION, amplifier, false, particles, icon);
    }

    //Привести эффект на игроке в соответствие с протоколом
    protected final void ensure(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        Holder<MobEffect> holder = this.effect.get();
        int amplifier = wantedAmplifier(entries);
        boolean particles = ProtocolEffectEntry.anyToggle(entries, SHOW_PARTICLES);
        boolean icon = ProtocolEffectEntry.anyToggle(entries, SHOW_ICON);

        MobEffectInstance current = player.getEffect(holder);
        if (current == null || current.getAmplifier() < amplifier) {
            if (player.addEffect(create(holder, amplifier, particles, icon))) {
                onApplied(player, amplifier);
            }
        } else if (EffectUtil.isInfinite(current)
                && (current.getAmplifier() != amplifier || current.isVisible() != particles || current.showIcon() != icon)) {
            //Наш бессрочный эффект, но настройки стали другими (протокол заменили на другой с тем же id, но с другими params):
            //ванильное наложение сильнее/слабее не заменит, поэтому подменяем экземпляр напрямую
            player.forceAddEffect(create(holder, amplifier, particles, icon), null);
        }
    }

    @Override
    public void onTick(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        ensure(player, entries);
    }

    @Override
    public void onEquipped(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        //Протокол надели снова - присматривать за хвостами прошлого раза больше не нужно
        Set<Holder<MobEffect>> watched = ORPHAN_WATCH.peek(player);
        if (watched != null) {
            watched.remove(this.effect.get());
            if (watched.isEmpty()) {
                ORPHAN_WATCH.remove(player);
            }
        }
    }

    @Override
    public void onUnequipped(ServerPlayer player) {
        Holder<MobEffect> holder = this.effect.get();
        MobEffectInstance current = player.getEffect(holder);
        if (current == null) {
            return;
        }
        if (EffectUtil.isInfinite(current)) {
            player.removeEffect(holder);
        } else {
            //Сверху висит чужое зелье, а под ним мог спрятаться наш бессрочный эффект (ваниль прячет слабый эффект под сильным
            //и возвращает его, когда сильный кончится). Увидеть спрятанное мы не можем, поэтому присматриваем:
            //как только бессрочный эффект всплывёт - снимаем (sweepOrphans)
            ORPHAN_WATCH.get(player).add(holder);
        }
    }

    //Раз в тик для каждого игрока (вызывает ProtocolManager). Снимает бессрочные эффекты, всплывшие после снятия протокола.
    //Пока присматривать не за кем (почти всегда) - один вызов isEmpty()
    public static void sweepOrphans(ServerPlayer player) {
        if (ORPHAN_WATCH.isEmpty()) {
            return;
        }
        Set<Holder<MobEffect>> watched = ORPHAN_WATCH.peek(player);
        if (watched == null) {
            return;
        }
        Iterator<Holder<MobEffect>> iterator = watched.iterator();
        while (iterator.hasNext()) {
            Holder<MobEffect> holder = iterator.next();
            MobEffectInstance current = player.getEffect(holder);
            if (current == null) {
                iterator.remove();
            } else if (EffectUtil.isInfinite(current)) {
                player.removeEffect(holder);
                iterator.remove();
            }
        }
        if (watched.isEmpty()) {
            ORPHAN_WATCH.remove(player);
        }
    }

}
