package com.willfp.eco.internal.spigot

import com.willfp.eco.core.Eco
import com.willfp.eco.core.EcoPlugin
import com.willfp.eco.core.Prerequisite
import com.willfp.eco.core.blocks.Blocks
import com.willfp.eco.core.data.ExternalDataStore
import com.willfp.eco.core.entities.Entities
import com.willfp.eco.core.integrations.IntegrationLoader
import com.willfp.eco.core.integrations.afk.AFKManager
import com.willfp.eco.core.integrations.anticheat.AnticheatManager
import com.willfp.eco.core.integrations.antigrief.AntigriefManager
import com.willfp.eco.core.integrations.customblocks.CustomBlocksManager
import com.willfp.eco.core.integrations.customentities.CustomEntitiesManager
import com.willfp.eco.core.integrations.customitems.CustomItemsManager
import com.willfp.eco.core.integrations.economy.EconomyManager
import com.willfp.eco.core.integrations.discord.DiscordManager
import com.willfp.eco.internal.discord.DiscordIntegrationImpl
import com.willfp.eco.core.integrations.mcmmo.McmmoManager
import com.willfp.eco.core.integrations.model.ModelManager
import com.willfp.eco.core.integrations.placeholder.PlaceholderManager
import com.willfp.eco.core.integrations.shop.ShopManager
import com.willfp.eco.core.items.Items
import com.willfp.eco.core.packet.PacketListener
import com.willfp.eco.core.particle.Particles
import com.willfp.eco.core.price.PriceFactory
import com.willfp.eco.core.price.Prices
import com.willfp.eco.core.recipe.Recipes
import com.willfp.eco.internal.blocks.BlockArgParserAgeable
import com.willfp.eco.internal.blocks.BlockArgParserAnaloguePowerable
import com.willfp.eco.internal.blocks.BlockArgParserAttachable
import com.willfp.eco.internal.blocks.BlockArgParserBamboo
import com.willfp.eco.internal.blocks.BlockArgParserBisected
import com.willfp.eco.internal.blocks.BlockArgParserBubbleColumn
import com.willfp.eco.internal.blocks.BlockArgParserCake
import com.willfp.eco.internal.blocks.BlockArgParserCampfire
import com.willfp.eco.internal.blocks.BlockArgParserCaveVinesPlant
import com.willfp.eco.internal.blocks.BlockArgParserChest
import com.willfp.eco.internal.blocks.BlockArgParserCommandBlock
import com.willfp.eco.internal.blocks.BlockArgParserComparator
import com.willfp.eco.internal.blocks.BlockArgParserCrafter
import com.willfp.eco.internal.blocks.BlockArgParserDaylightDetector
import com.willfp.eco.internal.blocks.BlockArgParserDirectional
import com.willfp.eco.internal.blocks.BlockArgParserDispenser
import com.willfp.eco.internal.blocks.BlockArgParserDoor
import com.willfp.eco.internal.blocks.BlockArgParserEndPortalFrame
import com.willfp.eco.internal.blocks.BlockArgParserFaceAttachable
import com.willfp.eco.internal.blocks.BlockArgParserFarmland
import com.willfp.eco.internal.blocks.BlockArgParserGate
import com.willfp.eco.internal.blocks.BlockArgParserHangable
import com.willfp.eco.internal.blocks.BlockArgParserHangingMoss
import com.willfp.eco.internal.blocks.BlockArgParserJigsaw
import com.willfp.eco.internal.blocks.BlockArgParserLevelled
import com.willfp.eco.internal.blocks.BlockArgParserLightable
import com.willfp.eco.internal.blocks.BlockArgParserMossyCarpet
import com.willfp.eco.internal.blocks.BlockArgParserMultipleFacing
import com.willfp.eco.internal.blocks.BlockArgParserNoteBlock
import com.willfp.eco.internal.blocks.BlockArgParserOpenable
import com.willfp.eco.internal.blocks.BlockArgParserOrientable
import com.willfp.eco.internal.blocks.BlockArgParserPointedDripstone
import com.willfp.eco.internal.blocks.BlockArgParserPowerable
import com.willfp.eco.internal.blocks.BlockArgParserQuantity
import com.willfp.eco.internal.blocks.BlockArgParserRail
import com.willfp.eco.internal.blocks.BlockArgParserRedstoneWire
import com.willfp.eco.internal.blocks.BlockArgParserRepeater
import com.willfp.eco.internal.blocks.BlockArgParserRespawnAnchor
import com.willfp.eco.internal.blocks.BlockArgParserRotatable
import com.willfp.eco.internal.blocks.BlockArgParserScaffolding
import com.willfp.eco.internal.blocks.BlockArgParserSculkSensor
import com.willfp.eco.internal.blocks.BlockArgParserSculkShrieker
import com.willfp.eco.internal.blocks.BlockArgParserSlab
import com.willfp.eco.internal.blocks.BlockArgParserSnow
import com.willfp.eco.internal.blocks.BlockArgParserSnowy
import com.willfp.eco.internal.blocks.BlockArgParserStairs
import com.willfp.eco.internal.blocks.BlockArgParserStructureBlock
import com.willfp.eco.internal.blocks.BlockArgParserTNT
import com.willfp.eco.internal.blocks.BlockArgParserTrial
import com.willfp.eco.internal.blocks.BlockArgParserTripwire
import com.willfp.eco.internal.blocks.BlockArgParserWall
import com.willfp.eco.internal.blocks.BlockArgParserWaterlogged
import com.willfp.eco.internal.blocks.tags.VanillaBlockTags
import com.willfp.eco.internal.entities.tags.VanillaEntityTags
import com.willfp.eco.internal.data.MavenVersionToStringAdapter
import com.willfp.eco.internal.data.VersionToStringAdapter
import com.willfp.eco.internal.entities.EntityArgParserAdult
import com.willfp.eco.internal.entities.EntityArgParserAttackDamage
import com.willfp.eco.internal.entities.EntityArgParserAttackSpeed
import com.willfp.eco.internal.entities.EntityArgParserBaby
import com.willfp.eco.internal.entities.EntityArgParserCharged
import com.willfp.eco.internal.entities.EntityArgParserEquipment
import com.willfp.eco.internal.entities.EntityArgParserExplosionRadius
import com.willfp.eco.internal.entities.EntityArgParserFirework
import com.willfp.eco.internal.entities.EntityArgParserFlySpeed
import com.willfp.eco.internal.entities.EntityArgParserFollowRange
import com.willfp.eco.internal.entities.EntityArgParserHealth
import com.willfp.eco.internal.entities.EntityArgParserJumpStrength
import com.willfp.eco.internal.entities.EntityArgParserKnockback
import com.willfp.eco.internal.entities.EntityArgParserKnockbackResistance
import com.willfp.eco.internal.entities.EntityArgParserName
import com.willfp.eco.internal.entities.EntityArgParserNoAI
import com.willfp.eco.internal.entities.EntityArgParserScale
import com.willfp.eco.internal.entities.EntityArgParserSilent
import com.willfp.eco.internal.entities.EntityArgParserSize
import com.willfp.eco.internal.entities.EntityArgParserTamed
import com.willfp.eco.internal.entities.EntityArgParserSpawnReinforcements
import com.willfp.eco.internal.entities.EntityArgParserSpeed
import com.willfp.eco.internal.items.ArgParserAttackAnimation
import com.willfp.eco.internal.items.ArgParserAttribute
import com.willfp.eco.internal.items.ArgParserBrewingFuel
import com.willfp.eco.internal.items.ArgParserColor
import com.willfp.eco.internal.items.ArgParserCompostable
import com.willfp.eco.internal.items.ArgParserCookingFuel
import com.willfp.eco.internal.items.ArgParserCustomModelData
import com.willfp.eco.internal.items.ArgParserEnchantment
import com.willfp.eco.internal.items.ArgParserEntity
import com.willfp.eco.internal.items.ArgParserFireResistant
import com.willfp.eco.internal.items.ArgParserFireworkBuilder
import com.willfp.eco.internal.items.ArgParserFireworkPower
import com.willfp.eco.internal.items.ArgParserFlag
import com.willfp.eco.internal.items.ArgParserGlider
import com.willfp.eco.internal.items.ArgParserGlint
import com.willfp.eco.internal.items.ArgParserHead
import com.willfp.eco.internal.items.ArgParserInteractAnimation
import com.willfp.eco.internal.items.ArgParserItemModel
import com.willfp.eco.internal.items.ArgParserItemName
import com.willfp.eco.internal.items.ArgParserMaxDamage
import com.willfp.eco.internal.items.ArgParserMaxStackSize
import com.willfp.eco.internal.items.ArgParserMobVisibility
import com.willfp.eco.internal.items.ArgParserName
import com.willfp.eco.internal.items.ArgParserPotionBuilder
import com.willfp.eco.internal.items.ArgParserPotteryPattern
import com.willfp.eco.internal.items.ArgParserTexture
import com.willfp.eco.internal.items.ArgParserTooltipStyle
import com.willfp.eco.internal.items.ArgParserTrim
import com.willfp.eco.internal.items.ArgParserUnbreakable
import com.willfp.eco.internal.items.ArgParserUnconsumable
import com.willfp.eco.internal.items.ArgParserUnenchantable
import com.willfp.eco.internal.items.ArgParserUngrindable
import com.willfp.eco.internal.items.ArgParserUseCooldown
import com.willfp.eco.internal.items.ArgParserVillagerFood
import com.willfp.eco.internal.items.ArgParserWaxed
import com.willfp.eco.internal.items.tags.VanillaItemTags
import com.willfp.eco.internal.lookup.SegmentParserGroup
import com.willfp.eco.internal.lookup.SegmentParserUseIfPresent
import com.willfp.eco.internal.particle.ParticleFactoryDustTransition
import com.willfp.eco.internal.particle.ParticleFactoryEntityEffect
import com.willfp.eco.internal.particle.ParticleFactoryRGB
import com.willfp.eco.internal.price.PriceFactoryEconomy
import com.willfp.eco.internal.price.PriceFactoryXP
import com.willfp.eco.internal.price.PriceFactoryXPLevels
import com.willfp.eco.internal.spigot.actionbar.PersistentActionBarService
import com.willfp.eco.internal.spigot.actionbar.PersistentActionBarTicker
import com.willfp.eco.internal.spigot.bossbar.TemporaryBossBarService
import com.willfp.eco.internal.spigot.experience.ExperienceBarService
import com.willfp.eco.internal.spigot.experience.ExperienceBarTicker
import com.willfp.eco.internal.spigot.anvil.AnvilMechanicsListener
import com.willfp.eco.internal.spigot.arrows.ArrowDataListener
import com.willfp.eco.internal.spigot.data.BlockDestroyListener
import com.willfp.eco.internal.spigot.data.DataYml
import com.willfp.eco.internal.spigot.data.PlayerBlockListener
import com.willfp.eco.internal.spigot.data.PlayerPlacedMarkers
import com.willfp.eco.internal.spigot.dragdrop.DragAndDropShellListener
import com.willfp.eco.internal.spigot.data.profiles.ProfileHandler
import com.willfp.eco.internal.spigot.data.profiles.ProfileLoadListener
import com.willfp.eco.internal.spigot.drops.CollatedRunnable
import com.willfp.eco.internal.spigot.entities.EntityArgParserNoClimb
import com.willfp.eco.internal.spigot.entities.SpiderClimbing
import com.willfp.eco.internal.spigot.eventlisteners.AutocrafterPatch
import com.willfp.eco.internal.spigot.eventlisteners.EntityDeathByEntityListeners
import com.willfp.eco.internal.spigot.eventlisteners.NaturalExpGainListenersPaper
import com.willfp.eco.internal.spigot.eventlisteners.NaturalExpGainListenersSpigot
import com.willfp.eco.internal.spigot.eventlisteners.PlayerHealthPatch
import com.willfp.eco.internal.spigot.eventlisteners.UnconsumablePatch
import com.willfp.eco.internal.spigot.eventlisteners.UnenchantablePatch
import com.willfp.eco.internal.spigot.eventlisteners.UngrindablePatch
import com.willfp.eco.internal.spigot.eventlisteners.PlayerJumpListenersPaper
import com.willfp.eco.internal.spigot.eventlisteners.PlayerJumpListenersSpigot
import com.willfp.eco.internal.spigot.eventlisteners.armor.ArmorChangeEventListeners
import com.willfp.eco.internal.spigot.eventlisteners.armor.ArmorListener
import com.willfp.eco.internal.spigot.eventlisteners.armor.ArmorListenerPaper
import com.willfp.eco.internal.spigot.gui.GUIListener
import com.willfp.eco.internal.spigot.gui.GUIQuitListener
import com.willfp.eco.internal.spigot.integrations.afk.AFKIntegrationCMI
import com.willfp.eco.internal.spigot.integrations.afk.AFKIntegrationEssentials
import com.willfp.eco.internal.spigot.integrations.anticheat.AnticheatSpartan
import com.willfp.eco.internal.spigot.integrations.anticheat.AnticheatVulcan
import com.willfp.eco.internal.spigot.integrations.antigrief.AntigriefBentoBox
import com.willfp.eco.internal.spigot.integrations.antigrief.AntigriefCombatLogX
import com.willfp.eco.internal.spigot.integrations.antigrief.AntigriefDeluxeCombat
import com.willfp.eco.internal.spigot.integrations.antigrief.AntigriefFabledSkyBlock
import com.willfp.eco.internal.spigot.integrations.antigrief.AntigriefFactionsUUID
import com.willfp.eco.internal.spigot.integrations.antigrief.AntigriefGriefPrevention
import com.willfp.eco.internal.spigot.integrations.antigrief.AntigriefHuskClaims
import com.willfp.eco.internal.spigot.integrations.antigrief.AntigriefHuskTowns
import com.willfp.eco.internal.spigot.integrations.antigrief.AntigriefIridiumSkyblock
import com.willfp.eco.internal.spigot.integrations.antigrief.AntigriefKingdoms
import com.willfp.eco.internal.spigot.integrations.antigrief.AntigriefLands
import com.willfp.eco.internal.spigot.integrations.antigrief.AntigriefPlotSquared
import com.willfp.eco.internal.spigot.integrations.antigrief.AntigriefPvPManager
import com.willfp.eco.internal.spigot.integrations.antigrief.AntigriefResidence
import com.willfp.eco.internal.spigot.integrations.antigrief.AntigriefRPGHorses
import com.willfp.eco.internal.spigot.integrations.antigrief.AntigriefSuperiorSkyblock2
import com.willfp.eco.internal.spigot.integrations.antigrief.AntigriefTowny
import com.willfp.eco.internal.spigot.integrations.antigrief.AntigriefWorldGuard
import com.willfp.eco.internal.spigot.integrations.customblocks.CustomBlocksCraftEngine
import com.willfp.eco.internal.spigot.integrations.customblocks.CustomBlocksItemsAdder
import com.willfp.eco.internal.spigot.integrations.customblocks.CustomBlocksNexo
import com.willfp.eco.internal.spigot.integrations.customblocks.CustomBlocksOraxen
import com.willfp.eco.internal.spigot.integrations.customentities.CustomEntitiesMythicMobs
import com.willfp.eco.internal.spigot.integrations.customitems.CustomItemsCraftEngine
import com.willfp.eco.internal.spigot.integrations.customitems.CustomItemsCustomCrafting
import com.willfp.eco.internal.spigot.integrations.customitems.CustomItemsCustomFishing
import com.willfp.eco.internal.spigot.integrations.customitems.CustomItemsDenizen
import com.willfp.eco.internal.spigot.integrations.customitems.CustomItemsExecutableItems
import com.willfp.eco.internal.spigot.integrations.customitems.CustomItemsHeadDatabase
import com.willfp.eco.internal.spigot.integrations.customitems.CustomItemsItemBridge
import com.willfp.eco.internal.spigot.integrations.customitems.CustomItemsItemsAdder
import com.willfp.eco.internal.spigot.integrations.customitems.CustomItemsMythicMobs
import com.willfp.eco.internal.spigot.integrations.customitems.CustomItemsNexo
import com.willfp.eco.internal.spigot.integrations.customitems.CustomItemsOraxen
import com.willfp.eco.internal.spigot.integrations.customrecipes.CustomRecipeCustomCrafting
import com.willfp.eco.internal.spigot.integrations.economy.EconomyVault
import com.willfp.eco.internal.spigot.integrations.mcmmo.McmmoIntegrationImpl
import com.willfp.eco.internal.spigot.integrations.model.EntityArgParserModel
import com.willfp.eco.internal.spigot.integrations.model.ModelIntegrationBetterModel
import com.willfp.eco.internal.spigot.integrations.model.ModelIntegrationModelEngine
import com.willfp.eco.internal.spigot.integrations.multiverseinventories.MultiverseInventoriesIntegration
import com.willfp.eco.internal.spigot.integrations.placeholder.PlaceholderIntegrationPAPI
import com.willfp.eco.internal.spigot.integrations.price.PriceFactoryCoinsEngine
import com.willfp.eco.internal.spigot.integrations.price.PriceFactoryPlayerPoints
import com.willfp.eco.internal.spigot.integrations.price.PriceFactoryRedisEconomy
import com.willfp.eco.internal.spigot.integrations.price.PriceFactoryRoyaleEconomy
import com.willfp.eco.internal.spigot.integrations.price.PriceFactoryUltraEconomy
import com.willfp.eco.internal.spigot.integrations.shop.ShopDeluxeSellwands
import com.willfp.eco.internal.spigot.integrations.shop.ShopEconomyShopGUI
import com.willfp.eco.internal.spigot.integrations.shop.ShopExcellentShop
import com.willfp.eco.internal.spigot.integrations.shop.ShopShopGuiPlus
import com.willfp.eco.internal.spigot.integrations.shop.ShopZShop
import com.willfp.eco.internal.spigot.proxies.FastItemStackFactoryProxy
import com.willfp.eco.internal.spigot.proxies.PacketHandlerProxy
import com.willfp.eco.internal.spigot.proxies.ThrownTridentProxy
import com.willfp.eco.internal.spigot.recipes.BukkitRecipeChangeListener
import com.willfp.eco.internal.spigot.recipes.BukkitRecipeChangeListenerPaper
import com.willfp.eco.internal.spigot.recipes.CraftingRecipeListener
import com.willfp.eco.internal.spigot.recipes.StackedRecipeListener
import com.willfp.eco.internal.spigot.recipes.listeners.ComplexInComplex
import com.willfp.eco.internal.spigot.recipes.listeners.ComplexInVanilla
import com.willfp.eco.internal.spigot.recipes.stackhandlers.ShapedCraftingRecipeStackHandler
import com.willfp.eco.internal.spigot.recipes.stackhandlers.ShapelessCraftingRecipeStackHandler
import com.willfp.eco.internal.spigot.recipes.workstation.BrewingPacketHandler
import com.willfp.eco.internal.spigot.recipes.workstation.GrindstonePacketHandler
import com.willfp.eco.internal.spigot.recipes.workstation.SmeltingFuelListener
import com.willfp.eco.internal.spigot.recipes.workstation.WorkstationRecipeListener
import com.willfp.eco.util.ClassUtils
import com.willfp.eco.util.PlayerUtils
import me.TechsCode.UltraEconomy.UltraEconomy
import dev.unnm3d.rediseconomy.api.RedisEconomyAPI
import me.qKing12.RoyaleEconomy.MultiCurrency.MultiCurrencyHandler
import net.kyori.adventure.platform.bukkit.BukkitAudiences
import net.milkbowl.vault.economy.Economy
import com.willfp.eco.internal.spigot.datapack.BookkeepingLedgerStorage
import com.willfp.eco.internal.spigot.datapack.DatapackRegistry
import com.willfp.eco.internal.spigot.display.DisplayRefresher
import com.willfp.eco.internal.spigot.proxies.DatapackCodecProxy
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.event.Listener
import org.bukkit.inventory.ItemStack
import su.nightexpress.excellenteconomy.api.ExcellentEconomyAPI

