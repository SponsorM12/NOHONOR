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
import zver.nohonor.recipe.custom.arc_phantamat.ArcPhantamatIngredient;
import zver.nohonor.recipe.custom.arc_phantamat.ArcPhantamatRecipe;

import java.util.ArrayList;
import java.util.List;

public class ArcPhantamatRecipeBuilder implements RecipeBuilder {

    private final RecipeCategory category;
    private final List<ArcPhantamatIngredient> ingredients = new ArrayList<>();
    private final ItemStackTemplate result;
    private final RecipeUnlockAdvancementBuilder advancementBuilder = new RecipeUnlockAdvancementBuilder();
    private @Nullable String group;

    private ArcPhantamatRecipeBuilder(RecipeCategory category, Ingredient firstIngredient, int firstCount, ItemStackTemplate result) {
        this.category = category;
        this.result = result;
        this.ingredients.add(new ArcPhantamatIngredient(firstIngredient, firstCount));
    }

    public static ArcPhantamatRecipeBuilder arcFuseRecipe(RecipeCategory category, Ingredient ingredient, ItemLike item, int outputCount) {
        return new ArcPhantamatRecipeBuilder(category, ingredient, 1, new ItemStackTemplate(item.asItem(), outputCount));
    }

    public static ArcPhantamatRecipeBuilder arcFuseRecipe(RecipeCategory category, Ingredient ingredient, ItemLike item) {
        return new ArcPhantamatRecipeBuilder(category, ingredient, 1, new ItemStackTemplate(item.asItem()));
    }

    // Меняет расход ПЕРВОГО материала (заданного в arkFuseRecipe) — по умолчанию 1.
    // Аналог withIngredientCount() у ArcCrucibleRecipeBuilder.
    public ArcPhantamatRecipeBuilder withIngredientCount(int count) {
        ingredients.set(0, new ArcPhantamatIngredient(ingredients.get(0).ingredient(), count));
        return this;
    }

    // Добавляет ещё один требуемый материал — максимум 5 материалов суммарно (считая первый).
    // Пример: andIngredient(Ingredient.of(ModItems.COPPER_INGOT), 3) — рецепту нужно ещё и 3 меди.
    public ArcPhantamatRecipeBuilder andIngredient(Ingredient ingredient, int count) {
        if (ingredients.size() >= ArcPhantamatRecipe.MAX_INPUT_SLOTS) {
            throw new IllegalStateException("ArcPhantamatRecipeBuilder supports at most "
                    + ArcPhantamatRecipe.MAX_INPUT_SLOTS + " distinct input materials");
        }
        ingredients.add(new ArcPhantamatIngredient(ingredient, count));
        return this;
    }

    public ArcPhantamatRecipeBuilder andIngredient(Ingredient ingredient) {
        return andIngredient(ingredient, 1);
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
        return RecipeBuilder.getDefaultRecipeId(this.result);
    }

    @Override
    public void save(RecipeOutput output, ResourceKey<Recipe<?>> id) {
        ArcPhantamatRecipe recipe = new ArcPhantamatRecipe(List.copyOf(this.ingredients), this.result);
        output.accept(id, recipe, this.advancementBuilder.build(output, id, this.category));
    }

}