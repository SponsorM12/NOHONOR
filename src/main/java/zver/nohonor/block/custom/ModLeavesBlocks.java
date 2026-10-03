package zver.nohonor.block.custom;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;

public class ModLeavesBlocks extends LeavesBlock {

    public static final MapCodec<ModLeavesBlocks> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    ExtraCodecs.floatRange(0.0F, 1.0F).fieldOf("leaf_particle_chance").forGetter(b -> b.particleChance),
                    ParticleTypes.CODEC.fieldOf("leaf_particle").forGetter(b -> b.leafParticle),
                    propertiesCodec()
            ).apply(instance, ModLeavesBlocks::new)
    );

    private final float particleChance;
    private final ParticleOptions leafParticle;

    public ModLeavesBlocks(float particleChance, ParticleOptions leafParticle, Properties properties) {
        super(particleChance, properties);
        this.particleChance = particleChance;
        this.leafParticle = leafParticle;
    }

    @Override
    protected void spawnFallingLeavesParticle(Level level, BlockPos pos, RandomSource random) {
        if (!level.isClientSide()) return;

        double x = pos.getX() + random.nextDouble();
        double y = pos.getY() - 0.05;
        double z = pos.getZ() + random.nextDouble();

        level.addParticle(leafParticle, x, y, z, 0.0, -0.05, 0.0);
    }

    @Override
    public MapCodec<? extends LeavesBlock> codec() {
        return CODEC;
    }

}