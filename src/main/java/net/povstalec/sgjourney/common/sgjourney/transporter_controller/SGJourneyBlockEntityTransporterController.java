package net.povstalec.sgjourney.common.sgjourney.transporter_controller;

import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.povstalec.sgjourney.api.common.transporter.ControlledTransporter;
import net.povstalec.sgjourney.api.common.transporter_controller.BlockEntityTransporterController;
import net.povstalec.sgjourney.common.block_entities.dhd.AbstractDHDEntity;
import net.povstalec.sgjourney.common.block_entities.transporter_controller.AbstractTransporterControllerEntity;
import net.povstalec.sgjourney.common.sgjourney.TransporterID;
import net.povstalec.sgjourney.common.sgjourney.TransporterInfo;

import javax.annotation.Nullable;
import java.util.Set;

public interface SGJourneyBlockEntityTransporterController<ControllerEntity extends AbstractTransporterControllerEntity<?>> extends BlockEntityTransporterController<ControllerEntity>
{
	// Stuff for handling Block Entities
	
	default void loadFromBlockEntity(AbstractTransporterControllerEntity<?> transporterController)
	{
		transporterController.setupAutoCache(receiverCache());
	}
	
	@Override
	default @Nullable Vec3 getPosition()
	{
		return controllerReturn(stargate -> stargate.getBlockPos().getCenter(), null);
	}
	
	@Override
	default double getMaxConnectionDistance()
	{
		return controllerReturn(AbstractTransporterControllerEntity::getMaxConnectionDistance, 0D);
	}
	
	@Override
	default void updateFromTransporter(ControlledTransporter transporter)
	{
		controllerRun(transporterController -> transporterController.updateController(transporter));
	}
	
	//============================================================================================
	//******************************************Dialing*******************************************
	//============================================================================================
	
	@Override
	default Set<Integer> getNetworks()
	{
		return controllerReturn(AbstractTransporterControllerEntity::getNetworks, Set.of());
	}
	
	@Override
	default void onDialAttempt(TransporterInfo.FeedbackMessage feedback, TransporterID transporterID)
	{
		controllerRun(transporterController -> transporterController.onDialAttempt(feedback, transporterID));
	}
	
	@Override
	default void onDialAttempt(TransporterInfo.FeedbackMessage feedback, Vec3i coords)
	{
		controllerRun(transporterController -> transporterController.onDialAttempt(feedback, coords));
	}
	
	@Override
	default void messageNearbyPlayers(Component message)
	{
		controllerRun(transporterController -> transporterController.sendMessageToNearbyPlayers(message, AbstractDHDEntity.DHD_INFO_DISTANCE));
	}
}
