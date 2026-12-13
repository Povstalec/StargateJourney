package net.povstalec.sgjourney.common.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

public class BearingBlock extends Block implements SimpleWaterloggedBlock
{
	public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
	public static final DirectionProperty FACING = BlockStateProperties.FACING;
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	
	public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
	public static final BooleanProperty ENGAGED = BooleanProperty.create("engaged");
	
	private static final VoxelShape BOTTOM_X_AXIS = Block.box(0.0D, 5.0D, 5.0D, 16.0D, 11.0D, 11.0D);
	private static final VoxelShape BOTTOM_Y_AXIS = Block.box(5.0D, 0.0D, 5.0D, 11.0D, 16.0D, 11.0D);
	private static final VoxelShape BOTTOM_Z_AXIS = Block.box(5.0D, 5.0D, 0.0D, 11.0D, 11.0D, 16.0D);
	
	private static final VoxelShape TOP_X_AXIS = Block.box(0.0D, 6.0D, 6.0D, 16.0D, 10.0D, 10.0D);
	private static final VoxelShape TOP_Y_AXIS = Block.box(6.0D, 0.0D, 6.0D, 10.0D, 16.0D, 10.0D);
	private static final VoxelShape TOP_Z_AXIS = Block.box(6.0D, 6.0D, 0.0D, 10.0D, 10.0D, 16.0D);
	
