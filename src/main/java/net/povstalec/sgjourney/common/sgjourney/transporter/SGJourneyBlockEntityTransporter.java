package net.povstalec.sgjourney.common.sgjourney.transporter;

import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.povstalec.sgjourney.StargateJourney;
import net.povstalec.sgjourney.api.common.transporter.BlockEntityTransporter;
import net.povstalec.sgjourney.api.common.transporter.ControlledTransporter;
import net.povstalec.sgjourney.api.common.transporter.Transporter;
import net.povstalec.sgjourney.api.common.transporter_controller.TransporterController;
import net.povstalec.sgjourney.common.block_entities.tech_interface.AbstractInterfaceEntity;
import net.povstalec.sgjourney.common.block_entities.transporter.AbstractTransporterEntity;
import net.povstalec.sgjourney.common.capabilities.SGJourneyEnergy;
import net.povstalec.sgjourney.common.data.BlockEntityList;
import net.povstalec.sgjourney.common.sgjourney.TransporterConnection;
import net.povstalec.sgjourney.common.sgjourney.TransporterID;
import net.povstalec.sgjourney.common.sgjourney.TransporterInfo;
import net.povstalec.sgjourney.common.sgjourney.Transporting;
import net.povstalec.sgjourney.common.sgjourney.info.TransporterIDFilterInfo;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

public interface SGJourneyBlockEntityTransporter<TransporterEntity extends AbstractTransporterEntity<?>> extends BlockEntityTransporter<TransporterEntity>, ControlledTransporter
{
	// Stuff for handling Block Entities
	
	void loadFromBlockEntity(AbstractTransporterEntity<?> transporterEntity);
	
	// Updating
	
	@Override
	default void updateTransporterController(TransporterController transporterController)
	{
		transporterRun(transporter -> transporter.updateTransporterController(transporterController));
	}
	
	@Override
	default void update()
	{
		BlockEntityTransporter.super.update();
		ControlledTransporter.super.update();
	}
	
	
	
	@Override
	default @Nullable Vec3 getPosition()
	{
		return getBlockPos().getCenter();
	}
	
	@Override
	@Nullable
	default Vec3 transportPos()
	{
		return transporterReturn(transporter -> transporter.transportPos().getCenter(), null);
	}
	
	// Updating
	
	default void updateBlockEntityList()
	{
		BlockEntityList.get(getServer()).setDirty();
	}
	
	@Override
	default void updateClient()
	{
		transporterRun(stargate ->
		{
			stargate.updateClient();
		});
	}
	
	@Override
	default void updateInterfaceBlocks(@Nullable AbstractInterfaceEntity.InterfaceType type, @Nullable String eventName, Object... objects)
	{
		transporterRun(transporterEntity ->
		{
			if(type == null)
				transporterEntity.updateInterfaceBlocks(eventName, objects);
			else
				switch(type)
				{
					case BASIC:
						transporterEntity.updateBasicInterfaceBlocks(eventName, objects);
						break;
					case CRYSTAL:
						transporterEntity.updateCrystalInterfaceBlocks(eventName, objects);
						break;
					case ADVANCED_CRYSTAL:
						transporterEntity.updateAdvancedCrystalInterfaceBlocks(eventName, objects);
						break;
				}
		});
	}
	
	@Override
	default TransporterInfo.FeedbackMessage resetTransporter(TransporterInfo.FeedbackMessage feedback)
	{
		TransporterEntity transporterEntity = getTransporterBlockEntity();
		
		if(transporterEntity != null)
			return transporterEntity.resetTransporter(feedback);
		else
			StargateJourney.LOGGER.error("Failed to reset Transporter as it does not exist");
		
		return feedback;
	}
	
	@Override
	default int getTimeUntilTransport()
	{
		return transporterReturn(transporter -> transporter.getTimeUntilTransport(), 0);
	}
	
	@Override
	default List<Entity> entitiesToTransport()
	{
		return transporterReturn(transporter -> transporter.entitiesToTransport(), ImmutableList.of());
	}
	
