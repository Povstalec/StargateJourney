package net.povstalec.sgjourney.common.block_entities.transporter_controller;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.povstalec.sgjourney.StargateJourney;
import net.povstalec.sgjourney.api.common.transporter.BlockEntityTransporter;
import net.povstalec.sgjourney.api.common.transporter.ControlledTransporter;
import net.povstalec.sgjourney.api.common.transporter.Transporter;
import net.povstalec.sgjourney.api.common.transporter_controller.BlockEntityTransporterController;
import net.povstalec.sgjourney.api.common.transporter_controller.TransporterController;
import net.povstalec.sgjourney.common.block_entities.ProtectedBlockEntity;
import net.povstalec.sgjourney.common.block_entities.StructureGenEntity;
import net.povstalec.sgjourney.common.block_entities.tech.EnergyBlockEntity;
import net.povstalec.sgjourney.common.capabilities.SGJourneyEnergy;
import net.povstalec.sgjourney.common.config.CommonPermissionConfig;
import net.povstalec.sgjourney.common.config.CommonTransporterConfig;
import net.povstalec.sgjourney.common.misc.*;
import net.povstalec.sgjourney.common.sgjourney.TransporterID;
import net.povstalec.sgjourney.common.sgjourney.TransporterInfo;
import net.povstalec.sgjourney.common.sgjourney.transporter_controller.SGJourneyBlockEntityTransporterController;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public abstract class AbstractTransporterControllerEntity<C extends SGJourneyBlockEntityTransporterController<?>> extends EnergyBlockEntity implements StructureGenEntity, ProtectedBlockEntity, PDAStatus
{
	public static final String TRANSPORTER_CONTROLLER = "transporter_controller";
	public static final String TRANSPORTER_POS = "transporter_pos";
	public static final String ENERGY_INVENTORY = "energy_inventory";
	
	public static final int CONTROLLER_INFO_DISTANCE = 5;
	
	public static final int DEFAULT_ENERGY_TARGET = 0;
	public static final int DEFAULT_ENERGY_TRANSFER = 0;
	public static final int DEFAULT_CONNECTION_DISTANCE = 16;
	
	protected StructureGenEntity.Step generationStep = Step.GENERATED;
	
	protected Direction direction;
	
	protected Set<Integer> networks = new TreeSet<>();
	
	protected long energyTarget = DEFAULT_ENERGY_TARGET;
	protected long maxEnergyTransfer = DEFAULT_ENERGY_TRANSFER;
	protected int maxConnectionDistance = DEFAULT_CONNECTION_DISTANCE; // Max distance from which it can connect to a Transporter and control it
	
	protected final ItemStackHandler energyItemHandler = createEnergyItemHandler();
	protected final LazyOptional<IItemHandler> lazyEnergyItemHandler = LazyOptional.of(() -> energyItemHandler);
	
	@Nullable
	protected Vec3i transporterRelativePos = null;
	
	protected boolean isProtected = false;
	
	protected C transporterController;
	
	public AbstractTransporterControllerEntity(BlockEntityType<?> type, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
	}
	
	@Override
	public void onLoad()
	{
		if(!level.isClientSide())
		{
			if(generationStep == StructureGenEntity.Step.READY)
				generate();
			
			updateClient();
		}
		
		super.onLoad();
	}
	
	@Override
	public void load(CompoundTag tag)
	{
		super.load(tag);
		
		if(tag.contains(GENERATION_STEP, CompoundTag.TAG_BYTE))
			generationStep = StructureGenEntity.Step.fromByte(tag.getByte(GENERATION_STEP));
		
		if(tag.contains(PROTECTED, CompoundTag.TAG_BYTE))
			isProtected = tag.getBoolean(PROTECTED);
		
		if(tag.contains(TRANSPORTER_POS, Tag.TAG_INT_ARRAY))
			transporterRelativePos = Conversion.intArrayToVec(tag.getIntArray(TRANSPORTER_POS));
		else
			transporterRelativePos = null;
		
		if(tag.contains(ENERGY_INVENTORY, Tag.TAG_COMPOUND))
			energyItemHandler.deserializeNBT(tag.getCompound(ENERGY_INVENTORY));
	}
	
	@Override
	protected void saveAdditional(@NotNull CompoundTag tag)
	{
		super.saveAdditional(tag);
		
		if(generationStep != Step.GENERATED)
			tag.putByte(GENERATION_STEP, generationStep.byteValue());
		
		if(transporterRelativePos != null)
			tag.putIntArray(TRANSPORTER_POS, Conversion.vecToIntArray(transporterRelativePos));
		
		tag.put(ENERGY_INVENTORY, energyItemHandler.serializeNBT());
	}
	
	@Override
	public void setRemoved()
	{
		if(level != null && level.isClientSide())
			controllerRun(dhd -> dhd.onControllerBlockEntityRemoved());
		super.setRemoved();
		lazyEnergyItemHandler.invalidate();
	}
	
	@Override
	public @NotNull CompoundTag getUpdateTag()
	{
		CompoundTag tag = new CompoundTag();
		
		tag.putLong(ENERGY, energyStorage.getTrueEnergyStored());
		
		if(transporterRelativePos != null)
			tag.putIntArray(TRANSPORTER_POS, Conversion.vecToIntArray(transporterRelativePos));
		
		controllerRun(dhd ->
		{
			CompoundTag controllerUpdateTag = dhd.getClientUpdateTag();
			if(controllerUpdateTag != null)
				tag.put(TRANSPORTER_CONTROLLER, controllerUpdateTag);
		});
		
		return tag;
	}
	
	@Override
	public void handleUpdateTag(CompoundTag tag)
	{
		energyStorage.setEnergyNoUpdate(tag.getLong(ENERGY));
		
		if(tag.contains(TRANSPORTER_POS, Tag.TAG_INT_ARRAY))
			transporterRelativePos = Conversion.intArrayToVec(tag.getIntArray(TRANSPORTER_POS));
		else
			transporterRelativePos = null;
		
		controllerRun(dhd -> dhd.onClientUpdate(tag.contains(TRANSPORTER_CONTROLLER) ? tag.getCompound(TRANSPORTER_CONTROLLER) : null));
	}
	
	@Override
	public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket packet)
	{
		CompoundTag tag = packet.getTag();
		if(tag != null)
			handleUpdateTag(tag);
	}
	
	public void setupAutoCache(AutoCache.Receiver<TransporterController, ControlledTransporter> transporterCache)
	{
		// Client
		if(level.isClientSide())
		{
			// Revalidation
			transporterCache.setRevalidate(() ->
			{
				if(transporterRelativePos == null)
					return false;
				
				BlockPos transporterPos = CoordinateHelper.Relative.getOffsetPos(getDirection(), getBlockPos(), transporterRelativePos);
				if(transporterPos != null)
				{
					BlockEntity blockEntity = level.getBlockEntity(transporterPos);
					if(blockEntity != null && blockEntity.getCapability(ControlledTransporter.CONTROLLED_TRANSPORTER_CAPABILITY).isPresent())
					{
						// Check if the Transporter at the saved pos is the same Transporter
						return transporterCache.getCached() == blockEntity.getCapability(ControlledTransporter.CONTROLLED_TRANSPORTER_CAPABILITY).resolve().get();
					}
				}
				
				return false;
			});
			// Client will only ever attempt to fetch Transporter from the relative pos provided by syncing
			transporterCache.setFetch(() ->
			{
				if(transporterRelativePos == null)
					return null;
				
				BlockPos transporterPos = CoordinateHelper.Relative.getOffsetPos(getDirection(), getBlockPos(), transporterRelativePos);
				if(transporterPos != null)
				{
					BlockEntity blockEntity = level.getBlockEntity(transporterPos);
					if(blockEntity != null && blockEntity.getCapability(ControlledTransporter.CONTROLLED_TRANSPORTER_CAPABILITY).isPresent())
						return blockEntity.getCapability(ControlledTransporter.CONTROLLED_TRANSPORTER_CAPABILITY).resolve().get();
				}
				
				return null;
			});
		}
		// Server
		else
		{
			// Revalidation - check if it's not too far
			transporterCache.setRevalidate(() ->
			{
				if(transporterRelativePos == null)
					return false;
				
				BlockPos transporterPos = CoordinateHelper.Relative.getOffsetPos(getDirection(), getBlockPos(), transporterRelativePos);
				if(transporterPos != null)
				{
					BlockEntity blockEntity = level.getBlockEntity(transporterPos);
					if(blockEntity != null && blockEntity.getCapability(ControlledTransporter.CONTROLLED_TRANSPORTER_CAPABILITY).isPresent())
					{
						ControlledTransporter transporter = blockEntity.getCapability(ControlledTransporter.CONTROLLED_TRANSPORTER_CAPABILITY).resolve().get();
						if(transporterCache.getCached() == transporter)
							return true;
						// Cache the new instance of Transporter we found at the position of the Transporter we were previously connected to
						else if((!transporter.controllerCache().isCached() || transporter.controllerCache().getCached() instanceof BlockEntityTransporterController<?> blockEntityTransporterController && blockEntityTransporterController.getBlockPos().equals(this.getBlockPos())) &&
							CoordinateHelper.Relative.distanceSqr(transporterPos, getBlockPos()) <= getMaxConnectionDistanceSqr())
						{
							transporterCache.setTwoWays(transporter);
							return true;
						}
					}
				}
				
				// No valid Transporter, we need to fetch a new one
				return false;
			});
			// Find nearest Transporter that isn't connected to a Controller
			transporterCache.setFetch(() -> LocatorHelper.getNearestCapability(ControlledTransporter.CONTROLLED_TRANSPORTER_CAPABILITY, level, worldPosition, maxConnectionDistance,
				transporter -> !transporter.controllerCache().isCached()));
			
			transporterCache.setOnChanged((oldTransporter, newTransporter) ->
			{
				if(newTransporter instanceof BlockEntityTransporter<?> blockEntityTransporter)
					transporterRelativePos = CoordinateHelper.Relative.getRelativeOffset(getDirection(), getBlockPos(), blockEntityTransporter.getBlockPos());
				else
					transporterRelativePos = null;
				
				if(newTransporter != null)
					controllerRun(newTransporter::updateTransporterController);
				setChanged();
				updateClient();
			});
		}
	}
	
	public Set<Integer> getNetworks()
	{
		return networks;
	}
	
	public Set<Integer> getTransporterNetworks()
	{
		return transporterReturn(Transporter::getNetworks, getNetworks());
	}
	
	public abstract Direction getDirection();
	
	
	
	public double getMaxConnectionDistance()
	{
		return maxConnectionDistance;
	}
	
	public double getMaxConnectionDistanceSqr()
	{
		return maxConnectionDistance * maxConnectionDistance;
	}
	
	/**
	 * @return Max distance for discovering nearby Transporters for the purposes of establishing a connection
	 */
	public double maxDiscoveryDistance()
	{
		return transporterReturn(Transporter::maxTransportRange, 0D);
	}
	
	public long getTransporterEnergy()
	{
		return transporterReturn(Transporter::getEnergyStored, -1L);
	}
	
	public long minStoredEnergy()
	{
		return energyStorage.getTrueMaxEnergyStored() * 2 / 3;
	}
	
	public long maxEnergyTransfer()
	{
		return this.maxEnergyTransfer < 0 ? CommonTransporterConfig.goauld_ring_panel_max_energy_extract.get() : this.maxEnergyTransfer;
	}
	
	public long getEnergyTarget()
	{
		return this.energyTarget < 0 ? CommonTransporterConfig.goauld_transport_rings_energy_capacity.get() : this.energyTarget; //TODO It would probably be better to get max capacity from the specific rings it's connected to
	}
	
	public void updateController(ControlledTransporter transporter)
	{
		updateClient();
		setChanged();
	}
	
	private ItemStackHandler createEnergyItemHandler()
	{
		return new ItemStackHandler(1)
		{
			@Override
			protected void onContentsChanged(int slot)
			{
				setChanged();
			}
			
			@Override
			public boolean isItemValid(int slot, @Nonnull ItemStack stack)
			{
				return stack.getCapability(ForgeCapabilities.ENERGY).isPresent();
			}
			
			// Limits the number of items per slot
			public int getSlotLimit(int slot)
			{
				return 1;
			}
			
			@Nonnull
			@Override
			public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate)
			{
				if(!isItemValid(slot, stack))
					return stack;
				
				return super.insertItem(slot, stack, simulate);
				
			}
		};
	}
	
	private void tryPowerTransporter(ControlledTransporter transporter, ItemStack energyStack)
	{
		if(transporter.getEnergyStored() < getEnergyTarget())
		{
			long needed = SGJourneyEnergy.energyToTarget(getEnergyTarget(), transporter.getEnergyStored(), maxEnergyTransfer());
			
			// Uses energy from an Energy Item if one is present
			if(InventoryUtil.stackHasEnergy(energyStack))
			{
				IEnergyStorage energyStorage = energyStack.getCapability(ForgeCapabilities.ENERGY).resolve().get();
				
				if(energyStorage instanceof SGJourneyEnergy sgjourneyEnergy)
				{
					long energySent = sgjourneyEnergy.extractLongEnergy(needed, false);
					transporter.receiveEnergy(energySent, false);
				}
				else
				{
					int energySent = energyStorage.extractEnergy(SGJourneyEnergy.regularEnergy(needed), false);
					transporter.receiveEnergy(energySent, false);
				}
			}
			// Uses energy from the Transporter energy buffer
			else
			{
				long energySent = energyStorage.depleteEnergy(needed, false);
				transporter.receiveEnergy(energySent, false);
			}
		}
	}
	
	@Override
	public void outputEnergy(Direction outputDirection)
	{
		ItemStack energyStack = energyItemHandler.getStackInSlot(0);
		
		// Stores energy in the Transporter Controller buffer
		if(energyStorage.getTrueEnergyStored() < minStoredEnergy())
		{
			try
			{
				extractItemEnergy(energyStack);
			}
			catch(Exception e)
			{
				StargateJourney.LOGGER.error(e.getMessage());
			}
		}
		// Sends energy to the Transporter
		else
			transporterRun(transporter -> tryPowerTransporter(transporter, energyStack));
	}
	
	public void sendMessageToNearbyPlayers(Component message, int distance)
	{
		AABB localBox = new AABB(getBlockPos()).inflate(distance);
		level.getEntitiesOfClass(Player.class, localBox).forEach((player) -> player.displayClientMessage(message, true));
	}
	
	// Do not confuse this with setRemoved()
	public void removeController()
	{
		controllerRun(dhd -> dhd.receiverCache().clearTwoWays());
	}
	
	@Override
	public void onChunkUnloaded()
	{
		if(level != null && level.isClientSide())
			controllerRun(dhd -> dhd.onControllerBlockEntityUnloaded());
		super.onChunkUnloaded();
	}
	
	@Nullable
	protected abstract C fetchController();
	
	@Nullable
	public C getController()
	{
		if(transporterController == null)
			transporterController = fetchController();
		
		return transporterController;
	}
	
	// Functional Interface stuff
	
	public void controllerRun(Consumer<C> consumer)
	{
		C transporterController = getController();
		
		if(transporterController != null)
			consumer.accept(transporterController);
	}
	
	public void controllerRun(Consumer<C> consumer, Runnable defaultAction)
	{
		C transporterController = getController();
		
		if(transporterController != null)
			consumer.accept(transporterController);
		else
			defaultAction.run();
	}
	
	public <T> T controllerReturn(Function<C, T> function, @Nullable T defaultValue)
	{
		C transporterController = getController();
		
		if(transporterController != null)
			return function.apply(transporterController);
		
		return defaultValue;
	}
	
	public <T> T controllerReturnOrSupply(Function<C, T> function, @NotNull Supplier<T> supplier)
	{
		C transporterController = getController();
		
		if(transporterController != null)
			return function.apply(transporterController);
		
		return supplier.get();
	}
	
	public boolean hasTransporter()
	{
		return controllerReturn(dhd -> dhd.receiverCache().isPresent(), false);
	}
	
	public void transporterRun(Consumer<ControlledTransporter> consumer)
	{
		controllerRun(dhd -> dhd.receiverCache().ifPresent(consumer));
	}
	
	public void transporterRun(Consumer<ControlledTransporter> consumer, Runnable defaultAction)
	{
		controllerRun(dhd -> dhd.receiverCache().ifPresentOrElse(consumer, defaultAction), defaultAction);
	}
	
	public <T> T transporterReturn(Function<ControlledTransporter, T> function, @Nullable T defaultValue)
	{
		return controllerReturn(dhd -> dhd.receiverCache().returnCachedOrDefault(function, defaultValue), defaultValue);
	}
	
	public <T> T transporterReturnOrSupply(Function<ControlledTransporter, T> function, @NotNull Supplier<T> supplier)
	{
		return controllerReturnOrSupply(dhd -> dhd.receiverCache().returnCachedOrSupplyDefault(function, supplier), supplier);
	}
	
	//============================================================================================
	//****************************************Capabilities****************************************
	//============================================================================================
	
	protected LazyOptional<TransporterController> getTransporterControllerCapability()
	{
		C transporterController = getController();
		
		if(transporterController == null)
			return LazyOptional.empty();
		
		return LazyOptional.of(() -> transporterController);
	}
	
	@Override
	public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> capability, Direction side)
	{
		if(capability == TransporterController.TRANSPORTER_CONTROLLER_CAPABILITY)
			return getTransporterControllerCapability().cast();
		
		return super.getCapability(capability, side);
	}
	
	//============================================================================================
	//******************************************Dialing*******************************************
	//============================================================================================
	
	public abstract void onDialAttempt(TransporterInfo.FeedbackMessage feedback, TransporterID transporterID);
	
	public abstract void onDialAttempt(TransporterInfo.FeedbackMessage feedback, Vec3i coords);
	
	public TransporterInfo.FeedbackMessage startCoordTransport(Vec3 coords)
	{
		return transporterReturn(transporter -> transporter.dialTransporter(Conversion.vec3ToVec3i(coords)), TransporterInfo.Feedback.NONE.withInfo());
	}
	
	public TransporterInfo.FeedbackMessage startIDTransport(TransporterID transporterID)
	{
		return transporterReturn(transporter -> transporter.dialTransporter(transporterID), TransporterInfo.Feedback.NONE.withInfo());
	}
	
	@Override
	public List<Component> getStatus()
	{
		List<Component> status = new ArrayList<>();
		
		transporterRun(transporter -> status.add(Component.translatable("info.sgjourney.transporter_connected").append(Component.literal(": ").append(ComponentHelper.coordinate(transporter.getPosition()))).withStyle(ChatFormatting.DARK_AQUA)),
			// Else
			() -> status.add(Component.translatable("info.sgjourney.no_transporter_connected").withStyle(ChatFormatting.DARK_AQUA)));
		
		return status;
	}
	
	public static void tick(Level level, BlockPos pos, BlockState state, AbstractTransporterControllerEntity controller)
	{
		if(level.isClientSide())
			return;
		
		controller.outputEnergy(null);
	}
	
	//============================================================================================
	//*****************************************Generation*****************************************
	//============================================================================================
	
	@Override
	public void setGenerationStep(Step step)
	{
		this.generationStep = step;
	}
	
	@Override
	public Step generationStep()
	{
		return generationStep;
	}
	
	@Override
	public void generateInStructure(WorldGenLevel level, RandomSource randomSource)
	{
		if(generationStep == Step.SETUP)
			generationStep = Step.READY; // Marks the Controller as ready for generation
	}
	
	public void generate()
	{
		generateEnergyItem();
		generateAdditional(Step.READY);
		
		generationStep = Step.GENERATED;
	}
	
	public void generateAdditional(StructureGenEntity.Step generationStep) {}
	
	protected abstract void generateEnergyItem();
	
	@Override
	public void setProtected(boolean isProtected)
	{
		this.isProtected = isProtected;
	}
	
	@Override
	public boolean isProtected()
	{
		return isProtected;
	}
	
	@Override
	public boolean hasPermissions(Player player, boolean sendMessage)
	{
		if(isProtected() && !player.hasPermissions(CommonPermissionConfig.protected_transporter_controller_permissions.get()))
		{
			if(sendMessage)
				player.displayClientMessage(Component.translatable("block.sgjourney.protected_permissions").withStyle(ChatFormatting.DARK_RED), true);
			
			return false;
		}
		
		return true;
	}
}
