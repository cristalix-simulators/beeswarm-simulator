package dev.matswuuu.simulator.beeswarm.player;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.battlepass.BattlePassService;
import dev.matswuuu.simulator.beeswarm.bee.BeeService;
import dev.matswuuu.simulator.beeswarm.equipment.Equipment;
import dev.matswuuu.simulator.beeswarm.equipment.EquipmentType;
import dev.matswuuu.simulator.beeswarm.equipment.config.EquipmentDefinition;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlotService;
import dev.matswuuu.simulator.booster.BoosterService;
import dev.matswuuu.simulator.chat.ChatService;
import dev.matswuuu.simulator.event.EventService;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.game.aura.AuraService;
import dev.matswuuu.simulator.game.perk.PerkService;
import dev.matswuuu.simulator.game.pet.PetService;
import dev.matswuuu.simulator.game.resource.config.GameResourceConfig;
import dev.matswuuu.simulator.guide.GuideService;
import dev.matswuuu.simulator.leaderboard.LeaderboardService;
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

import java.util.List;
import java.util.Map;

public class BeeSwarmPlayerInitializer extends SimulatorPlayerInitializer<BeeSwarmPlayer> {

    public static final String BIND_CATEGORY = "BeeSwarm";

    private final HiveSlotService hiveSlotService;
    private final BeeService beeService;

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
                                     HiveSlotService hiveSlotService,
                                     BeeService beeService) {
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
                leaderboardService
        );
        this.hiveSlotService = hiveSlotService;
        this.beeService = beeService;
    }

    @Override
    public void initializeData(BeeSwarmPlayer simulatorPlayer) {
        super.initializeData(simulatorPlayer);
        restoreEquipment(simulatorPlayer);
        hiveSlotService.initializeSlots(simulatorPlayer);
        beeService.initializeBees(simulatorPlayer);
    }

    private void restoreEquipment(BeeSwarmPlayer simulatorPlayer) {
        Map<EquipmentType, String> pending = simulatorPlayer.getPendingEquipmentNames();
        for (String name : List.copyOf(pending.values())) {
            gameObjectService.<Equipment, EquipmentDefinition>getDefinition(name)
                    .ifPresent(definition -> {
                        Equipment equipment = gameObjectService.create(definition, simulatorPlayer);
                        simulatorPlayer.setEquipment(equipment);
                    });
        }
        pending.clear();
    }

    @Override
    public void initializePlayer(BeeSwarmPlayer simulatorPlayer) {
        super.initializePlayer(simulatorPlayer);
    }

    @Override
    public void initializeMods(BeeSwarmPlayer simulatorPlayer) {
        super.initializeMods(simulatorPlayer);
    }

}
