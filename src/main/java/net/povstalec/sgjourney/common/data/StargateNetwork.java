package net.povstalec.sgjourney.common.data;

import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.povstalec.sgjourney.StargateJourney;
import net.povstalec.sgjourney.api.common.stargate.Stargate;
import net.povstalec.sgjourney.common.block_entities.stargate.AbstractStargateEntity;
import net.povstalec.sgjourney.common.capabilities.SGJourneyEnergy;
import net.povstalec.sgjourney.common.config.CommonGenerationConfig;
import net.povstalec.sgjourney.common.config.CommonStargateConfig;
import net.povstalec.sgjourney.common.config.StargateJourneyConfig;
import net.povstalec.sgjourney.common.events.custom.SGJourneyEvents;
import net.povstalec.sgjourney.common.init.TagInit;
import net.povstalec.sgjourney.common.misc.Trinary;
import net.povstalec.sgjourney.common.sgjourney.*;
import net.povstalec.sgjourney.common.sgjourney.stargate.SGJourneyBlockEntityStargate;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.*;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public final class StargateNetwork extends SavedData
{
	private static final boolean REQUIRE_ENERGY = !StargateJourneyConfig.disable_energy_use.get();
	
	public static final String FILE_NAME = StargateJourney.MODID + "-stargate_network";
	private static final String VERSION = "Version";

	private static final String CONNECTIONS = "Connections";

	// Should increment every time there's a significant change done to the Stargate Network or the way Stargates work
	private static final int UPDATE_VERSION = 23;
	
	private MinecraftServer server;
	private final Map<ResourceKey<Level>, List<Stargate>> dimensionStargates = new HashMap<>();
	private final Map<ResourceKey<AddressRegion>, RegionStargates> regionStargates = new HashMap<>();
	private final Map<UUID, StargateConnection> connections = new HashMap<>();
	
	private int version = 0; // The current version of theStargate Network
	private int oldVersion = 0; // The version of the Stargate Network that was loaded, before the network update happened
	
	//============================================================================================
	//******************************************Versions******************************************
	//============================================================================================
	
	public int getVersion()
	{
		return this.version;
	}
	
	public int getOldVersion()
	{
		return this.oldVersion;
	}
	
	/**
	 * @return True if the Stargate Network was updated during the loading of this game session
	 */
	public boolean wasUpdated()
	{
		return this.oldVersion == this.version;
	}
	
	private void updateVersion()
	{
		this.version = UPDATE_VERSION;
	}
	
	public boolean updateNetwork()
	{
		oldVersion = getVersion();
		
		if(getVersion() == UPDATE_VERSION)
		{
			StargateJourney.LOGGER.debug("Stargate Network is up to date (Version: {})", version);
			return false;
		}
		
		StargateJourney.LOGGER.debug("Detected an incompatible Stargate Network version (Version: {}) - updating to version {}", getVersion(), UPDATE_VERSION);
		
		stellarUpdate();
		return true;
	}
	
	public void eraseNetwork()
	{
		this.regionStargates.clear();
		this.dimensionStargates.clear();
		this.connections.clear();
		
		this.setDirty();
	}
	
	public void stellarUpdate()
	{
		for(Entry<UUID, StargateConnection> connectionEntry : getConnections().entrySet())
		{
			connectionEntry.getValue().terminate(server, StargateInfo.Feedback.CONNECTION_ENDED_BY_NETWORK.withInfo());
		}
		
		StargateJourney.LOGGER.debug("Connections terminated");
		
		Universe.get(server).eraseUniverseInfo();
		StargateJourney.LOGGER.debug("Universe erased");
		
		Universe.get(server).generateUniverseInfo();
		StargateJourney.LOGGER.debug("Universe regenerated");
		
		eraseNetwork();
		StargateJourney.LOGGER.debug("Stargate Network erased");
		
		resetStargates();
		StargateJourney.LOGGER.debug("Stargates reset");
		
		updateVersion();
		StargateJourney.LOGGER.debug("Version updated");
		
		preloadStargates();
		
		this.setDirty();
	}
	
	//============================================================================================
	//*****************************************Stargates******************************************
	//============================================================================================
	
	public void preloadStargates()
	{
		for(ResourceKey<Level> dimension : server.levelKeys())
		{
			SpaceLocation spaceLocation = SpaceLocation.fromDimension(server, dimension);
			if(spaceLocation.shouldPreLoadStargateStructures() && getStargatesInDimension(dimension).isEmpty())
			{
				StargateJourney.LOGGER.debug("Attempting to preload Stargates in {}", dimension.location());
				structureTagLoop: for(TagKey<Structure> structureTag : spaceLocation.preLoadStargateStructures())
				{
					StargateJourney.LOGGER.debug("Preloading Stargates for Structure Tag {}", structureTag.location());
					for(int i = 0; i < CommonGenerationConfig.max_stargate_structure_locate_attempts.get(); i++)
					{
						if(StargateNetwork.findStargatesInLevel(server.getLevel(dimension), structureTag).isNotDefault())
							break structureTagLoop;
					}
				}
			}
		}
	}
	
	public void addStargates()
	{
		BlockEntityList.get(server).getStargates().forEach((address, stargate) ->
		{
			if(stargate != null)
				addStargate(stargate);
		});
	}
	
	public void resetStargates()
	{
		HashMap<Address.Immutable, Stargate> stargates = BlockEntityList.get(server).getStargates();
		
		stargates.forEach((address, stargate) ->
		{
			if(stargate != null)
			{
				if(stargate.checkValidity())
				{
					if(!address.equals(stargate.get9ChevronAddress()))
						removeStargate(stargate);
					
					stargate.resetStargate(StargateInfo.Feedback.CONNECTION_ENDED_BY_NETWORK);
					
					stargate.update();
					addStargate(stargate);
					stargate.updateInterfaceBlocks(null, null);
				}
				else
					removeStargate(stargate);
			}
			else
				BlockEntityList.get(server).removeStargate(address);
		});
	}
	
	/**
	 * Adds a single Stargate to the Stargate Network
	 * @param stargate Stargate to be added
	 * @return True if Stargate was added to some Dimension or Address Region, otherwise false
	 */
	public boolean addStargate(Stargate stargate)
	{
		if(stargate == null)
		{
			StargateJourney.LOGGER.error("Could not add Stargate to Stargate Network because it's null");
			return false;
		}
		
		// Using | instead of || because both need to execute
		boolean added = addStargateToDimension(stargate.getDimension(), stargate) | addStargateToAddressRegion(stargate.getAddressRegionKey(), stargate);
		
		if(added)
			setDirty();
		
		return added;
	}
	
	private boolean addStargateToDimension(ResourceKey<Level> dimension, Stargate stargate)
	{
		if(dimension == null)
			return false;
		
		List<Stargate> stargatesInDimension = dimensionStargates.get(dimension);
		if(stargatesInDimension == null)
		{
			stargatesInDimension = new ArrayList<>();
			stargatesInDimension.add(stargate);
			dimensionStargates.put(dimension, stargatesInDimension);
			return true;
		}
		else
		{
			int index = Collections.binarySearch(stargatesInDimension, stargate);
			if(index < 0) // Stargate was not found
			{
				stargatesInDimension.add(-index - 1, stargate);
				return true;
			}
		}
		
		return false;
	}
	
	private boolean addStargateToAddressRegion(@Nullable ResourceKey<AddressRegion> addressRegionKey, Stargate stargate)
	{
		if(addressRegionKey == null)
			return false;
		
		RegionStargates region = regionStargates.get(addressRegionKey);
		if(region == null)
		{
			region = new RegionStargates(addressRegionKey);
			region.addStargate(server, stargate);
			regionStargates.put(addressRegionKey, region);
			return true;
		}
		else
			return region.addStargate(server, stargate);
	}
	
	public boolean removeStargate(Address.Immutable address)
	{
		if(address == null)
			return false;
		
		return removeStargate(getStargate(address));
	}
	
	/**
	 * Removes a single Stargate from the Stargate Network (and Block Entity List, if possible)
	 * @param stargate Stargate to be removed
	 * @return True if the Stargate was removed from some Dimension or Address Region (or the Block Entity List), otherwise false
	 */
	public boolean removeStargate(Stargate stargate)
	{
		if(stargate == null)
		{
			StargateJourney.LOGGER.error("Could not remove Stargate from Stargate Network because it's null");
			return false;
		}
		
		// Using | instead of || because both need to execute
		boolean removed = removeStargateFromAddressRegion(stargate.getAddressRegionKey(), stargate) | removeStargateFromDimension(stargate.getDimension(), stargate);
		if(removed)
		{
			setDirty();
			StargateJourney.LOGGER.debug("Removed {} from Stargate Network", stargate.get9ChevronAddress().toString());
		}
		
		if(stargate instanceof SGJourneyBlockEntityStargate<?>) // Attempt to remove it from the Block Entity List
			removed |= BlockEntityList.get(server).removeStargate(stargate.get9ChevronAddress());
		
		return removed;
	}
	
	private boolean removeStargateFromDimension(ResourceKey<Level> dimension, Stargate stargate)
	{
		List<Stargate> stargatesInDimension = dimensionStargates.get(dimension);
		if(stargatesInDimension == null)
			return false;
		
		return stargatesInDimension.remove(stargate);
	}
	
	private boolean removeStargateFromAddressRegion(@Nullable ResourceKey<AddressRegion> addressRegionKey, Stargate stargate)
	{
		if(addressRegionKey == null)
			return false;
		
		RegionStargates region = regionStargates.get(addressRegionKey);
		if(region == null)
			return false;
		
		return region.removeStargate(stargate);
	}
	
	public void updateStargateInNetwork(@NotNull Stargate stargate)
	{
		stargate.update();
		sortStargatesInRegion(stargate.getAddressRegionKey());
	}
	
	public void updateStargateEntityInNetwork(AbstractStargateEntity<?> stargateEntity)
	{
		Stargate stargate = getStargate(stargateEntity.get9ChevronAddress());
		
		if(stargate != null)
			updateStargateInNetwork(stargate);
	}
	
	public int getStargateCount()
	{
		return BlockEntityList.get(server).getStargateCount();
	}
	
	@Nullable
	public Stargate getStargate(Address address)
	{
		if(BlockEntityList.isReady(server))
			return BlockEntityList.get(server).getStargate(address);
		
		return null;
	}
	
	/**
	 * @param clazz Class of the Stargate being searched for
	 * @param address 9-Chevron Address of the Stargate being searched for
	 * @return Stargate with the specified 9-Chevron Address or null if none is found
	 * @throws ClassCastException if the found Stargate is not an instance of the provided class.
	 */
	@Nullable
	public <SG extends Stargate> SG getStargate(Class<SG> clazz, Address address)
	{
		if(BlockEntityList.isReady(server))
			return BlockEntityList.get(server).getStargate(clazz, address);
		
		return null;
	}
	
	@Nullable
	public Stargate getRandomStargate(RandomSource randomSource)
	{
		return BlockEntityList.get(server).getRandomStargate(randomSource);
	}
	
	//============================================================================================
	//************************************Dimension Stargates*************************************
	//============================================================================================
	
	/**
	 * @param dimension Dimension we want to get the Stargates from
	 * @return List of Stargates in the specified Dimension, or an empty list, in case the Dimension is not found in the Stargate Network
	 */
	public List<Stargate> getStargatesInDimension(ResourceKey<Level> dimension)
	{
		List<Stargate> stargatesInDimension = this.dimensionStargates.get(dimension);
		
		if(stargatesInDimension == null)
			return List.of();
		
		return stargatesInDimension;
	}
	
	/**
	 * @param dimension Dimension we want to get the Stargates from
	 * @param predicate Predicate that limits which Stargates can appear in the list
	 * @return List of Stargates in the specified Dimension, or an empty list, in case the Dimension is not found in the Stargate Network
	 */
	public List<Stargate> getStargatesInDimension(ResourceKey<Level> dimension, Predicate<Stargate> predicate)
	{
		List<Stargate> stargatesInDimension = this.dimensionStargates.get(dimension);
		
		if(stargatesInDimension == null)
			return List.of();
		
		return stargatesInDimension.stream().filter(predicate).toList();
	}
	
	//============================================================================================
	//**************************************Region Stargates**************************************
	//============================================================================================
	
	private void regionRun(ResourceKey<AddressRegion> addressRegionKey, Consumer<RegionStargates> consumer)
	{
		RegionStargates regionStargates = this.regionStargates.get(addressRegionKey);
		if(regionStargates != null)
			consumer.accept(regionStargates);
	}
	
	private <T> T regionReturn(ResourceKey<AddressRegion> addressRegionKey, Function<RegionStargates, T> function, T defaultValue)
	{
		RegionStargates regionStargates = this.regionStargates.get(addressRegionKey);
		if(regionStargates == null)
			return defaultValue;
		
		return function.apply(regionStargates);
	}
	
	public boolean hasStargatesInRegion(ResourceKey<AddressRegion> addressRegionKey)
	{
		return regionReturn(addressRegionKey, regionStargates -> !regionStargates.stargates.isEmpty(), false);
	}
	
	public List<Stargate> getStargatesInRegion(ResourceKey<AddressRegion> addressRegionKey)
	{
		return regionReturn(addressRegionKey, regionStargates -> regionStargates.stargates, List.of());
	}
	
	public List<Stargate> getStargatesInRegion(ResourceKey<AddressRegion> addressRegionKey, Predicate<Stargate> predicate)
	{
		return regionReturn(addressRegionKey, regionStargates -> regionStargates.stargates.stream().filter(predicate).toList(), List.of());
	}
	
	public List<Stargate> getShuffledStargatesInRegion(ResourceKey<AddressRegion> addressRegionKey, RandomSource randomSource)
	{
		return regionReturn(addressRegionKey, regionStargates -> Util.toShuffledList(regionStargates.stargates.stream(), randomSource), List.of());
	}
	
	public void sortStargatesInRegion(ResourceKey<AddressRegion> addressRegionKey)
	{
		// Sort Stargates in individual Dimensions
		Universe.get(server).getSpaceLocationsInAddressRegion(addressRegionKey).forEach(spaceLocation ->
		{
			if(this.dimensionStargates.containsKey(spaceLocation.getDimension()))
				this.dimensionStargates.get(spaceLocation.getDimension()).sort(null);
		});
		
		// Sort Stargates in the entire Address Region
		regionRun(addressRegionKey, regionStargates -> regionStargates.stargates.sort(null));
		setDirty();
	}
	
	@Nullable
	public Stargate findStargateInRegion(ResourceKey<AddressRegion> addressRegionKey, Address address)
	{
		return regionReturn(addressRegionKey, regionStargates -> regionStargates.findStargate(address), null);
	}
	
	@Nullable
	public Stargate getRandomStargateInRegion(ResourceKey<AddressRegion> addressRegionKey, long seed)
	{
		return regionReturn(addressRegionKey, regionStargates -> regionStargates.getRandomStargate(seed), null);
	}
	
	//============================================================================================
	//**************************************Primary Stargate**************************************
	//============================================================================================
	
	public boolean setPrimaryAddressForDimension(ResourceKey<Level> dimension, @Nullable Address.Immutable primaryAddress)
	{
		AddressRegion addressRegion = Universe.get(server).getAddressRegionFromDimension(dimension);
		if(addressRegion == null)
			return false;
		
		return setPrimaryAddressForAddressRegion(addressRegion.getResourceKey(), primaryAddress);
	}
	
	/**
	 * Sets the Stargate with the specified Address as the Primary Stargate of the specified Address Region
	 * @param addressRegionKey Key of the specified Address Region
	 * @param primaryAddress Address of the Primary Stargate
	 * @return True if the Primary Stargate was set successfully, otherwise false
	 */
	public boolean setPrimaryAddressForAddressRegion(ResourceKey<AddressRegion> addressRegionKey, @Nullable Address.Immutable primaryAddress)
	{
		if(primaryAddress != null && primaryAddress.getType() != Address.Type.ADDRESS_9_CHEVRON)
			return false;
		
		RegionStargates regionStargates = this.regionStargates.get(addressRegionKey);
		if(regionStargates == null)
			return false;
		
		StargateNetworkSettings settings = StargateNetworkSettings.get(server);
		
		if(primaryAddress == null)
		{
			regionStargates.primaryStargate = null;
			settings.setPrimaryAddress(addressRegionKey, null);
			
		}
		else if(primaryAddress.equals(settings.getPrimaryAddress(addressRegionKey)))
			return false;
		else
		{
			regionStargates.primaryStargate = regionStargates.findStargate(primaryAddress);
			settings.setPrimaryAddress(addressRegionKey, primaryAddress);
		}
		
		return true;
	}
	
	@Nullable
	public Address.Immutable getPrimaryAddressFromDimension(ResourceKey<Level> dimension)
	{
		AddressRegion addressRegion = Universe.get(server).getAddressRegionFromDimension(dimension);
		if(addressRegion == null)
			return null;
		
		return getPrimaryAddressFromAddressRegion(addressRegion.getResourceKey());
	}
	
	@Nullable
	public Address.Immutable getPrimaryAddressFromAddressRegion(ResourceKey<AddressRegion> addressRegionKey)
	{
		return StargateNetworkSettings.get(server).getPrimaryAddress(addressRegionKey);
	}
	
	@Nullable
	public Stargate getPrimaryStargateFromDimension(ResourceKey<Level> dimension)
	{
		AddressRegion addressRegion = Universe.get(server).getAddressRegionFromDimension(dimension);
		if(addressRegion == null)
			return null;
		
		return getPrimaryStargateFromAddressRegion(addressRegion.getResourceKey());
	}
	
	/**
	 * Like {@link #getPrimaryStargateFromDimension(ResourceKey) getPrimaryStargateFromDimension}, but will return null if the Primary Stargate is not located in the specified Dimension
	 * @param dimension Dimension to look for the Primary Stargate in
	 * @return Primary Stargate that's located in the specified Dimension, otherwise null
	 */
	@Nullable
	public Stargate getPrimaryStargateInDimension(ResourceKey<Level> dimension)
	{
		AddressRegion addressRegion = Universe.get(server).getAddressRegionFromDimension(dimension);
		if(addressRegion == null)
			return null;
		
		return getPrimaryStargateFromAddressRegion(addressRegion.getResourceKey());
	}
	
	@Nullable
	public Stargate getPrimaryStargateFromAddressRegion(ResourceKey<AddressRegion> addressRegionKey)
	{
		RegionStargates regionStargates = this.regionStargates.get(addressRegionKey);
		if(regionStargates != null)
			return regionStargates.primaryStargate;
		
		return null;
	}
	
	//============================================================================================
	//****************************************Connections*****************************************
	//============================================================================================
	
	public Map<UUID, StargateConnection> getConnections()
	{
		return new HashMap<>(this.connections);
	}
	
	@Nullable
	public StargateConnection getConnection(UUID connectionID)
	{
		return this.connections.get(connectionID);
	}
	
	public void handleConnections()
	{
		Map<UUID, StargateConnection> connections = new HashMap<>(this.connections);
		
		connections.forEach((uuid, connection) -> connection.tick(server));
		this.setDirty();
	}
	
	/**
	 * Attempts to create a StargateConnection
	 * (Note that there is no need to reset the Stargate, as that's handled further down the line)
	 * @param dialingStargate Stargate that initiated the connection
	 * @param dialedStargate Stargate that was dialed
	 * @param addressType Address type that was used to dial this Stargate
	 * @param doKawoosh Whether kawoosh should form when the connection is established
	 * @param action If action.simulate() is true, the connection attempt will only be simulated (won't actually create a connection or reset any Stargates)
	 * @return Stargate Feedback describing how successful the attempt was
	 */
	public StargateInfo.FeedbackMessage createConnection(Stargate dialingStargate, Stargate dialedStargate, Address.Type addressType, boolean doKawoosh, Dialing.Action action)
	{
		StargateConnection.Type connectionType = StargateConnection.getType(server, dialingStargate, dialedStargate);
		
		// Event for Stargate connecting, can be canceled - !!!NOTE That it does NOT reset the Stargate or actually change its feedback when canceled!!!
		if(SGJourneyEvents.onStargateConnect(server, dialingStargate, dialedStargate, connectionType, addressType, doKawoosh, action))
			return StargateInfo.Feedback.NONE.withInfo();
		
		// Will reset the Stargate if something's wrong
		if(!dialedStargate.checkValidity())
			return StargateInfo.Feedback.COULD_NOT_REACH_TARGET_STARGATE.withInfo();
		
		if(!CommonStargateConfig.allow_interstellar_8_chevron_addresses.get() &&
				addressType == Address.Type.ADDRESS_8_CHEVRON &&
				connectionType == StargateConnection.Type.INTERSTELLAR)
			return StargateInfo.Feedback.INVALID_8_CHEVRON_ADDRESS.withInfo();
		
		if(!CommonStargateConfig.allow_system_wide_connections.get() && connectionType == StargateConnection.Type.SYSTEM_WIDE)
			return StargateInfo.Feedback.INVALID_SYSTEM_WIDE_CONNECTION.withInfo();
		
		if(dialingStargate.equals(dialedStargate))
			return StargateInfo.Feedback.SELF_DIAL.withInfo();
		
		if(dialedStargate.isConnected())
			return StargateInfo.Feedback.ALREADY_CONNECTED.withInfo();
		
		if(dialedStargate.isObstructed())
			return StargateInfo.Feedback.TARGET_OBSTRUCTED.withInfo();
		
		if(REQUIRE_ENERGY && action != Dialing.Action.SIMULATE_ENOUGH_ENERGY)
		{
			if(dialingStargate.canExtract(connectionType.getEstablishingPowerCost()))
				dialingStargate.extractEnergy(connectionType.getEstablishingPowerCost(), action.simulate());
			else
				return StargateInfo.Feedback.NOT_ENOUGH_POWER.withInfo(SGJourneyEnergy.energyToString(connectionType.getEstablishingPowerCost()));
		}
		
		List<Stargate> dialedStargates = dialedStargate.getDialedStargates(dialingStargate, connectionType);
		if(dialedStargates.isEmpty())
			return StargateInfo.Feedback.COULD_NOT_REACH_TARGET_STARGATE.withInfo();
		
		StargateConnection connection = StargateConnection.create(connectionType, dialingStargate, dialedStargates, doKawoosh, action);
		if(connection != null)
		{
			if(!action.simulate())
				addConnection(connection);
			
			return switch(connectionType)
			{
				case SYSTEM_WIDE -> StargateInfo.Feedback.CONNECTION_ESTABLISHED_SYSTEM_WIDE.withInfo();
				case INTERSTELLAR -> StargateInfo.Feedback.CONNECTION_ESTABLISHED_INTERSTELLAR.withInfo();
				default -> StargateInfo.Feedback.CONNECTION_ESTABLISHED_INTERGALACTIC.withInfo();
			};
		}
		
		return StargateInfo.Feedback.COULD_NOT_REACH_TARGET_STARGATE.withInfo();
	}
	
	public boolean addConnection(StargateConnection connection)
	{
		if(!hasConnection(connection.getID()))
		{
			this.connections.put(connection.getID(), connection);
			SGJourneyEvents.onStargateConnectionEstablished(server, connection);
			
			return true;
		}
		
		return false;
	}
	
	public boolean hasConnection(UUID uuid)
	{
		return this.connections.containsKey(uuid);
	}
	
	public void terminateConnection(UUID uuid, StargateInfo.FeedbackMessage feedback)
	{
		StargateConnection connection = this.connections.get(uuid);
		
		if(connection != null)
			connection.terminate(server, feedback);
	}
	
	public void removeConnection(UUID uuid)
	{
		if(hasConnection(uuid))
		{
			this.connections.remove(uuid);
			StargateJourney.LOGGER.debug("Removed connection " + uuid);
		}
		else
			StargateJourney.LOGGER.error("Could not find connection " + uuid);
		this.setDirty();
	}
	
	public void printRegionStargates()
	{
		System.out.println("[Stargates in Address Regions]");
		this.regionStargates.forEach((addressRegion, regionStargates) ->
		{
			System.out.println("Address Region: " + addressRegion.location());
			regionStargates.stargates.forEach(stargate -> System.out.println("--- " + stargate.toString()));
		});
	}
	
	public void printDimensionStargates()
	{
		System.out.println("[Stargates in Dimensions]");
		this.dimensionStargates.forEach((dimension, dimensionStargates) ->
		{
			System.out.println("Dimension: " + dimension.location());
			dimensionStargates.forEach(stargate -> System.out.println("--- " + stargate.getPosition() + " " + stargate.toString()));
		});
	}
	
	public void printConnections()
	{
		System.out.println("[Connections]");
		this.connections.forEach((uuid, connection) -> connection.printConnection());
	}
	
	public boolean sendStargateMessage(AbstractStargateEntity<?> sendingStargate, UUID uuid, String messsage)
	{
		if(hasConnection(uuid))
		{
			this.connections.get(uuid).sendStargateMessage(sendingStargate.get9ChevronAddress(), messsage);
			return true;
		}
		else
			return false;
	}
	
	public void sendStargateTransmission(AbstractStargateEntity<?> sendingStargate, UUID uuid, int transmissionJumps, int frequency, String transmission)
	{
		if(hasConnection(uuid))
			this.connections.get(uuid).sendStargateTransmission(sendingStargate.get9ChevronAddress(), transmissionJumps, frequency, transmission);
	}
	
	public float checkStargateShieldingState(AbstractStargateEntity<?> sendingStargate, UUID uuid)
	{
		if(hasConnection(uuid))
			return this.connections.get(uuid).checkStargateShieldingState(sendingStargate.get9ChevronAddress());
		
		return 0;
	}
	
	
	
	private static boolean addStargatesFromChunk(ServerLevel level, int x, int z, List<AbstractStargateEntity<?>> stargates)
	{
		ChunkAccess chunk = level.getChunk(x, z);
		for(BlockPos pos : chunk.getBlockEntitiesPos())
		{
			if(level.getBlockEntity(pos) instanceof AbstractStargateEntity<?> stargate)
			{
				stargates.add(stargate);
				return true;
			}
		}
		
		return false;
	}
	
	private static void searchEdges(ServerLevel level, int xCenter, int yCenter, int radius, List<AbstractStargateEntity<?>> stargates)
	{
		if(radius == 0)
			addStargatesFromChunk(level, xCenter, yCenter, stargates);
		else
		{
			int xMin = xCenter - radius;
			int xMax = xCenter + radius;
			int yMin = yCenter - radius;
			int yMax = yCenter + radius;
			
			// Top
			for(int x = xMin; x <= xMax; x++)
			{
				if(addStargatesFromChunk(level, x, yMax, stargates))
					return;
			}
			// Right
			for(int y = yMax - 1; y >= yMin + 1; y--)
			{
				if(addStargatesFromChunk(level, xMax, y, stargates))
					return;
			}
			// Bottom
			for(int x = xMax; x >= xMin; x--)
			{
				if(addStargatesFromChunk(level, x, yMin, stargates))
					return;
			}
			// Left
			for(int y = yMin + 1; y <= yMax - 1; y++)
			{
				if(addStargatesFromChunk(level, xMin, y, stargates))
					return;
			}
		}
	}
	
	/**
	 * Attempts to locate a Structure and load any Stargates inside
	 * @param level ServerLevel to search for Structures with Stargates
	 * @param structureTag Tag specifying the Structure to search for
	 * @return FALSE if the level does not contain any Structures that are in the tag, DEFAULT if it did find a Structure, but it has no Stargate (that isn't obstructed), and TRUE if it found a Structure with at least one valid Stargate
	 */
	public static Trinary findStargatesInLevel(ServerLevel level, TagKey<Structure> structureTag)
	{
		if(level == null)
			return Trinary.FALSE;
		
		StargateJourney.LOGGER.debug("Attempting to locate the Stargate Structure in {}", level.dimension().location());
		
		int xOffset = CommonGenerationConfig.stargate_generation_center_x_chunk_offset.get();
		int zOffset = CommonGenerationConfig.stargate_generation_center_z_chunk_offset.get();
		// Nearest Structure that potentially has a Stargate
		BlockPos blockpos = level.findNearestMapStructure(structureTag, new BlockPos(xOffset * 16, 0, zOffset * 16), 150, true);
		if(blockpos == null)
		{
			StargateJourney.LOGGER.debug("Stargate Structure not found");
			return Trinary.FALSE;
		}
		// List of Stargate BlockEntities
		List<AbstractStargateEntity<?>> stargates = new ArrayList<>();
		
		int xCenter = SectionPos.blockToSectionCoord(blockpos.getX());
		int zCenter = SectionPos.blockToSectionCoord(blockpos.getZ());
		for(int radius = 0; radius <= 2; radius++)
		{
			searchEdges(level, xCenter, zCenter, radius, stargates);
		}
		
		if(stargates.isEmpty())
		{
			StargateJourney.LOGGER.debug("No Stargates found in Stargate Structure");
			return Trinary.DEFAULT;
		}
		
		boolean hasUnobstructedStargates = false;
		for(AbstractStargateEntity<?> stargate : stargates)
		{
			stargate.onLoad();
			if(!stargate.isObstructed())
				hasUnobstructedStargates = true;
		}
		
		return hasUnobstructedStargates ? Trinary.TRUE : Trinary.DEFAULT;
	}
	
	/**
	 * Attempts to locate a Structure and load any Stargates inside
	 * @param level ServerLevel to search for Structures with Stargates
	 * @return FALSE if the level does not contain any valid Structures, DEFAULT if it did find a Structure, but it has no Stargate (that isn't obstructed), and TRUE if it found a Structure with at least one valid Stargate
	 */
	public static Trinary findStargatesInLevel(ServerLevel level)
	{
		return findStargatesInLevel(level, CommonGenerationConfig.common_stargate_search.get() ? TagInit.Structures.HAS_STARGATE : TagInit.Structures.NETWORK_STARGATE);
	}
	
	//============================================================================================
	//*************************************Saving and Loading*************************************
	//============================================================================================
	
	private void serialize(CompoundTag tag)
	{
		tag.putInt(VERSION, this.version);
		tag.put(CONNECTIONS, serializeConnections());
	}
	
	private CompoundTag serializeConnections()
	{
		CompoundTag connectionsTag = new CompoundTag();
		
		this.connections.forEach((connectionID, connection) -> connectionsTag.put(connectionID.toString(), connection.serialize()));
		
		return connectionsTag;
	}
	
	private void deserialize(CompoundTag tag)
	{
		this.version = tag.getInt(VERSION);
		deserializeConnections(tag.getCompound(CONNECTIONS));
	}
	
	private void deserializeConnections(CompoundTag tag)
	{
		for(String connectionID : tag.getAllKeys())
		{
			try
			{
				UUID uuid = UUID.fromString(connectionID);
				StargateConnection connection = StargateConnection.deserialize(server, uuid, tag.getCompound(connectionID));
				
				if(connection != null)
					this.connections.put(uuid, connection);
			}
			catch(IllegalArgumentException ignored) {}
		}
	}
	
	//============================================================================================
	//**************************************Stargate Network**************************************
	//============================================================================================
	
	public StargateNetwork(MinecraftServer server)
	{
		this.server = server;
	}
	
	public static StargateNetwork create(MinecraftServer server)
	{
		return new StargateNetwork(server);
	}
	
	public static StargateNetwork load(MinecraftServer server, CompoundTag tag)
	{
		StargateNetwork data = create(server);
		
		data.server = server;
		data.deserialize(tag);
		
		return data;
	}

	public @NotNull CompoundTag save(@NotNull CompoundTag tag)
	{
		serialize(tag);
		return tag;
	}

    @Nonnull
	public static StargateNetwork get(Level level)
    {
        if(level.isClientSide())
            throw new RuntimeException("Don't access this client-side!");
    	
    	return StargateNetwork.get(level.getServer());
    }

    @Nonnull
	public static StargateNetwork get(MinecraftServer server)
    {
    	DimensionDataStorage storage = server.overworld().getDataStorage();
        
        return storage.computeIfAbsent((tag) -> load(server, tag), () -> create(server), FILE_NAME);
    }
	
	
	
	private static class RegionStargates
	{
		private final ResourceKey<AddressRegion> addressRegionKey;
		
		private final List<Stargate> stargates = new ArrayList<>();
		@Nullable
		private Stargate primaryStargate = null;
		
		private RegionStargates(ResourceKey<AddressRegion> addressRegionKey)
		{
			this.addressRegionKey = addressRegionKey;
		}
		
		/** Adds Stargate to an ordered list based on the following preferences:
		 * Stargate Preferences:
		 * 1. Has DHD
		 * 2. Stargate Generation
		 * 3. The number of times the Stargate was used
		 */
		private boolean addStargate(MinecraftServer server, Stargate addedStargate)
		{
			StargateNetworkSettings settings = StargateNetworkSettings.get(server);
			Address.Immutable primaryAddress = settings.getPrimaryAddress(addressRegionKey);
			
			if(primaryAddress == null)
			{
				if(addedStargate.isPrimary())
				{
					settings.setPrimaryAddress(addressRegionKey,  addedStargate.get9ChevronAddress());
					this.primaryStargate = addedStargate;
				}
			}
			else if(this.primaryStargate == null && primaryAddress.equals(addedStargate.get9ChevronAddress()))
				this.primaryStargate = addedStargate;
			
			int index = Collections.binarySearch(this.stargates, addedStargate);
			if(index < 0) // Stargate was not found
			{
				this.stargates.add(-index - 1, addedStargate);
				return true;
			}
			
			return false;
		}
		
		private boolean removeStargate(Stargate stargate)
		{
			if(stargate == this.primaryStargate)
				this.primaryStargate = null;
			
			return this.stargates.remove(stargate);
		}
		
		/**
		 * @param address Address to use for the search
		 * @return Returns the Stargate based on the specified Address, or null if there is no Stargate with this Address
		 */
		@Nullable
		private Stargate findStargate(Address address)
		{
			for(Stargate stargate : this.stargates)
			{
				if(address.equals(stargate.get9ChevronAddress()))
					return stargate;
			}
			
			return null;
		}
		
		@Nullable
		private Stargate getRandomStargate(long seed)
		{
			int size = this.stargates.size();
			
			if(size < 1)
				return null;
			
			Random random = new Random(seed);
			
			int randomValue = random.nextInt(0, size);
			
			return this.stargates.get(randomValue);
		}
	}
}
