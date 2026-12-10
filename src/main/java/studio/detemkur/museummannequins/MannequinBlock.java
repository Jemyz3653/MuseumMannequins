package studio.detemkur.museummannequins;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public final class MannequinBlock extends Block implements EntityBlock {
   public static final BooleanProperty GLASS = BooleanProperty.create("glass");

   public MannequinBlock(Properties var1) {
      super(var1);
      this.registerDefaultState(this.stateDefinition.any().setValue(GLASS, false));
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> var1) {
      var1.add(GLASS);
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos var1, BlockState var2) {
      return new MannequinEntity(var1, var2);
   }

   @Override
   public void setPlacedBy(Level var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
      if (var4 != null && var1.getBlockEntity(var2) instanceof MannequinEntity var6) {
         var6.owner(var4.getUUID());
      }
   }

   @Override
   protected InteractionResult useItemOn(ItemStack var1, BlockState var2, Level var3, BlockPos var4, Player var5, InteractionHand var6, BlockHitResult var7) {
      if (var1.is(Items.GLASS) && !var2.getValue(GLASS)) {
         if (var5 instanceof ServerPlayer var8 && var3.getBlockEntity(var4) instanceof MannequinEntity var9 && var9.canEdit(var8)) {
            var3.setBlockAndUpdate(var4, var2.setValue(GLASS, true));
            var1.consume(1, var5);
         }

         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.TRY_WITH_EMPTY_HAND;
      }
   }

   @Override
   protected InteractionResult useWithoutItem(BlockState var1, Level var2, BlockPos var3, Player var4, BlockHitResult var5) {
      if (var4.isShiftKeyDown()
         && var1.getValue(GLASS)
         && var4 instanceof ServerPlayer var6
         && var2.getBlockEntity(var3) instanceof MannequinEntity var7
         && var7.canEdit(var6)) {
         var2.setBlockAndUpdate(var3, var1.setValue(GLASS, false));
         if (!var4.getAbilities().instabuild) {
            popResource(var2, var3, new ItemStack(Items.GLASS));
         }
      }

      return InteractionResult.SUCCESS;
   }
}
