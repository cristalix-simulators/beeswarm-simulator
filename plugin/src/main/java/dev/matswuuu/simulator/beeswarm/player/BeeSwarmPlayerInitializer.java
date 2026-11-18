package dev.matswuuu.simulator.beeswarm.player;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.battlepass.BattlePassService;
import dev.matswuuu.simulator.beeswarm.bee.BeeService;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityService;
import dev.matswuuu.simulator.beeswarm.equipment.Equipment;
import dev.matswuuu.simulator.beeswarm.equipment.config.EquipmentConfig;
import dev.matswuuu.simulator.beeswarm.equipment.config.EquipmentDefinition;
import dev.matswuuu.simulator.beeswarm.hive.HivePollenConversionService;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlotService;
import dev.matswuuu.simulator.beeswarm.antchallenge.AntChallengeService;
import dev.matswuuu.simulator.beeswarm.mob.MobService;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarmService;
import dev.matswuuu.simulator.booster.BoosterService;
import dev.matswuuu.simulator.chat.ChatService;
import dev.matswuuu.simulator.event.EventService;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.game.aura.AuraService;
import dev.matswuuu.simulator.game.perk.PerkService;
import dev.matswuuu.simulator.game.pet.PetService;
import dev.matswuuu.simulator.game.resource.config.GameResourceConfig;
import dev.matswuuu.simulator.guide.GuideService;
import dev.matswuuu.simulator.achievement.AchievementService;
import dev.matswuuu.simulator.leaderboard.LeaderboardService;
import dev.matswuuu.simulator.rank.RankService;
import dev.matswuuu.simulator.notification.GameNotificationService;
import dev.matswuuu.simulator.notification.NotificationService;
import dev.matswuuu.simulator.player.SimulatorPlayerInitializer;
import dev.matswuuu.simulator.player.SimulatorPlayerService;
import dev.matswuuu.simulator.quest.QuestService;
import dev.matswuuu.simulator.rebirth.RebirthService;
import dev.matswuuu.simulator.rebirth.talent.TalentService;
import dev.matswuuu.simulator.resourcepack.ResourcePackService;
import dev.matswuuu.simulator.settings.PlayerSettingsService;
import dev.matswuuu.simulator.stat.StatService;
import dev.matswuuu.simulator.vip.VipService;
import dev.matswuuu.simulator.visual.VisualObjectService;
import dev.matswuuu.simulator.world.SimulatorWorldService;

import java.util.ArrayList;
import java.util.List;

public class BeeSwarmPlayerInitializer extends SimulatorPlayerInitializer<BeeSwarmPlayer> {

    public static final String BIND_CATEGORY = "BeeSwarm";

    private final HiveSlotService hiveSlotService;
    private final BeeService beeService;
    private final BeeSwarmService beeSwarmService;
    private final HivePollenConversionService hivePollenConversionService;
    private final BeeAbilityService beeAbilityService;
    private final MobService mobService;
    private final AntChallengeService antChallengeService;
    private final ConfigSupplier<EquipmentConfig> equipmentConfig;

    public BeeSwarmPlayerInitializer(SimulatorWorldService worldService,
                                     SimulatorPlayerService<?> playerService,
                                     ResourcePackService resourcePackService,
                                     StatService statService,
                                     GameObjectService gameObjectService,
                                     AuraService auraService,
                                     PetService petService,
                                     PerkService perkService,
                                     EventService eventService,
                                     PlayerSettingsService settingsService,
                                     GameNotificationService notificationService,
                                     VisualObjectService visualObjectService,
                                     ConfigSupplier<GameResourceConfig> resourceConfig,
                                     GuideService guideService,
                                     BattlePassService battlePassService,
                                     QuestService questService,
                                     BoosterService boosterService,
                                     RebirthService rebirthService,
                                     TalentService talentService,
                                     VipService vipService,
                                     ChatService chatService,
                                     LeaderboardService leaderboardService,
                                     RankService rankService,
                                     HiveSlotService hiveSlotService,
                                     BeeService beeService,
                                     BeeSwarmService beeSwarmService,
                                     HivePollenConversionService hivePollenConversionService,
                                     BeeAbilityService beeAbilityService,
                                     MobService mobService,
                                     AntChallengeService antChallengeService,
                                     ConfigSupplier<EquipmentConfig> equipmentConfig) {
        super(
                BIND_CATEGORY,
                worldService,
                playerService,
                resourcePackService,
                statService,
                gameObjectService,
                auraService,
                petService,
                perkService,
                eventService,
                settingsService,
                notificationService,
                visualObjectService,
                resourceConfig,
                guideService,
                battlePassService,
                questService,
                boosterService,
                rebirthService,
                talentService,
                vipService,
                chatService,
                leaderboardService,
                rankService
        );
        this.hiveSlotService = hiveSlotService;
        this.beeService = beeService;
        this.beeSwarmService = beeSwarmService;
        this.hivePollenConversionService = hivePollenConversionService;
        this.beeAbilityService = beeAbilityService;
        this.mobService = mobService;
        this.antChallengeService = antChallengeService;
        this.equipmentConfig = equipmentConfig;
    }

