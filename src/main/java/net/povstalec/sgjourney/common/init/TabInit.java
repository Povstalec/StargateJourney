package net.povstalec.sgjourney.common.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.povstalec.sgjourney.StargateJourney;
import net.povstalec.sgjourney.common.block_entities.StructureGenEntity;
import net.povstalec.sgjourney.common.blocks.CartoucheBlock;
import net.povstalec.sgjourney.common.blocks.SymbolBlock;
import net.povstalec.sgjourney.common.blocks.dhd.*;
import net.povstalec.sgjourney.common.blocks.stargate.AbstractStargateBaseBlock;
import net.povstalec.sgjourney.common.blocks.stargate.PegasusStargateBlock;
import net.povstalec.sgjourney.common.blocks.transporter.AncientTransportRingsBlock;
import net.povstalec.sgjourney.common.blocks.transporter.GoauldTransportRingsBlock;
import net.povstalec.sgjourney.common.blocks.transporter_controller.GoauldRingPanelBlock;
import net.povstalec.sgjourney.common.config.CommonStargateConfig;
import net.povstalec.sgjourney.common.items.*;
import net.povstalec.sgjourney.common.items.armor.PersonalShieldItem;
import net.povstalec.sgjourney.common.misc.InventoryUtil;
import net.povstalec.sgjourney.common.sgjourney.Address;
import net.povstalec.sgjourney.common.sgjourney.StargateVariant;

import java.util.ArrayList;
import java.util.List;