/**
 * The base eco plugin, containing everything shared between platform implementations.
 */
abstract class EcoSpigotPlugin : EcoPlugin() {
    /**
     * data.yml, where eco stores its internal data.
     */
    abstract val dataYml: DataYml

    /**
     * The handler responsible for loading and saving player profiles.
     */
    abstract val profileHandler: ProfileHandler

    /**
     * The adventure audience provider, only present on servers without native adventure support.
     */
    protected var bukkitAudiences: BukkitAudiences? = null

    /**
     * The brewing packet handler, registered as both a listener and a packet listener.
     */
    private val brewingPacketHandler = BrewingPacketHandler(this)

    /**
     * Sends displayed items to players again after reloads.
     */
    val displayRefresher = DisplayRefresher(this) { getProxy(PacketHandlerProxy::class.java).clearDisplayFrame(it) }

    /**
     * Picks and sends every player's persistent action bar.
     */
    val persistentActionBars = PersistentActionBarService(this.logger)

    private val persistentActionBarTicker = PersistentActionBarTicker(this, persistentActionBars)

    /**
     * Picks what every player's experience bar shows.
     */
    val experienceBars = ExperienceBarService(this.logger)

    private val experienceBarTicker = ExperienceBarTicker(this, experienceBars)

    /**
     * Shows and expires temporary boss bars.
     */
    val temporaryBossBars = TemporaryBossBarService(this)

