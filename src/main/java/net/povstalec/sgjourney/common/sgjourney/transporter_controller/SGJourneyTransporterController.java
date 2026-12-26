package net.povstalec.sgjourney.common.sgjourney.transporter_controller;

import net.minecraft.nbt.CompoundTag;
import net.povstalec.sgjourney.api.common.transporter.ControlledTransporter;
import net.povstalec.sgjourney.api.common.transporter_controller.TransporterController;
import net.povstalec.sgjourney.common.misc.AutoCache;

import javax.annotation.Nullable;

public abstract class SGJourneyTransporterController implements TransporterController
{
	public final AutoCache.Receiver<TransporterController, ControlledTransporter> transporterCache = new AutoCache.Receiver<>(this);
	
	@Override
	public AutoCache.Receiver<TransporterController, ControlledTransporter> receiverCache()
	{
		return transporterCache;
	}
	
	@Override
	public void onClientUpdate(@Nullable CompoundTag tag)
	{
		receiverCache().markDirty();
	}
}