public class TabInit
{
	public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =  DeferredRegister.create(Registries.CREATIVE_MODE_TAB, StargateJourney.MODID);
	
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> STARGATE_ITEMS = CREATIVE_MODE_TABS.register("stargate_items", () ->
		CreativeModeTab.builder().icon(() -> new ItemStack(ItemInit.NAQUADAH.get()))
		.title(Component.translatable("itemGroup.stargate_items"))
				.displayItems((parameters, items) ->
				{
					items.accept(ItemInit.RAW_NAQUADAH.get());
					items.accept(ItemInit.REFINED_NAQUADAH.get());
					items.accept(ItemInit.NAQUADAH_INGOT.get());
					items.accept(ItemInit.NAQUADAH_NUGGET.get());
					
					items.accept(ItemInit.NAQUADAH_COPPER_MIXTURE.get());
					items.accept(ItemInit.NAQUADAH_COPPER_ALLOY.get());
					items.accept(ItemInit.NAQUADAH_COPPER_NUGGET.get());
					
					items.accept(ItemInit.NAQUADAH_IRON_MIXTURE.get());
					items.accept(ItemInit.NAQUADAH_IRON_ALLOY.get());
					items.accept(ItemInit.NAQUADAH_IRON_NUGGET.get());
					
					items.accept(ItemInit.PURE_NAQUADAH.get());
					items.accept(ItemInit.NAQUADAH.get());
					
					items.accept(ItemInit.RAW_NAQUADRIA.get());
					
					items.accept(ItemInit.RAW_TRINIUM.get());
					items.accept(ItemInit.TRINIUM_INGOT.get());
					items.accept(ItemInit.TRINIUM_NUGGET.get());
					
					items.accept(ItemInit.CHARCOAL_STICK.get());
					
					items.accept(ItemInit.LIQUID_NAQUADAH_BUCKET.get());
					items.accept(ItemInit.HEAVY_LIQUID_NAQUADAH_BUCKET.get());
					items.accept(ItemInit.VIAL.get());
					items.accept(VialItem.liquidNaquadahSetup());
					items.accept(VialItem.heavyLiquidNaquadahSetup());
					
					items.accept(ItemInit.NAQUADAH_ROD.get());
					items.accept(ItemInit.NAQUADAH_IRON_ROD.get());
					items.accept(ItemInit.NAQUADAH_COPPER_ROD.get());
					items.accept(ItemInit.TRINIUM_ROD.get());
					items.accept(ItemInit.REACTION_CHAMBER.get());
					items.accept(ItemInit.NAQUADAH_GENERATOR_CORE.get());
					items.accept(NaquadahFuelRodItem.fuelRodSetup());
					//items.accept(ItemInit.LIQUID_NAQUADAH_REACTOR_CORE.get());
					items.accept(ItemInit.PLASMA_CONVERTER.get());
					items.accept(ItemInit.MATTER_PROJECTOR.get());
					
					items.accept(ItemInit.NAQUADAH_POWER_CELL.get());
					items.accept(PowerCellItem.liquidNaquadahSetup());
					items.accept(PowerCellItem.heavyLiquidNaquadahSetup());
					
					items.accept(ItemInit.ANCIENT_TRANSPORT_RING.get());
					items.accept(ItemInit.GOAULD_TRANSPORT_RING.get());
					
					items.accept(ItemInit.POCKET_CRYSTAL_COMPUTER.get());
					items.accept(ItemInit.PDA.get());
					//items.accept(ItemInit.ANCIENT_REMOTE.get());
					
					items.accept(ItemInit.GDO.get());
					
					//items.accept(ItemInit.ARCHEOLOGIST_NOTEBOOK.get());
					
					items.accept(ItemInit.WOODEN_GRAVER.get());
					items.accept(ItemInit.STONE_GRAVER.get());
					items.accept(ItemInit.IRON_GRAVER.get());
					items.accept(ItemInit.GOLDEN_GRAVER.get());
					items.accept(ItemInit.DIAMOND_GRAVER.get());
					items.accept(ItemInit.NETHERITE_GRAVER.get());
					items.accept(ItemInit.NAQUADAH_GRAVER.get());
					items.accept(ItemInit.TRINIUM_GRAVER.get());
					
					items.accept(ItemInit.NAQUADAH_SWORD.get());
					items.accept(ItemInit.NAQUADAH_PICKAXE.get());
					items.accept(ItemInit.NAQUADAH_AXE.get());
					items.accept(ItemInit.NAQUADAH_SHOVEL.get());
					items.accept(ItemInit.NAQUADAH_HOE.get());
					
					items.accept(ItemInit.NAQUADAH_HELMET.get());
					items.accept(ItemInit.NAQUADAH_CHESTPLATE.get());
					items.accept(ItemInit.NAQUADAH_LEGGINGS.get());
					items.accept(ItemInit.NAQUADAH_BOOTS.get());
					
					items.accept(ItemInit.TRINIUM_SWORD.get());
					items.accept(ItemInit.TRINIUM_PICKAXE.get());
					items.accept(ItemInit.TRINIUM_AXE.get());
					items.accept(ItemInit.TRINIUM_SHOVEL.get());
					items.accept(ItemInit.TRINIUM_HOE.get());
					
					items.accept(ItemInit.TRINIUM_HELMET.get());
					items.accept(ItemInit.TRINIUM_CHESTPLATE.get());
					items.accept(ItemInit.TRINIUM_LEGGINGS.get());
					items.accept(ItemInit.TRINIUM_BOOTS.get());
					
					items.accept(ItemInit.TRINIUM_ARROW.get());
					
					items.accept(ItemInit.KARA_KESH.get());
					items.accept(ItemInit.GOAULD_RING_REMOTE.get());
					
					items.accept(ItemInit.JAFFA_STAFF_HEAD.get());
					items.accept(ItemInit.MATOK.get());
					
					items.accept(ItemInit.JACKAL_HELMET.get());
					items.accept(ItemInit.FALCON_HELMET.get());
					items.accept(ItemInit.JAFFA_HELMET.get());
					items.accept(ItemInit.JAFFA_CHESTPLATE.get());
					items.accept(ItemInit.JAFFA_LEGGINGS.get());
					items.accept(ItemInit.JAFFA_BOOTS.get());
					
					items.accept(ItemInit.SYSTEM_LORD_HELMET.get());
					items.accept(ItemInit.SYSTEM_LORD_CHESTPLATE.get());
					items.accept(ItemInit.SYSTEM_LORD_LEGGINGS.get());
					items.accept(ItemInit.SYSTEM_LORD_BOOTS.get());
					
					items.accept(ItemInit.ZPM.get());
					items.accept(PersonalShieldItem.personalShieldSetup());
					
					items.accept(ItemInit.SYRINGE.get());
					items.accept(SyringeItem.addContents(SyringeItem.Contents.PROTOTYPE_ATA));
					items.accept(SyringeItem.addContents(SyringeItem.Contents.ATA));
					
					items.accept(ItemInit.UNITY_SHARD.get());
					
					// items.accept(ItemInit.CRYSTAL_CONFIGURATOR.get());
					
					items.accept(ItemInit.CRYSTAL_BASE.get());
					items.accept(ItemInit.ADVANCED_CRYSTAL_BASE.get());
					
					items.accept(ItemInit.CRYSTAL_ADAPTER.get());
					items.accept(ItemInit.ADVANCED_CRYSTAL_ADAPTER.get());
					items.accept(ItemInit.LARGE_CONTROL_CRYSTAL.get());
					items.accept(ItemInit.CONTROL_CRYSTAL.get());
					items.accept(ItemInit.ADVANCED_CONTROL_CRYSTAL.get());
					items.accept(ItemInit.MEMORY_CRYSTAL.get());
					items.accept(ItemInit.ADVANCED_MEMORY_CRYSTAL.get());
					items.accept(ItemInit.MATERIALIZATION_CRYSTAL.get());
					items.accept(ItemInit.ADVANCED_MATERIALIZATION_CRYSTAL.get());
					items.accept(ItemInit.ENERGY_CRYSTAL.get());
					items.accept(ItemInit.ADVANCED_ENERGY_CRYSTAL.get());
					items.accept(ItemInit.TRANSFER_CRYSTAL.get());
					items.accept(ItemInit.ADVANCED_TRANSFER_CRYSTAL.get());
					items.accept(ItemInit.COMMUNICATION_CRYSTAL.get());
					items.accept(ItemInit.ADVANCED_COMMUNICATION_CRYSTAL.get());
					
					//items.accept(ItemInit.SMALL_NAQUADAH_BATTERY.get());
					
					items.accept(ItemInit.GOAULD.get());
					items.accept(ItemInit.GOAULD_CARCASS.get());
					items.accept(ItemInit.COOKED_GOAULD.get());
					items.accept(ItemInit.GOAULD_FOSSIL.get());
					
					//items.accept(ItemInit.EYE_OF_RA_BANNER_PATTERN.get());
				}).build());

	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> STARGATE_STUFF = CREATIVE_MODE_TABS.register("stargate_stuff", () ->
		CreativeModeTab.builder().icon(() -> new ItemStack(BlockInit.MILKY_WAY_STARGATE.get()))
		.title(Component.translatable("itemGroup.stargate_stuff"))
		.withTabsBefore(ResourceLocation.fromNamespaceAndPath(StargateJourney.MODID, "stargate_blocks")).withTabsAfter(ResourceLocation.fromNamespaceAndPath(StargateJourney.MODID, "stargate_items"))
				.displayItems((parameters, items) ->
				{
					items.accept(BlockInit.UNIVERSE_STARGATE.get());
					items.accept(UniverseDHDBlock.universeCrystalSetup(parameters.holders()));
					items.accept(BlockInit.MILKY_WAY_STARGATE.get());
					items.accept(AbstractStargateBaseBlock.localPointOfOrigin(new ItemStack(BlockInit.MILKY_WAY_STARGATE.get()), BlockEntityInit.MILKY_WAY_STARGATE.get()));
					items.accept(MilkyWayDHDBlock.milkyWayCrystalSetup(parameters.holders()));
					items.accept(BlockInit.PEGASUS_STARGATE.get());
					items.accept(PegasusStargateBlock.localSymbols(new ItemStack(BlockInit.PEGASUS_STARGATE.get()), BlockEntityInit.PEGASUS_STARGATE.get()));
					items.accept(PegasusDHDBlock.pegasusCrystalSetup(parameters.holders()));
					items.accept(BlockInit.CLASSIC_STARGATE.get());
					items.accept(AbstractStargateBaseBlock.localPointOfOrigin(new ItemStack(BlockInit.CLASSIC_STARGATE.get()), BlockEntityInit.CLASSIC_STARGATE.get()));
					items.accept(BlockInit.CLASSIC_STARGATE_BASE_BLOCK.get());
					items.accept(BlockInit.CLASSIC_STARGATE_CHEVRON_BLOCK.get());
					items.accept(BlockInit.CLASSIC_STARGATE_RING_BLOCK.get());
					items.accept(ClassicDHDBlock.classicCrystalSetup(parameters.holders()));
					items.accept(BlockInit.TOLLAN_STARGATE.get());
					items.accept(BlockInit.ANDROMEDA_STARGATE.get());
					items.accept(AbstractStargateBaseBlock.localPointOfOrigin(new ItemStack(BlockInit.ANDROMEDA_STARGATE.get()), BlockEntityInit.ANDROMEDA_STARGATE.get()));
					items.accept(AndromedaDHDBlock.andromedaCrystalSetup(parameters.holders()));
					
					items.accept(ItemInit.AUTO_DIALER.get());
					
					items.accept(ItemInit.FUSION_CORE.get());
					items.accept(ItemInit.NAQUADAH_GENERATOR_CORE.get());
					items.accept(NaquadahFuelRodItem.fuelRodSetup());
					//items.accept(ItemInit.LIQUID_NAQUADAH_REACTOR_CORE.get());
					
					items.accept(BlockInit.UNIVERSE_STARGATE_CHEVRON.get());
					
					items.accept(BlockInit.UNIVERSE_STARGATE_BEARING.get());
					items.accept(BlockInit.EXPOSED_UNIVERSE_STARGATE_BEARING.get());
					items.accept(BlockInit.WEATHERED_UNIVERSE_STARGATE_BEARING.get());
					items.accept(BlockInit.OXIDIZED_UNIVERSE_STARGATE_BEARING.get());
					items.accept(BlockInit.WAXED_UNIVERSE_STARGATE_BEARING.get());
					items.accept(BlockInit.WAXED_EXPOSED_UNIVERSE_STARGATE_BEARING.get());
					items.accept(BlockInit.WAXED_WEATHERED_UNIVERSE_STARGATE_BEARING.get());
					items.accept(BlockInit.WAXED_OXIDIZED_UNIVERSE_STARGATE_BEARING.get());
					
					items.accept(BlockInit.BASIC_INTERFACE.get());
					items.accept(BlockInit.CRYSTAL_INTERFACE.get());
					items.accept(BlockInit.ADVANCED_CRYSTAL_INTERFACE.get());
					
					items.accept(ItemInit.STARGATE_SHIELDING_RING.get());
					
					items.accept(ItemInit.COPPER_IRIS.get());
					items.accept(ItemInit.IRON_IRIS.get());
					items.accept(ItemInit.GOLDEN_IRIS.get());
					items.accept(ItemInit.DIAMOND_IRIS.get());
					items.accept(ItemInit.NETHERITE_IRIS.get());
					
					items.accept(ItemInit.NAQUADAH_IRIS.get());
					items.accept(ItemInit.NAQUADAH_COPPER_IRIS.get());
					items.accept(ItemInit.NAQUADAH_IRON_IRIS.get());
					items.accept(ItemInit.TRINIUM_IRIS.get());
					
					items.accept(ItemInit.BRONZE_IRIS.get());
					items.accept(ItemInit.STEEL_IRIS.get());
					
					items.accept(ItemInit.CALL_FORWARDING_DEVICE.get());
					
					if(CommonStargateConfig.enable_classic_stargate_upgrades.get())
					{
						items.accept(StargateUpgradeItem.stargateType(BlockInit.UNIVERSE_STARGATE.get()));
						items.accept(StargateUpgradeItem.stargateType(BlockInit.MILKY_WAY_STARGATE.get()));
						items.accept(StargateUpgradeItem.stargateType(BlockInit.PEGASUS_STARGATE.get()));
						items.accept(StargateUpgradeItem.stargateType(BlockInit.TOLLAN_STARGATE.get()));
						items.accept(StargateUpgradeItem.stargateType(BlockInit.ANDROMEDA_STARGATE.get()));
					}
					if(CommonStargateConfig.enable_stargate_variants.get())
					{
						items.accept(ItemInit.STARGATE_VARIANT_CRYSTAL.get());
						parameters.holders()
							.lookup(StargateVariant.REGISTRY_KEY)
							.ifPresent(regLookup ->
								regLookup.listElementIds()
									.forEach(variantId ->
										items.accept(StargateVariantItem.stargateVariant(variantId.location()))
									)
							);
					}
				}).build());

	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> STARGATE_BLOCKS = CREATIVE_MODE_TABS.register("stargate_blocks", () ->
		CreativeModeTab.builder().icon(() -> new ItemStack(BlockInit.NAQUADAH_BLOCK.get()))
		.title(Component.translatable("itemGroup.stargate_blocks"))
				.displayItems((parameters, items) ->
				{
					items.accept(BlockInit.UNIVERSE_STARGATE_CHEVRON.get());
					
					items.accept(BlockInit.UNIVERSE_STARGATE_BEARING.get());
					items.accept(BlockInit.EXPOSED_UNIVERSE_STARGATE_BEARING.get());
					items.accept(BlockInit.WEATHERED_UNIVERSE_STARGATE_BEARING.get());
					items.accept(BlockInit.OXIDIZED_UNIVERSE_STARGATE_BEARING.get());
					items.accept(BlockInit.WAXED_UNIVERSE_STARGATE_BEARING.get());
					items.accept(BlockInit.WAXED_EXPOSED_UNIVERSE_STARGATE_BEARING.get());
					items.accept(BlockInit.WAXED_WEATHERED_UNIVERSE_STARGATE_BEARING.get());
					items.accept(BlockInit.WAXED_OXIDIZED_UNIVERSE_STARGATE_BEARING.get());
					
					items.accept(AncientTransportRingsBlock.transportRingsItemSetup(parameters.holders()));
					items.accept(GoauldTransportRingsBlock.transportRingsItemSetup(parameters.holders()));
					items.accept(GoauldRingPanelBlock.ringPanelItemSetup(parameters.holders()));
					
					items.accept(BlockInit.ARCHEOLOGY_TABLE.get());
					items.accept(BlockInit.GOLDEN_IDOL.get());
					
					items.accept(BlockInit.SANDSTONE_HIEROGLYPHS.get());
					items.accept(BlockInit.SANDSTONE_SWITCH.get());
					items.accept(BlockInit.SANDSTONE_WITH_LAPIS.get());
					items.accept(BlockInit.SANDSTONE_WITH_GOLD.get());
					items.accept(BlockInit.SANDSTONE_SYMBOL.get());
					items.accept(SymbolBlock.localPointOfOrigin(BlockEntityInit.SANDSTONE_SYMBOL.get(), BlockInit.SANDSTONE_SYMBOL.get()), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
					items.accept(SymbolBlock.randomPointOfOrigin(BlockEntityInit.SANDSTONE_SYMBOL.get(), BlockInit.SANDSTONE_SYMBOL.get()), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
					items.accept(BlockInit.SANDSTONE_CARTOUCHE.get());
					items.accept(CartoucheBlock.localAddressSetup(BlockEntityInit.SANDSTONE_CARTOUCHE.get(), BlockInit.SANDSTONE_CARTOUCHE.get(), Address.Type.ADDRESS_7_CHEVRON), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
					items.accept(CartoucheBlock.localAddressSetup(BlockEntityInit.SANDSTONE_CARTOUCHE.get(), BlockInit.SANDSTONE_CARTOUCHE.get(), Address.Type.ADDRESS_8_CHEVRON), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
					items.accept(CartoucheBlock.localAddressSetup(BlockEntityInit.SANDSTONE_CARTOUCHE.get(), BlockInit.SANDSTONE_CARTOUCHE.get(), Address.Type.ADDRESS_9_CHEVRON), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
					
					items.accept(BlockInit.RED_SANDSTONE_GLYPHS.get());
					items.accept(BlockInit.RED_SANDSTONE_SWITCH.get());
					items.accept(BlockInit.RED_SANDSTONE_WITH_LAPIS.get());
					items.accept(BlockInit.RED_SANDSTONE_WITH_GOLD.get());
					items.accept(BlockInit.RED_SANDSTONE_SYMBOL.get());
					items.accept(SymbolBlock.localPointOfOrigin(BlockEntityInit.RED_SANDSTONE_SYMBOL.get(), BlockInit.RED_SANDSTONE_SYMBOL.get()), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
					items.accept(SymbolBlock.randomPointOfOrigin(BlockEntityInit.RED_SANDSTONE_SYMBOL.get(), BlockInit.RED_SANDSTONE_SYMBOL.get()), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
					items.accept(BlockInit.RED_SANDSTONE_CARTOUCHE.get());
					items.accept(CartoucheBlock.localAddressSetup(BlockEntityInit.RED_SANDSTONE_CARTOUCHE.get(), BlockInit.RED_SANDSTONE_CARTOUCHE.get(), Address.Type.ADDRESS_7_CHEVRON), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
					items.accept(CartoucheBlock.localAddressSetup(BlockEntityInit.RED_SANDSTONE_CARTOUCHE.get(), BlockInit.RED_SANDSTONE_CARTOUCHE.get(), Address.Type.ADDRESS_8_CHEVRON), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
					items.accept(CartoucheBlock.localAddressSetup(BlockEntityInit.RED_SANDSTONE_CARTOUCHE.get(), BlockInit.RED_SANDSTONE_CARTOUCHE.get(), Address.Type.ADDRESS_9_CHEVRON), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
					
					items.accept(BlockInit.STONE_SYMBOL.get());
					items.accept(SymbolBlock.localPointOfOrigin(BlockEntityInit.STONE_SYMBOL.get(), BlockInit.STONE_SYMBOL.get()), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
					items.accept(SymbolBlock.randomPointOfOrigin(BlockEntityInit.STONE_SYMBOL.get(), BlockInit.STONE_SYMBOL.get()), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
					items.accept(BlockInit.STONE_CARTOUCHE.get());
					items.accept(CartoucheBlock.localAddressSetup(BlockEntityInit.STONE_CARTOUCHE.get(), BlockInit.STONE_CARTOUCHE.get(), Address.Type.ADDRESS_7_CHEVRON), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
					items.accept(CartoucheBlock.localAddressSetup(BlockEntityInit.STONE_CARTOUCHE.get(), BlockInit.STONE_CARTOUCHE.get(), Address.Type.ADDRESS_8_CHEVRON), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
					items.accept(CartoucheBlock.localAddressSetup(BlockEntityInit.STONE_CARTOUCHE.get(), BlockInit.STONE_CARTOUCHE.get(), Address.Type.ADDRESS_9_CHEVRON), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
					
					items.accept(BlockInit.FIRE_PIT.get());
					
					items.accept(BlockInit.NAQUADAH_LIQUIDIZER.get());
					items.accept(BlockInit.HEAVY_NAQUADAH_LIQUIDIZER.get());
					
					items.accept(BlockInit.CRYSTALLIZER.get());
					items.accept(BlockInit.ADVANCED_CRYSTALLIZER.get());
					
					items.accept(BlockInit.NAQUADAH_REACTOR.get());
					items.accept(BlockInit.NAQUADAH_GENERATOR_MARK_I.get());
					items.accept(BlockInit.NAQUADAH_GENERATOR_MARK_II.get());
					
					items.accept(BlockInit.BASIC_INTERFACE.get());
					items.accept(BlockInit.CRYSTAL_INTERFACE.get());
					items.accept(BlockInit.ADVANCED_CRYSTAL_INTERFACE.get());
					
					items.accept(BlockInit.TRANSCEIVER.get());
					
					items.accept(BlockInit.ANCIENT_GENE_DETECTOR.get());
					
					items.accept(BlockInit.ZPM_HOLDER.get());
					items.accept(BlockInit.ZPM_PLUG.get());
					items.accept(BlockInit.ZPM_PORT.get());
					items.accept(BlockInit.ZPM_HUB.get());
					
					items.accept(BlockInit.NAQUADAH_WIRE.get());
					items.accept(BlockInit.SMALL_NAQUADAH_CABLE.get());
					items.accept(BlockInit.MEDIUM_NAQUADAH_CABLE.get());
					items.accept(BlockInit.LARGE_NAQUADAH_CABLE.get());
					
					//items.accept(BlockInit.LARGE_NAQUADAH_BATTERY.get());
					
					items.accept(BlockInit.SULFUR_SAND.get());
					items.accept(BlockInit.BUDDING_UNITY.get());
					items.accept(BlockInit.SMALL_UNITY_BUD.get());
					items.accept(BlockInit.MEDIUM_UNITY_BUD.get());
					items.accept(BlockInit.LARGE_UNITY_BUD.get());
					items.accept(BlockInit.UNITY_CLUSTER.get());
					
					items.accept(BlockInit.NAQUADAH_ORE.get());
					items.accept(BlockInit.DEEPSLATE_NAQUADAH_ORE.get());
					items.accept(BlockInit.NETHER_NAQUADAH_ORE.get());
					items.accept(BlockInit.NAQUADRIA_ORE.get());
					items.accept(BlockInit.DEEPSLATE_NAQUADRIA_ORE.get());
					items.accept(BlockInit.NETHER_NAQUADRIA_ORE.get());
					items.accept(BlockInit.TRINIUM_ORE.get());
					items.accept(BlockInit.DEEPSLATE_TRINIUM_ORE.get());
					items.accept(BlockInit.NETHER_TRINIUM_ORE.get());
					
					items.accept(BlockInit.RAW_NAQUADAH_BLOCK.get());
					items.accept(BlockInit.PURE_NAQUADAH_BLOCK.get());
					items.accept(BlockInit.RAW_NAQUADRIA_BLOCK.get());
					items.accept(BlockInit.RAW_TRINIUM_BLOCK.get());
					
					// Naquadah-Iron Blocks
					items.accept(BlockInit.NAQUADAH_BLOCK.get());
					items.accept(BlockInit.NAQUADAH_STAIRS.get());
					items.accept(BlockInit.NAQUADAH_SLAB.get());
					items.accept(BlockInit.CUT_NAQUADAH_BLOCK.get());
					items.accept(BlockInit.CUT_NAQUADAH_STAIRS.get());
					items.accept(BlockInit.CUT_NAQUADAH_SLAB.get());
					items.accept(BlockInit.NAQUADAH_PILLAR.get());
					items.accept(BlockInit.POLISHED_NAQUADAH_BLOCK.get());
					items.accept(BlockInit.POLISHED_NAQUADAH_STAIRS.get());
					items.accept(BlockInit.POLISHED_NAQUADAH_SLAB.get());
					items.accept(BlockInit.CHISELED_NAQUADAH_BLOCK.get());
					items.accept(BlockInit.SMOOTH_NAQUADAH_BLOCK.get());
					items.accept(BlockInit.SMOOTH_NAQUADAH_STAIRS.get());
					items.accept(BlockInit.SMOOTH_NAQUADAH_SLAB.get());
					
					// Naquadah-Copper Blocks
					items.accept(BlockInit.NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.NAQUADAH_COPPER_SLAB.get());
					items.accept(BlockInit.EXPOSED_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.EXPOSED_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.EXPOSED_NAQUADAH_COPPER_SLAB.get());
					items.accept(BlockInit.WEATHERED_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.WEATHERED_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.WEATHERED_NAQUADAH_COPPER_SLAB.get());
					items.accept(BlockInit.OXIDIZED_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.OXIDIZED_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.OXIDIZED_NAQUADAH_COPPER_SLAB.get());
					
					items.accept(BlockInit.CUT_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.CUT_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.CUT_NAQUADAH_COPPER_SLAB.get());
					items.accept(BlockInit.EXPOSED_CUT_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.EXPOSED_CUT_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.EXPOSED_CUT_NAQUADAH_COPPER_SLAB.get());
					items.accept(BlockInit.WEATHERED_CUT_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.WEATHERED_CUT_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.WEATHERED_CUT_NAQUADAH_COPPER_SLAB.get());
					items.accept(BlockInit.OXIDIZED_CUT_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.OXIDIZED_CUT_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.OXIDIZED_CUT_NAQUADAH_COPPER_SLAB.get());
					
					items.accept(BlockInit.NAQUADAH_COPPER_PILLAR.get());
					items.accept(BlockInit.EXPOSED_NAQUADAH_COPPER_PILLAR.get());
					items.accept(BlockInit.WEATHERED_NAQUADAH_COPPER_PILLAR.get());
					items.accept(BlockInit.OXIDIZED_NAQUADAH_COPPER_PILLAR.get());
					
					items.accept(BlockInit.POLISHED_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.POLISHED_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.POLISHED_NAQUADAH_COPPER_SLAB.get());
					items.accept(BlockInit.NAQUADAH_COPPER_LAMP.get());
					items.accept(BlockInit.EXPOSED_POLISHED_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.EXPOSED_POLISHED_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.EXPOSED_POLISHED_NAQUADAH_COPPER_SLAB.get());
					items.accept(BlockInit.EXPOSED_NAQUADAH_COPPER_LAMP.get());
					items.accept(BlockInit.WEATHERED_POLISHED_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.WEATHERED_POLISHED_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.WEATHERED_POLISHED_NAQUADAH_COPPER_SLAB.get());
					items.accept(BlockInit.WEATHERED_NAQUADAH_COPPER_LAMP.get());
					items.accept(BlockInit.OXIDIZED_POLISHED_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.OXIDIZED_POLISHED_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.OXIDIZED_POLISHED_NAQUADAH_COPPER_SLAB.get());
					items.accept(BlockInit.OXIDIZED_NAQUADAH_COPPER_LAMP.get());
					
					items.accept(BlockInit.CHISELED_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.EXPOSED_CHISELED_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.WEATHERED_CHISELED_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.OXIDIZED_CHISELED_NAQUADAH_COPPER_BLOCK.get());
					
					items.accept(BlockInit.SMOOTH_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.SMOOTH_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.SMOOTH_NAQUADAH_COPPER_SLAB.get());
					items.accept(BlockInit.EXPOSED_SMOOTH_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.EXPOSED_SMOOTH_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.EXPOSED_SMOOTH_NAQUADAH_COPPER_SLAB.get());
					items.accept(BlockInit.WEATHERED_SMOOTH_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.WEATHERED_SMOOTH_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.WEATHERED_SMOOTH_NAQUADAH_COPPER_SLAB.get());
					items.accept(BlockInit.OXIDIZED_SMOOTH_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.OXIDIZED_SMOOTH_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.OXIDIZED_SMOOTH_NAQUADAH_COPPER_SLAB.get());
					
					items.accept(BlockInit.WAXED_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.WAXED_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.WAXED_NAQUADAH_COPPER_SLAB.get());
					items.accept(BlockInit.WAXED_EXPOSED_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.WAXED_EXPOSED_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.WAXED_EXPOSED_NAQUADAH_COPPER_SLAB.get());
					items.accept(BlockInit.WAXED_WEATHERED_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.WAXED_WEATHERED_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.WAXED_WEATHERED_NAQUADAH_COPPER_SLAB.get());
					items.accept(BlockInit.WAXED_OXIDIZED_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.WAXED_OXIDIZED_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.WAXED_OXIDIZED_NAQUADAH_COPPER_SLAB.get());
					
					items.accept(BlockInit.WAXED_CUT_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.WAXED_CUT_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.WAXED_CUT_NAQUADAH_COPPER_SLAB.get());
					items.accept(BlockInit.WAXED_EXPOSED_CUT_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.WAXED_EXPOSED_CUT_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.WAXED_EXPOSED_CUT_NAQUADAH_COPPER_SLAB.get());
					items.accept(BlockInit.WAXED_WEATHERED_CUT_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.WAXED_WEATHERED_CUT_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.WAXED_WEATHERED_CUT_NAQUADAH_COPPER_SLAB.get());
					items.accept(BlockInit.WAXED_OXIDIZED_CUT_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.WAXED_OXIDIZED_CUT_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.WAXED_OXIDIZED_CUT_NAQUADAH_COPPER_SLAB.get());
					
					items.accept(BlockInit.WAXED_NAQUADAH_COPPER_PILLAR.get());
					items.accept(BlockInit.WAXED_EXPOSED_NAQUADAH_COPPER_PILLAR.get());
					items.accept(BlockInit.WAXED_WEATHERED_NAQUADAH_COPPER_PILLAR.get());
					items.accept(BlockInit.WAXED_OXIDIZED_NAQUADAH_COPPER_PILLAR.get());
					
					items.accept(BlockInit.WAXED_POLISHED_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.WAXED_POLISHED_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.WAXED_POLISHED_NAQUADAH_COPPER_SLAB.get());
					items.accept(BlockInit.WAXED_NAQUADAH_COPPER_LAMP.get());
					items.accept(BlockInit.WAXED_EXPOSED_POLISHED_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.WAXED_EXPOSED_POLISHED_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.WAXED_EXPOSED_POLISHED_NAQUADAH_COPPER_SLAB.get());
					items.accept(BlockInit.WAXED_EXPOSED_NAQUADAH_COPPER_LAMP.get());
					items.accept(BlockInit.WAXED_WEATHERED_POLISHED_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.WAXED_WEATHERED_POLISHED_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.WAXED_WEATHERED_POLISHED_NAQUADAH_COPPER_SLAB.get());
					items.accept(BlockInit.WAXED_WEATHERED_NAQUADAH_COPPER_LAMP.get());
					items.accept(BlockInit.WAXED_OXIDIZED_POLISHED_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.WAXED_OXIDIZED_POLISHED_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.WAXED_OXIDIZED_POLISHED_NAQUADAH_COPPER_SLAB.get());
					items.accept(BlockInit.WAXED_OXIDIZED_NAQUADAH_COPPER_LAMP.get());
					
					items.accept(BlockInit.WAXED_CHISELED_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.WAXED_EXPOSED_CHISELED_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.WAXED_WEATHERED_CHISELED_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.WAXED_OXIDIZED_CHISELED_NAQUADAH_COPPER_BLOCK.get());
					
					items.accept(BlockInit.WAXED_SMOOTH_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.WAXED_SMOOTH_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.WAXED_SMOOTH_NAQUADAH_COPPER_SLAB.get());
					items.accept(BlockInit.WAXED_EXPOSED_SMOOTH_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.WAXED_EXPOSED_SMOOTH_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.WAXED_EXPOSED_SMOOTH_NAQUADAH_COPPER_SLAB.get());
					items.accept(BlockInit.WAXED_WEATHERED_SMOOTH_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.WAXED_WEATHERED_SMOOTH_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.WAXED_WEATHERED_SMOOTH_NAQUADAH_COPPER_SLAB.get());
					items.accept(BlockInit.WAXED_OXIDIZED_SMOOTH_NAQUADAH_COPPER_BLOCK.get());
					items.accept(BlockInit.WAXED_OXIDIZED_SMOOTH_NAQUADAH_COPPER_STAIRS.get());
					items.accept(BlockInit.WAXED_OXIDIZED_SMOOTH_NAQUADAH_COPPER_SLAB.get());
					
					// Naquadah-Iron Blocks
					items.accept(BlockInit.NAQUADAH_IRON_BLOCK.get());
					items.accept(BlockInit.NAQUADAH_IRON_STAIRS.get());
					items.accept(BlockInit.NAQUADAH_IRON_SLAB.get());
					items.accept(BlockInit.CUT_NAQUADAH_IRON_BLOCK.get());
					items.accept(BlockInit.CUT_NAQUADAH_IRON_STAIRS.get());
					items.accept(BlockInit.CUT_NAQUADAH_IRON_SLAB.get());
					items.accept(BlockInit.NAQUADAH_IRON_PILLAR.get());
					items.accept(BlockInit.POLISHED_NAQUADAH_IRON_BLOCK.get());
					items.accept(BlockInit.POLISHED_NAQUADAH_IRON_STAIRS.get());
					items.accept(BlockInit.POLISHED_NAQUADAH_IRON_SLAB.get());
					items.accept(BlockInit.CHISELED_NAQUADAH_IRON_BLOCK.get());
					items.accept(BlockInit.SMOOTH_NAQUADAH_IRON_BLOCK.get());
					items.accept(BlockInit.SMOOTH_NAQUADAH_IRON_STAIRS.get());
					items.accept(BlockInit.SMOOTH_NAQUADAH_IRON_SLAB.get());
					
					items.accept(BlockInit.TRINIUM_BLOCK.get());
					items.accept(BlockInit.TRINIUM_STAIRS.get());
					items.accept(BlockInit.TRINIUM_SLAB.get());
					items.accept(BlockInit.CUT_TRINIUM_BLOCK.get());
					items.accept(BlockInit.CUT_TRINIUM_STAIRS.get());
					items.accept(BlockInit.CUT_TRINIUM_SLAB.get());
					items.accept(BlockInit.TRINIUM_PILLAR.get());
					items.accept(BlockInit.POLISHED_TRINIUM_BLOCK.get());
					items.accept(BlockInit.POLISHED_TRINIUM_STAIRS.get());
					items.accept(BlockInit.POLISHED_TRINIUM_SLAB.get());
					items.accept(BlockInit.CHISELED_TRINIUM_BLOCK.get());
					items.accept(BlockInit.SMOOTH_TRINIUM_BLOCK.get());
					items.accept(BlockInit.SMOOTH_TRINIUM_STAIRS.get());
					items.accept(BlockInit.SMOOTH_TRINIUM_SLAB.get());
				}).build());
	
	@SubscribeEvent
	public static void addCreative(final BuildCreativeModeTabContentsEvent event)
	{
		if(event.getTabKey() == CreativeModeTabs.OP_BLOCKS && event.hasPermissions())
			getHiddenItems().forEach(itemStack -> event.accept(itemStack, CreativeModeTab.TabVisibility.PARENT_TAB_ONLY));
	}
	
	private static List<ItemStack> hiddenItems = null;
	
	public static List<ItemStack> getHiddenItems()
	{
		if(hiddenItems == null)
		{
			hiddenItems = new ArrayList<>();
			
			hiddenItems.add(InventoryUtil.generationStep(BlockEntityInit.UNIVERSE_STARGATE.get(), new ItemStack(BlockInit.UNIVERSE_STARGATE.get()), StructureGenEntity.Step.SETUP));
			hiddenItems.add(UniverseDHDBlock.generatedDHD());
			hiddenItems.add(InventoryUtil.generationStep(BlockEntityInit.MILKY_WAY_STARGATE.get(), new ItemStack(BlockInit.MILKY_WAY_STARGATE.get()), StructureGenEntity.Step.SETUP));
			hiddenItems.add(MilkyWayDHDBlock.generatedDHD());
			hiddenItems.add(InventoryUtil.generationStep(BlockEntityInit.PEGASUS_STARGATE.get(), new ItemStack(BlockInit.PEGASUS_STARGATE.get()), StructureGenEntity.Step.SETUP));
			hiddenItems.add(PegasusDHDBlock.generatedDHD());
			hiddenItems.add(InventoryUtil.generationStep(BlockEntityInit.CLASSIC_STARGATE.get(), new ItemStack(BlockInit.CLASSIC_STARGATE.get()), StructureGenEntity.Step.SETUP));
			hiddenItems.add(ClassicDHDBlock.generatedDHD());
			hiddenItems.add(InventoryUtil.generationStep(BlockEntityInit.TOLLAN_STARGATE.get(), new ItemStack(BlockInit.TOLLAN_STARGATE.get()), StructureGenEntity.Step.SETUP));
			hiddenItems.add(InventoryUtil.generationStep(BlockEntityInit.ANDROMEDA_STARGATE.get(), new ItemStack(BlockInit.ANDROMEDA_STARGATE.get()), StructureGenEntity.Step.SETUP));
			hiddenItems.add(AndromedaDHDBlock.generatedDHD());
			
			hiddenItems.add(InventoryUtil.generationStep(BlockEntityInit.ANCIENT_TRANSPORT_RINGS.get(), new ItemStack(BlockInit.ANCIENT_TRANSPORT_RINGS.get()), StructureGenEntity.Step.SETUP));
			hiddenItems.add(InventoryUtil.generationStep(BlockEntityInit.GOAULD_TRANSPORT_RINGS.get(), new ItemStack(BlockInit.GOAULD_TRANSPORT_RINGS.get()), StructureGenEntity.Step.SETUP));
			hiddenItems.add(InventoryUtil.generationStep(BlockEntityInit.GOAULD_RING_PANEL.get(), new ItemStack(BlockInit.GOAULD_RING_PANEL.get()), StructureGenEntity.Step.SETUP));
		}
		
		return hiddenItems;
	}
	
	public static void register(IEventBus eventBus)
	{
		CREATIVE_MODE_TABS.register(eventBus);
	}
}
