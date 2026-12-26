package net.povstalec.sgjourney.common.block_entities.transporter;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.povstalec.sgjourney.common.config.CommonTransporterConfig;
import net.povstalec.sgjourney.common.config.SyncedConfig;
import net.povstalec.sgjourney.common.data.TransporterNetwork;
import net.povstalec.sgjourney.common.init.BlockEntityInit;
import net.povstalec.sgjourney.common.init.TransporterInit;
import net.povstalec.sgjourney.common.sgjourney.transporter.transport_rings.ancient.AncientBlockEntityTransportRings;

import javax.annotation.Nullable;

public class AncientTransportRingsEntity extends AbstractTransportRingsEntity<AncientBlockEntityTransportRings>
{
	public AncientTransportRingsEntity(BlockPos pos, BlockState state)
	{
		super(BlockEntityInit.ANCIENT_TRANSPORT_RINGS.get(), TransporterInit.ANCIENT_TRANSPORT_RINGS.get(), pos, state, 0);
	}
	
	@Override
	@Nullable
	protected AncientBlockEntityTransportRings fetchTransporter()
	{
		if(level.isClientSide())
			return new AncientBlockEntityTransportRings(getTransporterType(), level.getServer(), this);
		
		AncientBlockEntityTransportRings transporter = TransporterNetwork.get(level).getTransporter(AncientBlockEntityTransportRings.class, this.transporterID);
		if(transporter != null)
			setupAutoCache(transporter.controllerCache());
		
		return transporter;
	}
	
	@Override
	public long getEnergyCapacity()
	{
		return SyncedConfig.ancient_transport_rings_energy_capacity.get();
	}
	
	@Override
	public long getMaxEnergyReceive()
	{
		return CommonTransporterConfig.ancient_transport_rings_max_energy_receive.get();
	}
}
