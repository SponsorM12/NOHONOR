package zver.nohonor.entity.custom.flying_loot;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import zver.nohonor.entity.ModEntityTypes;

//ЛЕТЯЩИЙ ЛУТ - чисто декоративная сущность для Quick Stack.
//ВАЖНО: перенос предмета УЖЕ произошёл на сервере до её спавна (см. QuickStackHandler) -
//эта сущность ничего не переносит, только красиво это показывает.
//
//Намеренно НЕ наследуется от ItemEntity: иначе на неё сработал бы существующий
//ItemEntitySpecialBehaviorMixin (SpecialItemBehavior) - Люмель превращал бы воду
//под собой в лёд на лету, Лютый - "взрывался" бы над водой, и т.д. Декорации
//это не нужно, поэтому берём голый Entity + собственная простая физика,
//по образцу RisingBlockEntity.
public class FlyingLootEntity extends Entity {

    private static final EntityDataAccessor<ItemStack> DATA_ITEM =
            SynchedEntityData.defineId(FlyingLootEntity.class, EntityDataSerializers.ITEM_STACK);

    private static final double SPEED = 0.32; //блоков за тик
    private static final double ARRIVAL_DISTANCE = 0.35;
    private static final int MAX_LIFETIME = 60; //страховка ~3 сек, если цель недостижима

    //Нужна только серверу для расчёта направления каждый тик - синхронизировать
    //клиентам не требуется, они и так видят интерполированное движение через
    //обычный трекер сущностей (как и с RisingBlockEntity)
    private BlockPos target = BlockPos.ZERO;
    private int age;

    public FlyingLootEntity(EntityType<? extends FlyingLootEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true; //летит сквозь блоки/игроков - чистая декорация, не физический объект
    }

    public FlyingLootEntity(Level level) {
        this(ModEntityTypes.FLYING_LOOT, level);
    }

    public static FlyingLootEntity launch(Level level, Vec3 from, BlockPos target, ItemStack visual) {
        FlyingLootEntity entity = new FlyingLootEntity(level);
        entity.setPos(from.x, from.y +0.3f, from.z);
        entity.xo = from.x;
        entity.yo = from.y;
        entity.zo = from.z;
        entity.target = target.immutable();
        entity.setItem(visual);
        level.addFreshEntity(entity);
        return entity;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_ITEM, ItemStack.EMPTY);
    }

    public ItemStack getItem() {
        return this.entityData.get(DATA_ITEM);
    }

    public void setItem(ItemStack stack) {
        this.entityData.set(DATA_ITEM, stack.copy());
    }

    public int getAge() {
        return this.age;
    }

    @Override
    public void tick() {
        this.move(MoverType.SELF, this.getDeltaMovement());

        if (this.level() instanceof ServerLevel serverLevel) {
            this.age++;

            Vec3 targetCenter = Vec3.atCenterOf(this.target).add(0.0, 0.3, 0.0);
            Vec3 toTarget = targetCenter.subtract(this.position());
            double distance = toTarget.length();

            if (distance <= ARRIVAL_DISTANCE || this.age > MAX_LIFETIME) {
                serverLevel.playSound(null, this.target, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS,
                        0.6f, 1.4f + serverLevel.getRandom().nextFloat() * 0.2f);
                this.discard();
                return;
            }

            //Постоянная скорость точно на цель. Без гравитации/инерции - декорация, а не физика
            Vec3 newMotion = toTarget.scale(1.0 / distance).scale(Math.min(SPEED, distance));
            this.setDeltaMovement(newMotion);
        }
    }

    @Override
    public boolean isPickable() {
        return false; //никто не должен уметь взаимодействовать с этой сущностью
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false; //неуязвима
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putInt("Age", this.age);
        output.store("TargetPos", BlockPos.CODEC, this.target);
        output.store("Item", ItemStack.OPTIONAL_CODEC, this.getItem());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.age = input.getIntOr("Age", 0);
        this.target = input.read("TargetPos", BlockPos.CODEC).orElse(BlockPos.ZERO);
        this.setItem(input.read("Item", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY));
    }

}