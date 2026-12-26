package net.povstalec.sgjourney.api.common.transporter_controller;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.povstalec.sgjourney.api.common.transporter.ControlledTransporter;
import net.povstalec.sgjourney.common.misc.AutoCache;
import net.povstalec.sgjourney.common.sgjourney.TransporterID;
import net.povstalec.sgjourney.common.sgjourney.TransporterInfo;

import javax.annotation.Nullable;
import java.util.Set;

public interface TransporterController extends AutoCache.IController<TransporterController, ControlledTransporter>
{
	Capability<TransporterController> TRANSPORTER_CONTROLLER_CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {});
	
	/**
	 * @return Current Minecraft Server
	 */
	@Nullable
	MinecraftServer getServer();
	
	/**
	 * @return Dimension the Transporter Controller is located in or null if it's not located in any Dimension
	 */
	@Nullable
	ResourceKey<Level> getDimension();
	
	/**
	 * @return Level the Transporter Controller is currently located in, null if it's not located in any Level
	 */
	@Nullable
	Level getLevel();
	
	/**
	 * @return Position vector of the Transporter Controller's center or null if it doesn't have a position
	 */
	@Nullable
	Vec3 getPosition();
	
	/**
	 * @return Returns true if this Transporter Controller is loaded (for example, in the case of Transporter Controller placed in the world, if the Chunk the Transporter Controller is located in is loaded)
	 */
	boolean isLoaded();
	
	/**
	 * @return Transporter the Controller is currently connected to, or null if it isn't connected to one
	 */
	@Nullable
	default ControlledTransporter getTransporter()
	{
		return receiverCache().get();
	}
	
	/**
	 * @return Maximum distance from which this Controller can connect to a Transporter
	 */
	double getMaxConnectionDistance();
	
	/**
	 * @return Maximum distance (squared) from which this Controller can connect to a Transporter
	 */
	default double getMaxConnectionDistanceSqr()
	{
		return getMaxConnectionDistance() * getMaxConnectionDistance();
	}
	
	// Updating
	
	/**
	 * Updates this Transporter Controller, typically runs as a result of {@link ControlledTransporter#update()} being run
	 */
	default void update() {}
	
	/**
	 * Updates this Transporter Controller's information on the client-side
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
	 * Updates this Transporter Controller with information from the Transporter it's connected to
	 * @param transporter Transporter that initiated the update
	 */
	void updateFromTransporter(ControlledTransporter transporter);
	
	/**
	 * @return Set of networks this Transporter Controller allows the Transporter to be a part of
	 * (combines with the Transporter's internal set of networks it's a part of)
	 */
	Set<Integer> getNetworks();
	
	//============================================================================================
	//******************************************Dialing*******************************************
	//============================================================================================
	
	/**
	 * Attempts to dial the transporter using a Transporter ID
	 * @param transporterID Transporter ID to dial
	 * @return Feedback from attempting to engage the Stargate
	 */
	default TransporterInfo.FeedbackMessage dialTransporter(TransporterID transporterID)
	{
		receiverCache().markDirtyTwoWays();
		return receiverCache().returnOrSupplyDefault(transporter -> transporter.controllerDialTransporter(transporterID),
			() ->
			{
				messageNearbyPlayers(Component.translatable("message.sgjourney.transporter_controller.error.not_connected_to_transporter").withStyle(ChatFormatting.DARK_RED));
				return TransporterInfo.Feedback.NONE.withInfo();
			});
	}
	
	
	/**
	 * Attempts to dial the transporter using coordinates
	 * @param coords Coordinates to dial
	 * @return Feedback from attempting to engage the Stargate
	 */
	default TransporterInfo.FeedbackMessage dialTransporter(Vec3i coords)
	{
		receiverCache().markDirtyTwoWays();
		return receiverCache().returnOrSupplyDefault(transporter -> transporter.controllerDialTransporter(coords),
			() ->
			{
				messageNearbyPlayers(Component.translatable("message.sgjourney.transporter_controller.error.not_connected_to_transporter").withStyle(ChatFormatting.DARK_RED));
				return TransporterInfo.Feedback.NONE.withInfo();
			});
	}
	
	/**
	 * This method typically runs when an attempt to dial the Transporter is made
	 * @param feedback Feedback from attempting to dial the Transporter
	 * @param otherID TransporterID the Transporter attempted to dial
	 */
	void onDialAttempt(TransporterInfo.FeedbackMessage feedback, TransporterID otherID);
	
	/**
	 * This method typically runs when an attempt to dial the Transporter is made
	 * @param feedback Feedback from attempting to dial the Transporter
	 * @param coords Coordinates the Transporter attempted to dial
	 */
	void onDialAttempt(TransporterInfo.FeedbackMessage feedback, Vec3i coords);
	
	/**
	 * This method typically runs when a Transporter's recent feedback needs to be propagated to the Transporter Controller,
	 * allowing the Controller to display the message to nearby players, for example
	 * @param feedback Stargate's feedback
	 */
	default void receiveTransporterFeedback(TransporterInfo.FeedbackMessage feedback)
	{
		if(feedback.feedback().isError())
			messageNearbyPlayers(feedback.getMessageComponent());
	}
	
	/**
	 * This method typically runs when there is an attempt to display a message to players near the Transporter Controller
	 * (This method does not necessarily need to be overridden, the Controller can simply not to display any messages)
	 * @param message Message to display
	 */
	default void messageNearbyPlayers(Component message) {}
}
