package net.povstalec.sgjourney.common.block_entities.transporter;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.povstalec.sgjourney.common.config.CommonTransporterConfig;
import net.povstalec.sgjourney.common.config.SyncedConfig;
import net.povstalec.sgjourney.common.data.TransporterNetwork;
import net.povstalec.sgjourney.common.init.BlockEntityInit;
import net.povstalec.sgjourney.common.init.TransporterInit;
import net.povstalec.sgjourney.common.sgjourney.transporter.transport_rings.goauld.GoauldBlockEntityTransportRings;

import javax.annotation.Nullable;

public class GoauldTransportRingsEntity extends AbstractTransportRingsEntity<GoauldBlockEntityTransportRings>
{
	public GoauldTransportRingsEntity(BlockPos pos, BlockState state)
	{
		super(BlockEntityInit.GOAULD_TRANSPORT_RINGS.get(), TransporterInit.GOAULD_TRANSPORT_RINGS.get(), pos, state, 1);
	}
	
	@Override
	@Nullable
	protected GoauldBlockEntityTransportRings fetchTransporter()
	{
		if(level.isClientSide())
			return new GoauldBlockEntityTransportRings(getTransporterType(), level.getServer(), this);
		
		GoauldBlockEntityTransportRings transporter = TransporterNetwork.get(level).getTransporter(GoauldBlockEntityTransportRings.class, this.transporterID);
		if(transporter != null)
			setupAutoCache(transporter.controllerCache());
		
		return transporter;
	}
	
	@Override
	public long getEnergyCapacity()
	{
		return SyncedConfig.goauld_transport_rings_energy_capacity.get();
	}
	
	@Override
	public long getMaxEnergyReceive()
	{
		return CommonTransporterConfig.goauld_transport_rings_max_energy_receive.get();
	}
}