    /**
     * Owns every plugin's datapack, and all the timing decisions around them.
     */
    val datapackRegistry: DatapackRegistry by lazy {
        DatapackRegistry(
            logger = this.logger,
            ledgerStorage = BookkeepingLedgerStorage(this.profileHandler.bookkeeping),
            proxyProvider = { this.getProxy(DatapackCodecProxy::class.java) }
        )
    }

    init {
        Items.registerArgParser(ArgParserEnchantment)
        Items.registerArgParser(ArgParserColor)
        Items.registerArgParser(ArgParserTexture)
        Items.registerArgParser(ArgParserPotionBuilder)
        Items.registerArgParser(ArgParserFireworkBuilder)
        Items.registerArgParser(ArgParserFireworkPower)
        Items.registerArgParser(ArgParserCustomModelData)
        Items.registerArgParser(ArgParserFlag)
        Items.registerArgParser(ArgParserUnbreakable)
        Items.registerArgParser(ArgParserName)
        Items.registerArgParser(ArgParserHead)
        Items.registerArgParser(ArgParserEntity)
        Items.registerArgParser(ArgParserFireResistant)
        Items.registerArgParser(ArgParserGlider)
        Items.registerArgParser(ArgParserGlint)
        Items.registerArgParser(ArgParserItemModel)
        Items.registerArgParser(ArgParserItemName)
        Items.registerArgParser(ArgParserMaxDamage)
        Items.registerArgParser(ArgParserMaxStackSize)
        Items.registerArgParser(ArgParserTooltipStyle)
        Items.registerArgParser(ArgParserTrim)
        Items.registerArgParser(ArgParserAttribute)
        Items.registerArgParser(ArgParserUnenchantable)
        Items.registerArgParser(ArgParserUngrindable)
        Items.registerArgParser(ArgParserUnconsumable)
        Items.registerArgParser(ArgParserUseCooldown)
        Items.registerArgParser(ArgParserAttackAnimation)
        Items.registerArgParser(ArgParserBrewingFuel)
        Items.registerArgParser(ArgParserCompostable)
        Items.registerArgParser(ArgParserCookingFuel)
        Items.registerArgParser(ArgParserInteractAnimation)
        Items.registerArgParser(ArgParserMobVisibility)
        Items.registerArgParser(ArgParserPotteryPattern)
        Items.registerArgParser(ArgParserVillagerFood)
        Items.registerArgParser(ArgParserWaxed)

        Blocks.registerArgParser(BlockArgParserAgeable)
        Blocks.registerArgParser(BlockArgParserAnaloguePowerable)
        Blocks.registerArgParser(BlockArgParserAttachable)
        Blocks.registerArgParser(BlockArgParserBamboo)
        Blocks.registerArgParser(BlockArgParserBisected)
        Blocks.registerArgParser(BlockArgParserBubbleColumn)
        Blocks.registerArgParser(BlockArgParserCake)
        Blocks.registerArgParser(BlockArgParserCampfire)
        Blocks.registerArgParser(BlockArgParserCaveVinesPlant)
        Blocks.registerArgParser(BlockArgParserChest)
        Blocks.registerArgParser(BlockArgParserCommandBlock)
        Blocks.registerArgParser(BlockArgParserComparator)
        Blocks.registerArgParser(BlockArgParserCrafter)
        Blocks.registerArgParser(BlockArgParserDaylightDetector)
        Blocks.registerArgParser(BlockArgParserDirectional)
        Blocks.registerArgParser(BlockArgParserDispenser)
        Blocks.registerArgParser(BlockArgParserDoor)
        Blocks.registerArgParser(BlockArgParserEndPortalFrame)
        Blocks.registerArgParser(BlockArgParserFaceAttachable)
        Blocks.registerArgParser(BlockArgParserFarmland)
        Blocks.registerArgParser(BlockArgParserGate)
        Blocks.registerArgParser(BlockArgParserHangable)
        Blocks.registerArgParser(BlockArgParserHangingMoss)
        Blocks.registerArgParser(BlockArgParserJigsaw)
        Blocks.registerArgParser(BlockArgParserLevelled)
        Blocks.registerArgParser(BlockArgParserLightable)
        Blocks.registerArgParser(BlockArgParserMossyCarpet)
        Blocks.registerArgParser(BlockArgParserMultipleFacing)
        Blocks.registerArgParser(BlockArgParserNoteBlock)
        Blocks.registerArgParser(BlockArgParserOpenable)
        Blocks.registerArgParser(BlockArgParserOrientable)
        Blocks.registerArgParser(BlockArgParserPointedDripstone)
        Blocks.registerArgParser(BlockArgParserPowerable)
        Blocks.registerArgParser(BlockArgParserQuantity)
        Blocks.registerArgParser(BlockArgParserRail)
        Blocks.registerArgParser(BlockArgParserRedstoneWire)
        Blocks.registerArgParser(BlockArgParserRepeater)
        Blocks.registerArgParser(BlockArgParserRespawnAnchor)
        Blocks.registerArgParser(BlockArgParserRotatable)
        Blocks.registerArgParser(BlockArgParserScaffolding)
        Blocks.registerArgParser(BlockArgParserSculkSensor)
        Blocks.registerArgParser(BlockArgParserSculkShrieker)
        Blocks.registerArgParser(BlockArgParserSlab)
        Blocks.registerArgParser(BlockArgParserSnow)
        Blocks.registerArgParser(BlockArgParserSnowy)
        Blocks.registerArgParser(BlockArgParserStairs)
        Blocks.registerArgParser(BlockArgParserStructureBlock)
        Blocks.registerArgParser(BlockArgParserTNT)
        Blocks.registerArgParser(BlockArgParserTrial)
        Blocks.registerArgParser(BlockArgParserTripwire)
        Blocks.registerArgParser(BlockArgParserWall)
        Blocks.registerArgParser(BlockArgParserWaterlogged)

        Entities.registerArgParser(EntityArgParserName)
        Entities.registerArgParser(EntityArgParserNoAI)
        Entities.registerArgParser(EntityArgParserAttackDamage)
        Entities.registerArgParser(EntityArgParserAttackSpeed)
        Entities.registerArgParser(EntityArgParserFlySpeed)
        Entities.registerArgParser(EntityArgParserFollowRange)
        Entities.registerArgParser(EntityArgParserHealth)
        Entities.registerArgParser(EntityArgParserKnockback)
        Entities.registerArgParser(EntityArgParserKnockbackResistance)
        Entities.registerArgParser(EntityArgParserSize)
        Entities.registerArgParser(EntityArgParserSpawnReinforcements)
        Entities.registerArgParser(EntityArgParserSpeed)
        Entities.registerArgParser(EntityArgParserBaby)
        Entities.registerArgParser(EntityArgParserAdult)
        Entities.registerArgParser(EntityArgParserTamed)
        Entities.registerArgParser(EntityArgParserCharged)
        Entities.registerArgParser(EntityArgParserExplosionRadius)
        Entities.registerArgParser(EntityArgParserSilent)
        Entities.registerArgParser(EntityArgParserEquipment)
        Entities.registerArgParser(EntityArgParserJumpStrength)
        Entities.registerArgParser(EntityArgParserScale)
        Entities.registerArgParser(EntityArgParserFirework)
        Entities.registerArgParser(EntityArgParserNoClimb)
        Entities.registerArgParser(EntityArgParserModel)

        Prices.registerDefaultPriceFactory(PriceFactoryEconomy)
        Prices.registerDefaultPriceFactory(PriceFactoryXPLevels)
        Prices.registerDefaultPriceFactory(PriceFactoryXP)

        Particles.registerParticleFactory(ParticleFactoryRGB)
        Particles.registerParticleFactory(ParticleFactoryDustTransition)
        Particles.registerParticleFactory(ParticleFactoryEntityEffect)

        CraftingRecipeListener.registerListener(ComplexInComplex)
        CraftingRecipeListener.registerListener(ComplexInVanilla)

        StackedRecipeListener.registerHandler(ShapedCraftingRecipeStackHandler)
        StackedRecipeListener.registerHandler(ShapelessCraftingRecipeStackHandler)

        SegmentParserGroup.register()
        SegmentParserUseIfPresent.register()

        CustomItemsManager.registerProviders()
        CustomBlocksManager.registerProviders()

        ExternalDataStore.registerAdapter(VersionToStringAdapter)
        // Handle with shadow.
        val className = listOf(
            "org",
            "apache",
            "maven",
            "artifact",
            "versioning",
            "DefaultArtifactVersion"
        ).joinToString(".")
        if (ClassUtils.exists(className)) {
            ExternalDataStore.registerAdapter(MavenVersionToStringAdapter(className))
        }

        // Register internal Discord webhook integration
        DiscordManager.register(DiscordIntegrationImpl(this))
    }

