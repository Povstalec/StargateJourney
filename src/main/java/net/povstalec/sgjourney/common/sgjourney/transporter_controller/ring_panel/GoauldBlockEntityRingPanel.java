package net.povstalec.sgjourney.common.sgjourney.transporter_controller.ring_panel;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.povstalec.sgjourney.common.block_entities.transporter_controller.GoauldRingPanelEntity;
import net.povstalec.sgjourney.common.block_entities.transporter_controller.AbstractTransporterControllerEntity;
import net.povstalec.sgjourney.common.sgjourney.transporter_controller.SGJourneyBlockEntityTransporterController;
import org.jetbrains.annotations.Nullable;

public class GoauldBlockEntityRingPanel extends GoauldRingPanel implements SGJourneyBlockEntityTransporterController<AbstractTransporterControllerEntity<?>>
{
	protected final GoauldRingPanelEntity ringPanelEntity;
	
	public GoauldBlockEntityRingPanel(GoauldRingPanelEntity ringPanelEntity)
	{
		this.ringPanelEntity = ringPanelEntity;
		loadFromBlockEntity(ringPanelEntity);
	}
	
	@Override
	public BlockPos getBlockPos()
	{
		return ringPanelEntity.getBlockPos();
	}
	
	@Override
	public @Nullable AbstractTransporterControllerEntity<?> getTransporterControllerBlockEntity()
	{
		return ringPanelEntity;
	}
	
	@Override
	public @Nullable MinecraftServer getServer()
	{
		return ringPanelEntity.getLevel().getServer();
	}
	
	@Override
	public @Nullable ResourceKey<Level> getDimension()
	{
		return ringPanelEntity.getLevel().dimension();
	}
	
	@Override
	public @Nullable Level getLevel()
	{
		return ringPanelEntity.getLevel();
	}
	
	@Override
	public void updateFromBlockEntity(AbstractTransporterControllerEntity<?> transporterController) {}
}
