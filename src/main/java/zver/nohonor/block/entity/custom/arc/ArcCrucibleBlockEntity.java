package zver.nohonor.block.entity.custom.arc;

import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.WorldlyContainer;
import org.jspecify.annotations.Nullable;
import zver.nohonor.block.custom.arc.ArcCrucibleBlock;
import zver.nohonor.block.entity.ImplementedInventory;
import zver.nohonor.block.entity.ModBlockEntities;
import zver.nohonor.menu.custom.arc_crucible.ArcCrucibleMenu;
import zver.nohonor.recipe.ModRecipes;
import zver.nohonor.recipe.custom.arc_crucible.ArcCrucibleInput;
import zver.nohonor.recipe.custom.arc_crucible.ArcCrucibleRecipe;

import java.util.List;
import java.util.Optional;

public class ArcCrucibleBlockEntity extends BlockEntity implements ExtendedMenuProvider<BlockPos>, ImplementedInventory, WorldlyContainer {
    // 0 = вход, 1-3 = выходы
    public final NonNullList<ItemStack> inventory = NonNullList.withSize(4, ItemStack.EMPTY);

    private static final int INPUT_SLOT = 0;
    // Это НЕ "слот под Алюминий / слот под Титан" — это общий пул из трёх ячеек. Какой физический
    // слот достанется конкретному предмету, решается каждый раз заново в distributeOutputs():
    // сперва предмет ищет ячейку, где он уже лежит и есть место, а если такой нет — берёт
    // любую совсем пустую. Поэтому один и тот же ресурс вполне может занимать сразу две ячейки
    // (например, Алюминий залил свою "родную" под завязку и продолжил во вторую, которая
    // рецепту Боксита не нужна была изначально), а рецепт с одним выходом (Смола → Резина)
    // способен разлиться аж на все три.
    private static final int[] OUTPUT_SLOTS = {1, 2, 3};

    private final ContainerData data;
    private int progress = 0;
    private int maxProgress = 320;