    /**
     * Warn about conflicting plugins, then enable everything that requires a running server.
     */
    override fun handleEnable() {
        // Before anything reads the key registry, most importantly profile migration in createTasks.
        PlayerUtils.registerDataKeys()

        this.logger.info("Scanning for conflicts...")
        val conflicts = ConflictFinder.searchForConflicts(this)
        for (conflict in conflicts) {
            this.logger.warning(conflict.conflictMessage)
        }
        if (conflicts.isNotEmpty()) {
            this.logger.warning(
                "You can fix the conflicts by either removing the conflicting plugins, " +
                        "or by asking on the support discord to have them patched!"
            )
            this.logger.warning(
                "Only remove potentially conflicting plugins if you see " +
                        "Loader Constraint Violation / LinkageError anywhere"
            )
        } else {
            this.logger.info("No conflicts found!")
        }

        // Do it again here
        CustomItemsManager.registerProviders()
        CustomBlocksManager.registerProviders()

        // Register events for ShopSellEvent
        for (integration in ShopManager.getRegisteredIntegrations()) {
            val listener = integration.sellEventAdapter
            if (listener != null) {
                this.eventManager.registerListener(listener)
            }
        }

        // Init FIS
        this.getProxy(FastItemStackFactoryProxy::class.java).create(ItemStack(Material.AIR)).unwrap()

        // Init adventure
        if (!Prerequisite.HAS_PAPER.isMet) {
            bukkitAudiences = BukkitAudiences.create(this)
        }

        // Init vanilla tags
        VanillaItemTags.register()
        VanillaBlockTags.register()
        VanillaEntityTags.register()

        // Worlds are loaded by now, so anything already published is committed to.
        this.datapackRegistry.onWorldsLoaded()
        this.datapackRegistry.handleOrphanedPacks(this.configYml.getBool("datapacks.remove-orphaned"))
    }

