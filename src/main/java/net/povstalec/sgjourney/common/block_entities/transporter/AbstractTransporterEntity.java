package net.povstalec.sgjourney.common.block_entities.transporter;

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
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.world.ForgeChunkManager;
import net.povstalec.sgjourney.StargateJourney;
import net.povstalec.sgjourney.api.common.transporter.BlockEntityTransporter;
import net.povstalec.sgjourney.api.common.transporter.ControlledTransporter;
import net.povstalec.sgjourney.api.common.transporter.Transporter;
import net.povstalec.sgjourney.api.common.transporter_controller.BlockEntityTransporterController;
import net.povstalec.sgjourney.api.common.transporter_controller.TransporterController;
import net.povstalec.sgjourney.common.block_entities.ProtectedBlockEntity;
import net.povstalec.sgjourney.common.block_entities.StructureGenEntity;
import net.povstalec.sgjourney.common.block_entities.tech.EnergySlotBlockEntity;
import net.povstalec.sgjourney.common.block_entities.tech_interface.AdvancedCrystalInterfaceEntity;
import net.povstalec.sgjourney.common.block_entities.tech_interface.BasicInterfaceEntity;
import net.povstalec.sgjourney.common.block_entities.tech_interface.CrystalInterfaceEntity;
import net.povstalec.sgjourney.common.blocks.tech_interface.AbstractInterfaceBlock;
import net.povstalec.sgjourney.common.compatibility.cctweaked.SGJourneyPeripheralWrapper;
import net.povstalec.sgjourney.common.compatibility.cctweaked.peripherals.TransporterPeripheral;
import net.povstalec.sgjourney.common.config.CommonPermissionConfig;
import net.povstalec.sgjourney.common.data.BlockEntityList;
import net.povstalec.sgjourney.common.data.TransporterNetwork;
import net.povstalec.sgjourney.common.misc.*;
import net.povstalec.sgjourney.common.sgjourney.TransporterID;
import net.povstalec.sgjourney.common.sgjourney.TransporterInfo;
import net.povstalec.sgjourney.common.sgjourney.info.TransporterIDFilterInfo;
import net.povstalec.sgjourney.common.sgjourney.transporter.SGJourneyBlockEntityTransporter;
import net.povstalec.sgjourney.common.sgjourney.transporter.TransporterType;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public abstract class AbstractTransporterEntity<TR extends SGJourneyBlockEntityTransporter<?>> extends EnergySlotBlockEntity implements StructureGenEntity,
		Nameable, TransporterIDFilterInfo.Interface, ProtectedBlockEntity, PDAStatus
{
	public static final String TRANSPORTER = "transporter";
	public static final String TRANSPORTER_ID = TransporterID.TRANSPORTER_ID;
	public static final String CUSTOM_NAME = "CustomName";
	
	public static final String NETWORKS = "networks";
	public static final String RESTRICT_NETWORK = "restrict_network";
	
	public static final String CONTROLLER_POS = "controller_pos";
	
	public static final long MIN_CONTROLLER_SEARCH_DISTANCE = 64;
	
	private final TransporterType<TR> transporterType;
	
	protected boolean transporterCacheRequiresUpdate = true;
	@Nullable
	protected TR transporter = null;
	
	protected StructureGenEntity.Step generationStep = Step.GENERATED;
	
	protected TransporterInfo.FeedbackMessage recentFeedback = TransporterInfo.Feedback.NONE.withInfo();
	
	protected TransporterID.Immutable transporterID = new TransporterID.Immutable();
	
	protected Trinary restrictNetwork = Trinary.DEFAULT;
	protected Set<Integer> networks = new TreeSet<>();
	public final int defaultNetwork;
	
	@Nullable
	protected UUID connectionID = null;

	@Nullable
	protected Component name = null;
	
	@Nullable
	protected Vec3i controllerRelativePos = null;
	protected long controllerSearchDistance = MIN_CONTROLLER_SEARCH_DISTANCE;
	
	protected TransporterIDFilterInfo transporterIDFilterInfo = new TransporterIDFilterInfo();
	
	protected boolean isProtected = false;
	
	public AbstractTransporterEntity(BlockEntityType<?> blockEntityType, TransporterType<TR> transporterType, BlockPos pos, BlockState state, int defaultNetwork)
	{
		super(blockEntityType, pos, state);
		this.transporterType = transporterType;
		
		this.defaultNetwork = defaultNetwork;
	}
	
	@Override
    public void onLoad()
	{
		if(level.isClientSide())
		{
			// Cache a Transporter that's gonna be used for as long as this AbstractTransporterEntity exists on the client
			cacheTransporter(fetchTransporter());
		}
		else
		{
			checkTransporter();
			
			if(generationStep == Step.READY)
				generate();
		}
		
		super.onLoad();
	}
	
	@Override
	public void load(CompoundTag tag)
	{
		super.load(tag);
		
		if(tag.contains(GENERATION_STEP, CompoundTag.TAG_BYTE))
			generationStep = StructureGenEntity.Step.fromByte(tag.getByte(GENERATION_STEP));
		
		if(tag.contains(TRANSPORTER_ID, Tag.TAG_INT_ARRAY))
			transporterID = new TransporterID.Immutable(tag.getIntArray(TRANSPORTER_ID));
    	
    	if(tag.contains(CUSTOM_NAME, Tag.TAG_STRING))
	         name = Component.Serializer.fromJson(tag.getString(CUSTOM_NAME));
		
		restrictNetwork = Trinary.fromInt(tag.getByte(RESTRICT_NETWORK));
		if(tag.contains(NETWORKS, Tag.TAG_INT_ARRAY))
			networks = new TreeSet<>(Arrays.stream(tag.getIntArray(NETWORKS)).boxed().toList());
		
		if(tag.contains(CONTROLLER_POS, Tag.TAG_INT_ARRAY))
			controllerRelativePos = Conversion.intArrayToVec(tag.getIntArray(CONTROLLER_POS));
		else
			controllerRelativePos = null;
	}
	
	@Override
	protected void saveAdditional(@NotNull CompoundTag tag)
	{
		if(generationStep != Step.GENERATED)
			tag.putByte(GENERATION_STEP, generationStep.byteValue());
		
		if(transporterID.isValid())
			tag.putIntArray(TRANSPORTER_ID, transporterID.toArray());
		
		super.saveAdditional(tag);
		
		if(name != null)
	         tag.putString(CUSTOM_NAME, Component.Serializer.toJson(name));
		
		tag.putByte(RESTRICT_NETWORK, restrictNetwork.value);
		if(!networks.isEmpty())
			tag.putIntArray(NETWORKS, networks.stream().toList());
		
		if(controllerRelativePos != null)
			tag.putIntArray(CONTROLLER_POS, Conversion.vecToIntArray(controllerRelativePos));
	}
	
	@Override
	public @NotNull CompoundTag getUpdateTag()
	{
		CompoundTag tag = super.getUpdateTag();
		
		tag.putByte(RESTRICT_NETWORK, restrictNetwork.value);
		tag.putIntArray(NETWORKS, networks.stream().toList());
		
		transporterRun(transporter ->
		{
			CompoundTag transporterUpdateTag = transporter.getClientUpdateTag();
			if(transporterUpdateTag != null)
				tag.put(TRANSPORTER, transporterUpdateTag);
		});
		
		return tag;
	}
	
	@Override
	public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket packet)
	{
		super.onDataPacket(net, packet);
		CompoundTag tag = packet.getTag();
		if(tag != null)
			handleUpdateTag(tag);
	}
	
	@Override
	public void handleUpdateTag(CompoundTag tag)
	{
		super.handleUpdateTag(tag);
		
		restrictNetwork = Trinary.fromInt(tag.getByte(RESTRICT_NETWORK));
		networks = new TreeSet<>(Arrays.stream(tag.getIntArray(NETWORKS)).boxed().toList());
		
		transporterRun(transporter -> transporter.onClientUpdate(tag.contains(TRANSPORTER) ? tag.getCompound(TRANSPORTER) : null));
	}
	
	public void updateTransporterController(TransporterController transporterController)
	{
		transporterRun(transporterController::updateFromTransporter);
	}
	
	//============================================================================================
	//********************************************Info********************************************
	//============================================================================================
	
	public void setupAutoCache(AutoCache.Controller<TransporterController, ControlledTransporter> controllerCache)
	{
		// Client
		if(level.isClientSide())
		{
			// Anything goes, Transporter Controller is responsible for taking care of everything on client
			controllerCache.setRevalidate(() -> true);
			controllerCache.setFetch(controllerCache::getCached);
		}
		// Server
		else
		{
			controllerCache.setRevalidate(() ->
			{
				if(controllerRelativePos == null)
					return false;
				
				BlockPos dhdPos = CoordinateHelper.Relative.getOffsetPos(getDirection(), getBlockPos(), controllerRelativePos);
				if(dhdPos != null)
				{
					BlockEntity blockEntity = level.getBlockEntity(dhdPos);
					if(blockEntity != null && blockEntity.getCapability(TransporterController.TRANSPORTER_CONTROLLER_CAPABILITY).isPresent())
					{
						TransporterController transporterController = blockEntity.getCapability(TransporterController.TRANSPORTER_CONTROLLER_CAPABILITY).resolve().get();
						if(controllerCache.getCached() == transporterController)
							return true;
						// Cache the new instance of Transporter Controller we found at the position of the Controller we were previously connected to
						else if((!transporterController.receiverCache().isCached() || transporterController.receiverCache().getCached() instanceof BlockEntityTransporter<?> blockEntityTransporter && blockEntityTransporter.getBlockPos().equals(this.getBlockPos())) &&
							CoordinateHelper.Relative.distanceSqr(dhdPos, getBlockPos()) <= transporterController.getMaxConnectionDistanceSqr())
						{
							controllerCache.setTwoWays(transporterController);
							return true;
						}
					}
				}
				
				// No valid Transporter Controller, we need to fetch a new one
				return false;
			});
			controllerCache.setFetch(() -> LocatorHelper.getNearestCapability(TransporterController.TRANSPORTER_CONTROLLER_CAPABILITY, level, worldPosition, controllerSearchDistance,
				dhd -> !dhd.receiverCache().isCached()));
			
			controllerCache.setOnChanged((oldController, newController) ->
			{
				if(newController instanceof BlockEntityTransporterController<?> blockEntityTransporterController)
				{
					controllerRelativePos = CoordinateHelper.Relative.getRelativeOffset(getDirection(), getBlockPos(), blockEntityTransporterController.getBlockPos());
					controllerSearchDistance = Math.round(Math.sqrt(CoordinateHelper.Relative.distanceSqr(blockEntityTransporterController.getBlockPos(), getBlockPos())));
					// Transporter will search at a distance equal to the distance of the last Controller it was connected to (or 64 if there was no Controller connected to it previously)
					if(controllerSearchDistance < MIN_CONTROLLER_SEARCH_DISTANCE)
						controllerSearchDistance = MIN_CONTROLLER_SEARCH_DISTANCE; // Make sure the distance is at least 64
				}
				else
					controllerRelativePos = null;
				
				updateTransporter();
				updateClient();
			});
		}
	}
	
	public final TransporterType<TR> getTransporterType()
	{
		return transporterType;
	}
	
	public void setID(TransporterID.Immutable transporterID)
	{
    	this.transporterID = transporterID;
		setChanged();
		StargateJourney.LOGGER.info("Set ID to " + transporterID);
	}
	
	public TransporterID.Immutable getID()
	{
		return this.transporterID;
	}
	
	public void addTransporterToNetwork()
	{
		if(!transporterID.isValid() || BlockEntityList.get(level).containsTransporter(transporterID))
			setID(BlockEntityList.get(level).generateTransporterID(level.getRandom()));
		
		cacheTransporter(BlockEntityList.get(level).addTransporter(this));
		TransporterNetwork.get(level).addTransporter(transporter);
		setChanged();
	}
	
	public void removeTransporter()
	{
		transporterRun(transporter -> transporter.bypassDisconnectTransporter(TransporterInfo.Feedback.TRANSPORTER_DESTROYED.withInfo()));
		transporterRun(transporter -> transporter.controllerCache().clearTwoWays());
		TransporterNetwork.get(level).removeTransporter(this.transporterID);
	}
	
	@Override
	public List<Component> getStatus()
	{
		List<Component> status = new ArrayList<>();
		
		status.add(Component.translatable("info.sgjourney.transporter_id").append(": ").withStyle(ChatFormatting.DARK_AQUA).append(this.transporterID.toComponent(true)));
		status.add(Component.translatable("info.sgjourney.add_to_network").append(": " + (generationStep == Step.GENERATED)).withStyle(ChatFormatting.YELLOW));
		controllerRun(transporterController -> status.add(Component.translatable("info.sgjourney.transporter_controller_connected").append(Component.literal(": ").append(ComponentHelper.coordinate(transporterController.getPosition()))).withStyle(ChatFormatting.GOLD)),
			// Else
			() -> status.add(Component.translatable("info.sgjourney.no_transporter_controller_connected").withStyle(ChatFormatting.GOLD)));
		status.add(Component.translatable("info.sgjourney.network_restrictions").append(": " + hasNetworkRestrictions()).withStyle(ChatFormatting.AQUA));
		status.add(Component.translatable("info.sgjourney.networks").append(": " + getNetworks()));
		
		return status;
	}
	
	public void setCustomName(@Nullable Component name)
	{
		this.name = name;
	}
	
	@Override
	public @NotNull Component getName()
	{
		return this.name != null ? this.name : Component.translatable(getBlockState().getBlock().getDescriptionId());
	}
	
	@Override
	public @Nullable Component getCustomName()
	{
		return this.name;
	}
	
	
	public TransporterInfo.FeedbackMessage setRecentFeedback(TransporterInfo.FeedbackMessage feedback)
	{
		if(feedback.feedback() != TransporterInfo.Feedback.NONE)
			this.recentFeedback = feedback;
		
		return feedback;
	}
	
	public TransporterInfo.FeedbackMessage getRecentFeedback()
	{
		return this.recentFeedback;
	}
	
	public Set<Integer> getNetworks()
	{
		Set<Integer> networks = new TreeSet<>(this.networks);
		transporterRun(transporter -> transporter.controllerCache().ifPresent(controller -> networks.addAll(controller.getNetworks())));
		
		if(!networks.isEmpty())
			return networks;
		
		return Set.of(defaultNetwork);
	}
	
	public Set<Integer> getCachedNetworks()
	{
		Set<Integer> networks = new TreeSet<>(this.networks);
		transporterRun(transporter -> transporter.controllerCache().ifCached(controller -> networks.addAll(controller.getNetworks())));
		
		if(!networks.isEmpty())
			return networks;
		
		return Set.of(defaultNetwork);
	}
	
	public boolean addNetwork(int network)
	{
		boolean result = this.networks.add(network);
		updateTransporter();
		updateClient();
		return result;
	}
	
	public boolean removeNetwork(int network)
	{
		boolean result = this.networks.remove(network);
		updateTransporter();
		updateClient();
		return result;
	}
	
	public Trinary getRestrictNetwork()
	{
		return this.restrictNetwork;
	}
	
	public boolean hasNetworkRestrictions()
	{
		if(getRestrictNetwork().isNotDefault()) // If the restrictions (presumably set by a computer) aren't default, use them
			return getRestrictNetwork().isTrue();
		
		return false;
	}
	
	public void setRestrictNetwork(Trinary restrictNetwork)
	{
		this.restrictNetwork = restrictNetwork;
		updateTransporter();
		updateClient();
	}
	
	public boolean isNetworkRestricted(Collection<Integer> networks)
	{
		return transporterReturn(connectedTransporter -> connectedTransporter.isNetworkRestricted(networks), false);
	}
	
	
	
	public Direction getDirection()
	{
		return Direction.NORTH; // Hardcoded to North just so the Transporter has some Direction to store its relative Controller position
	}
	
	public abstract boolean isConnected();
	
	public abstract boolean isObstructed();
	
	public boolean canTransport()
	{
		return !this.isConnected();
	}
	
	public abstract int getTransferEfficiency();
	
	public abstract double maxTransportRange();
	
	public abstract double energyReach();
	
	public abstract boolean allowInterdimensionalTransport();
	
	private static TransporterInfo.Feedback noTransporter()
	{
		StargateJourney.LOGGER.error("AbstractTransporterEntity.noTransporter: This Transporter could not be found in Transporter Network");
		return TransporterInfo.Feedback.UNKNOWN_ERROR;
	}
	
	public TransporterInfo.FeedbackMessage dialTransporter(TransporterID otherID)
	{
		if(!level.isClientSide())
		{
			setRecentFeedback(transporterReturnOrSupply(transporter -> transporter.dialTransporter(otherID), () -> noTransporter().withInfo()));
			onDialAttempt(this.recentFeedback, otherID);
		}
		return this.recentFeedback;
	}
	
	public TransporterInfo.FeedbackMessage dialTransporter(Vec3i coords)
	{
		if(!level.isClientSide())
		{
			setRecentFeedback(transporterReturnOrSupply(transporter -> transporter.dialTransporter(coords), () -> noTransporter().withInfo()));
			onDialAttempt(this.recentFeedback, coords);
		}
		return this.recentFeedback;
	}
	
	public void onDialAttempt(TransporterInfo.FeedbackMessage feedback, TransporterID otherID) {}
	
	public void onDialAttempt(TransporterInfo.FeedbackMessage feedback, Vec3i coords) {}
	
	public boolean connectTransporter(UUID connectionID)
	{
		this.connectionID = connectionID;
		setConnected(true);
		
		return true;
	}
	
	@Nullable
	public UUID getConnectionID()
	{
		return this.connectionID;
	}
	
	public void checkTransporter()
	{
		if(isConnected())
		{
			// Will reset the Transporter if it incorrectly thinks it's connected
			if(!TransporterNetwork.get(getLevel()).hasConnection(getConnectionID()))
				resetTransporter(TransporterInfo.Feedback.CONNECTION_ENDED_BY_NETWORK);
		}
	}
	
	public TransporterInfo.FeedbackMessage controllerDisconnectTransporter(TransporterController transporterController, TransporterInfo.FeedbackMessage feedback)
	{
		return disconnectTransporter(feedback);
	}
	
	public TransporterInfo.FeedbackMessage disconnectTransporter(TransporterInfo.FeedbackMessage feedback)
	{
		//TODO Extra checks for disconnect?
		
		return bypassDisconnectTransporter(feedback);
	}
	
	public TransporterInfo.FeedbackMessage bypassDisconnectTransporter(TransporterInfo.FeedbackMessage feedback)
	{
		if(connectionID != null)
			TransporterNetwork.get(level).terminateConnection(this.connectionID, feedback.feedback());
		return resetTransporter(feedback);
	}
	
	public void updateBasicInterfaceBlocks(@Nullable String eventName, Object... objects)
	{
		for(Direction direction : Direction.values())
		{
			BlockPos pos = this.getBlockPos().relative(direction);
			BlockState state = level.getBlockState(pos);
			
			if(level.getBlockEntity(pos) instanceof BasicInterfaceEntity interfaceEntity
					&& direction.getOpposite() == state.getValue(AbstractInterfaceBlock.FACING))
			{
				if(eventName != null)
					interfaceEntity.queueEvent(eventName, objects);
				level.updateNeighborsAt(pos, level.getBlockState(pos).getBlock());
				interfaceEntity.setChanged();
			}
		}
	}
	
	public void updateCrystalInterfaceBlocks(@Nullable String eventName, Object... objects)
	{
		for(Direction direction : Direction.values())
		{
			BlockPos pos = this.getBlockPos().relative(direction);
			BlockState state = level.getBlockState(pos);
			
			if(level.getBlockEntity(pos) instanceof CrystalInterfaceEntity interfaceEntity
					&& direction.getOpposite() == state.getValue(AbstractInterfaceBlock.FACING))
			{
				if(eventName != null)
					interfaceEntity.queueEvent(eventName, objects);
				level.updateNeighborsAt(pos, level.getBlockState(pos).getBlock());
				interfaceEntity.setChanged();
			}
		}
	}
	
	public void updateAdvancedCrystalInterfaceBlocks(@Nullable String eventName, Object... objects)
	{
		for(Direction direction : Direction.values())
		{
			BlockPos pos = this.getBlockPos().relative(direction);
			BlockState state = level.getBlockState(pos);
			
			if(level.getBlockEntity(pos) instanceof AdvancedCrystalInterfaceEntity interfaceEntity
					&& direction.getOpposite() == state.getValue(AbstractInterfaceBlock.FACING))
			{
				if(eventName != null)
					interfaceEntity.queueEvent(eventName, objects);
				level.updateNeighborsAt(pos, level.getBlockState(pos).getBlock());
				interfaceEntity.setChanged();
			}
		}
	}
	
	public void updateInterfaceBlocks(@Nullable String eventName, Object... objects)
	{
		updateBasicInterfaceBlocks(eventName, objects);
		updateCrystalInterfaceBlocks(eventName, objects);
		updateAdvancedCrystalInterfaceBlocks(eventName, objects);
	}
	
	public void updateTransporter()
	{
		if(level.isClientSide())
			return;
		
		TransporterNetwork.get(level).updateTransporterEntityInNetwork(this);
	}
	
	public TransporterInfo.FeedbackMessage resetTransporter(TransporterInfo.FeedbackMessage feedback)
	{
		this.connectionID = null;
		setConnected(false);
		
		try
		{
			if(feedback.feedback() == TransporterInfo.Feedback.UNKNOWN_ERROR)
				throw new RuntimeException("Unknown Transporter Error");
			else
				StargateJourney.LOGGER.debug("Reset Transporter {} at {} {} {}", transporterID, getBlockPos().toShortString(), getLevel().dimension().location(), feedback);
		}
		catch(RuntimeException e)
		{
			StargateJourney.LOGGER.error("Reset Transporter {} at {} {} {}", transporterID, getBlockPos().toShortString(), getLevel().dimension().location(), feedback, e);
			return setRecentFeedback(feedback);
		}
		
		return setRecentFeedback(feedback);
	}
	
	public TransporterInfo.FeedbackMessage resetTransporter(TransporterInfo.Feedback feedback, Object... additionalInfo)
	{
		return resetTransporter(feedback.withInfo(additionalInfo));
	}
	
	protected void loadChunk(boolean load)
	{
		if(!level.isClientSide())
			ForgeChunkManager.forceChunk(level.getServer().getLevel(level.dimension()), StargateJourney.MODID, this.getBlockPos(),
					level.getChunk(this.getBlockPos()).getPos().x, level.getChunk(this.getBlockPos()).getPos().z, load, true);
	}
	
	public abstract void registerInterfaceMethods(SGJourneyPeripheralWrapper<TransporterPeripheral> wrapper);
	
	//============================================================================================
	//*******************************************Energy*******************************************
	//============================================================================================
	
	/**
	 * @return Total energy stored (including the energy inside Energy Crystals)
	 */
	public long getTotalEnergyStored()
	{
		return energyStorage.getTrueEnergyStored();
	}
	
	/**
	 * @return Total energy capacity, including the capacity of Energy Crystals
	 */
	public long getTotalEnergyCapacity()
	{
		return energyStorage.getTrueMaxEnergyStored();
	}
	
	//============================================================================================
	//********************************************Info********************************************
	//============================================================================================
	
	@Override
	public TransporterIDFilterInfo transporterIDFilterInfo()
	{
		return this.transporterIDFilterInfo;
	}
	
	//========================================================================================================
	//**********************************************Transporting**********************************************
	//========================================================================================================
	
	public int getTimeUntilTransport()
	{
		return 0; // Based on hoverStartTicks in the renderer
	}
	
	@Nullable
	public abstract List<Entity> entitiesToTransport();
	
	public abstract BlockPos transportPos();
	
	public abstract void updateTicks(int transportTicks, int connectionTime);
	
	public abstract void setConnected(boolean connected);
	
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
			generationStep = Step.READY; // Marks the Transporter as ready for generation
	}
	
	public void generate()
	{
		addTransporterToNetwork();
		
		generateEnergyItem();
		generateAdditional(Step.READY);
		
		generationStep = Step.GENERATED;
	}
	
	public void generateAdditional(StructureGenEntity.Step generationStep) {}
	
	protected abstract void generateEnergyItem();
	
	//========================================================================================================
	//**********************************************Transporter***********************************************
	//========================================================================================================
	
	protected void cacheTransporter(TR transporter)
	{
		this.transporterCacheRequiresUpdate = false;
		this.transporter = transporter;
	}
	
	/**
	 * On Client-side: Constructs a new instance of SGJourneyBlockEntityStargate and returns it.
	 * On Server-side: Fetches a Stargate with the same Address as this BlockEntity and desired class from the Stargate Network and returns is, returns null if it doesn't find one.
	 * @return Stargate, if there is a Stargate with the same Address and desired class in the Stargate Network, or null if there isn't one
	 */
	@Nullable
	protected abstract TR fetchTransporter();
	
	@Nullable
	public TR getTransporter()
	{
		// Level is null, let's not return anything
		if(level == null)
			return null;
		
		// Don't fetch Transporter from the Transporter Network on the client-side
		if(!level.isClientSide() && transporterCacheRequiresUpdate && BlockEntityList.isReady(level))
			cacheTransporter(fetchTransporter());
		
		return transporter;
	}
	
	public void transporterRun(Consumer<TR> consumer)
	{
		TR transporter = getTransporter();
		
		if(transporter != null)
			consumer.accept(transporter);
	}
	
	public void transporterRun(Consumer<TR> consumer, Runnable defaultAction)
	{
		TR transporter = getTransporter();
		
		if(transporter != null)
			consumer.accept(transporter);
		else
			defaultAction.run();
	}
	
	public <R> R transporterReturn(Function<TR, R> consumer, @Nullable R defaultValue)
	{
		TR transporter = getTransporter();
		
		if(transporter != null)
			return consumer.apply(transporter);
		
		return defaultValue;
	}
	
	public <R> R transporterReturnOrSupply(Function<TR, R> consumer, Supplier<R> supplier)
	{
		TR transporter = getTransporter();
		
		if(transporter != null)
			return consumer.apply(transporter);
		
		return supplier.get();
	}
	
	public boolean hasController()
	{
		return transporterReturn(stargate -> stargate.controllerCache().isPresent(), false);
	}
	
	public void controllerRun(Consumer<TransporterController> consumer)
	{
		transporterRun(transporter -> transporter.controllerCache().ifPresent(consumer));
	}
	
	public void controllerRun(Consumer<TransporterController> consumer, Runnable defaultAction)
	{
		transporterRun(transporter -> transporter.controllerCache().ifPresentOrElse(consumer, defaultAction), defaultAction);
	}
	
	public <T> T controllerReturn(Function<TransporterController, T> function, @Nullable T defaultValue)
	{
		return transporterReturn(transporter -> transporter.controllerCache().returnCachedOrDefault(function, defaultValue), defaultValue);
	}
	
	public <T> T controllerReturnOrSupply(Function<TransporterController, T> function, @NotNull Supplier<T> supplier)
	{
		return transporterReturnOrSupply(transporter -> transporter.controllerCache().returnCachedOrSupplyDefault(function, supplier), supplier);
	}
	
	//============================================================================================
	//****************************************Capabilities****************************************
	//============================================================================================
	
	protected LazyOptional<Transporter> getTransporterCapability()
	{
		TR transporter = getTransporter();
		
		if(transporter == null)
			return LazyOptional.empty();
		
		return LazyOptional.of(() -> transporter);
	}
	
	@Override
	public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> capability, Direction side)
	{
		if(capability == Transporter.TRANSPORTER_CAPABILITY || capability == ControlledTransporter.CONTROLLED_TRANSPORTER_CAPABILITY)
			return getTransporterCapability().cast();
		
		return super.getCapability(capability, side);
	}
	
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
		if(isProtected() && !player.hasPermissions(CommonPermissionConfig.protected_transporter_permissions.get()))
		{
			if(sendMessage)
				player.displayClientMessage(Component.translatable("block.sgjourney.protected_permissions").withStyle(ChatFormatting.DARK_RED), true);
			
			return false;
		}
		
		return true;
	}
}
