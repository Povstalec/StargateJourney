package net.povstalec.sgjourney.common.items.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;

public class BearingBlockItem extends BlockItem
{
	public BearingBlockItem(Block block, Properties properties)
	{
		super(block, properties);
	}
	
	@Override
	protected boolean canPlace(BlockPlaceContext context, BlockState state)
	{
		BlockPos blockpos = context.getClickedPos();
		Level level = context.getLevel();
		
		Player player = context.getPlayer();
		CollisionContext collisioncontext = player == null ? CollisionContext.empty() : CollisionContext.of(player);
		
		Direction direction = context.getClickedFace();
		int maxBuildHeight = level.getMaxBuildHeight();
		
		if(direction == Direction.UP)
			maxBuildHeight -= 1;
		
		if(blockpos.getY() > maxBuildHeight || !level.getBlockState(blockpos.relative(direction)).canBeReplaced(context))
		{
			player.displayClientMessage(new TranslatableComponent("block.sgjourney.bearing.not_enough_space"), true);
			return false;
		}
		
		return (!this.mustSurvive() || state.canSurvive(context.getLevel(), context.getClickedPos())) && context.getLevel().isUnobstructed(state, context.getClickedPos(), collisioncontext);
	}
}
