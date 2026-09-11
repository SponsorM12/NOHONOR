package zver.nohonor.datagen.recipe.custom;

import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeUnlockAdvancementBuilder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import org.jspecify.annotations.Nullable;
import zver.nohonor.recipe.custom.arc_crucible.ArcCrucibleRecipe;

import java.util.ArrayList;
import java.util.List;

public class ArcCrucibleRecipeBuilder implements RecipeBuilder {

    private final RecipeCategory category;
    private final Ingredient ingredient;
    private final List<ItemStackTemplate> results = new ArrayList<>();
    private int ingredientCount = 1;
    private final RecipeUnlockAdvancementBuilder advancementBuilder = new RecipeUnlockAdvancementBuilder();
    private @Nullable String group;

    private ArcCrucibleRecipeBuilder(RecipeCategory category, Ingredient ingredient, ItemStackTemplate firstResult) {
        this.category = category;
        this.ingredient = ingredient;
        this.results.add(firstResult);
    }

    public static ArcCrucibleRecipeBuilder arcProcessRecipe(RecipeCategory category, Ingredient ingredient, ItemLike item, int count) {
        return new ArcCrucibleRecipeBuilder(category, ingredient, new ItemStackTemplate(item.asItem(), count));
    }

    public static ArcCrucibleRecipeBuilder arcProcessRecipe(RecipeCategory category, Ingredient ingredient, ItemLike item) {
        return new ArcCrucibleRecipeBuilder(category, ingredient, new ItemStackTemplate(item.asItem()));
    }

    // Добавляет второй/третий результат крафта — максимум 3 суммарно (считая первый, заданный в arcProcessRecipe).
    public ArcCrucibleRecipeBuilder andOutput(ItemLike item, int count) {
        if (results.size() >= 3) {
            throw new IllegalStateException("ArcCrucibleRecipeBuilder supports at most 3 outputs");
        }
        results.add(new ItemStackTemplate(item.asItem(), count));
        return this;
    }

    public ArcCrucibleRecipeBuilder andOutput(ItemLike item) {
        return andOutput(item, 1);
    }

    // Меняет расход входного предмета за один крафт (по умолчанию — 1).
    public ArcCrucibleRecipeBuilder withIngredientCount(int count) {
        this.ingredientCount = count;
        return this;
    }

    @Override
    public RecipeBuilder unlockedBy(String name, Criterion<?> criterion) {
        advancementBuilder.unlockedBy(name, criterion);
        return this;
    }

    @Override
    public RecipeBuilder group(@Nullable String group) {
        this.group = group;
        return this;
    }

    @Override
    public ResourceKey<Recipe<?>> defaultId() {
        return RecipeBuilder.getDefaultRecipeId(this.results.get(0));
    }

    @Override
    public void save(RecipeOutput output, ResourceKey<Recipe<?>> id) {
        ArcCrucibleRecipe recipe = new ArcCrucibleRecipe(this.ingredient, this.ingredientCount, List.copyOf(this.results));
        output.accept(id, recipe, this.advancementBuilder.build(output, id, this.category));
    }

}
