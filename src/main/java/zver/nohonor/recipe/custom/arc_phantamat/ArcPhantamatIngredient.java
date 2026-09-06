package zver.nohonor.recipe.custom.arc_phantamat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.crafting.Ingredient;

// Один "материал" в рецепте: какой предмет (ingredient) и сколько его нужно суммарно
// по всем пяти входным слотам (count) — без привязки к тому, в каком конкретно слоте лежит.
public record ArcPhantamatIngredient(Ingredient ingredient, int count) {

    public ArcPhantamatIngredient {
        if (count < 1) {
            throw new IllegalStateException("ArcPhantamatIngredient count must be >= 1, got " + count);
        }
    }

    public static final Codec<ArcPhantamatIngredient> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Ingredient.CODEC.fieldOf("ingredient").forGetter(ArcPhantamatIngredient::ingredient),
                    ExtraCodecs.intRange(1, 320).optionalFieldOf("count", 1).forGetter(ArcPhantamatIngredient::count)
            ).apply(instance, ArcPhantamatIngredient::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ArcPhantamatIngredient> STREAM_CODEC =
            StreamCodec.composite(
                    Ingredient.CONTENTS_STREAM_CODEC,
                    ArcPhantamatIngredient::ingredient,

                    ByteBufCodecs.VAR_INT,
                    ArcPhantamatIngredient::count,

                    ArcPhantamatIngredient::new);

}