package studio.detemkur.museummannequins;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentMap.Builder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class MannequinEntity extends BlockEntity {
   public static final Pose[] POSES = new Pose[]{Pose.STANDING, Pose.SITTING, Pose.CROUCHING, Pose.SLEEPING, Pose.SWIMMING};
   public String mob = "minecraft:pig";
   public float yaw;
   public float head;
   public float pitch;
   public float stride;
   public float scale = 1.0F;
   public float offset;
   public boolean fitCase;
   public int pose;
   private UUID owner;

   public MannequinEntity(BlockPos var1, BlockState var2) {
      super(MuseumMannequins.ENTITY, var1, var2);
   }

   public void owner(UUID var1) {
      this.owner = var1;
      this.setChanged();
   }

   public boolean canEdit(ServerPlayer var1) {
      return this.owner == null || this.owner.equals(var1.getUUID()) || var1.level().getServer().getPlayerList().isOp(var1.nameAndId());
   }

   public void configure(String var1, float var2, float var3, float var4, int var5, float var6, float var7, float var8, boolean var9) {
      this.mob = var1;
      this.yaw = var2 % 360.0F;
      this.head = Math.clamp(var3, -180.0F, 180.0F);
      this.pitch = Math.clamp(var4, -90.0F, 90.0F);
      this.pose = var5;
      this.stride = Math.clamp(var6, 0.0F, 360.0F);
      this.scale = Math.clamp(var7, 0.05F, 8.0F);
      this.offset = Math.clamp(var8, -4.0F, 8.0F);
      this.fitCase = var9;
      this.setChanged();
      if (this.level != null) {
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 2);
      }
   }

   @Override
   protected void saveAdditional(ValueOutput var1) {
      super.saveAdditional(var1);
      var1.putString("mob", this.mob);
      var1.putFloat("yaw", this.yaw);
      var1.putFloat("head", this.head);
      var1.putFloat("pitch", this.pitch);
      var1.putInt("pose", this.pose);
      var1.putFloat("stride", this.stride);
      var1.putFloat("scale", this.scale);
      var1.putFloat("offset", this.offset);
      var1.putBoolean("fitCase", this.fitCase);
      if (this.owner != null) {
         var1.store("owner", UUIDUtil.CODEC, this.owner);
      }
   }

   @Override
   protected void loadAdditional(ValueInput var1) {
      super.loadAdditional(var1);
      this.mob = var1.getStringOr("mob", "minecraft:pig");
      this.yaw = finite(var1.getFloatOr("yaw", 0.0F));
      this.head = Math.clamp(finite(var1.getFloatOr("head", 0.0F)), -180.0F, 180.0F);
      this.pitch = Math.clamp(finite(var1.getFloatOr("pitch", 0.0F)), -90.0F, 90.0F);
      this.pose = Math.clamp(var1.getIntOr("pose", 0), 0, POSES.length - 1);
      this.stride = Math.clamp(finite(var1.getFloatOr("stride", 0.0F)), 0.0F, 360.0F);
      this.scale = Math.clamp(finite(var1.getFloatOr("scale", 1.0F)), 0.05F, 8.0F);
      this.offset = Math.clamp(finite(var1.getFloatOr("offset", 0.0F)), -4.0F, 8.0F);
      this.fitCase = var1.getBooleanOr("fitCase", true);
      this.owner = var1.<UUID>read("owner", UUIDUtil.CODEC).orElse(null);
   }

   private static float finite(float var0) {
      return Float.isFinite(var0) ? var0 : 0.0F;
   }

   @Override
   protected void collectImplicitComponents(Builder var1) {
      super.collectImplicitComponents(var1);
      CompoundTag var2 = new CompoundTag();
      var2.putString("mob", this.mob);
      var2.putFloat("yaw", this.yaw);
      var2.putFloat("head", this.head);
      var2.putFloat("pitch", this.pitch);
      var2.putInt("pose", this.pose);
      var2.putFloat("stride", this.stride);
      var2.putFloat("scale", this.scale);
      var2.putFloat("offset", this.offset);
      var2.putBoolean("fitCase", this.fitCase);
      var1.set(DataComponents.CUSTOM_DATA, CustomData.of(var2));
   }

   @Override
   protected void applyImplicitComponents(DataComponentGetter var1) {
      super.applyImplicitComponents(var1);
      CustomData var2 = var1.get(DataComponents.CUSTOM_DATA);
      if (var2 != null && this.level != null) {
         this.loadAdditional(TagValueInput.create(ProblemReporter.DISCARDING, this.level.registryAccess(), var2.copyTag()));
      }
   }

   public CompoundTag getUpdateTag(net.minecraft.core.HolderGetter.Provider var1) {
      TagValueOutput var2 = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, var1);
      this.saveAdditional(var2);
      return var2.buildResult();
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }
}