    /**
     * Shut down integrations and flush player data to storage.
     */
    override fun handleDisable() {
        temporaryBossBars.removeAll()
        DiscordManager.shutdown()
        this.logger.info("Saving player data...")
        val start = System.currentTimeMillis()
        profileHandler.save()
        this.logger.info("Saved player data! Took ${System.currentTimeMillis() - start}ms")
        Eco.get().adventure?.close()
    }

    /**
     * Start the collated runnable, and check recipe batching if no profile migration is pending.
     */
    override fun createTasks() {
        CollatedRunnable(this)

        persistentActionBarTicker.startAll()
        experienceBarTicker.startAll()

        this.scheduler.global().runTimer(
            TemporaryBossBarService.TICK_INTERVAL,
            TemporaryBossBarService.TICK_INTERVAL
        ) { temporaryBossBars.tick() }

        if (!profileHandler.migrateIfNecessary()) {
            profileHandler.profileWriter.startTickingAutosave()
            profileHandler.profileWriter.startTickingSaves()
            profileHandler.startSyncIfEnabled()
            profileHandler.backfillIfNecessary()
        }

        this.scheduler.global().runTimer(
            this.configYml.getInt("display-frame-ttl").toLong(),
            this.configYml.getInt("display-frame-ttl").toLong(),
        ) { getProxy(PacketHandlerProxy::class.java).clearDisplayFrames() }

        this.scheduler.global().runTimer(1L, 20L) {
            Recipes.checkBatching()
        }

        val refreshInterval = this.configYml.getInt("display-refresh-interval").toLong()

        if (refreshInterval > 0) {
            displayRefresher.startPeriodicRefresh(refreshInterval)
        }
    }

