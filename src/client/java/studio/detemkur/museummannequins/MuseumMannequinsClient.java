package studio.detemkur.museummannequins;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;

public final class MuseumMannequinsClient implements ClientModInitializer {
   public void onInitializeClient() {
      BlockEntityRenderers.register((net.minecraft.core.WritableRegistry<net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider<?,?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, MuseumMannequins.ENTITY, MannequinRenderer::new);
      UseBlockCallback.EVENT
         .register(
            (UseBlockCallback)(var0, var1, var2, var3) -> {
               if (var1.isClientSide()
                  && !var0.isShiftKeyDown()
                  && var0.getItemInHand(var2).isEmpty()
                  && var1.getBlockEntity(var3.getBlockPos()) instanceof MannequinEntity var4) {
                  Minecraft.getInstance().setScreenAndShow(new MannequinScreen(var4));
                  return InteractionResult.SUCCESS;
               } else {
                  return InteractionResult.PASS;
               }
            }
         );
   }
}
