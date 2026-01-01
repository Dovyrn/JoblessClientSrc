package dev.dov.jobless.client.mixin;

import net.minecraft.world.chunk.PalettedContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = PalettedContainer.class)
public interface IPalettedContainer<T> {

    @Invoker("get")
    T getIndex(int i);

}