    /**
     * Register custom content from other plugins, once every plugin has loaded.
     */
    override fun handleAfterLoad() {
        CustomItemsManager.registerAllItems()
        CustomBlocksManager.registerAllBlocks()
        CustomEntitiesManager.registerAllEntities()
        ShopManager.registerEcoProvider()
    }

    /**
     * Get the loaders for every plugin eco integrates with.
     *
     * @return The integration loaders.
     */
    override fun loadIntegrationLoaders(): List<IntegrationLoader> {
        return listOf(
            // AntiGrief
            IntegrationLoader("IridiumSkyblock") { AntigriefManager.register(AntigriefIridiumSkyblock()) },
            IntegrationLoader("DeluxeCombat") { AntigriefManager.register(AntigriefDeluxeCombat()) },
            IntegrationLoader("SuperiorSkyblock2") { AntigriefManager.register(AntigriefSuperiorSkyblock2()) },
            IntegrationLoader("BentoBox") { AntigriefManager.register(AntigriefBentoBox()) },
            IntegrationLoader("WorldGuard") { AntigriefManager.register(AntigriefWorldGuard()) },
            IntegrationLoader("GriefPrevention") { AntigriefManager.register(AntigriefGriefPrevention()) },
            IntegrationLoader("FactionsUUID") { AntigriefManager.register(AntigriefFactionsUUID()) },
            IntegrationLoader("Towny") { AntigriefManager.register(AntigriefTowny()) },
            IntegrationLoader("Lands") { AntigriefManager.register(AntigriefLands(this)) },
            IntegrationLoader("Kingdoms") { AntigriefManager.register(AntigriefKingdoms()) },
            IntegrationLoader("RPGHorses") { AntigriefManager.register(AntigriefRPGHorses()) },
            IntegrationLoader("Residence") { AntigriefManager.register(AntigriefResidence()) },
            IntegrationLoader("HuskTowns") { AntigriefManager.register(AntigriefHuskTowns()) },
            IntegrationLoader("HuskClaims") { AntigriefManager.register(AntigriefHuskClaims()) },
            IntegrationLoader("CombatLogX") { AntigriefManager.register(AntigriefCombatLogX()) },
            IntegrationLoader("PvPManager") { AntigriefManager.register(AntigriefPvPManager()) },
            IntegrationLoader("FabledSkyblock") { AntigriefManager.register(AntigriefFabledSkyBlock()) },
            IntegrationLoader("PlotSquared") { AntigriefManager.register(AntigriefPlotSquared()) },

            // Anticheat
            IntegrationLoader("Spartan") { AnticheatManager.register(AnticheatSpartan()) },
            IntegrationLoader("Vulcan") { AnticheatManager.register(AnticheatVulcan()) },

            // Custom Entities
            IntegrationLoader("MythicMobs") { CustomEntitiesManager.register(CustomEntitiesMythicMobs()) },

            // Custom Items
            IntegrationLoader("Oraxen") {
                CustomItemsManager.register(CustomItemsOraxen(this))
                CustomBlocksManager.register(CustomBlocksOraxen(this))
            },
            IntegrationLoader("Nexo") {
                CustomItemsManager.register(CustomItemsNexo(this))
                CustomBlocksManager.register(CustomBlocksNexo(this))
            },
            IntegrationLoader("ItemsAdder") {
                CustomItemsManager.register(CustomItemsItemsAdder(this))
                CustomBlocksManager.register(CustomBlocksItemsAdder())
            },
            IntegrationLoader("CraftEngine") {
                CustomItemsManager.register(CustomItemsCraftEngine(this))
                CustomBlocksManager.register(CustomBlocksCraftEngine(this))
            },
            IntegrationLoader("HeadDatabase") { CustomItemsManager.register(CustomItemsHeadDatabase(this)) },
            IntegrationLoader("ExecutableItems") { CustomItemsManager.register(CustomItemsExecutableItems()) },
            IntegrationLoader("CustomCrafting") {
                CustomItemsManager.register(CustomItemsCustomCrafting())
                CraftingRecipeListener.registerValidator(CustomRecipeCustomCrafting())
            },
            IntegrationLoader("MythicMobs") { CustomItemsManager.register(CustomItemsMythicMobs(this)) },
            IntegrationLoader("CustomFishing") { CustomItemsManager.register(CustomItemsCustomFishing(this)) },
            IntegrationLoader("Denizen") { CustomItemsManager.register(CustomItemsDenizen()) },
            IntegrationLoader("ItemBridge") { CustomItemsManager.register(CustomItemsItemBridge()) },

            // Shop
            IntegrationLoader("ShopGUIPlus") { ShopManager.register(ShopShopGuiPlus()) },
            IntegrationLoader("zShop") { ShopManager.register(ShopZShop()) },
            IntegrationLoader("DeluxeSellwands") { ShopManager.register(ShopDeluxeSellwands()) },
            IntegrationLoader("EconomyShopGUI") { ShopManager.register(ShopEconomyShopGUI()) },
            IntegrationLoader("EconomyShopGUI-Premium") { ShopManager.register(ShopEconomyShopGUI()) },
            IntegrationLoader("ExcellentShop") { ShopManager.register(ShopExcellentShop()) },

            // AFK
            IntegrationLoader("Essentials") { AFKManager.register(AFKIntegrationEssentials()) },
            IntegrationLoader("CMI") { AFKManager.register(AFKIntegrationCMI()) },

            // Economy
            IntegrationLoader("Vault") {
                val rsp = Bukkit.getServer().servicesManager.getRegistration(Economy::class.java)
                if (rsp != null) {
                    EconomyManager.register(EconomyVault(rsp.provider))
                }
            },

            // Price
            IntegrationLoader("UltraEconomy") {
                for (currency in UltraEconomy.getAPI().currencies) {
                    registerCurrency(PriceFactoryUltraEconomy(currency))
                }
            },
            IntegrationLoader("PlayerPoints") { Prices.registerPriceFactory(PriceFactoryPlayerPoints()) },
            IntegrationLoader("RoyaleEconomy") {
                if (!MultiCurrencyHandler.getCurrencies().isNullOrEmpty()) {
                    for (currency in MultiCurrencyHandler.getCurrencies()) {
                        registerCurrency(PriceFactoryRoyaleEconomy(currency))
                    }
                }
            },
            IntegrationLoader("ExcellentEconomy") {
                val rsp = Bukkit.getServer().servicesManager.getRegistration(ExcellentEconomyAPI::class.java)
                if (rsp != null) {
                    val api = rsp.provider
                    for (currency in api.currencies) {
                        registerCurrency(PriceFactoryCoinsEngine(api, currency))
                    }
                }
            },
            IntegrationLoader("RedisEconomy") {
                val api = RedisEconomyAPI.getAPI()
                if (api != null) {
                    for (currency in api.currencies) {
                        registerCurrency(PriceFactoryRedisEconomy(currency))
                    }
                }
            },

            // Placeholder
            IntegrationLoader("PlaceholderAPI") { PlaceholderManager.addIntegration(PlaceholderIntegrationPAPI()) },

            // Misc
            IntegrationLoader("mcMMO") { McmmoManager.register(McmmoIntegrationImpl()) },
            IntegrationLoader("Multiverse-Inventories") {
                this.eventManager.registerListener(
                    MultiverseInventoriesIntegration(this)
                )
            },
            IntegrationLoader("ModelEngine") { ModelManager.register(ModelIntegrationModelEngine()) },
            IntegrationLoader("BetterModel") { ModelManager.register(ModelIntegrationBetterModel()) }
        )
    }