	@Override
	default boolean checkValidity()
	{
		TransporterEntity transporter = getTransporterBlockEntity();
		
		if(transporter == null)
		{
			StargateJourney.LOGGER.error("Transporter not found");
			return false;
			
		}
		else if(!getID().equals(transporter.getID()))
		{
			StargateJourney.LOGGER.error("Block Entity ID wasn't equal to Transporter ID");
			if(!transporter.getID().isValid()) // In case Transporter ID becomes invalid for some reason during updating, it should get updated from this Transporter's ID
				transporter.setID(new TransporterID.Immutable(getID()));
			else
				return false;
		}
		
		return true;
	}
	
	//============================================================================================
	//*******************************************Energy*******************************************
	//============================================================================================
	
	@Override
	default SGJourneyEnergy getEnergyStorage()
	{
		return transporterReturn(stargate -> stargate.energyStorage, null);
	}
	
	@Override
	default long getEnergyStored()
	{
		return transporterReturn(transporter -> transporter.energyStorage.getTrueEnergyStored(), 0L);
	}
	
	@Override
	default long getEnergyCapacity()
	{
		return transporterReturn(transporter -> transporter.energyStorage.getTrueMaxEnergyStored(), 0L);
	}
	
	@Override
	default long extractEnergy(long energy, boolean simulate)
	{
		return transporterReturn(transporter -> transporter.energyStorage.depleteEnergy(energy, simulate), 0L);
	}
	
	@Override
	default long receiveEnergy(long energy, boolean simulate)
	{
		return transporterReturn(transporter -> transporter.energyStorage.receiveLongEnergy(energy, simulate), 0L);
	}
	
	//============================================================================================
	//***********************************Transporter Connection***********************************
	//============================================================================================
	
	@Override
	default double maxTransportRange()
	{
		return transporterReturn(transporter -> transporter.maxTransportRange(), 0D);
	}
	
	@Override
	default double energyReach()
	{
		return transporterReturn(transporter -> transporter.energyReach(), 0D);
	}
	
	@Override
	default boolean transportTravelers(TransporterConnection connection, Transporter receivingTransporter, List<Entity> travelers)
	{
		return transporterReturn(transporter -> Transporting.transportTravelers(getServer(), connection, this, receivingTransporter, travelers), false);
		
	}
	
	@Override
	default void connect(UUID connectionID)
	{
		transporterRun(transporter -> transporter.connectTransporter(connectionID));
	}
	
	@Override
	default boolean isConnected()
	{
		return transporterReturn(transporter -> transporter.isConnected(), false);
	}
	
	@Override
	default boolean isObstructed()
	{
		return transporterReturn(transporter -> transporter.isObstructed(), false);
	}
	
	@Override
	default void updateTicks(int transportTicks, int connectionTime)
	{
		transporterRun(transporter -> transporter.updateTicks(transportTicks, connectionTime));
	}
	
	@Override
	default TransporterInfo.FeedbackMessage disconnectTransporter(TransporterInfo.FeedbackMessage feedback)
	{
		return transporterReturnOrSupply(transporter -> transporter.disconnectTransporter(feedback), BlockEntityTransporter::noTransporterBlockEntity);
	}
	
	@Override
	default TransporterInfo.FeedbackMessage bypassDisconnectTransporter(TransporterInfo.FeedbackMessage feedback)
	{
		return transporterReturnOrSupply(transporter -> transporter.bypassDisconnectTransporter(feedback), BlockEntityTransporter::noTransporterBlockEntity);
	}
	
	default TransporterInfo.FeedbackMessage controllerDisconnectTransporter(TransporterController transporterController, TransporterInfo.FeedbackMessage feedback)
	{
		return transporterReturnOrSupply(transporter -> transporter.controllerDisconnectTransporter(transporterController, feedback), BlockEntityTransporter::noTransporterBlockEntity);
	}
	
	//============================================================================================
	//**********************************Additional functionality**********************************
	//============================================================================================
	
	@Override
	default TransporterIDFilterInfo transporterIDFilterInfo()
	{
		return transporterReturn(transporter -> transporter.transporterIDFilterInfo(), new TransporterIDFilterInfo());
	}
}
