package dev.matswuuu.beeswarm.structure.blender;

import dev.matswuuu.beeswarm.structure.StructureService;
import dev.matswuuu.beeswarm.user.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BlenderService {

    StructureService structureService;
//
//    public CraftingItem getCraftingItem(String structureName, String itemName) {
//        var blender = structureService.<Blender>getStructure(structureName);
//        return blender.getItems().get(itemName);
//    }


//    private CraftingItem getCraftingItem(String itemName) {
//        return blender.getItems().stream()
//                .filter(item -> item.itemName().equals(itemName))
//                .findFirst()
//                .orElse(null);
//    }
//
//    private long getTotal(User user, CraftingItem craftingItem) {
//        var userItems = user.getItems();
//        return craftingItem.price().entrySet().stream()
//                .mapToLong(e -> {
//                    var inventoryItem = userItems.get(e.getKey());
//                    return inventoryItem == null ? 0 : inventoryItem.getAmount() / e.getValue();
//                })
//                .min()
//                .orElse(0);
//    }
//
//    private long getCraftTime(BlenderItem blenderItem) {
//        return getCraftingItem(blenderItem.getItemName()).craftTime().toMillis();
//    }
//
//    @MessageHandler(MessageChannel.BLENDER_REQUEST_CHOICE_SCREEN_LOAD)
//    public void onUserRequestBlenderChoiceScreenLoad(@Sender Player player) {
//        ModTransferManager.get().send(MessageChannel.BLENDER_CHOICE_SCREEN_LOAD,
//                player, blender.getItems());
//    }
//
//    @MessageHandler(MessageChannel.BLENDER_REQUEST_CRAFT_SCREEN_LOAD)
//    public void onUserRequestCraftScreenLoad(@Sender User user) {
//        var blenderItem = user.getBlenderItem();
//        ModTransferManager.get().send(MessageChannel.BLENDER_CRAFT_SCREEN_LOAD, user,
//                blenderItem.getTimeStarted(),
//                blenderItem.getItemName(),
//                blenderItem.getAmount(),
//                getCraftTime(blenderItem)
//        );
//    }
//
//    @MessageHandler(MessageChannel.BLENDER_CRAFT_START)
//    public void onUserStartCraft(@Sender User user, String itemName, long amount) {
//        var craftingItem = getCraftingItem(itemName);
//        if (getTotal(user, craftingItem) < amount) return;
//
//        userRepository.changeItemAmount(user, craftingItem.price(), -1 * amount);
//        user.setBlenderItem(new BlenderItem(itemName, amount));
//        ModTransferManager.get().send(MessageChannel.BLENDER_IS_CRAFT_SCREEN_LOADED, user);
//    }
//
//    @MessageHandler(MessageChannel.BLENDER_SPEED)
//    public void onUserSpeedCraft(@Sender User user) {
//        var blenderItem = user.getBlenderItem();
//        var amount = blenderItem.getAmount();
//        var userItems = user.getItems();
//
//        if (userItems.containsKey(ItemName.TICKET) &&
//                userItems.get(ItemName.TICKET).getAmount() >= amount) {
//            var done = blenderItem.getTimeCompleted() / getCraftTime(blenderItem);
//            end(user, amount);
//            userRepository.changeItemAmount(user, ItemName.TICKET, -(amount - done));
//        }
//    }
//
//    @MessageHandler(MessageChannel.BLENDER_END)
//    public void onUserCancelCraft(@Sender User user) {
//        var blenderItem = user.getBlenderItem();
//        var done = blenderItem.getTimeCompleted() / getCraftTime(blenderItem);
//        end(user, done);
//    }
//
//    private void end(User user, long done) {
//        var blenderItem = user.getBlenderItem();
//        var itemName = blenderItem.getItemName();
//        userRepository.changeItemAmount(user, itemName, done);
//
//        var rest = blenderItem.getAmount() - done;
//        if (rest > 0)
//            userRepository.changeItemAmount(user, getCraftingItem(itemName).price(), rest);
//
//        user.setBlenderItem(null);
//
//        ModTransferManager.get().send(
//                MessageChannel.BLENDER_IS_CHOICE_SCREEN_LOADED, user);
//    }

}