    /**
     * Register a currency price factory, skipping it if its name is already taken by another
     * factory, so that one clashing currency doesn't stop the rest from loading.
     */
    private fun registerCurrency(factory: PriceFactory) {
        try {
            Prices.registerPriceFactory(factory)
        } catch (e: IllegalStateException) {
            this.logger.warning(e.message)
        }
    }

    /**
     * Get the listeners to register, including the paper or spigot specific variants.
     *
     * @return The listeners.
     */
    override fun loadListeners(): List<Listener> {
        val playerPlacedMarkers = PlayerPlacedMarkers(this)

        val listeners = mutableListOf(
            AnvilMechanicsListener(this),
            DragAndDropShellListener(),
            ArmorListener(),
            EntityDeathByEntityListeners(this),
            CraftingRecipeListener(this),
            StackedRecipeListener(this),
            BukkitRecipeChangeListener,
            WorkstationRecipeListener(this),
            SmeltingFuelListener(),
            brewingPacketHandler,
            GUIListener(this),
            GUIQuitListener,
            ArrowDataListener(this),
            ArmorChangeEventListeners(this),
            ProfileLoadListener(this, profileHandler),
            PlayerBlockListener(this, playerPlacedMarkers),
            BlockDestroyListener(playerPlacedMarkers),
            ServerLocking,
            OutdatedPlugins,
            AutocrafterPatch,
            PlayerHealthPatch,
            UnenchantablePatch,
            UngrindablePatch,
            SpiderClimbing,
            UnconsumablePatch,
            persistentActionBarTicker,
            experienceBarTicker
        )

        if (Prerequisite.HAS_PAPER.isMet) {
            listeners.add(PlayerJumpListenersPaper())
            listeners.add(NaturalExpGainListenersPaper())
            listeners.add(ArmorListenerPaper())
            listeners.add(BukkitRecipeChangeListenerPaper)
            listeners.add(this.getProxy(ThrownTridentProxy::class.java).getListener())
        } else {
            listeners.add(PlayerJumpListenersSpigot())
            listeners.add(NaturalExpGainListenersSpigot())
        }

        return listeners
    }

    /**
     * Get the packet listeners to register, including those provided by the NMS proxy.
     *
     * @return The packet listeners.
     */
    override fun loadPacketListeners(): List<PacketListener> {
        val packetListeners = this.getProxy(PacketHandlerProxy::class.java).getPacketListeners(this) +
            listOf(brewingPacketHandler, GrindstonePacketHandler(this))

        if (!Prerequisite.HAS_PAPER.isMet) {
            return packetListeners
        }

        return packetListeners + this.getProxy(ThrownTridentProxy::class.java).getPacketListener()
    }
}
