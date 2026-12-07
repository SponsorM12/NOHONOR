package zver.nohonor.effect.custom;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class OblivionEffect extends MobEffect {
    //ЗАБВЕНИЕ - пока эффект висит, ПАССИВНЫЕ протоколы не работают: все слоты, кроме Core (нейтральные и стихийные),
    //"забыты" - у них нет ни хуков, ни атрибутов, ни иммунитетов, ни покадровой логики. Протокол Core работает как обычно.
    //Протоколы никуда не деваются: их можно доставать и класть, а когда эффект кончится, они снова заработают сами.
    //Уровень эффекта ни на что не влияет.
    //Вся логика в одном месте - ProtocolManager.collectActive (единственная точка, через которую протоколы читаются)
    public OblivionEffect(MobEffectCategory category, int color) {
        super(category, color);
    }
}
