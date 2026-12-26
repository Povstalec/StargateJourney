package net.povstalec.sgjourney.common.sgjourney.transporter.transport_rings.ancient;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.povstalec.sgjourney.common.block_entities.transporter.AbstractTransporterEntity;
import net.povstalec.sgjourney.common.block_entities.transporter.AncientTransportRingsEntity;
import net.povstalec.sgjourney.common.misc.Conversion;
import net.povstalec.sgjourney.common.sgjourney.TransporterID;
import net.povstalec.sgjourney.common.sgjourney.transporter.TransporterType;
import net.povstalec.sgjourney.common.sgjourney.transporter.transport_rings.SGJourneyBlockEntityTransportRings;

import javax.annotation.Nullable;

public class AncientBlockEntityTransportRings extends AncientTransportRings implements SGJourneyBlockEntityTransportRings<AncientTransportRingsEntity>
{
	// Transporter BlockEntity cache
	protected boolean transporterCacheRequiresUpdate = true;
	protected AncientTransportRingsEntity transporterBlockEntity = null;
	
	protected BlockPos blockPos;
	
	public AncientBlockEntityTransportRings(TransporterType<?> type, MinecraftServer server)
	{
		super(type, server);
	}
	
	public AncientBlockEntityTransportRings(TransporterType<?> type, MinecraftServer server, AncientTransportRingsEntity transporter)
	{
		this(type, server);
		
		loadFromBlockEntity(transporter);
	}
	
	@Override
	public BlockPos getBlockPos()
	{
		return this.blockPos;
	}
	
	protected void cacheTransporterEntity(@Nullable AncientTransportRingsEntity transporter)
	{
		this.transporterCacheRequiresUpdate = false;
		this.transporterBlockEntity = transporter;
	}
	
	public void invalidateCachedTransporterEntity()
	{
		if(!this.transporterCacheRequiresUpdate)
		{
			this.transporterCacheRequiresUpdate = true;
			this.transporterBlockEntity = null;
		}
	}
	
	protected @Nullable AncientTransportRingsEntity fetchTransporterEntity()
	{
		Level level = getLevel();
		if(level != null && level.getBlockEntity(blockPos) instanceof AncientTransportRingsEntity transporter)
			return transporter;
		
		return null;
	}
	
	@Nullable
	public AncientTransportRingsEntity getTransporterBlockEntity()
	{
		if(this.transporterCacheRequiresUpdate)
			cacheTransporterEntity(fetchTransporterEntity());
		
		return this.transporterBlockEntity;
	}
	
	@Override
	public void onTransporterBlockEntityUnloaded()
	{
		if(getServer() != null)
			invalidateCachedTransporterEntity();
	}
	
	@Override
	public void onTransporterBlockEntityRemoved()
	{
		if(getServer() != null)
			invalidateCachedTransporterEntity();
	}
	
	@Override
	public void loadFromBlockEntity(AbstractTransporterEntity<?> transporterEntity)
	{
		this.transporterID = transporterEntity.getID();
		
		this.level = transporterEntity.getLevel();
		this.dimension = transporterEntity.getLevel().dimension();
		this.blockPos = transporterEntity.getBlockPos();
		
		this.name = transporterEntity.getCustomName();
		
		this.hasNetworkRestrictions = transporterEntity.hasNetworkRestrictions();
		this.networks = transporterEntity.getNetworks();
		
		this.transferEfficiency = transporterEntity.getTransferEfficiency();
		
		this.allowInterdimensionalTransport = transporterEntity.allowInterdimensionalTransport();
	}
	
	@Override
	public void updateFromBlockEntity(AncientTransportRingsEntity transporter)
	{
		this.hasNetworkRestrictions = transporter.hasNetworkRestrictions();
		// Retrieving cached ones here too because they're influenced by the Transporter Controller
		this.networks = transporter.getCachedNetworks();
		
		this.transferEfficiency = transporter.getTransferEfficiency();
		
		this.allowInterdimensionalTransport = transporter.allowInterdimensionalTransport();
		
		// Make sure any changes are saved to the Block Entity List
		if(!transporter.getLevel().isClientSide())
			updateBlockEntityList();
	}
	
	//============================================================================================
	//*************************************Saving and Loading*************************************
	//============================================================================================
	
	@Override
	public void serializeNBT(CompoundTag tag)
	{
		tag.putIntArray(COORDINATES, Conversion.blockPosToIntArray(blockPos));
		
		super.serializeNBT(tag);
	}
	
	public void deserializeNBT(TransporterID transporterID, CompoundTag tag)
	{
		blockPos = Conversion.intArrayToBlockPos(tag.getIntArray(COORDINATES));
		
		super.deserializeNBT(transporterID, tag);
	}
}
