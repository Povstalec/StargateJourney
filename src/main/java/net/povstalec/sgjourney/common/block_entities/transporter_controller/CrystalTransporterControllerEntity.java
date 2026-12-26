package net.povstalec.sgjourney.common.block_entities.transporter_controller;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.povstalec.sgjourney.api.common.transporter.ControlledTransporter;
import net.povstalec.sgjourney.api.common.transporter_controller.TransporterController;
import net.povstalec.sgjourney.common.items.crystals.AbstractCrystalItem;
import net.povstalec.sgjourney.common.items.crystals.CommunicationCrystalItem;
import net.povstalec.sgjourney.common.items.crystals.CrystalCache;
import net.povstalec.sgjourney.common.misc.AutoCache;
import net.povstalec.sgjourney.common.sgjourney.transporter_controller.SGJourneyBlockEntityTransporterController;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nonnull;

public abstract class CrystalTransporterControllerEntity<C extends SGJourneyBlockEntityTransporterController<?>> extends AbstractTransporterControllerEntity<C> implements CrystalCache.Interface<CrystalTransporterControllerEntity<C>>
{
	public static final String CRYSTAL_INVENTORY = "crystal_inventory";
	
	public final CrystalCache<CrystalTransporterControllerEntity<C>> crystalCache = createCrystalCache();
	
	protected final ItemStackHandler crystalItemHandler = createCrystalItemHandler();
	protected final LazyOptional<IItemHandler> lazyCrystalItemHandler = LazyOptional.of(() -> crystalItemHandler);
	
	public CrystalTransporterControllerEntity(BlockEntityType<?> type, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
	}
	
	@Override
	public void load(CompoundTag tag)
	{
		super.load(tag);
		
		if(tag.contains(CRYSTAL_INVENTORY))
			crystalItemHandler.deserializeNBT(tag.getCompound(CRYSTAL_INVENTORY));
		else
			crystalItemHandler.deserializeNBT(tag.getCompound("Inventory")); //TODO For legacy reasons
	}
	
	@Override
	protected void saveAdditional(@NotNull CompoundTag tag)
	{
		tag.put(CRYSTAL_INVENTORY, crystalItemHandler.serializeNBT());
		super.saveAdditional(tag);
	}
	
	@Override
	public void onLoad()
	{
		super.onLoad();
		crystalCache.recalculateCrystals();
	}
	
	@Override
	public void setRemoved()
	{
		super.setRemoved();
		lazyCrystalItemHandler.invalidate();
	}
	
	@Override
	public CrystalCache<CrystalTransporterControllerEntity<C>> getCrystalCache()
	{
		return crystalCache;
	}
	
	protected CrystalCache<CrystalTransporterControllerEntity<C>> createCrystalCache()
	{
		return new CrystalCache.Generic6<>(this, CrystalCache.ALL)
		{
			@Override
			protected void onReset()
			{
				networks.clear();
				
				energyTarget = 0;
				maxEnergyTransfer = 0;
			}
			
			@Override
			protected void fetchCrystals()
			{
				for(int i = 0; i < 6; i++)
				{
					ItemStack stack = crystalItemHandler.getStackInSlot(i);
					Item item = stack.getItem();
					
					if(item instanceof AbstractCrystalItem crystal)
						crystalCache.addCrystal(i, crystal);
				}
			}
			
			@Override
			protected void updateFromCrystals()
			{
				// If there are 4 regular crystals or 3 advanced crystals
				if(crystalCache.energyCrystals().count(false) >= 4 || crystalCache.energyCrystals().count(true) >= 3)
					energyTarget = -1;
				else
					crystalCache.energyCrystals().forEach(slot -> energyTarget += slot.crystal.energyTargetIncrease());
				
				// If there are 4 regular crystals or 3 advanced crystals
				if(crystalCache.transferCrystals().count(false) >= 4 || crystalCache.energyCrystals().count(true) >= 3)
					maxEnergyTransfer = -1;
				else
					crystalCache.transferCrystals().forEach(slot -> maxEnergyTransfer += slot.crystal.getMaxTransfer());
				
				crystalCache.communicationCrystals().forEach(slot ->
				{
					// Collect frequencies of different Communication Crystals and interpret them as networks the Transporter is in
					if(CommunicationCrystalItem.hasFrequency(crystalItemHandler.getStackInSlot(slot.index)))
						networks.add(CommunicationCrystalItem.getFrequency(crystalItemHandler.getStackInSlot(slot.index)));
				});
				
				controllerRun(controller ->
				{
 					AutoCache.Receiver<TransporterController, ControlledTransporter> transporterCache = controller.receiverCache();
					transporterCache.markDirtyTwoWays();
					transporterCache.ifPresent(transporter -> transporter.updateFromTransporterController(controller));
				});
			}
		};
	}
	
	//============================================================================================
	//*****************************************Inventory******************************************
	//============================================================================================
	
	public abstract void onCrystalContentsChanged(int slot);
	
	private ItemStackHandler createCrystalItemHandler()
	{
		return new ItemStackHandler(6)
		{
			@Override
			protected void onContentsChanged(int slot)
			{
				setChanged();
				onCrystalContentsChanged(slot);
				crystalCache.recalculateCrystals();
			}
			
			@Override
			public boolean isItemValid(int slot, @Nonnull ItemStack stack)
			{
				if(stack.getItem() instanceof AbstractCrystalItem crystal && !crystal.isLarge())
					return crystalCache.isSupported(crystal.getType());
				
				return false;
			}
			
			// Limits the number of items per slot
			public int getSlotLimit(int slot)
			{
				return 1;
			}
			
			@Nonnull
			@Override
			public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate)
			{
				if(!isItemValid(slot, stack))
					return stack;
				
				return super.insertItem(slot, stack, simulate);
				
			}
		};
	}
	
	public LazyOptional<IItemHandler> getCrystalItemHandler()
	{
		return lazyCrystalItemHandler.cast();
	}
}
