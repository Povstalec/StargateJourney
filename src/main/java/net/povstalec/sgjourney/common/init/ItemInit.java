package net.povstalec.sgjourney.common.init;

import com.google.common.collect.Sets;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.povstalec.sgjourney.StargateJourney;
import net.povstalec.sgjourney.common.config.CommonIrisConfig;
import net.povstalec.sgjourney.common.items.*;
import net.povstalec.sgjourney.common.items.armor.FalconArmorItem;
import net.povstalec.sgjourney.common.items.armor.JackalArmorItem;
import net.povstalec.sgjourney.common.items.armor.PersonalShieldItem;
import net.povstalec.sgjourney.common.items.crystals.*;
import net.povstalec.sgjourney.common.items.energy_cores.FusionCoreItem;
import net.povstalec.sgjourney.common.items.energy_cores.NaquadahGeneratorCoreItem;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ItemInit
{
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(StargateJourney.MODID);
	
	// Materials
	public static final DeferredItem<Item> RAW_NAQUADAH = ITEMS.register("raw_naquadah",
			() -> new Item(new Item.Properties().fireResistant()));
	public static final DeferredItem<Item> NAQUADAH_INGOT = ITEMS.register("naquadah_ingot",
			() -> new Item(new Item.Properties().fireResistant()));
	public static final DeferredItem<Item> NAQUADAH_NUGGET = ITEMS.register("naquadah_nugget",
			() -> new Item(new Item.Properties().fireResistant()));
	public static final DeferredItem<Item> NAQUADAH_COPPER_MIXTURE = ITEMS.register("naquadah_copper_mixture",
			() -> new Item(new Item.Properties().fireResistant()));
	public static final DeferredItem<Item> NAQUADAH_COPPER_ALLOY = ITEMS.register("naquadah_copper_alloy",
			() -> new Item(new Item.Properties().fireResistant()));
	public static final DeferredItem<Item> NAQUADAH_COPPER_NUGGET = ITEMS.register("naquadah_copper_nugget",
			() -> new Item(new Item.Properties().fireResistant()));
	public static final DeferredItem<Item> NAQUADAH_IRON_MIXTURE = ITEMS.register("naquadah_iron_mixture",
			() -> new Item(new Item.Properties().fireResistant()));
	public static final DeferredItem<Item> NAQUADAH_IRON_ALLOY = ITEMS.register("naquadah_iron_alloy",
			() -> new Item(new Item.Properties().fireResistant()));
	public static final DeferredItem<Item> NAQUADAH_IRON_NUGGET = ITEMS.register("naquadah_iron_nugget",
			() -> new Item(new Item.Properties().fireResistant()));
	public static final DeferredItem<Item> REFINED_NAQUADAH = ITEMS.register("refined_naquadah",
			() -> new Item(new Item.Properties().fireResistant()));
	//TODO Enriched Naquadah
	public static final DeferredItem<Item> PURE_NAQUADAH = ITEMS.register("pure_naquadah",
			() -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(16).fireResistant()));
	public static final DeferredItem<Item> NAQUADAH = ITEMS.register("naquadah",
			() -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(16).fireResistant()));
	
	
	public static final DeferredItem<Item> RAW_NAQUADRIA = ITEMS.register("raw_naquadria",
			() -> new Item(new Item.Properties().fireResistant()));
	
	public static final DeferredItem<Item> RAW_TRINIUM = ITEMS.register("raw_trinium",
			() -> new Item(new Item.Properties()));
	public static final DeferredItem<Item> TRINIUM_INGOT = ITEMS.register("trinium_ingot",
			() -> new Item(new Item.Properties()));
	public static final DeferredItem<Item> TRINIUM_NUGGET = ITEMS.register("trinium_nugget",
			() -> new Item(new Item.Properties()));
	//TODO Refined Trinium
	
	// Crafting Items
	public static final DeferredItem<Item> NAQUADAH_ROD = ITEMS.register("naquadah_rod",
			() -> new Item(new Item.Properties().fireResistant()));
	public static final DeferredItem<Item> NAQUADAH_IRON_ROD = ITEMS.register("naquadah_iron_rod",
			() -> new Item(new Item.Properties().fireResistant()));
	public static final DeferredItem<Item> NAQUADAH_COPPER_ROD = ITEMS.register("naquadah_copper_rod",
			() -> new Item(new Item.Properties().fireResistant()));
	public static final DeferredItem<Item> TRINIUM_ROD = ITEMS.register("trinium_rod",
			() -> new Item(new Item.Properties()));
	
	public static final DeferredItem<Item> REACTION_CHAMBER = ITEMS.register("reaction_chamber",
			() -> new Item(new Item.Properties().fireResistant()));
	public static final DeferredItem<Item> PLASMA_CONVERTER = ITEMS.register("plasma_converter",
			() -> new Item(new Item.Properties().fireResistant()));
	public static final DeferredItem<Item> MATTER_PROJECTOR = ITEMS.register("matter_projector",
			() -> new Item(new Item.Properties().fireResistant().rarity(Rarity.UNCOMMON)));
	
	public static final DeferredItem<Item> ANCIENT_TRANSPORT_RING = ITEMS.register("ancient_transport_ring",
			() -> new Item(new Item.Properties().rarity(Rarity.RARE).fireResistant()));
	public static final DeferredItem<Item> GOAULD_TRANSPORT_RING = ITEMS.register("goauld_transport_ring",
			() -> new Item(new Item.Properties().rarity(Rarity.RARE).fireResistant()));
	
	public static final DeferredItem<Item> UNITY_SHARD = ITEMS.register("unity_shard",
			() -> new Item(new Item.Properties()));

	public static final DeferredItem<Item> CRYSTAL_BASE = ITEMS.register("crystal_base",
			() -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(16)));
	public static final DeferredItem<Item> ADVANCED_CRYSTAL_BASE = ITEMS.register("advanced_crystal_base",
			() -> new Item(new Item.Properties().rarity(Rarity.RARE).stacksTo(16)));
	
	// Food
	public static final DeferredItem<Item> GOAULD_BURGER = ITEMS.register("goauld_burger",
			() -> new Item(new Item.Properties().food(FoodInit.GOAULD_BURGER)));
	public static final DeferredItem<Item> JAFFA_CAKE = ITEMS.register("jaffa_cake",
			() -> new Item(new Item.Properties().food(FoodInit.JAFFA_CAKE)));
	
	// Useful Items
	public static final DeferredItem<Item> SCHRODINGERS_MAP = ITEMS.register("schrodingers_map",
		() -> new SchrodingersMapItem(new Item.Properties().stacksTo(1)));
	
	public static final DeferredItem<Item> CHARCOAL_STICK = ITEMS.register("charcoal_stick",
		() -> new CharcoalStickItem(new Item.Properties().stacksTo(1)));
	public static final DeferredItem<Item> SYMBOL_PAPER = ITEMS.register("symbol_paper",
		() -> new SymbolPaperItem(new Item.Properties().stacksTo(1)));
	
	public static final DeferredItem<Item> LIQUID_NAQUADAH_BUCKET = ITEMS.register("liquid_naquadah_bucket",
			() -> new BucketItem(FluidInit.LIQUID_NAQUADAH_SOURCE.get(), new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));
	public static final DeferredItem<Item> HEAVY_LIQUID_NAQUADAH_BUCKET = ITEMS.register("heavy_liquid_naquadah_bucket",
			() -> new BucketItem(FluidInit.HEAVY_LIQUID_NAQUADAH_SOURCE.get(), new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));
	
	public static final DeferredItem<VialItem> VIAL = ITEMS.register("vial",
			() -> new VialItem(new Item.Properties().stacksTo(1)));
	
	public static final DeferredItem<Item> GOAULD_RING_REMOTE = ITEMS.register("goauld_ring_remote",
			() -> new RingRemoteItem(new RingRemoteItem.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
	public static final DeferredItem<Item> KARA_KESH = ITEMS.register("kara_kesh",
			() -> new KaraKeshItem(new KaraKeshItem.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
	
	public static final DeferredItem<Item> JAFFA_STAFF_HEAD = ITEMS.register("jaffa_staff_head",
			() -> new Item(new Item.Properties().stacksTo(1)));
	
	public static final DeferredItem<Item> MATOK = ITEMS.register("matok",
			() -> new StaffWeaponItem(new StaffWeaponItem.Properties().stacksTo(1)));
	
	public static final DeferredItem<Item> PDA = ITEMS.register("pda",
			() -> new PDAItem(new PDAItem.Properties().stacksTo(1).rarity(Rarity.RARE).fireResistant()));
	
	/*public static final DeferredItem<Item> UNIVERSE_DIALER = ITEMS.register("universe_dialer",
			() -> new DialerItem(new PDAItem.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));*/
	
	/*public static final DeferredItem<Item> LIQUID_NAQUADAH_REACTOR_CORE = ITEMS.register("liquid_naquadah_reactor_core",
			() -> new LiquidNaquadahReactorCoreItem(new LiquidNaquadahReactorCoreItem.Properties().stacksTo(1)));*/
	public static final DeferredItem<Item> NAQUADAH_GENERATOR_CORE = ITEMS.register("naquadah_generator_core",
			() -> new NaquadahGeneratorCoreItem(new NaquadahGeneratorCoreItem.Properties().stacksTo(1)));
	public static final DeferredItem<Item> FUSION_CORE = ITEMS.register("fusion_core",
			() -> new FusionCoreItem(new FusionCoreItem.Properties().stacksTo(1).rarity(Rarity.EPIC)));
	
	public static final DeferredItem<Item> ZPM = ITEMS.register("zero_point_module",
			() -> new ZeroPointModule(new ZeroPointModule.Properties().stacksTo(1).rarity(Rarity.EPIC)));
	
	public static final DeferredItem<Item> SYRINGE = ITEMS.register("syringe",
			() -> new SyringeItem(new SyringeItem.Properties().stacksTo(1)));
	
	public static final DeferredItem<ArcheologistNotebook> ARCHEOLOGIST_NOTEBOOK = ITEMS.register("archeologist_notebook",
			() -> new ArcheologistNotebook(new Item.Properties().stacksTo(1)));
	
	// Crystals
	public static final DeferredItem<Item> CRYSTAL_ADAPTER = ITEMS.register("crystal_adapter",
			() -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(16)));
	public static final DeferredItem<ControlCrystalItem> CONTROL_CRYSTAL = ITEMS.register("control_crystal",
			() -> new ControlCrystalItem(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(16)));
	public static final DeferredItem<ControlCrystalItem> LARGE_CONTROL_CRYSTAL = ITEMS.register("large_control_crystal",
			() -> new ControlCrystalItem.Large(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(16)));
	public static final DeferredItem<MemoryCrystalItem> MEMORY_CRYSTAL = ITEMS.register("memory_crystal",
			() -> new MemoryCrystalItem(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(16)));
	public static final DeferredItem<MaterializationCrystalItem> MATERIALIZATION_CRYSTAL = ITEMS.register("materialization_crystal",
			() -> new MaterializationCrystalItem(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(16)));
	public static final DeferredItem<EnergyCrystalItem> ENERGY_CRYSTAL = ITEMS.register("energy_crystal",
			() -> new EnergyCrystalItem(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(16)));
	public static final DeferredItem<TransferCrystalItem> TRANSFER_CRYSTAL = ITEMS.register("transfer_crystal",
			() -> new TransferCrystalItem(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(16)));
	public static final DeferredItem<CommunicationCrystalItem> COMMUNICATION_CRYSTAL = ITEMS.register("communication_crystal",
			() -> new CommunicationCrystalItem(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(16)));
	
	public static final DeferredItem<Item> ADVANCED_CRYSTAL_ADAPTER = ITEMS.register("advanced_crystal_adapter",
			() -> new Item(new Item.Properties().rarity(Rarity.RARE).stacksTo(16)));
	public static final DeferredItem<ControlCrystalItem> ADVANCED_CONTROL_CRYSTAL = ITEMS.register("advanced_control_crystal",
			() -> new ControlCrystalItem.Advanced(new Item.Properties().rarity(Rarity.RARE).stacksTo(16)));
	public static final DeferredItem<MemoryCrystalItem> ADVANCED_MEMORY_CRYSTAL = ITEMS.register("advanced_memory_crystal",
			() -> new MemoryCrystalItem.Advanced(new Item.Properties().rarity(Rarity.RARE).stacksTo(16)));
	public static final DeferredItem<MaterializationCrystalItem> ADVANCED_MATERIALIZATION_CRYSTAL = ITEMS.register("advanced_materialization_crystal",
			() -> new MaterializationCrystalItem.Advanced(new Item.Properties().rarity(Rarity.RARE).stacksTo(16)));
	public static final DeferredItem<EnergyCrystalItem> ADVANCED_ENERGY_CRYSTAL = ITEMS.register("advanced_energy_crystal",
			() -> new EnergyCrystalItem.Advanced(new Item.Properties().rarity(Rarity.RARE).stacksTo(16)));
	public static final DeferredItem<TransferCrystalItem> ADVANCED_TRANSFER_CRYSTAL = ITEMS.register("advanced_transfer_crystal",
			() -> new TransferCrystalItem.Advanced(new Item.Properties().rarity(Rarity.RARE).stacksTo(16)));
	public static final DeferredItem<CommunicationCrystalItem> ADVANCED_COMMUNICATION_CRYSTAL = ITEMS.register("advanced_communication_crystal",
			() -> new CommunicationCrystalItem.Advanced(new Item.Properties().rarity(Rarity.RARE).stacksTo(16)));

	public static final DeferredItem<StargateUpgradeItem> STARGATE_UPGRADE_CRYSTAL = ITEMS.register("stargate_upgrade_crystal",
			() -> new StargateUpgradeItem(new Item.Properties().rarity(Rarity.RARE).stacksTo(16)));
	public static final DeferredItem<StargateVariantItem> STARGATE_VARIANT_CRYSTAL = ITEMS.register("stargate_variant_crystal",
			() -> new StargateVariantItem(new Item.Properties().rarity(Rarity.RARE).stacksTo(16)));
	
	// Tools
	public static final DeferredItem<GraverItem> WOODEN_GRAVER = ITEMS.register("wooden_graver",
		() -> new GraverItem(Tiers.WOOD, new Item.Properties()));
	public static final DeferredItem<GraverItem> STONE_GRAVER = ITEMS.register("stone_graver",
		() -> new GraverItem(Tiers.STONE, new Item.Properties()));
	//TODO COPPER_GRAVER
	public static final DeferredItem<GraverItem> IRON_GRAVER = ITEMS.register("iron_graver",
		() -> new GraverItem(Tiers.IRON, new Item.Properties()));
	public static final DeferredItem<GraverItem> GOLDEN_GRAVER = ITEMS.register("golden_graver",
		() -> new GraverItem(Tiers.GOLD, new Item.Properties()));
	public static final DeferredItem<GraverItem> DIAMOND_GRAVER = ITEMS.register("diamond_graver",
		() -> new GraverItem(Tiers.DIAMOND, new Item.Properties()));
	public static final DeferredItem<GraverItem> NETHERITE_GRAVER = ITEMS.register("netherite_graver",
		() -> new GraverItem(Tiers.NETHERITE, new Item.Properties()));
	public static final DeferredItem<GraverItem> NAQUADAH_GRAVER = ITEMS.register("naquadah_graver",
		() -> new GraverItem(ToolMaterialInit.NAQUADAH, new Item.Properties().fireResistant()));
	public static final DeferredItem<GraverItem> TRINIUM_GRAVER = ITEMS.register("trinium_graver",
		() -> new GraverItem(ToolMaterialInit.TRINIUM, new Item.Properties()));
	
	public static final DeferredItem<SwordItem> NAQUADAH_SWORD = ITEMS.register("naquadah_sword",
		() -> new SwordItem(ToolMaterialInit.NAQUADAH, new Item.Properties().fireResistant().attributes(SwordItem.createAttributes(ToolMaterialInit.NAQUADAH, 4, -2.4F))));
	public static final DeferredItem<PickaxeItem> NAQUADAH_PICKAXE = ITEMS.register("naquadah_pickaxe",
		() -> new PickaxeItem(ToolMaterialInit.NAQUADAH, new Item.Properties().fireResistant().attributes(PickaxeItem.createAttributes(ToolMaterialInit.NAQUADAH, 2, -2.8F))));
	public static final DeferredItem<AxeItem> NAQUADAH_AXE = ITEMS.register("naquadah_axe",
		() -> new AxeItem(ToolMaterialInit.NAQUADAH, new Item.Properties().fireResistant().attributes(AxeItem.createAttributes(ToolMaterialInit.NAQUADAH, 6, -3.0F))));
	public static final DeferredItem<ShovelItem> NAQUADAH_SHOVEL = ITEMS.register("naquadah_shovel",
		() -> new ShovelItem(ToolMaterialInit.NAQUADAH, new Item.Properties().fireResistant().attributes(ShovelItem.createAttributes(ToolMaterialInit.NAQUADAH, 2.5F, -3.0F))));
	public static final DeferredItem<HoeItem> NAQUADAH_HOE = ITEMS.register("naquadah_hoe",
		() -> new HoeItem(ToolMaterialInit.NAQUADAH, new Item.Properties().fireResistant().attributes(HoeItem.createAttributes(ToolMaterialInit.NAQUADAH, -2, 0))));
	
	public static final DeferredItem<SwordItem> TRINIUM_SWORD = ITEMS.register("trinium_sword",
			() -> new SwordItem(ToolMaterialInit.TRINIUM, new Item.Properties().attributes(SwordItem.createAttributes(ToolMaterialInit.TRINIUM, 4, -2.4f))));
	public static final DeferredItem<PickaxeItem> TRINIUM_PICKAXE = ITEMS.register("trinium_pickaxe",
			() -> new PickaxeItem(ToolMaterialInit.TRINIUM, new Item.Properties().attributes(PickaxeItem.createAttributes(ToolMaterialInit.TRINIUM, 2, -2.8f))));
	public static final DeferredItem<AxeItem> TRINIUM_AXE = ITEMS.register("trinium_axe",
			() -> new AxeItem(ToolMaterialInit.TRINIUM, new Item.Properties().attributes(AxeItem.createAttributes(ToolMaterialInit.TRINIUM, 6.0f, -3.0f))));
	public static final DeferredItem<ShovelItem> TRINIUM_SHOVEL = ITEMS.register("trinium_shovel",
			() -> new ShovelItem(ToolMaterialInit.TRINIUM, new Item.Properties().attributes(ShovelItem.createAttributes(ToolMaterialInit.TRINIUM, 2.5f, -3.0f))));
	public static final DeferredItem<HoeItem> TRINIUM_HOE = ITEMS.register("trinium_hoe",
			() -> new HoeItem(ToolMaterialInit.TRINIUM, new Item.Properties().attributes(HoeItem.createAttributes(ToolMaterialInit.TRINIUM, -2, 0.0f))));
	
	public static final DeferredItem<Item> TRINIUM_ARROW = ITEMS.register("trinium_arrow",
			() -> new TriniumArrowItem(new Item.Properties()));
	
	// Armor
	public static final DeferredItem<ArmorItem> NAQUADAH_HELMET = ITEMS.register("naquadah_helmet",
			() -> new ArmorItem(ArmorMaterialInit.NAQUADAH, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(42)).fireResistant()));
	public static final DeferredItem<ArmorItem> NAQUADAH_CHESTPLATE = ITEMS.register("naquadah_chestplate",
			() -> new ArmorItem(ArmorMaterialInit.NAQUADAH, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(42)).fireResistant()));
	public static final DeferredItem<ArmorItem> NAQUADAH_LEGGINGS = ITEMS.register("naquadah_leggings",
			() -> new ArmorItem(ArmorMaterialInit.NAQUADAH, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(42)).fireResistant()));
	public static final DeferredItem<ArmorItem> NAQUADAH_BOOTS = ITEMS.register("naquadah_boots",
			() -> new ArmorItem(ArmorMaterialInit.NAQUADAH, ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(42)).fireResistant()));
	
	public static final DeferredItem<ArmorItem> TRINIUM_HELMET = ITEMS.register("trinium_helmet",
			() -> new ArmorItem(ArmorMaterialInit.TRINIUM, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(25))));
	public static final DeferredItem<ArmorItem> TRINIUM_CHESTPLATE = ITEMS.register("trinium_chestplate",
			() -> new ArmorItem(ArmorMaterialInit.TRINIUM, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(25))));
	public static final DeferredItem<ArmorItem> TRINIUM_LEGGINGS = ITEMS.register("trinium_leggings",
			() -> new ArmorItem(ArmorMaterialInit.TRINIUM, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(25))));
	public static final DeferredItem<ArmorItem> TRINIUM_BOOTS = ITEMS.register("trinium_boots",
			() -> new ArmorItem(ArmorMaterialInit.TRINIUM, ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(25))));
	
	public static final DeferredItem<ArmorItem> JAFFA_HELMET = ITEMS.register("jaffa_helmet",
			() -> new ArmorItem(ArmorMaterialInit.JAFFA, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(42)).fireResistant()));
	public static final DeferredItem<ArmorItem> JAFFA_CHESTPLATE = ITEMS.register("jaffa_chestplate",
			() -> new ArmorItem(ArmorMaterialInit.JAFFA, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(42)).fireResistant()));
	public static final DeferredItem<ArmorItem> JAFFA_LEGGINGS = ITEMS.register("jaffa_leggings",
			() -> new ArmorItem(ArmorMaterialInit.JAFFA, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(42)).fireResistant()));
	public static final DeferredItem<ArmorItem> JAFFA_BOOTS = ITEMS.register("jaffa_boots",
			() -> new ArmorItem(ArmorMaterialInit.JAFFA, ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(42)).fireResistant()));
	
	public static final DeferredItem<JackalArmorItem> JACKAL_HELMET = ITEMS.register("jackal_helmet",
			() -> new JackalArmorItem(ArmorMaterialInit.JAFFA, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(42)).fireResistant()));
	public static final DeferredItem<FalconArmorItem> FALCON_HELMET = ITEMS.register("falcon_helmet",
			() -> new FalconArmorItem(ArmorMaterialInit.JAFFA, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(42)).fireResistant()));
	
	public static final DeferredItem<ArmorItem> SYSTEM_LORD_HELMET = ITEMS.register("system_lord_helmet",
			() -> new ArmorItem(ArmorMaterialInit.SYSTEM_LORD, ArmorItem.Type.HELMET, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(42)).fireResistant()));
	public static final DeferredItem<ArmorItem> SYSTEM_LORD_CHESTPLATE = ITEMS.register("system_lord_chestplate",
			() -> new ArmorItem(ArmorMaterialInit.SYSTEM_LORD, ArmorItem.Type.CHESTPLATE, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(42)).fireResistant()));
	public static final DeferredItem<ArmorItem> SYSTEM_LORD_LEGGINGS = ITEMS.register("system_lord_leggings",
			() -> new ArmorItem(ArmorMaterialInit.SYSTEM_LORD, ArmorItem.Type.LEGGINGS, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(42)).fireResistant()));
	public static final DeferredItem<ArmorItem> SYSTEM_LORD_BOOTS = ITEMS.register("system_lord_boots",
			() -> new ArmorItem(ArmorMaterialInit.SYSTEM_LORD, ArmorItem.Type.BOOTS, new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(42)).fireResistant()));
	
	public static final DeferredItem<NaquadahFuelRodItem> NAQUADAH_FUEL_ROD = ITEMS.register("naquadah_fuel_rod",
			() -> new NaquadahFuelRodItem(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1).fireResistant()));
	
	public static final DeferredItem<PowerCellItem> NAQUADAH_POWER_CELL = ITEMS.register("naquadah_power_cell",
			() -> new PowerCellItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
	
	public static final DeferredItem<PersonalShieldItem> PERSONAL_SHIELD_EMITTER = ITEMS.register("personal_shield_emitter",
			() -> new PersonalShieldItem(ArmorMaterialInit.PERSONAL_SHIELD, ArmorItem.Type.CHESTPLATE, new Item.Properties().rarity(Rarity.RARE).stacksTo(1).fireResistant()));
	
	public static final DeferredItem<CallForwardingDevice> CALL_FORWARDING_DEVICE = ITEMS.register("call_forwarding_device",
			() -> new CallForwardingDevice(new Item.Properties().rarity(Rarity.RARE).stacksTo(1).fireResistant()));
	
	public static final DeferredItem<CrystalComputerItem> POCKET_CRYSTAL_COMPUTER = ITEMS.register("pocket_crystal_computer",
			() -> new CrystalComputerItem(new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1)));
	
	public static final DeferredItem<GDOItem> GDO = ITEMS.register("gdo",
			() -> new GDOItem(new Item.Properties().stacksTo(1)));
	
	public static final DeferredItem<AutoDialerItem> AUTO_DIALER = ITEMS.register("auto_dialer",
		() -> new AutoDialerItem(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1).fireResistant()));
	
	/*public static final RegistryObject<DialerItem> ANCIENT_REMOTE = ITEMS.register("ancient_remote",
			() -> new DialerItem(new Item.Properties().stacksTo(1)));*/
	
	// Shielding
	public static final DeferredItem<Item> STARGATE_SHIELDING_RING = ITEMS.register("stargate_shielding_ring",
			() -> new Item(new Item.Properties().stacksTo(1)));
	
	// Irises
	public static final DeferredItem<StargateIrisItem> COPPER_IRIS = ITEMS.register("copper_iris",
			() -> new StargateIrisItem(new Item.Properties().stacksTo(1), StargateIrisItem.COPPER_IRIS, () -> CommonIrisConfig.copper_iris_durability.get()));
	public static final DeferredItem<StargateIrisItem> IRON_IRIS = ITEMS.register("iron_iris",
			() -> new StargateIrisItem(new Item.Properties().stacksTo(1), StargateIrisItem.IRON_IRIS, () -> CommonIrisConfig.iron_iris_durability.get()));
	public static final DeferredItem<StargateIrisItem> GOLDEN_IRIS = ITEMS.register("golden_iris",
			() -> new StargateIrisItem(new Item.Properties().stacksTo(1), StargateIrisItem.GOLD_IRIS, () -> CommonIrisConfig.gold_iris_durability.get()));
	public static final DeferredItem<StargateIrisItem> DIAMOND_IRIS = ITEMS.register("diamond_iris",
			() -> new StargateIrisItem(new Item.Properties().stacksTo(1), StargateIrisItem.DIAMOND_IRIS, () -> CommonIrisConfig.diamond_iris_durability.get()));
	public static final DeferredItem<StargateIrisItem> NETHERITE_IRIS = ITEMS.register("netherite_iris",
			() -> new StargateIrisItem(new Item.Properties().stacksTo(1).fireResistant(), StargateIrisItem.NETHERITE_IRIS, () -> CommonIrisConfig.netherite_iris_durability.get()));
	
	public static final DeferredItem<StargateIrisItem> NAQUADAH_IRIS = ITEMS.register("naquadah_iris",
			() -> new StargateIrisItem(new Item.Properties().stacksTo(1).fireResistant(), StargateIrisItem.NAQUADAH_IRIS, () -> CommonIrisConfig.naquadah_iris_durability.get()));
	public static final DeferredItem<StargateIrisItem> NAQUADAH_COPPER_IRIS = ITEMS.register("naquadah_copper_iris",
			() -> new StargateIrisItem(new Item.Properties().stacksTo(1).fireResistant(), StargateIrisItem.NAQUADAH_COPPER_ALLOY_IRIS, () -> CommonIrisConfig.naquadah_copper_alloy_iris_durability.get()));
	public static final DeferredItem<StargateIrisItem> NAQUADAH_IRON_IRIS = ITEMS.register("naquadah_iron_iris",
			() -> new StargateIrisItem(new Item.Properties().stacksTo(1).fireResistant(), StargateIrisItem.NAQUADAH_IRON_ALLOY_IRIS, () -> CommonIrisConfig.naquadah_iron_alloy_iris_durability.get()));
	public static final DeferredItem<StargateIrisItem> TRINIUM_IRIS = ITEMS.register("trinium_iris",
			() -> new StargateIrisItem(new Item.Properties().stacksTo(1), StargateIrisItem.TRINIUM_IRIS, () -> CommonIrisConfig.trinium_iris_durability.get()));

	public static final DeferredItem<StargateIrisItem> BRONZE_IRIS = ITEMS.register("bronze_iris",
			() -> new StargateIrisItem(new Item.Properties().stacksTo(1), StargateIrisItem.BRONZE_IRIS, () -> CommonIrisConfig.bronze_iris_durability.get()));
	public static final DeferredItem<StargateIrisItem> STEEL_IRIS = ITEMS.register("steel_iris",
			() -> new StargateIrisItem(new Item.Properties().stacksTo(1), StargateIrisItem.STEEL_IRIS, () -> CommonIrisConfig.steel_iris_durability.get()));
	
	/*public static final DeferredItem<BatteryItem> SMALL_NAQUADAH_BATTERY = ITEMS.register("small_naquadah_battery",
			() -> new BatteryItem(new Item.Properties().rarity(Rarity.RARE).stacksTo(1)));*/
	
	public static final DeferredItem<GoauldItem> GOAULD = ITEMS.register("goauld",
			() -> new GoauldItem(new Item.Properties().stacksTo(1)));
	public static final DeferredItem<Item> GOAULD_CARCASS = ITEMS.register("goauld_carcass",
			() -> new Item(new Item.Properties().food(FoodInit.RAW_GOAULD)));
	public static final DeferredItem<Item> COOKED_GOAULD = ITEMS.register("cooked_goauld",
			() -> new Item(new Item.Properties().food(FoodInit.COOKED_GOAULD)));
	public static final DeferredItem<Item> GOAULD_FOSSIL = ITEMS.register("goauld_fossil",
			() -> new Item(new Item.Properties()));
	
	// Banner Patterns
	/*public static final DeferredItem<BannerPatternItem> EYE_OF_RA_BANNER_PATTERN = ITEMS.register("eye_of_ra_banner_pattern",
		() -> new BannerPatternItem(TagInit.BannerPatterns.EYE_OF_RA, (new Item.Properties()).stacksTo(1).rarity(Rarity.UNCOMMON)));*/
		
	
	public static void register(IEventBus eventBus)
	{
		ITEMS.register(eventBus);
		
		// Aliases
		ITEMS.addAlias(StargateJourney.sgjourneyLocation("transport_rings"), StargateJourney.sgjourneyLocation("goauld_transport_rings"));
		ITEMS.addAlias(StargateJourney.sgjourneyLocation("ring_panel"), StargateJourney.sgjourneyLocation("goauld_ring_panel"));
		
		ITEMS.addAlias(StargateJourney.sgjourneyLocation("naquadah_alloy"), StargateJourney.sgjourneyLocation("naquadah_iron_alloy"));
		ITEMS.addAlias(StargateJourney.sgjourneyLocation("naquadah_alloy_nugget"), StargateJourney.sgjourneyLocation("naquadah_iron_alloy_nugget"));
		ITEMS.addAlias(StargateJourney.sgjourneyLocation("naquadah_alloy_iris"), StargateJourney.sgjourneyLocation("naquadah_iron_alloy_iris"));
		ITEMS.addAlias(StargateJourney.sgjourneyLocation("ring_remote"), StargateJourney.sgjourneyLocation("goauld_ring_remote"));
	}
	
	public static Set<ItemAbility> ofItemAbilities(ItemAbility... actions)
	{
		return Stream.of(actions).collect(Collectors.toCollection(Sets::newIdentityHashSet));
	}
}
