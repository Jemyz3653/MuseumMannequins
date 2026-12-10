package studio.detemkur.museummannequins;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.FelineRenderState;
import net.minecraft.client.renderer.entity.state.FoxRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.PandaRenderState;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.phys.Vec3;

final class MannequinRenderer implements BlockEntityRenderer<MannequinEntity, MannequinRenderer.State> {
   private final EntityRenderDispatcher dispatcher;
   private final WeakHashMap<MannequinEntity, LivingEntity> previews = new WeakHashMap<>();
   private int nextPreviewId = -1;

   MannequinRenderer(Context var1) {
      this.dispatcher = var1.entityRenderer();
   }

   public MannequinRenderer.State createRenderState() {
      return new MannequinRenderer.State();
   }

   public void extractRenderState(MannequinEntity var1, MannequinRenderer.State var2, float var3, Vec3 var4, CrumblingOverlay var5) {
      BlockEntityRenderer.super.extractRenderState(var1, var2, var3, var4, var5);
      var2.mob = null;
      Identifier var6 = Identifier.tryParse(var1.mob);
      if (var6 != null && BuiltInRegistries.ENTITY_TYPE.containsKey(var6) && var1.getLevel() != null) {
         EntityType var7 = BuiltInRegistries.ENTITY_TYPE.getValue(var6);
         if (var7 != null && var7.canSummon()) {
            LivingEntity var8 = this.previews.get(var1);
            if (var8 == null || var8.getType() != var7) {
               if (!(var7.create(var1.getLevel(), EntitySpawnReason.LOAD) instanceof LivingEntity var9)) {
                  return;
               }

               var9.setId(this.nextPreviewId--);
               var9.setNoGravity(true);
               if (var9 instanceof Mob var14) {
                  var14.setNoAi(true);
               }

               if (var9 instanceof Slime var15) {
                  var15.setSize(1, false);
               }

               var8 = var9;
               this.previews.put(var1, var8);
            }

            var8.setPos(Vec3.atBottomCenterOf(var1.getBlockPos()));
            var8.setPose(MannequinEntity.POSES[var1.pose]);
            var8.setOnGround(true);
            var8.setYRot(0.0F);
            var8.setYHeadRot(var1.head);
            var8.setXRot(var1.pitch);
            if (var8 instanceof TamableAnimal var12) {
               var12.setInSittingPose(var1.pose == 1);
            }

            EntityRenderState var13 = this.dispatcher.extractEntity(var8, 0.0F);
            var13.ageInTicks = 0.0F;
            var13.nameTag = null;
            var13.shadowRadius = 0.0F;
            var13.lightCoords = var2.lightCoords;
            var13.displayFireAnimation = false;
            var13.leashStates = null;
            if (var13 instanceof LivingEntityRenderState var16) {
               var16.bodyRot = 0.0F;
               var16.yRot = var1.head;
               var16.xRot = var1.pitch;
               var16.walkAnimationPos = var1.stride / 18.0F;
               var16.walkAnimationSpeed = var1.stride == 0.0F ? 0.0F : 1.0F;
               if (var16 instanceof HumanoidRenderState var11) {
                  var11.isPassenger = var1.pose == 1;
                  var11.isCrouching = var1.pose == 2;
                  var11.swimAmount = var1.pose == 4 ? 1.0F : 0.0F;
                  var11.isVisuallySwimming = var1.pose == 4;
               }

               if (var16 instanceof WolfRenderState var18) {
                  var18.isSitting = var1.pose == 1;
               }

               if (var16 instanceof FelineRenderState var19) {
                  var19.isSitting = var1.pose == 1;
                  var19.isCrouching = var1.pose == 2;
               }

               if (var16 instanceof FoxRenderState var20) {
                  var20.isSitting = var1.pose == 1;
                  var20.isCrouching = var1.pose == 2;
                  var20.crouchAmount = var1.pose == 2 ? 3.0F : 0.0F;
                  var20.isSleeping = var1.pose == 3;
                  if (var1.pose == 3) {
                     var16.pose = Pose.STANDING;
                  }
               }

               if (var16 instanceof PandaRenderState var21) {
                  var21.isSitting = var1.pose == 1;
                  var21.sitAmount = var1.pose == 1 ? 1.0F : 0.0F;
               }

               if (var16.pose == Pose.SLEEPING) {
                  var16.bedOrientation = Direction.SOUTH;
               }
            }

            var2.mob = var13;
            EntityDimensions var17 = var8.getType().getDimensions();
            float var22 = Math.min(1.0F, Math.min(0.8F / Math.max(0.1F, var17.width()), 0.85F / Math.max(0.1F, var17.height())));
            if (var1.pose == 3 || var1.pose == 4) {
               var22 = Math.min(var22, 0.8F / Math.max(0.1F, var17.height()));
            }

            var2.scale = var1.scale * (var1.fitCase ? var22 : 1.0F);
            var2.yaw = var1.yaw;
            var2.offset = var1.offset;
         }
      }
   }

   public void submit(MannequinRenderer.State var1, PoseStack var2, SubmitNodeCollector var3, CameraRenderState var4) {
      if (var1.mob != null) {
         var2.pushPose();
         var2.translate(0.5, 0.075 + var1.offset, 0.5);
         var2.rotateDegrees(Axis.YP, var1.yaw);
         var2.scale(var1.scale, var1.scale, var1.scale);
         this.dispatcher.submit(var1.mob, var4, 0.0, 0.0, 0.0, var2, var3);
         var2.popPose();
      }
   }

   @Override
   public boolean shouldRenderOffScreen() {
      return true;
   }

   static final class State extends BlockEntityRenderState {
      EntityRenderState mob;
      float scale;
      float yaw;
      float offset;
   }
}
