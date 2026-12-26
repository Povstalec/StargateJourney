package net.povstalec.sgjourney.common.block_entities.transporter_controller;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.povstalec.sgjourney.common.config.CommonTechConfig;
import net.povstalec.sgjourney.common.config.CommonTransporterConfig;
import net.povstalec.sgjourney.common.config.SyncedConfig;
import net.povstalec.sgjourney.common.init.BlockEntityInit;
import net.povstalec.sgjourney.common.items.PowerCellItem;
import net.povstalec.sgjourney.common.sgjourney.transporter_controller.ring_panel.GoauldBlockEntityRingPanel;

import javax.annotation.Nullable;

public class GoauldRingPanelEntity extends RingPanelEntity<GoauldBlockEntityRingPanel>
{
	public GoauldRingPanelEntity(BlockPos pos, BlockState state)
	{
		super(BlockEntityInit.GOAULD_RING_PANEL.get(), pos, state);
	}
	
	@Override
	protected @Nullable GoauldBlockEntityRingPanel fetchController()
	{
		return new GoauldBlockEntityRingPanel(this);
	}
	
	//============================================================================================
	//*******************************************Energy*******************************************
	//============================================================================================
	
	@Override
	public long getEnergyCapacity()
	{
		return SyncedConfig.goauld_ring_panel_energy_capacity.get();
	}
	
	@Override
	public long getMaxEnergyReceive()
	{
		return CommonTransporterConfig.goauld_ring_panel_max_energy_receive.get();
	}
	
	@Override
	public long getMaxEnergyExtract()
	{
		return 0;
	}
	
	@Override
	public long getMaxEnergyDeplete()
	{
		return CommonTransporterConfig.goauld_ring_panel_max_energy_extract.get();
	}
	
	@Override
	public long buttonPressEnergyCost()
	{
		return CommonTransporterConfig.goauld_ring_panel_button_press_energy_cost.get();
	}
	
	//============================================================================================
	//*****************************************Generation*****************************************
	//============================================================================================
	
	@Override
	public void generateEnergyItem()
	{
		energyItemHandler.setStackInSlot(0, PowerCellItem.randomLiquidNaquadahSetup(CommonTechConfig.vial_capacity.get() / 3, CommonTechConfig.vial_capacity.get()));
	}
}
