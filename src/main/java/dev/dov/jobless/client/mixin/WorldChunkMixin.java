package dev.dov.jobless.client.mixin;

import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.events.impl.UpdateBlockEvent;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = WorldChunk.class)
public abstract class WorldChunkMixin {

    @Shadow
    @Final
    World world;

    @Shadow
    public abstract BlockState getBlockState(BlockPos pos);

    @Inject(method = "setBlockState",at = @At("TAIL"))
    void setBlockState(BlockPos pos, BlockState state, boolean moved, CallbackInfoReturnable<BlockState> cir) {
        if (this.world.isClient){
            UpdateBlockEvent event = new UpdateBlockEvent(pos,state);
            Client.getInstance().getEventBus().post(event);
        }
    }

    @Inject(method = "setBlockState",at = @At("HEAD"))
    void preSetBlockState(BlockPos pos, BlockState state, boolean moved, CallbackInfoReturnable<BlockState> cir){
        if (this.world.isClient) {
            UpdateBlockEvent event = new UpdateBlockEvent(pos,this.getBlockState(pos));
            Client.getInstance().getEventBus().pre(event);
        }
    }
}
