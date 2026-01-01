package dev.dov.jobless.client.mixin;


import net.minecraft.client.world.ClientChunkManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientChunkManager.class)
public interface IClientChunkManager {

    @Accessor(value = "chunks")
    ClientChunkManager.ClientChunkMap getChunks();
}