	public BearingBlock(Properties properties, int poweredLightLevel, int engagedLightLevel)
	{
		super(properties.lightLevel((state) ->
		{
			if(state.getValue(HALF) == DoubleBlockHalf.LOWER)
				return 0;
			
			if(state.getValue(POWERED))
				return poweredLightLevel;
			
			return state.getValue(ENGAGED) ? engagedLightLevel : 0;
		}));
		this.registerDefaultState(this.stateDefinition.any()
			.setValue(HALF, DoubleBlockHalf.LOWER)
			.setValue(FACING, Direction.UP)
			.setValue(WATERLOGGED, false)
			.setValue(POWERED, false)
			.setValue(ENGAGED, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> state)
	{
		state.add(HALF).add(FACING).add(WATERLOGGED).add(POWERED).add(ENGAGED);
	}
	
	public @NotNull BlockState rotate(BlockState state, Rotation rotation)
	{
		return state.setValue(FACING, rotation.rotation().rotate(state.getValue(FACING)));
	}
	
	public @NotNull BlockState mirror(BlockState rotation, Mirror mirror)
	{
		return rotation.setValue(FACING, mirror.rotation().rotate(rotation.getValue(FACING)));
	}
	
	@Override
	public boolean propagatesSkylightDown(@NotNull BlockState state, @NotNull BlockGetter reader, @NotNull BlockPos pos)
	{
		return true;
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context)
	{
		FluidState fluidstate = context.getLevel().getFluidState(context.getClickedPos());
		return this.defaultBlockState()
				.setValue(FACING, context.getClickedFace())
				.setValue(WATERLOGGED, fluidstate.getType() == Fluids.WATER);
	}
	
	@Override
	public void onRemove(BlockState oldState, Level level, BlockPos pos, BlockState newState, boolean isMoving)
	{
		BlockPos otherPos = otherHalfPos(oldState, pos);
		
		if(oldState.getBlock() != newState.getBlock())
		{
			// Bearing Block was replaced with another Bearing Block
			if(newState.getBlock() instanceof BearingBlock)
			{
				BlockState otherState = level.getBlockState(otherPos);
				if(newState.getBlock() != otherState.getBlock() && otherState.getBlock() instanceof BearingBlock)
					level.setBlock(otherPos, newState.getBlock().withPropertiesOf(otherState), Block.UPDATE_ALL);
			}
			// Bearing Block was destroyed
			else if(level.getBlockState(otherPos).getBlock() == oldState.getBlock())
			{
				FluidState fluidstate = level.getFluidState(otherPos);
				level.setBlock(otherPos, fluidstate.getType() == Fluids.WATER ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
			}
		}
		// Some value of the BlockState changed
		else
		{
			boolean powered = newState.getValue(POWERED);
			boolean engaged = newState.getValue(ENGAGED);
			
			BlockState otherState = level.getBlockState(otherPos);
			if(otherState.getBlock() instanceof BearingBlock && (powered != otherState.getValue(POWERED) || engaged != otherState.getValue(ENGAGED)))
				level.setBlock(otherPos, otherState.setValue(POWERED, powered).setValue(ENGAGED, engaged), Block.UPDATE_ALL);
		}
		
		super.onRemove(oldState, level, pos, newState, isMoving);
	}
	
	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity entity, @NotNull ItemStack stack)
	{
		// Place other half
		BlockPos otherPos = otherHalfPos(state, pos);
		setBearingState(defaultBlockState().setValue(HALF, DoubleBlockHalf.UPPER).setValue(FACING, state.getValue(FACING)), level, otherPos, state.getValue(POWERED), state.getValue(ENGAGED));
	}

	@Override
	public FluidState getFluidState(BlockState state)
	{
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
	}

	@Override
	public void neighborChanged(BlockState state, Level level, BlockPos pos1, Block block, BlockPos pos2, boolean p_55671_)
	{
		if(!level.isClientSide())
		{
			boolean isPowered = state.getValue(POWERED);
			
			if(isPowered != level.hasNeighborSignal(pos1))
			{
				if(isPowered)
	               level.scheduleTick(pos1, this, 4);
	            else
	               level.setBlock(pos1, state.cycle(POWERED), 2);
			}
		}
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext collision)
	{
		if(state.getValue(HALF) == DoubleBlockHalf.LOWER)
		{
			return switch(state.getValue(FACING).getAxis())
			{
				case Y -> BOTTOM_Y_AXIS;
				case X -> BOTTOM_X_AXIS;
				case Z -> BOTTOM_Z_AXIS;
			};
		}
		else
		{
			return switch(state.getValue(FACING).getAxis())
			{
				case Y -> TOP_Y_AXIS;
				case X -> TOP_X_AXIS;
				case Z -> TOP_Z_AXIS;
			};
		}
	}
	
	@Override
	public BlockState updateShape(BlockState state1, Direction direction, BlockState state2, LevelAccessor levelAccessor, BlockPos pos1, BlockPos pos2)
	{
		if(state1.getValue(WATERLOGGED))
			levelAccessor.scheduleTick(pos1, Fluids.WATER, Fluids.WATER.getTickDelay(levelAccessor));

		return super.updateShape(state1, direction, state2, levelAccessor, pos1, pos2);
	}
	
	@Override
	public void onPlace(BlockState state1, Level level, BlockPos pos, BlockState state2, boolean p_55728_)
	{
		for(Direction direction : Direction.values())
		{
			level.updateNeighborsAt(pos.relative(direction), this);
		}
	}
	
	@Override
	public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource randomSource)
	{
		if(state.getValue(POWERED) && !level.hasNeighborSignal(pos))
			level.setBlock(pos, state.cycle(POWERED).setValue(ENGAGED, false), Block.UPDATE_ALL);
		else
			level.setBlock(pos, state.setValue(ENGAGED, false), Block.UPDATE_ALL);
	}
	
	public BlockPos otherHalfPos(BlockState state, BlockPos pos)
	{
		Direction direction = state.getValue(FACING);
		if(state.getValue(HALF) == DoubleBlockHalf.UPPER)
			return pos.relative(direction.getOpposite());
		else
			return pos.relative(direction);
	}
	
	public void setBearingState(BlockState state, Level level, BlockPos pos, boolean powered, boolean engaged)
	{
		FluidState fluidState = level.getFluidState(pos);
		
		level.setBlock(pos, state.setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER)
			.setValue(POWERED, powered).setValue(ENGAGED, engaged), Block.UPDATE_ALL);
	}
	
	public void engageBearing(BlockState state, Level level, BlockPos pos)
	{
		setBearingState(state, level, pos, state.getValue(POWERED), true);
		
		level.scheduleTick(pos, this, 20);
	}
}
