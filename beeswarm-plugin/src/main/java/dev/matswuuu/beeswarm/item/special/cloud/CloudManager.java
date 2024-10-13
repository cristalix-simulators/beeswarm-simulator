package dev.matswuuu.beeswarm.item.special.cloud;

//@Component
//@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
//@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class CloudManager {

//    UserRepository userRepository;
//    FieldService fieldService;
//    Map<UUID, Boolean> clouds = new HashMap<>();
//
//    @GenericEventHandler
//    public void onUserActivateUsableItem(UserActivateUsableItemEvent<CloudVial> event) {
//        var user = event.getGamePlayer();
//        spawnCloud(user, fieldService.getField(user));
//    }
//
//    @GenericEventHandler
//    public void onUserIntersectsEntityBB(UserIntersectEntityBBEvent event) {
//        var uuid = event.getMobUuid();
//        if (!clouds.containsKey(uuid) || clouds.get(uuid)) return;
//
//        var user = event.getGamePlayer();
//        var state = event.isIntersect();
//
//        clouds.put(uuid, state);
//        userRepository.changeStats(user, Stats.POLLEN, state ? 0.25 : -0.25);
//    }
//
//    private void spawnCloud(User user, Field field) {
//        var uuid = UUID.randomUUID();
//        clouds.put(uuid, false);

//        var b = field.getRandomFlowerBlock().getBlock();
//        var outData = new AdvancedModTransfer()
//                .writeUUID(uuid)
//                .writeString(field.getWorld())
//                .writeInt(300)
//                .writeInt(b.getY());
//
//        for (int i = 0; i < 5; i++) {
//            var block = field.getRandomFlowerBlock().getBlock();
//
//            outData.writeInt(block.getX())
//                    .writeInt(block.getZ());
//        }
//
//        outData.send("bss:create_cloud", user);
//    }

}
