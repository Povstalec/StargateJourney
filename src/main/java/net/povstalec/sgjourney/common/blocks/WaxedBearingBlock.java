package net.povstalec.sgjourney.common.blocks;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;
import org.jetbrains.annotations.Nullable;

public class WaxedBearingBlock extends BearingBlock
{
	public WaxedBearingBlock(BlockBehaviour.Properties properties, int poweredLightLevel, int engagedLightLevel)
	{
		super(properties, poweredLightLevel, engagedLightLevel);
	}
	
	@Nullable
	public BlockState getToolModifiedState(BlockState state, UseOnContext context, ToolAction toolAction, boolean simulate)
	{
		ItemStack itemStack = context.getItemInHand();
		if(ToolActions.AXE_WAX_OFF == toolAction && itemStack.canPerformAction(toolAction))
			return SGJourneyWeatheringBlock.getUnwaxed(state).orElse(null);
		
		return super.getToolModifiedState(state, context, toolAction, simulate);
	}
}
