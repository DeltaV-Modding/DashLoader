package dev.notalpha.dashloader.mixin.accessor;

import net.minecraft.client.render.model.BasicBakedModel;
import net.minecraftforge.client.ChunkRenderTypeSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BasicBakedModel.class)
public interface ForgeRenderTypesAccessor {
	@Accessor(value = "blockRenderTypes", remap = false)
	ChunkRenderTypeSet getBlockRenderTypes();
}
