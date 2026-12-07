package zver.nohonor.mixin.attribute;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zver.nohonor.attribute.ModAttributes;

//АТРИБУТЫ: критический шанс есть у всех живых сущностей (и у игрока в том числе - его supplier строится
//через createLivingAttributes). Без этой строки атрибут "не существует" у сущности: AttributeMap его не создаст
//(AttributeSupplier.createInstance вернёт null), а getValue упадёт с IllegalArgumentException.
//Работает и на клиенте: тот же класс, синхронизацию обеспечивает setSyncable(true).
@Mixin(LivingEntity.class)
public abstract class LivingEntityCriticalChanceMixin {

    @Inject(method = "createLivingAttributes", at = @At("RETURN"))
    private static void nohonor$addCriticalHitChance(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
        cir.getReturnValue().add(ModAttributes.CRITICAL_HIT_CHANCE, 0.0);
    }

}