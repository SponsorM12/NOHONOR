package zver.nohonor.custom_mechanics.protocol;

//Доступ к protected-полю LivingEntity.attackStrengthTicker (счётчик перезарядки атаки: растёт каждый тик, обнуляется ударом).
//Реализует его LivingEntityAttackTickerMixin. Нужен Ambidextrous: на время удара второй рукой в поле подставляется
//счётчик второй руки, чтобы ванильный Player.attack посчитал силу удара именно по ней.
public interface AttackTickerAccess {

    int nohonor$getAttackStrengthTicker();

    void nohonor$setAttackStrengthTicker(int value);

}