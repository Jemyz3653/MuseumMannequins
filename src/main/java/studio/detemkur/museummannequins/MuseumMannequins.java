package studio.detemkur.museummannequins;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.ModifyOutput;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public final class MuseumMannequins implements ModInitializer {
   public static final String ID = "museummannequins";
   public static Block DISPLAY;
   public static BlockEntityType<MannequinEntity> ENTITY;

   public static Identifier id(String var0) {
      return Identifier.fromNamespaceAndPath("museummannequins", var0);
   }

   public void onInitialize() {
      ResourceKey var1 = ResourceKey.create(Registries.BLOCK, id("mannequin"));
      DISPLAY = Registry.register(
         BuiltInRegistries.BLOCK, var1, new MannequinBlock(Properties.of().setId(var1).strength(1.5F).sound(BlockSoundSets.WOOD).noOcclusion())
      );
      ResourceKey var2 = ResourceKey.create(Registries.ITEM, id("mannequin"));
      BlockItem var3 = Registry.register(
         BuiltInRegistries.ITEM, var2, new BlockItem(DISPLAY, new net.minecraft.world.item.Item.Properties().setId(var2).useBlockDescriptionPrefix())
      );
      ENTITY = Registry.register(
         BuiltInRegistries.BLOCK_ENTITY_TYPE, id("mannequin"), FabricBlockEntityTypeBuilder.create(MannequinEntity::new, new Block[]{DISPLAY}).build()
      );
      CreativeModeTabEvents.modifyOutputEvent(
            ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("minecraft", "functional_blocks"))
         )
         .register((ModifyOutput)var1x -> var1x.accept(var3));
      PayloadTypeRegistry.serverboundPlay().register(MuseumMannequins.Configure.TYPE, MuseumMannequins.Configure.CODEC);
      ServerPlayNetworking.registerGlobalReceiver(
         MuseumMannequins.Configure.TYPE,
         (var0, var1x) -> var1x.server()
            .execute(
               () -> {
                  ServerPlayer var2x = var1x.player();
                  ServerLevel var3x = var2x.level();
                  if (var2x.getAbilities().mayBuild
                     && var2x.isWithinBlockInteractionRange(var0.pos, 0.0)
                     && var3x.hasChunkAt(var0.pos)
                     && var2x.mayInteract(var3x, var0.pos)
                     && var3x.getBlockEntity(var0.pos) instanceof MannequinEntity var4
                     && var4.canEdit(var2x)) {
                     Identifier var7 = Identifier.tryParse(var0.mob);
                     if (var7 != null
                        && var7.getNamespace().equals("minecraft")
                        && BuiltInRegistries.ENTITY_TYPE.containsKey(var7)
                        && Float.isFinite(var0.yaw)
                        && Float.isFinite(var0.head)
                        && Float.isFinite(var0.pitch)
                        && Float.isFinite(var0.stride)
                        && Float.isFinite(var0.scale)
                        && Float.isFinite(var0.offset)
                        && var0.pose >= 0
                        && var0.pose < MannequinEntity.POSES.length) {
                        EntityType var6 = BuiltInRegistries.ENTITY_TYPE.getValue(var7);
                        if (var6 != null && var6.canSummon() && var6.create(var3x, EntitySpawnReason.LOAD) instanceof LivingEntity) {
                           var4.configure(var7.toString(), var0.yaw, var0.head, var0.pitch, var0.pose, var0.stride, var0.scale, var0.offset, var0.fitCase);
                        }
                     }
                  }
               }
            )
      );
   }

   public record Configure(BlockPos pos, String mob, float yaw, float head, float pitch, int pose, float stride, float scale, float offset, boolean fitCase)
      implements CustomPacketPayload {
      public static final Type<MuseumMannequins.Configure> TYPE = new Type<>(MuseumMannequins.id("configure_v2"));
      public static final StreamCodec<FriendlyByteBuf, MuseumMannequins.Configure> CODEC = CustomPacketPayload.codec(
         (var0, var1) -> {
            var1.writeBlockPos(var0.pos);
            var1.writeUtf(var0.mob, 128);
            var1.writeFloat(var0.yaw);
            var1.writeFloat(var0.head);
            var1.writeFloat(var0.pitch);
            var1.writeVarInt(var0.pose);
            var1.writeFloat(var0.stride);
            var1.writeFloat(var0.scale);
            var1.writeFloat(var0.offset);
            var1.writeBoolean(var0.fitCase);
         },
         var0 -> new MuseumMannequins.Configure(
            var0.readBlockPos(),
            var0.readUtf(128),
            var0.readFloat(),
            var0.readFloat(),
            var0.readFloat(),
            var0.readVarInt(),
            var0.readFloat(),
            var0.readFloat(),
            var0.readFloat(),
            var0.readBoolean()
         )
      );

      @Override
      public Type<MuseumMannequins.Configure> type() {
         return TYPE;
      }
   }
}
