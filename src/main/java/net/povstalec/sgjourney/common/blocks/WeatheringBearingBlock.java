package net.povstalec.sgjourney.common.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class WeatheringBearingBlock extends BearingBlock implements SGJourneyWeatheringBlock
{
	private final SGJourneyWeatheringBlock.WeatherState weatherState;
	
	public WeatheringBearingBlock(SGJourneyWeatheringBlock.WeatherState weatherState, Properties properties, int poweredLightLevel, int engagedLightLevel)
	{
		super(properties, poweredLightLevel, engagedLightLevel);
		this.weatherState = weatherState;
	}
	
	@Override
	public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource randomSource)
	{
		this.onRandomTick(state, level, pos, randomSource);
	}
	
	@Override
	public void applyChangeOverTime(BlockState state, ServerLevel level, BlockPos pos, RandomSource randomSource)
	{
		int age = this.getAge().ordinal();
		int sameAge = 0;
		int older = 0;
		
		for(BlockPos otherPos : BlockPos.withinManhattan(pos, 1, 1, 1))
		{
			// Make sure the bearing ignores its other half when checking how many weathering blocks there are around
			if(!otherPos.equals(pos) && !otherPos.equals(pos.relative(state.getValue(FACING))))
			{
				BlockState otherState = level.getBlockState(otherPos);
				int otherAge = SGJourneyWeatheringBlock.getWeatherAge(otherState, level, otherPos);
				if(otherAge >= 0)
				{
					if(otherAge < age) // If there is a younger block nearby, don't increase age further
						return;
					
					if(otherAge > age)
						older++;
					else
						sameAge++;
				}
			}
		}
		
		float modifier = (float)(older + 1) / (float)(older + sameAge + 1);
		float probability = modifier * modifier * this.getChanceModifier();
		if(randomSource.nextFloat() < probability)
		{
			this.getNext(state).ifPresent((nextState) ->
			{
				level.setBlockAndUpdate(pos, nextState);
				
				BlockPos otherPos = pos.relative(state.getValue(FACING));
				FluidState fluidstate = level.getFluidState(otherPos);
				level.setBlockAndUpdate(otherPos, nextState.getBlock().defaultBlockState()
					.setValue(HALF, DoubleBlockHalf.UPPER)
					.setValue(FACING, state.getValue(FACING))
					.setValue(WATERLOGGED, fluidstate.getType() == Fluids.WATER)
					.setValue(POWERED, state.getValue(POWERED))
					.setValue(ENGAGED, state.getValue(ENGAGED)));
			});
		}
	}
	
	@Override
	public boolean isRandomlyTicking(BlockState state)
	{
		if(state.getValue(HALF) == DoubleBlockHalf.UPPER)
			return false;
		
		return SGJourneyWeatheringBlock.getNext(state.getBlock()).isPresent();
	}
	
	@Override
	public @NotNull WeatherState getAge()
	{
		return this.weatherState;
	}
	
	@Nullable
	public BlockState getToolModifiedState(BlockState state, UseOnContext context, ToolAction toolAction, boolean simulate)
	{
		ItemStack itemStack = context.getItemInHand();
		if(ToolActions.AXE_SCRAPE == toolAction && itemStack.canPerformAction(toolAction))
			return SGJourneyWeatheringBlock.getPrevious(state).orElse(null);
		
		return super.getToolModifiedState(state, context, toolAction, simulate);
	}
	
	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult result)
	{
		if(tryApplyWax(state, level, pos, player, hand))
			return InteractionResult.SUCCESS;
		
		return super.use(state, level, pos, player, hand, result);
	}
}
