package net.povstalec.sgjourney.api.common.transporter;

import net.minecraft.core.Vec3i;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.povstalec.sgjourney.api.common.transporter_controller.TransporterController;
import net.povstalec.sgjourney.common.block_entities.transporter.AbstractTransporterEntity;
import net.povstalec.sgjourney.common.data.TransporterNetwork;
import net.povstalec.sgjourney.common.misc.AutoCache;
import net.povstalec.sgjourney.common.sgjourney.TransporterID;
import net.povstalec.sgjourney.common.sgjourney.TransporterInfo;
import net.povstalec.sgjourney.common.sgjourney.transporter.SGJourneyBlockEntityTransporter;

import javax.annotation.Nullable;

/**
 * Interface representing a Transporter, which is intended to connect to a {@link TransporterController}.
 * <p>
 *     The implementation of {@link AutoCache.IReceiver#controllerCache()} is expected to be fully capable of recognizing nearby instances of {@link TransporterController}
 *     and choosing one to connect to, as well as maintaining this connection across multiple game sessions.
 * </p>
 * <p>
 *     Recognizing nearby instances of {@link TransporterController} is done by searching for the {@link TransporterController#TRANSPORTER_CONTROLLER_CAPABILITY}.
 * </p>
 * <p>
 *     For an example of how to make the AutoCache work, see {@link SGJourneyBlockEntityTransporter#loadFromBlockEntity(AbstractTransporterEntity)}.
 * </p>
 */
public interface ControlledTransporter extends Transporter, AutoCache.IReceiver<TransporterController, ControlledTransporter>
{
	Capability<ControlledTransporter> CONTROLLED_TRANSPORTER_CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {});
	
	/**
	 * @return Controller the Transporter is currently connected to, or null if it isn't connected to one
	 */
	@Nullable
	default TransporterController getTransporterController()
	{
		return controllerCache().get();
	}
	
	// Updating
	
	/**
	 * Runs when a Transporter Controller requires an update (typically this would be the Transporter Controller connected to this Transporter)
	 * @param transporterController Controller to update
	 */
	void updateTransporterController(TransporterController transporterController);
	
	/**
	 * Updates this Transporter with information from the provided Controller
	 * @param transporterController Controller to update from
	 */
	default void updateFromTransporterController(TransporterController transporterController)
	{
		if(getServer() != null)
			TransporterNetwork.get(getServer()).updateTransporterInNetwork(this);
	}
	
	/**
	 * Updates this Transporter, typically used whenever the Transporter needs updating, like when a Transporter
	 * is added to/removed from the Transporter Network and the Transporter priority list needs to be recalculated
	 */
	@Override
	default void update()
	{
		controllerCache().ifPresent(TransporterController::update);
		updateClient();
	}
	
	//============================================================================================
	//******************************************Dialing*******************************************
	//============================================================================================
	
	/**
	 * Method to {@link Transporter#indirectDialTransporter(TransporterID) indirectly dial Transporter ID} using a Transporter Controller
	 * @param otherID Transporter ID to dial
	 * @return Feedback from dialing
	 */
	default TransporterInfo.FeedbackMessage controllerDialTransporter(TransporterID otherID)
	{
		return indirectDialTransporter(otherID);
	}
	
	/**
	 * Method to {@link Transporter#indirectDialTransporter(Vec3i) indirectly dial coordinates} using a Transporter Controller
	 * @param coords Coordinates to dial
	 * @return Feedback from dialing
	 */
	default TransporterInfo.FeedbackMessage controllerDialTransporter(Vec3i coords)
	{
		return indirectDialTransporter(coords);
	}
	
	/**
	 * {@link Transporter#disconnectTransporter(TransporterInfo.FeedbackMessage) Disconnects the Transporter} using a Transporter Controller
	 * @param transporterController Transporter Controller that's being used to disconnect the Transporter
	 * @param feedback Feedback Message containing the reason for disconnecting the Transporter
	 * @return Feedback with information regarding how this Transporter's disconnect attempt went
	 */
	default TransporterInfo.FeedbackMessage controllerDisconnectTransporter(TransporterController transporterController, TransporterInfo.FeedbackMessage feedback)
	{
		return disconnectTransporter(feedback);
	}
}
