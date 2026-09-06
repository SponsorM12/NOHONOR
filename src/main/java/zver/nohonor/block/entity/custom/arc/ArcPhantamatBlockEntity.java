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
import zver.nohonor.block.custom.arc.ArcPhantamatBlock;
import zver.nohonor.block.entity.ImplementedInventory;
import zver.nohonor.block.entity.ModBlockEntities;
import zver.nohonor.menu.custom.arc_phantamat.ArcPhantamatMenu;
import zver.nohonor.recipe.ModRecipes;
import zver.nohonor.recipe.custom.arc_phantamat.ArcPhantamatRecipe;
import zver.nohonor.recipe.custom.arc_phantamat.ArcPhantamatIngredient;
import zver.nohonor.recipe.custom.arc_phantamat.ArcPhantamatInput;

import java.util.List;
import java.util.Optional;

public class ArcPhantamatBlockEntity extends BlockEntity implements ExtendedMenuProvider<BlockPos>, ImplementedInventory, WorldlyContainer {
    // 0-4 = входы (общий пул, без привязки материала к конкретному слоту), 5 = выход
    public final NonNullList<ItemStack> inventory = NonNullList.withSize(6, ItemStack.EMPTY);

    private static final int[] INPUT_SLOTS = {0, 1, 2, 3, 4};
    private static final int OUTPUT_SLOT = 5;
    private static final int[] ALL_SLOTS = {0, 1, 2, 3, 4, OUTPUT_SLOT};

    private final ContainerData data;
    private int progress = 0;
    private int maxProgress = 320;

    public ArcPhantamatBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super(ModBlockEntities.ARC_PHANTAMAT_BE, worldPosition, blockState);
        this.data = new ContainerData() {
            @Override
            public int get(int dataId) {
                return switch (dataId) {
                    case 0 -> ArcPhantamatBlockEntity.this.progress;
                    case 1 -> ArcPhantamatBlockEntity.this.maxProgress;
                    default -> 0;
                };
            }

            @Override
            public void set(int dataId, int value) {
                switch (dataId) {
                    case 0 -> ArcPhantamatBlockEntity.this.progress = value;
                    case 1 -> ArcPhantamatBlockEntity.this.maxProgress = value;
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
    @Override
    public int[] getSlotsForFace(Direction side) {
        return ALL_SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack itemStack, @Nullable Direction direction) {
        return index != OUTPUT_SLOT;
    }

    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
        return index == OUTPUT_SLOT;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("phantamat.progress", progress);
        output.putInt("phantamat.max_progress", maxProgress);

        ContainerHelper.saveAllItems(output, inventory);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        progress = input.getIntOr("phantamat.progress", 0);
        maxProgress = input.getIntOr("phantamat.max_progress", 320);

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
        return Component.translatable("block.nohonor.arc_phantamat");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new ArcPhantamatMenu(containerId, inventory, this, this.data);
    }

    public void tick(Level level, BlockPos pos, BlockState state) {
        if (hasRecipe()) {
            increaseCraftingProgress();
            level.setBlockAndUpdate(pos, state.setValue(ArcPhantamatBlock.LIT, true));
            setChanged(level, pos, state);

            if (hasCraftingFinished()) {
                craftItem();
                resetProgress();
            }
        } else {
            resetProgress();
            level.setBlockAndUpdate(pos, state.setValue(ArcPhantamatBlock.LIT, false));
        }
    }

    private boolean hasRecipe() {
        Optional<RecipeHolder<ArcPhantamatRecipe>> recipeHolder = getCurrentRecipe();
        if (recipeHolder.isEmpty()) {
            return false;
        }

        // Достаточность материалов recipe.matches() уже проверил (через recipeAccess ниже).
        // Здесь остаётся только убедиться, что готовый предмет поместится в единственный выход.
        ItemStack output = recipeHolder.get().value().assemble();
        return canInsertOutput(output);
    }

    private Optional<RecipeHolder<ArcPhantamatRecipe>> getCurrentRecipe() {
        List<ItemStack> inputs = List.of(
                inventory.get(INPUT_SLOTS[0]), inventory.get(INPUT_SLOTS[1]), inventory.get(INPUT_SLOTS[2]),
                inventory.get(INPUT_SLOTS[3]), inventory.get(INPUT_SLOTS[4])
        );
        return ((ServerLevel) level).recipeAccess()
                .getRecipeFor(ModRecipes.ARC_PHANTAMAT_TYPE, new ArcPhantamatInput(inputs), level);
    }

    private boolean canInsertOutput(ItemStack output) {
        ItemStack slotStack = inventory.get(OUTPUT_SLOT);
        if (slotStack.isEmpty()) {
            return true;
        }
        return slotStack.is(output.getItem())
                && slotStack.getCount() + output.getCount() <= slotStack.getMaxStackSize();
    }

    private void craftItem() {
        Optional<RecipeHolder<ArcPhantamatRecipe>> recipeHolder = getCurrentRecipe();
        ArcPhantamatRecipe recipe = recipeHolder.get().value();
        ItemStack output = recipe.assemble();

        consumeInputs(recipe);

        ItemStack outputSlotStack = inventory.get(OUTPUT_SLOT);
        if (outputSlotStack.isEmpty()) {
            inventory.set(OUTPUT_SLOT, output.copy());
        } else {
            outputSlotStack.grow(output.getCount());
        }
    }

    // Расходует материалы из пяти входных слотов под требования рецепта — без привязки
    // к конкретному физическому слоту. Для каждого требования (материал + количество) сканирует
    // слоты 0..4 по порядку и снимает нужное количество с тех, где предмет подходит; когда в
    // одном слоте кончилось — переходит к следующему подходящему (тот самый "буфер"). Слот
    // с посторонним предметом, который ни под одно требование не подходит, не трогается вообще —
    // именно это и лечит баг "нужный материал есть, но соседний слот забит мусором".
    // Как и distributeOutputs() у ArcCrucible: сначала всё считается на копии (remaining[]),
    // и только если рецепт целиком укладывается — меняется реальный инвентарь, одним махом.
    private void consumeInputs(ArcPhantamatRecipe recipe) {
        int[] remaining = new int[INPUT_SLOTS.length];
        for (int i = 0; i < INPUT_SLOTS.length; i++) {
            remaining[i] = inventory.get(INPUT_SLOTS[i]).getCount();
        }

        for (ArcPhantamatIngredient requirement : recipe.ingredients()) {
            int needed = requirement.count();
            for (int i = 0; i < INPUT_SLOTS.length && needed > 0; i++) {
                ItemStack slotStack = inventory.get(INPUT_SLOTS[i]);
                if (remaining[i] <= 0 || slotStack.isEmpty() || !requirement.ingredient().test(slotStack)) {
                    continue;
                }
                int take = Math.min(needed, remaining[i]);
                remaining[i] -= take;
                needed -= take;
            }
            if (needed > 0) {
                // Не должны сюда попасть — hasRecipe() перед этим уже подтвердил достаточность
                // тем же алгоритмом. Если состояние всё же успело поменяться между тиками —
                // просто пропускаем крафт в этот тик, инвентарь не трогаем.
                return;
            }
        }

        for (int i = 0; i < INPUT_SLOTS.length; i++) {
            ItemStack slotStack = inventory.get(INPUT_SLOTS[i]);
            inventory.set(INPUT_SLOTS[i], remaining[i] <= 0 ? ItemStack.EMPTY : slotStack.copyWithCount(remaining[i]));
        }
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
        if (!level.isClientSide()) {
            level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
        }
    }

}