    @Override
    public void initializeData(BeeSwarmPlayer simulatorPlayer) {
        super.initializeData(simulatorPlayer);
        gameObjectService.normalize(simulatorPlayer.getEquipment().values());
        hiveSlotService.initializeSlots(simulatorPlayer);
        beeService.initializeBees(simulatorPlayer);
        mobService.initMobs(simulatorPlayer);
        simulatorPlayer.invalidateStatCache();
    }

    /**
     * Equips the selected equipment of the inventory, one piece per slot. Legacy saves kept the
     * equipped pieces apart from the inventory: those are matched to an owned piece by name, or
     * added to the inventory. Initial equipment the player does not own yet is added and equipped
     * if its slot is empty; owning it already means an empty slot was the player's choice.
     */
    private void initializeEquipment(BeeSwarmPlayer simulatorPlayer) {
        List<Equipment> legacy = new ArrayList<>(simulatorPlayer.getEquipment().values());

        List<Equipment> owned = simulatorPlayer.getInventory()
                .getItems(BeeSwarmInventorySections.EQUIPMENT, Equipment.class);
        for (Equipment equipment : owned) {
            if (!equipment.isSelected()) continue;
            if (isSlotTaken(simulatorPlayer, equipment)) {
                equipment.setSelected(false);
            } else {
                simulatorPlayer.setEquipment(equipment);
            }
        }

        for (Equipment equipment : legacy) {
            if (isSlotTaken(simulatorPlayer, equipment)) continue;
            Equipment match = owned.stream()
                    .filter(item -> item.getName().equals(equipment.getName()))
                    .findFirst()
                    .orElse(null);
            if (match == null) {
                addEquipment(simulatorPlayer, equipment);
            } else {
                simulatorPlayer.setEquipment(match);
            }
        }

        for (String name : equipmentConfig.get().getInitialEquipment()) {
            if (simulatorPlayer.getInventory().getItem(BeeSwarmInventorySections.EQUIPMENT, name).isPresent()) continue;
            Equipment equipment = gameObjectService.create(name);
            if (isSlotTaken(simulatorPlayer, equipment)) continue;
            addEquipment(simulatorPlayer, equipment);
        }
    }

    private boolean isSlotTaken(BeeSwarmPlayer simulatorPlayer, Equipment equipment) {
        return simulatorPlayer.getEquipment(equipment.getEquipmentType()).isPresent();
    }

    @SuppressWarnings("unchecked")
    private void addEquipment(BeeSwarmPlayer simulatorPlayer, Equipment equipment) {
        ((SimulatorPlayerService<BeeSwarmPlayer>) playerService).addItem(simulatorPlayer, equipment);
        simulatorPlayer.setEquipment(equipment);
    }

    @Override
    public void initializePlayer(BeeSwarmPlayer simulatorPlayer) {
        super.initializePlayer(simulatorPlayer);
        initializeEquipment(simulatorPlayer);
        // A blender craft only progresses while its player is online
        if (simulatorPlayer.getBlenderCraft() != null) {
            simulatorPlayer.getBlenderCraft().resume(System.currentTimeMillis());
        }
    }

    @Override
    public void initializeMods(BeeSwarmPlayer simulatorPlayer) {
        super.initializeMods(simulatorPlayer);
        if (!simulatorPlayer.isModsLoaded()) return;

        beeSwarmService.addSwarm(simulatorPlayer);
    }

    /**
     * Runs on quit before the player is saved, so the pollen their bees carry is back in the bag.
     */
    @Override
    public void destroy(BeeSwarmPlayer simulatorPlayer) {
        super.destroy(simulatorPlayer);
        hivePollenConversionService.stop(simulatorPlayer);
        // Before the mobs despawn, so the challenge clears its own ants and pays out while the player is here.
        antChallengeService.destroy(simulatorPlayer);
        mobService.despawnAll(simulatorPlayer);
        beeAbilityService.removePlayer(simulatorPlayer);
        simulatorPlayer.clearBuffs();
        beeSwarmService.removeSwarm(simulatorPlayer);
        if (simulatorPlayer.getBlenderCraft() != null) {
            simulatorPlayer.getBlenderCraft().pause(System.currentTimeMillis());
        }
    }

}