    public ArcCrucibleBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super(ModBlockEntities.ARC_CRUCIBLE_BE, worldPosition, blockState);
        this.data = new ContainerData() {
            @Override
            public int get(int dataId) {
                return switch (dataId) {
                    case 0 -> ArcCrucibleBlockEntity.this.progress;
                    case 1 -> ArcCrucibleBlockEntity.this.maxProgress;
                    default -> 0;
                };
            }

            @Override
            public void set(int dataId, int value) {
                switch (dataId) {
                    case 0 -> ArcCrucibleBlockEntity.this.progress = value;
                    case 1 -> ArcCrucibleBlockEntity.this.maxProgress = value;
                }
            }

            @Override
            public int getCount() {
                return 2;
            }
        };
    }


    @Override
    public NonNullList<ItemStack> getItems() {
        return inventory;
    }

    /* HOPPER / АВТОМАТИКА */
    // Обычный Container (через ImplementedInventory) не разделяет вход и выход — воронка видела
    // все 4 ячейки и как источник, и как приёмник разом, поэтому забирала Боксит из входа
    // и запихивала предметы в выходные ячейки. WorldlyContainer лечит это: getSlotsForFace
    // отдаёт воронке все ячейки на ощупь, а дальше canPlaceItemThroughFace/canTakeItemThroughFace
    // решают, что с ними реально можно делать — класть только во вход, забирать только из выхода.
    private static final int[] ALL_SLOTS = {INPUT_SLOT, OUTPUT_SLOTS[0], OUTPUT_SLOTS[1], OUTPUT_SLOTS[2]};

    @Override
    public int[] getSlotsForFace(Direction side) {
        return ALL_SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack itemStack, @Nullable Direction direction) {
        return index == INPUT_SLOT;
    }

    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
        return index != INPUT_SLOT;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("crystallizer.progress", progress);
        output.putInt("crystallizer.max_progress", maxProgress);

        ContainerHelper.saveAllItems(output, inventory);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        progress = input.getIntOr("crystallizer.progress", 0);
        maxProgress = input.getIntOr("crystallizer.max_progress", 320);

        ContainerHelper.loadAllItems(input, inventory);
    }

    public void drops() {
        Containers.dropContents(this.level, this.worldPosition, inventory);
    }

    @Override
    public BlockPos getScreenOpeningData(ServerPlayer player) {
        return this.worldPosition;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.nohonor.arc_crucible");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new ArcCrucibleMenu(containerId, inventory, this, this.data);
    }

    public void tick(Level level, BlockPos pos, BlockState state) {
        if(hasRecipe()) {
            increaseCraftingProgress();
            level.setBlockAndUpdate(pos, state.setValue(ArcCrucibleBlock.LIT, true));
            setChanged(level, pos, state);

            if(hasCraftingFinished()) {
                craftItem();
                resetProgress();
            }
        } else {
            resetProgress();
            level.setBlockAndUpdate(pos, state.setValue(ArcCrucibleBlock.LIT, false));
        }
    }

    private boolean hasRecipe() {
        Optional<RecipeHolder<ArcCrucibleRecipe>> recipeHolder = getCurrentRecipe();
        if(recipeHolder.isEmpty()) {
            return false;
        }

        List<ItemStack> outputs = recipeHolder.get().value().assembleAll();
        return canDistributeOutputs(outputs);
    }

    private Optional<RecipeHolder<ArcCrucibleRecipe>> getCurrentRecipe() {
        return ((ServerLevel) level).recipeAccess()
                .getRecipeFor(ModRecipes.ARC_CRUCIBLE_TYPE, new ArcCrucibleInput(inventory.get(INPUT_SLOT)), level);
    }

    // Крафт — одна совместная порция: либо распределяются ВСЕ заявленные выходы рецепта, либо
    // ничего не происходит вообще. "Есть место" проверяется не по фиксированной привязке
    // OUTPUT_SLOTS[i], а по общему пулу из трёх ячеек — см. distributeOutputs().
    private boolean canDistributeOutputs(List<ItemStack> outputs) {
        return distributeOutputs(outputs, false);
    }

    private void craftItem() {
        Optional<RecipeHolder<ArcCrucibleRecipe>> recipeHolder = getCurrentRecipe();
        ArcCrucibleRecipe recipe = recipeHolder.get().value();
        List<ItemStack> outputs = recipe.assembleAll();

        ItemStack inputStack = inventory.get(INPUT_SLOT);
        inventory.set(INPUT_SLOT, inputStack.copyWithCount(inputStack.getCount() - recipe.inputCount()));

        // hasRecipe() уже прогнал ту же проверку через canDistributeOutputs(), так что здесь
        // commit не должен провалиться — но даже если бы состояние успело измениться,
        // distributeOutputs ничего не тронет наполовину: либо всё, либо ничего.
        distributeOutputs(outputs, true);
    }

    // Раскладывает outputs по OUTPUT_SLOTS как по общему пулу из трёх ячеек:
    //  1) для каждого выхода сперва добиваются ячейки, где уже лежит тот же самый предмет;
    //  2) остаток идёт в совсем пустые ячейки (может понадобиться больше одной, если предмету
    //     не хватило места в "родной" ячейке — именно так Алюминий из примера с Бокситом
    //     занимает третью, никем не забронированную ячейку, когда его собственная уже полна);
    //  3) если хотя бы одному выходу физически некуда деться ни в одной из трёх ячеек — весь
    //     крафт не выполняется (совместная порция не делится на части).
    // Сначала всё считается на временной копии текущих стаков; реальный инвентарь меняется одним
    // махом и только если commit == true и всё поместилось — никаких промежуточных потерь
    // и никаких скрытых резервов сверх того, что реально лежит в трёх ячейках.
    private boolean distributeOutputs(List<ItemStack> outputs, boolean commit) {
        ItemStack[] working = new ItemStack[OUTPUT_SLOTS.length];
        for (int i = 0; i < OUTPUT_SLOTS.length; i++) {
            working[i] = inventory.get(OUTPUT_SLOTS[i]).copy();
        }

        for (ItemStack output : outputs) {
            int remaining = output.getCount();

            for (int i = 0; i < working.length && remaining > 0; i++) {
                ItemStack slotStack = working[i];
                if (!slotStack.isEmpty() && slotStack.is(output.getItem())) {
                    int room = slotStack.getMaxStackSize() - slotStack.getCount();
                    int toAdd = Math.min(remaining, room);
                    if (toAdd > 0) {
                        slotStack.grow(toAdd);
                        remaining -= toAdd;
                    }
                }
            }

            for (int i = 0; i < working.length && remaining > 0; i++) {
                if (working[i].isEmpty()) {
                    int toAdd = Math.min(remaining, output.getMaxStackSize());
                    working[i] = output.copyWithCount(toAdd);
                    remaining -= toAdd;
                }
            }

            if (remaining > 0) {
                return false;
            }
        }

        if (commit) {
            for (int i = 0; i < OUTPUT_SLOTS.length; i++) {
                inventory.set(OUTPUT_SLOTS[i], working[i]);
            }
        }
        return true;
    }

    private void increaseCraftingProgress() {
        progress++;
    }

    private boolean hasCraftingFinished() {
        return progress >= maxProgress;
    }

    private void resetProgress() {
        progress = 0;
        maxProgress = 320;
    }

    /* BLOCK ENTITY SYNC METHODS */
    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider pRegistries) {
        return saveWithoutMetadata(pRegistries);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if(!level.isClientSide()) {
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
        }
    }

}