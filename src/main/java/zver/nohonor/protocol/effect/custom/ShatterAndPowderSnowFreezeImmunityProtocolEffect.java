package zver.nohonor.protocol.effect.custom;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import zver.nohonor.effect.ModEffects;
import zver.nohonor.protocol.effect.ImmunityProtocolEffect;
import zver.nohonor.protocol.effect.ProtocolEffectEntry;

import java.util.List;

//Shatter And Powder Snow Freeze Immunity: два иммунитета в одном протоколе.
//  1) Раскол (ModEffects.SHATTER): не накладывается, уже висящий снимается (как у Shatter Immunity);
//  2) "Заморозка" = ванильное замерзание в рыхлом снегу (своего эффекта "Заморозка" в моде нет, Max подтвердил):
//     шкала льда не копится, ледяной урон не наносится, замедление от льда не появляется, рамка льда на экране не висит.
//     Само замерзание на сервере отключает миксин на LivingEntity.canFreeze (LivingEntityProtocolDamageMixin) - так же,
//     как ваниль делает для кожаных ботинок. Но одного миксина мало, из-за клиента:
//       - в 26.x лёд в рыхлом снегу копит КЛИЕНТ сам (+1 за тик, ваниль считает блоки и на клиенте игрока);
//         слоты протоколов на клиенте пусты, поэтому для клиента canFreeze() остаётся true, и он честно набирает 140 - рамка на экране;
//       - таять лёд умеет только СЕРВЕР, а у сервера лёд всё время 0: значение не меняется, и клиенту ничего не отправляется.
//         Рамка висела вечно и пропадала только после снятия протокола (сервер сам начинал считать лёд и слал значения).
//     Поэтому onTick сам "пересылает" клиенту нулевой лёд: каждый тик, пока игрок в рыхлом снегу, и два раза в секунду всегда.
//     Клиент успевает набрать 1-2 из 140 - это незаметно (рамка не видна, сердца не замёрзшие).
//Рыхлый снег как блок продолжает вязнуть (замедление ногами из блока остаётся): иммунитет именно к замерзанию.
//Параметров нет.
//Пример: /give @s nohonor:protocol_neutral[nohonor:protocol_data={effects:[{effect:"shatter_and_powder_snow_freeze_immunity"}]}]
public class ShatterAndPowderSnowFreezeImmunityProtocolEffect extends ImmunityProtocolEffect {

    //Раз в сколько тиков пересылать клиенту нулевой лёд, даже когда игрок не в рыхлом снегу (страховка от гонок клиента и сервера)
    private static final int RESYNC_INTERVAL_TICKS = 10;

    @Override
    public String descriptionKey() {
        return "protocol.nohonor.shatter_and_powder_snow_freeze_immunity.desc";
    }

    @Override
    protected List<Holder<MobEffect>> blockedEffects() {
        return List.of(ModEffects.SHATTER);
    }

    @Override
    public void onTick(ServerPlayer player, List<ProtocolEffectEntry> entries) {
        super.onTick(player, entries);
        if (player.isFreezing()) {
            //Лёд уже был на игроке (протокол надели позже): сбрасываем сразу. Значение меняется - клиент получит 0 сам
            player.clearFreeze();
        } else if (player.isInPowderSnow || player.tickCount % RESYNC_INTERVAL_TICKS == 0) {
            //У сервера лёд уже 0 и не меняется, поэтому ваниль клиенту его не шлёт, а клиент мог накопить своё.
            //Меняем 0 -> 1 -> 0 в одном тике: значение помечается изменённым и уходит клиенту уже нулём
            player.setTicksFrozen(1);
            player.setTicksFrozen(0);
        }
    }

}
