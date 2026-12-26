package net.povstalec.sgjourney.common.sgjourney.dhd;

import net.minecraft.nbt.CompoundTag;
import net.povstalec.sgjourney.api.common.dhd.DHD;
import net.povstalec.sgjourney.api.common.stargate.DHDControlledStargate;
import net.povstalec.sgjourney.common.misc.AutoCache;

import javax.annotation.Nullable;

public abstract class SGJourneyDHD implements DHD
{
	public final AutoCache.Receiver<DHD, DHDControlledStargate> stargateCache = new AutoCache.Receiver<>(this);
	
	@Override
	public AutoCache.Receiver<DHD, DHDControlledStargate> receiverCache()
	{
		return stargateCache;
	}
	
	@Override
	public void onClientUpdate(@Nullable CompoundTag tag)
	{
		receiverCache().markDirty();
	}
}
