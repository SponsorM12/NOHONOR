package zver.nohonor.recipe.custom.arc_crucible;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import zver.nohonor.recipe.ModRecipes;

import java.util.List;

public record ArcCrucibleRecipe(Ingredient inputItem, int inputCount,
                                List<ItemStackTemplate> outputs) implements Recipe<ArcCrucibleInput> {

    public ArcCrucibleRecipe {
        if (outputs.isEmpty() || outputs.size() > 3) {
            throw new IllegalStateException("ArcCrucibleRecipe must have between 1 and 3 outputs, got " + outputs.size());
        }
    }

    // Конструктор под старые рецепты: один результат, расход входа — 1 штука.
    public ArcCrucibleRecipe(Ingredient inputItem, ItemStackTemplate output) {
        this(inputItem, 1, List.of(output));
    }

    public static final MapCodec<ArcCrucibleRecipe> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Ingredient.CODEC.fieldOf("ingredient").forGetter(ArcCrucibleRecipe::inputItem),
                    ExtraCodecs.intRange(1, 99).optionalFieldOf("ingredient_count", 1).forGetter(ArcCrucibleRecipe::inputCount),
                    ItemStackTemplate.CODEC.listOf().fieldOf("results").forGetter(ArcCrucibleRecipe::outputs)
            ).apply(instance, ArcCrucibleRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ArcCrucibleRecipe> STREAM_CODEC =
            StreamCodec.composite(
                    Ingredient.CONTENTS_STREAM_CODEC,
                    ArcCrucibleRecipe::inputItem,

                    ByteBufCodecs.VAR_INT,
                    ArcCrucibleRecipe::inputCount,

                    ItemStackTemplate.STREAM_CODEC.apply(ByteBufCodecs.list(3)),
                    ArcCrucibleRecipe::outputs,

                    ArcCrucibleRecipe::new);

    @Override
    public boolean matches(ArcCrucibleInput input, Level level) {
        if (level.isClientSide()) {
            return false;
        }

        return inputItem.test(input.getItem(0)) && input.getItem(0).getCount() >= inputCount;
    }

    @Override
    public ItemStack assemble(ArcCrucibleInput input) {
        // Первый результат — то, что видит общий интерфейс Recipe (например, книга рецептов).
        // Все результаты сразу забираются через assembleAll() в ArcCrucibleBlockEntity.
        return outputs.get(0).create().copy();
    }

    public List<ItemStack> assembleAll() {
        return outputs.stream().map(template -> template.create().copy()).toList();
    }

    @Override
    public boolean showNotification() {
        return true;
    }

    @Override
    public String group() {
        return "Crystallizing";
    }

    @Override
    public RecipeSerializer<? extends Recipe<ArcCrucibleInput>> getSerializer() {
        return ModRecipes.ARC_CRUCIBLE_SERIALIZER;
    }

    @Override
    public RecipeType<? extends Recipe<ArcCrucibleInput>> getType() {
        return ModRecipes.ARC_CRUCIBLE_TYPE;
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
