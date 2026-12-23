package io.github.lukas0923xcv.exactmobs.mixin;

import io.github.lukas0923xcv.exactmobs.BlockKinds;
import io.github.lukas0923xcv.exactmobs.SectionKinds;
import java.util.Arrays;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelChunkSection.class)
public abstract class LevelChunkSectionMixin implements SectionKinds {
    @Unique
    private byte[] exact$kinds;
    @Unique
    private int exact$phase;

    @Unique
    private byte[] exact$simpleKinds;
    @Unique
    private int exact$simplePhase;
    @Unique
    private int exact$simpleChanges;

    @Shadow
    public abstract BlockState getBlockState(int x, int y, int z);

    @Override
    public byte exact$kind(int x, int y, int z, int phase) {
        byte[] kinds = this.exact$kinds;
        if (this.exact$phase != phase) {
            this.exact$phase = phase;
            if (kinds == null) {
                kinds = new byte[4096];
                this.exact$kinds = kinds;
            } else {
                Arrays.fill(kinds, BlockKinds.UNKNOWN);
            }
        }
        int i = y << 8 | z << 4 | x;
        byte kind = kinds[i];
        if (kind == BlockKinds.UNKNOWN) {
            kind = BlockKinds.of(this.getBlockState(x, y, z));
            kinds[i] = kind;
        }
        return kind;
    }

    @Override
    public byte exact$kindAmongSimple(int x, int y, int z, int phase, int changes) {
        byte[] kinds = this.exact$simpleKinds;
        if (this.exact$simplePhase != phase || this.exact$simpleChanges != changes) {
            this.exact$simplePhase = phase;
            this.exact$simpleChanges = changes;
            if (kinds == null) {
                kinds = new byte[4096];
                this.exact$simpleKinds = kinds;
            } else {
                Arrays.fill(kinds, BlockKinds.UNKNOWN);
            }
        }
        return kinds[y << 8 | z << 4 | x];
    }

    @Override
    public void exact$setKindAmongSimple(int x, int y, int z, byte kind) {
        byte[] kinds = this.exact$simpleKinds;
        if (kinds != null) {
            kinds[y << 8 | z << 4 | x] = kind;
        }
    }

    @Inject(method = "setBlockState(IIILnet/minecraft/world/level/block/state/BlockState;Z)Lnet/minecraft/world/level/block/state/BlockState;",
        at = @At("HEAD"))
    private void exact$onChanged(int x, int y, int z, BlockState state, boolean checkThreading, CallbackInfoReturnable<BlockState> cir) {
        // memory of an earlier phase is thrown away before it is used again
        byte[] kinds = this.exact$kinds;
        if (kinds != null) {
            kinds[y << 8 | z << 4 | x] = BlockKinds.UNKNOWN;
        }
    }
}
