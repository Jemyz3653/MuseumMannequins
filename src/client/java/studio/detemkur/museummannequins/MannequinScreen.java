package studio.detemkur.museummannequins;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

final class MannequinScreen extends Screen {
   private static final String[] LABELS = new String[]{"mob", "yaw", "head", "pitch", "stride", "scale", "offset"};
   private final BlockPos pos;
   private final String mob;
   private final float[] values;
   private final EditBox[] fields = new EditBox[7];
   private int pose;
   private boolean fitCase;
   private Component status = Component.empty();

   MannequinScreen(MannequinEntity var1) {
      super(Component.translatable("museummannequins.editor"));
      this.pos = var1.getBlockPos();
      this.mob = var1.mob;
      this.pose = var1.pose;
      this.fitCase = var1.fitCase;
      this.values = new float[]{var1.yaw, var1.head, var1.pitch, var1.stride, var1.scale, var1.offset};
   }

   private int x() {
      return this.width / 2 - 150;
   }

   private int y() {
      return Math.max(24, (this.height - 180) / 2);
   }

   private int fieldX(int var1) {
      return this.x() + (var1 == 0 ? 86 : (var1 <= 3 ? 80 : 235));
   }

   private int fieldY(int var1) {
      return this.y() + (var1 == 0 ? 0 : (var1 <= 3 ? var1 : (var1 == 5 ? 1 : (var1 == 6 ? 2 : 3))) * 25);
   }

   @Override
   protected void init() {
      String[] var1 = new String[7];

      for (int var2 = 0; var2 < 7; var2++) {
         var1[var2] = this.fields[var2] == null ? (var2 == 0 ? this.mob : Float.toString(this.values[var2 - 1])) : this.fields[var2].getValue();
      }

      int var5 = this.x();
      int var3 = this.y();

      for (int var4 = 0; var4 < 7; var4++) {
         this.fields[var4] = new EditBox(this.font, this.fieldX(var4), this.fieldY(var4), var4 == 0 ? 214 : 65, 20, this.label(LABELS[var4]));
         this.fields[var4].setMaxLength(var4 == 0 ? 128 : 10);
         this.fields[var4].setValue(var1[var4]);
         this.addRenderableWidget(this.fields[var4]);
      }

      this.addRenderableWidget(Button.builder(this.poseLabel(), var1x -> {
         this.pose = (this.pose + 1) % MannequinEntity.POSES.length;
         var1x.setMessage(this.poseLabel());
      }).bounds(var5, var3 + 105, 145, 20).build());
      this.addRenderableWidget(Button.builder(this.fitLabel(), var1x -> {
         this.fitCase = !this.fitCase;
         var1x.setMessage(this.fitLabel());
      }).bounds(var5 + 155, var3 + 105, 145, 20).build());
      this.addRenderableWidget(Button.builder(this.label("apply"), var1x -> this.apply()).bounds(var5, var3 + 132, 145, 20).build());
      this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), var1x -> this.onClose()).bounds(var5 + 155, var3 + 132, 145, 20).build());
   }

   private Component label(String var1) {
      return Component.translatable("museummannequins." + var1);
   }

   private Component fitLabel() {
      return this.label(this.fitCase ? "fit_case" : "natural_size");
   }

   private Component poseLabel() {
      return this.label("pose." + this.pose);
   }

   private void apply() {
      try {
         float var1 = this.number(1);
         float var2 = this.number(2);
         float var3 = this.number(3);
         float var4 = this.number(4);
         float var5 = this.number(5);
         float var6 = this.number(6);
         if (var5 < 0.05F || var5 > 8.0F || var6 < -4.0F || var6 > 8.0F) {
            throw new IllegalArgumentException();
         }

         if (!ClientPlayNetworking.canSend(MuseumMannequins.Configure.TYPE)) {
            return;
         }

         ClientPlayNetworking.send(
            new MuseumMannequins.Configure(this.pos, this.fields[0].getValue().trim(), var1, var2, var3, this.pose, var4, var5, var6, this.fitCase)
         );
         this.status = this.label("sent");
      } catch (IllegalArgumentException var7) {
         this.status = this.label("invalid");
      }
   }

   private float number(int var1) {
      float var2 = Float.parseFloat(this.fields[var1].getValue().replace(',', '.'));
      if (!Float.isFinite(var2)) {
         throw new IllegalArgumentException();
      } else {
         return var2;
      }
   }

   public void extractRenderState(GuiGraphicsExtractor var1) {
        int var2=var1.mouseX(), var3=var1.mouseY();
        float var4=var1.partialTicks();
      int var5 = this.x();
      int var6 = this.y();
      var1.fill(var5 - 8, var6 - 26, var5 + 308, var6 + 190, -299555026);
      var1.centeredText(this.font, this.title, this.width / 2, var6 - 18, -1585762);

      for (int var7 = 0; var7 < 7; var7++) {
         var1.text(this.font, this.label(LABELS[var7]), var7 == 0 ? var5 : (var7 <= 3 ? var5 : var5 + 155), this.fieldY(var7) + 6, -1, false);
      }

      var1.centeredText(this.font, this.status, this.width / 2, var6 + 160, -11884);
      var1.centeredText(this.font, this.label("scale_hint"), this.width / 2, var6 + 176, -3355444);
      super.extractRenderState(var1);
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }
}
