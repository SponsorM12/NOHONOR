package zver.nohonor.protocol.effect;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

//Один сработавший Тотем бессмертия: контекст для ProtocolEffect.onTotemUsed. Создаётся ProtocolManager на каждое срабатывание
//и одним и тем же объектом обходит протоколы всех игроков - так протоколы могут договариваться (см. claim()).
//Предмет-тотем к этому моменту уже потрачен ванилью (или нашим кодом, если он взят из инвентаря): здесь только его копия.
public final class TotemUse {

    private final LivingEntity user;
    private final ItemStack totem;
    private final DamageSource killingBlow;
    private final InteractionHand hand;
    private boolean claimed;

    public TotemUse(LivingEntity user, ItemStack totem, DamageSource killingBlow, InteractionHand hand) {
        this.user = user;
        this.totem = totem;
        this.killingBlow = killingBlow;
        this.hand = hand;
    }

    //Чей тотем сработал. Обычно игрок, но тотем из руки сработает и у моба, если ему его выдали
    public LivingEntity user() {
        return this.user;
    }

    //Копия сработавшего тотема, ровно один предмет (со всеми компонентами). Менять её нельзя: отдавать дальше - только .copy()
    public ItemStack totem() {
        return this.totem;
    }

    //Смертельный удар, который тотем отбил. Тот, кто его нанёс, - killingBlow().getEntity() (для стрелы это стрелок)
    public DamageSource killingBlow() {
        return this.killingBlow;
    }

    //Рука, из которой взят тотем. null - тотем сработал из инвентаря (протокол Inventory Totem Activation)
    public InteractionHand hand() {
        return this.hand;
    }

    //Предмет-тотем может достаться только кому-то одному: тот, кто его забрал, помечает его. Остальные видят isClaimed()
    public boolean isClaimed() {
        return this.claimed;
    }

    public void claim() {
        this.claimed = true;
    }

}
