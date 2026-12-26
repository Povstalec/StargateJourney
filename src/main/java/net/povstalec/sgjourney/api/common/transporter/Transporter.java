package net.povstalec.sgjourney.api.common.transporter;

import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.energy.IEnergyStorage;
import net.povstalec.sgjourney.common.block_entities.tech_interface.AbstractInterfaceEntity;
import net.povstalec.sgjourney.common.capabilities.SGJourneyEnergy;
import net.povstalec.sgjourney.common.data.Universe;
import net.povstalec.sgjourney.common.misc.CoordinateHelper;
import net.povstalec.sgjourney.common.sgjourney.AddressRegion;
import net.povstalec.sgjourney.common.sgjourney.TransporterConnection;
import net.povstalec.sgjourney.common.sgjourney.TransporterID;
import net.povstalec.sgjourney.common.sgjourney.TransporterInfo;
import net.povstalec.sgjourney.common.sgjourney.info.TransporterIDFilterInfo;
import net.povstalec.sgjourney.common.sgjourney.transporter.TransporterType;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Interface representing a Transporter capable of connecting to other Transporters
 */
public interface Transporter extends Comparable<Transporter>
{
	Capability<Transporter> TRANSPORTER_CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {});
	
	String DIMENSION = "Dimension"; //TODO Change this to "dimension"
	
	String CUSTOM_NAME = "CustomName"; //TODO Change this to "custom_name"
	
	String NETWORK_RESTRICTIONS = "network_restrictions";
	String NETWORKS = "networks";
	
	TransporterType<?> getTransporterType();
	
	/**
	 * @return Current Minecraft Server
	 */
	MinecraftServer getServer();
	
	/**
	 * @return ID of the Transporter
	 */
	TransporterID getID();
	
	/**
	 * @return Dimension the Transporter is located in or null if it's not located in any Dimension
	 */
	@Nullable
	ResourceKey<Level> getDimension();
	
	/**
	 * @return Level the Transporter is currently located in, null if it's not located in any Level
	 */
	@Nullable
	default Level getLevel()
	{
		ResourceKey<Level> dimension = getDimension();
		if(dimension == null)
			return null;
		
		return getServer().getLevel(dimension);
	}
	
	/**
	 * @return Address Region the Transporter is located in or null if it's not located in any Address Region
	 */
	@Nullable
	default AddressRegion getAddressRegion()
	{
		return Universe.get(getServer()).getAddressRegionFromDimension(getDimension());
	}
	
	/**
	 * @return Resource Key of the Address Region the Transporter is located in or null if it's not located in any Address Region
	 */
	@Nullable
	default ResourceKey<AddressRegion> getAddressRegionKey()
	{
		AddressRegion addressRegion = getAddressRegion();
		if(addressRegion == null)
			return null;
		
		return addressRegion.getResourceKey();
	}
	
	/**
	 * @return Position vector of the Transporter's center or null if it doesn't have a position
	 */
	@Nullable
	Vec3 getPosition();
	
	/**
	 * @return Unit Vector with the direction the Transporter is facing or null if it doesn't have a position
	 */
	@Nullable
	Vec3 getForward();
	
	/**
	 * @return Unit Vector with the direction the Transporter considers up or null if it doesn't have a position
	 */
	@Nullable
	Vec3 getUp();
	
	/**
	 * @return Unit Vector with the direction the Transporter considers right or null if it doesn't have a position
	 */
	@Nullable
	Vec3 getRight();
	
	/**
	 * @return Inner Radius of the Transporter or {@literal <= 0} if the Transporter doesn't have a real form
	 */
	double getInnerRadius();
	
	/**
	 * @return True if this Transporter has network restrictions active
	 */
	boolean hasNetworkRestrictions();
	
	/**
	 * @return Set of networks this Transporter is a part of
	 */
	Set<Integer> getNetworks();
	
	/**
	 * @param networks Network IDs to test
	 * @return False if the provided networks pass the restriction check successfully, otherwise true
	 */
	default boolean isNetworkRestricted(Collection<Integer> networks)
	{
		return false;
	}
	
	/**
	 * @param network Network ID to test
	 * @return False if the provided network passes the restriction check successfully, otherwise true
	 */
	default boolean isNetworkRestricted(int network)
	{
		return isNetworkRestricted(List.of(network));
	}
	
	//TODO Javadoc
	int getTransferEfficiency();
	
	//TODO Javadoc
	default double distanceFrom(DimensionType dimensionType, Vec3 pos)
	{
		if(getLevel() != null && getPosition() != null)
			return CoordinateHelper.distanceAcrossDimensions(getLevel().dimensionType(), getPosition(), dimensionType, pos);
		
		return Double.NaN; // Distance not applicable
	}
	
	//TODO Javadoc
	default double distanceFrom(Transporter other)
	{
		if(other.getLevel() != null && other.getPosition() != null)
			return distanceFrom(other.getLevel().dimensionType(), other.getPosition());
		
		return Double.NaN; // Distance not applicable
	}
	
	//TODO Javadoc
	default double distanceFromSqr(DimensionType dimensionType, Vec3 pos)
	{
		if(getLevel() != null && getPosition() != null)
			return CoordinateHelper.distanceAcrossDimensionsSqr(getLevel().dimensionType(), getPosition(), dimensionType, pos);
		
		return Double.NaN; // Distance not applicable
	}
	
	//TODO Javadoc
	default double distanceFromSqr(Transporter other)
	{
		if(other.getLevel() != null && other.getPosition() != null)
			return distanceFromSqr(other.getLevel().dimensionType(), other.getPosition());
		
		return Double.NaN; // Distance not applicable
	}
	
	//TODO Javadoc
	boolean allowInterdimensionalTransport();
	
	/**
	 * Transforms the vector from an absolute coordinate system to a coordinate system relative to Transporter, where X is the direction which the Transporter is facing, Y is Transporter's up direction and Z is Transporter's right direction
	 * @param vector Vector to be transformed
	 * @param scaleWithTransporter Whether the coordinates should scale with the Transporter (for example, relative position within the Transporter should be scaled with it, but momentum should not)
	 * @return A new vector with the coordinates of the original vector, but transformed to Transporter's relative coordinate system
	 */
	default Vec3 toTransporterCoords(Vec3 vector, boolean scaleWithTransporter)
	{
		Vec3 result = CoordinateHelper.Relative.fromOrthogonalBasis(vector, getForward(), getUp(), getRight());
		
		if(scaleWithTransporter)
			return new Vec3(result.x() / getInnerRadius(), result.y(), result.z() / getInnerRadius());
		
		return result;
	}
	
	/**
	 * Transforms the vector from a Transporter's relative coordinate system, where X is the direction which the Transporter is facing, Y is Transporter's up direction and Z is Transporter's right direction,
	 * with the X and Z vectors being a percentage of the Transporter's radius, to a vector in the absolute coordinate system
	 * @param vector Vector to be transformed
	 * @param scaleWithTransporter Whether the coordinates should scale with the Transporter (for example, relative position within the Transporter should be scaled with it, but momentum should not)
	 * @return A new vector with the coordinates of the original vector, but transformed to absolute coordinate system
	 */
	default Vec3 fromTransporterCoords(Vec3 vector, boolean scaleWithTransporter)
	{
		if(scaleWithTransporter)
			vector = new Vec3(vector.x() * getInnerRadius(), vector.y(), vector.z() * getInnerRadius());
		
		return CoordinateHelper.Relative.toOrthogonalBasis(vector, getForward(), getUp(), getRight());
	}
	
	@Nullable
	Vec3 transportPos();
	
	/**
	 * @return Returns true if this Transporter is valid (for example, in the case of BlockEntity-based Transporters, if the Block Entity can still be found in the world and if its ID is the same as the Transporter object's)
	 */
	boolean checkValidity();
	
	/**
	 * @return Returns true if this Transporter is loaded (for example, in the case of Transporters placed in the world, if the Chunk the Transporter is located in is loaded)
	 */
	boolean isLoaded();
	
	// Updating
	
	/**
	 * Updates this Transporter, typically used whenever the Transporter needs updating, like when a Transporter
	 * is added to/removed from the Transporter Network and the Transporter priority list needs to be recalculated
	 */
	default void update() {}
	
	/**
	 * Updates this Transporter's information on the client-side
	 */
	default void updateClient() {}
	
	/**
	 * Creates a CompoundTag containing information to be delivered to the client-side
	 * @return CompoundTag containing client update information
	 */
	@Nullable
	default CompoundTag getClientUpdateTag()
	{
		return null;
	}
	
	/**
	 * Updates the client-side with information contained in the tag
	 * @param tag CompoundTag containing client update information
	 */
	default void onClientUpdate(@Nullable CompoundTag tag) {}
	
	/**
	 * Update all Tech Interfaces that are currently connected to the Transporter
	 * @param type Type of Interfaces that should be updated, null will update all types
	 * @param eventName Name of the event with which to update the Interfaces, leave as null if there is none
	 * @param objects Objects that can be sent along with the event to update Interfaces
	 */
	default void updateInterfaceBlocks(@Nullable AbstractInterfaceEntity.InterfaceType type, @Nullable String eventName, Object... objects) {}
	
	//TODO Javadoc
	@Nullable
	Component getName();
	
	//TODO Javadoc
	TransporterInfo.FeedbackMessage resetTransporter(TransporterInfo.FeedbackMessage feedback);
	
	//TODO Javadoc
	default TransporterInfo.FeedbackMessage resetTransporter(TransporterInfo.Feedback feedback, Object... additionalInfo)
	{
		return resetTransporter(feedback.withInfo(additionalInfo));
	}
	
	//============================================================================================
	//*******************************************Energy*******************************************
	//============================================================================================
	
	/**
	 * @return Transporter's Energy Storage
	 */
	@Nullable
	IEnergyStorage getEnergyStorage();
	
	/**
	 * @return Energy currently stored in the Transporter's energy buffer
	 */
	default long getEnergyStored()
	{
		IEnergyStorage energyStorage = getEnergyStorage();
		if(energyStorage == null)
			return 0L;
		
		if(energyStorage instanceof SGJourneyEnergy sgJourneyEnergy)
			return sgJourneyEnergy.getTrueEnergyStored();
		else
			return energyStorage.getEnergyStored();
	}
	
	/**
	 * @return Max amount of energy that can be stored in the Transporter's energy buffer
	 */
	default long getEnergyCapacity()
	{
		IEnergyStorage energyStorage = getEnergyStorage();
		if(energyStorage == null)
			return 0L;
		
		if(energyStorage instanceof SGJourneyEnergy sgJourneyEnergy)
			return sgJourneyEnergy.getTrueMaxEnergyStored();
		else
			return energyStorage.getMaxEnergyStored();
	}
	
	/**
	 * Extracts energy from the Transporter's energy buffer (used mainly for drawing energy to establish the Transporter Connection)
	 * @param energy Amount of energy to be depleted
	 * @param simulate True if the depletion will only be simulated and the amount of energy in the Transporter's energy buffer will stay the same, if false, the energy is extracted from the energy buffer
	 * @return Amount of energy that was actually depleted
	 */
	default long extractEnergy(long energy, boolean simulate)
	{
		IEnergyStorage energyStorage = getEnergyStorage();
		if(energyStorage == null)
			return 0L;
		
		if(energyStorage instanceof SGJourneyEnergy sgJourneyEnergy)
			return sgJourneyEnergy.depleteEnergy(energy, simulate);
		else
			return energyStorage.extractEnergy(SGJourneyEnergy.regularEnergy(energy), simulate);
	}
	
	/**
	 * Checks if the Transporter can extract the specified amount of energy
	 * @param energyExtracted Amount of energy to be extracted
	 * @return True if the Transporter can extract the specified amount of energy, otherwise false
	 */
	default boolean canExtract(long energyExtracted)
	{
		return extractEnergy(energyExtracted, true) >= energyExtracted;
	}
	
	/**
	 * Funnels energy into the Transporter's energy buffer
	 * @param energy Amount of energy to receive
	 * @param simulate True if the depletion will only be simulated and the amount of energy in the Transporter's energy buffer will stay the same, if false, the energy is received by the energy buffer
	 * @return Amount of energy that was actually received
	 */
	default long receiveEnergy(long energy, boolean simulate)
	{
		IEnergyStorage energyStorage = getEnergyStorage();
		if(energyStorage == null)
			return 0L;
		
		if(energyStorage instanceof SGJourneyEnergy sgJourneyEnergy)
			return sgJourneyEnergy.receiveLongEnergy(energy, simulate);
		else
			return energyStorage.receiveEnergy(SGJourneyEnergy.regularEnergy(energy), simulate);
	}
	
	//============================================================================================
	//******************************************Dialing*******************************************
	//============================================================================================
	
	/**
	 * Method to dial a Transporter ID that also allows the Transporter to do extra stuff before establishing a connection fully
	 * @param otherID Transporter ID to dial
	 * @return Feedback from dialing
	 */
	default TransporterInfo.FeedbackMessage indirectDialTransporter(TransporterID otherID)
	{
		return dialTransporter(otherID);
	}
	
	/**
	 * Method to dial a Transporter ID that doesn't allow the Transporter to do any extra stuff
	 * @param otherID Transporter ID to dial
	 * @return Feedback from dialing
	 */
	TransporterInfo.FeedbackMessage dialTransporter(TransporterID otherID);
	
	/**
	 * Method to dial coordinates that also allows the Transporter to do extra stuff before establishing a connection fully
	 * @param coords Coordinates to dial
	 * @return Feedback from dialing
	 */
	default TransporterInfo.FeedbackMessage indirectDialTransporter(Vec3i coords)
	{
		return dialTransporter(coords);
	}
	
	/**
	 * Method to dial coordinates that doesn't allow the Transporter to do any extra stuff
	 * @param coords Coordinates to dial
	 * @return Feedback from dialing
	 */
	TransporterInfo.FeedbackMessage dialTransporter(Vec3i coords);
	
	/**
	 * Disconnects the Transporter (respects connection, so if it is in progress, it will not end it)
	 * @param feedback Feedback Message containing the reason for disconnecting the Transporter
	 * @return Feedback with information regarding how this Transporter's disconnect attempt went
	 */
	TransporterInfo.FeedbackMessage disconnectTransporter(TransporterInfo.FeedbackMessage feedback);
	
	/**
	 * Disconnects the Transporter regardless of what state the connection is in
	 * @param feedback Feedback Message containing the reason for disconnecting the Transporter
	 * @return Feedback with information regarding how this Transporter's disconnect attempt went
	 */
	TransporterInfo.FeedbackMessage bypassDisconnectTransporter(TransporterInfo.FeedbackMessage feedback);
	
	//============================================================================================
	//***********************************Transporter Connection***********************************
	//============================================================================================
	
	//TODO Javadoc
	double maxTransportRange();
	
	//TODO Javadoc
	double energyReach();
	
	//TODO Javadoc
	int getTimeUntilTransport();
	
	//TODO Javadoc
	List<Entity> entitiesToTransport();
	
	//TODO Javadoc
	boolean transportTravelers(TransporterConnection connection, Transporter receivingTransporter, List<Entity> travelers);
	
	//TODO Javadoc
	boolean receiveTraveler(TransporterConnection connection, Transporter sendingTransporter, Entity traveler, Vec3 relativePosition, Vec3 relativeMomentum, Vec3 relativeLookAngle);
	
	//TODO Javadoc
	void connect(UUID connectionID);
	
	//TODO Javadoc
	boolean isConnected();
	
	/**
	 * @return True if this Transporter is currently obstructed, otherwise false
	 */
	boolean isObstructed();
	
	//TODO Javadoc
	void updateTicks(int transportTicks, int connectionTime);
	
	//TODO Javadoc
	TransporterInfo.FeedbackMessage tryConnect(Transporter initiatingTransporter);
	
	//TODO Javadoc
	@Override
	default int compareTo(@NotNull Transporter other)
	{
		return other.getID().compareTo(this.getID());
	}
	
	//============================================================================================
	//**********************************Additional functionality**********************************
	//============================================================================================
	
	//TODO Javadoc
	TransporterIDFilterInfo transporterIDFilterInfo();
	
	//============================================================================================
	//*************************************Saving and Loading*************************************
	//============================================================================================
	
	/**
	 * Serializes Transporter info into a tag
	 * @param tag CompoundTag that will store the serialized information
	 */
	void serializeNBT(CompoundTag tag);
	
	/**
	 * Deserializes the Transporter info
	 * @param transporterID ID of the Transporter
	 * @param tag CompoundTag containing information to be deserialized
	 */
	void deserializeNBT(TransporterID transporterID, CompoundTag tag);
}
