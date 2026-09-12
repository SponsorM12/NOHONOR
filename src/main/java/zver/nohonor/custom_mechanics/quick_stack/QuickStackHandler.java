package zver.nohonor.custom_mechanics.quick_stack;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.Vec3;
import zver.nohonor.entity.custom.flying_loot.FlyingLootEntity;
import zver.nohonor.item.ModDataComponents;
import zver.nohonor.tag.ModTags;

import java.util.*;

public final class QuickStackHandler {

    private static final int SEARCH_RADIUS = 6;
    private static final long COOLDOWN_TICKS = 15;
    private static final int INVENTORY_SLOT_START = 9;
    private static final int INVENTORY_SLOT_END = 36;

    private static final boolean DEBUG_CHAT = true; //временно, для отладки - потом выключить/убрать

    private static final Map<ServerPlayer, Long> LAST_USE = new WeakHashMap<>();

    private QuickStackHandler() {}

    public static void perform(ServerPlayer player) {
        ServerLevel level = (ServerLevel) player.level();

        long now = level.getGameTime();
        Long last = LAST_USE.get(player);
        if (last != null && now - last < COOLDOWN_TICKS) {
            return;
        }
        LAST_USE.put(player, now);

        List<Target> targets = collectTargets(player, level);

        Inventory inventory = player.getInventory();
        Vec3 launchFrom = player.position().add(0.0, player.getEyeHeight() * 0.5, 0.0);

        for (int slot = INVENTORY_SLOT_START; slot < INVENTORY_SLOT_END; slot++) {
            ItemStack source = inventory.getItem(slot);
            if (source.isEmpty()) {
                continue;
            }

            if (source.has(ModDataComponents.LOCKED)) {
                debugChat(player, source, 0, "залочен");
                continue;
            }

            ItemStack reportStack = source.copy();
            int totalMoved = 0;

            for (Target target : targets) {
                if (source.isEmpty()) {
                    break;
                }

                int before = source.getCount();
                distributeInto(source, target.container());
                int moved = before - source.getCount();

                if (moved > 0) {
                    totalMoved += moved;
                    inventory.setItem(slot, source);
                    target.container().setChanged();
                    ItemStack visual = reportStack.copyWithCount(moved);
                    FlyingLootEntity.launch(level, launchFrom, target.visualPos(), visual);
                }
            }

            if (totalMoved > 0) {
                debugChat(player, reportStack, totalMoved, null);
            } else {
                debugChat(player, reportStack, 0, "нет подходящей цели рядом");
            }
        }

    }

    private static void distributeInto(ItemStack source, Container container) {
        // 1. Проверяем, есть ли вообще такой предмет в контейнере
        boolean hasMatchingItem = false;
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack existing = container.getItem(i);
            if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(existing, source)) {
                hasMatchingItem = true;
                break;
            }
        }

        if (!hasMatchingItem) {
            return;
        }

        // 2. Доливаем в существующие неполные стаки
        for (int i = 0; i < container.getContainerSize() && !source.isEmpty(); i++) {
            ItemStack existing = container.getItem(i);
            if (existing.isEmpty() || !ItemStack.isSameItemSameComponents(existing, source)) {
                continue;
            }
            int room = existing.getMaxStackSize() - existing.getCount();
            if (room <= 0) {
                continue;
            }
            int take = Math.min(room, source.getCount());
            existing.grow(take);
            container.setItem(i, existing);
            source.shrink(take);
        }

        // 3. Если остались предметы, раскладываем по пустым слотам этого же контейнера
        for (int i = 0; i < container.getContainerSize() && !source.isEmpty(); i++) {
            ItemStack existing = container.getItem(i);
            if (!existing.isEmpty()) {
                continue;
            }
            int take = Math.min(source.getMaxStackSize(), source.getCount());
            ItemStack newStack = source.copyWithCount(take);
            container.setItem(i, newStack);
            source.shrink(take);
        }
    }

    private static List<Target> collectTargets(ServerPlayer player, ServerLevel level) {
        List<Target> found = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();

        BlockPos origin = player.blockPosition();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        BlockPos nearestEnderChest = null;
        double nearestEnderChestDistSqr = Double.MAX_VALUE;

        for (int dx = -SEARCH_RADIUS; dx <= SEARCH_RADIUS; dx++) {
            for (int dy = -SEARCH_RADIUS; dy <= SEARCH_RADIUS; dy++) {
                for (int dz = -SEARCH_RADIUS; dz <= SEARCH_RADIUS; dz++) {
                    cursor.setWithOffset(origin, dx, dy, dz);
                    if (visited.contains(cursor)) {
                        continue;
                    }

                    BlockState state = level.getBlockState(cursor);
                    if (!state.is(ModTags.Blocks.QUICK_STACK_CONTAINERS)) {
                        continue;
                    }

                    BlockPos pos = cursor.immutable();

                    if (state.getBlock() instanceof EnderChestBlock) {
                        double distSqr = origin.distSqr(pos);
                        if (distSqr < nearestEnderChestDistSqr) {
                            nearestEnderChestDistSqr = distSqr;
                            nearestEnderChest = pos;
                        }
                        continue;
                    }

                    if (!(level.getBlockEntity(pos) instanceof Container container)) {
                        continue;
                    }

                    if (state.hasProperty(ChestBlock.TYPE)) {
                        ChestType type = state.getValue(ChestBlock.TYPE);
                        if (type != ChestType.SINGLE) {
                            Direction connectedDir = ChestBlock.getConnectedDirection(state);
                            BlockPos otherPos = pos.relative(connectedDir);
                            if (level.getBlockState(otherPos).is(state.getBlock())
                                    && level.getBlockEntity(otherPos) instanceof Container otherContainer) {
                                visited.add(otherPos);
                                container = type == ChestType.RIGHT
                                        ? new CompoundContainer(container, otherContainer)
                                        : new CompoundContainer(otherContainer, container);
                            }
                        }
                    }

                    found.add(new Target(container, pos, origin.distSqr(pos)));
                }
            }
        }

        if (nearestEnderChest != null) {
            found.add(new Target(player.getEnderChestInventory(), nearestEnderChest, nearestEnderChestDistSqr));
        }

        found.sort(Comparator.comparingDouble(Target::distSqr));
        return found;
    }

    private record Target(Container container, BlockPos visualPos, double distSqr) {}

    private static void debugChat(ServerPlayer player, ItemStack stack, int moved, String failReason) {
        if (!DEBUG_CHAT) return;
        String name = stack.getHoverName().getString();
        String line = failReason != null
                ? "§7[QuickStack] §c✗ " + name + " x" + stack.getCount() + " — " + failReason
                : "§7[QuickStack] §a✓ " + name + " x" + moved + " перенесено";
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal(line));
    }

}