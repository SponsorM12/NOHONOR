package zver.nohonor.recipe.custom.arc_phantamat;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import zver.nohonor.recipe.ModRecipes;

import java.util.List;

public record ArcPhantamatRecipe(List<ArcPhantamatIngredient> ingredients,
                                 ItemStackTemplate output) implements Recipe<ArcPhantamatInput> {

    // Пять физических слотов входа — потолок на количество РАЗНЫХ материалов в одном рецепте
    // (не путать с "count" внутри ArkPhantamatIngredient, который может быть больше 5).
    public static final int MAX_INPUT_SLOTS = 5;

    public ArcPhantamatRecipe {
        if (ingredients.isEmpty() || ingredients.size() > MAX_INPUT_SLOTS) {
            throw new IllegalStateException("ArkPhantamatRecipe must require between 1 and " + MAX_INPUT_SLOTS
                    + " distinct materials, got " + ingredients.size());
        }
    }

    public static final MapCodec<ArcPhantamatRecipe> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    ArcPhantamatIngredient.CODEC.listOf().fieldOf("ingredients").forGetter(ArcPhantamatRecipe::ingredients),
                    ItemStackTemplate.CODEC.fieldOf("result").forGetter(ArcPhantamatRecipe::output)
            ).apply(instance, ArcPhantamatRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ArcPhantamatRecipe> STREAM_CODEC =
            StreamCodec.composite(
                    ArcPhantamatIngredient.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_INPUT_SLOTS)),
                    ArcPhantamatRecipe::ingredients,

                    ItemStackTemplate.STREAM_CODEC,
                    ArcPhantamatRecipe::output,

                    ArcPhantamatRecipe::new);

    // Проверка "хватает ли материалов" без привязки к конкретному слоту: для каждого требования
    // рецепта по очереди сканируем все пять слотов и снимаем нужное количество с любых, где
    // предмет подходит — сперва из первого подходящего слота, когда в нём кончилось, переходим
    // к следующему (это и есть "буфер" из твоего описания). Слот с посторонним предметом,
    // который не подходит ни под одно требование, никогда не трогается и не мешает крафту.
    @Override
    public boolean matches(ArcPhantamatInput input, Level level) {
        if (level.isClientSide()) {
            return false;
        }

        int[] remaining = new int[input.size()];
        for (int i = 0; i < input.size(); i++) {
            remaining[i] = input.getItem(i).getCount();
        }

        for (ArcPhantamatIngredient requirement : ingredients) {
            int needed = requirement.count();
            for (int i = 0; i < input.size() && needed > 0; i++) {
                ItemStack slotStack = input.getItem(i);
                if (remaining[i] <= 0 || slotStack.isEmpty() || !requirement.ingredient().test(slotStack)) {
                    continue;
                }
                int take = Math.min(needed, remaining[i]);
                remaining[i] -= take;
                needed -= take;
            }
            if (needed > 0) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack assemble(ArcPhantamatInput input) {
        return assemble();
    }

    public ItemStack assemble() {
        return output.create().copy();
    }

    @Override
    public boolean showNotification() {
        return true;
    }

    @Override
    public String group() {
        return "Fusing";
    }

    @Override
    public RecipeSerializer<? extends Recipe<ArcPhantamatInput>> getSerializer() {
        return ModRecipes.ARC_PHANTAMAT_SERIALIZER;
    }

    @Override
    public RecipeType<? extends Recipe<ArcPhantamatInput>> getType() {
        return ModRecipes.ARC_PHANTAMAT_TYPE;
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

}