package dev.matswuuu.beeswarm.structure.blender;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.structure.UserPressStructureEvent;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.structure.StructureService;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BlenderManager {

    StructureService structureService;
    UserRepository userRepository;

    @NonFinal
    Blender blender;

    @PostConstruct
    public void init() {
        this.blender = structureService.getSingleStructure(Blender.class);
    }

    private CraftingItem getCraftingItem(String itemName) {
        return blender.getItems().stream()
                .filter(item -> item.itemName().equals(itemName))
                .findFirst()
                .orElse(null);
    }

    private long getTotal(User user, CraftingItem craftingItem) {
        var userItems = user.getItems();
        return craftingItem.price().entrySet().stream()
                .mapToLong(e -> {
                    var inventoryItem = userItems.get(e.getKey());
                    return inventoryItem == null ? 0 : inventoryItem.getAmount() / e.getValue();
                })
                .min()
                .orElse(0);
    }

    private long getCraftTime(BlenderItem blenderItem) {
        return getCraftingItem(blenderItem.getItemName()).craftTime().toMillis();
    }

    @GenericEventHandler
    public void onUserPressStructure(UserPressStructureEvent<Blender> event) {
        var user = event.getGamePlayer();
        var blenderItem = user.getBlenderItem();

        if (blenderItem == null) {
            ModTransferManager.get().send(
                    ModTransferChannel.BLENDER_IS_CHOICE_SCREEN_LOADED, user);
        } else {
            if (blenderItem.isEnded(getCraftTime(blenderItem))) {
                end(user, blenderItem.getAmount());
            } else {
                ModTransferManager.get().send(
                        ModTransferChannel.BLENDER_IS_CRAFT_SCREEN_LOADED, user);
            }
        }
    }

    @MessageHandler(ModTransferChannel.BLENDER_REQUEST_CHOICE_SCREEN_LOAD)
    public void onUserRequestBlenderChoiceScreenLoad(@Sender Player player) {
        ModTransferManager.get().send(ModTransferChannel.BLENDER_CHOICE_SCREEN_LOAD,
                player, blender.getItems());
    }

    @MessageHandler(ModTransferChannel.BLENDER_REQUEST_CRAFT_SCREEN_LOAD)
    public void onUserRequestCraftScreenLoad(@Sender User user) {
        var blenderItem = user.getBlenderItem();
        ModTransferManager.get().send(ModTransferChannel.BLENDER_CRAFT_SCREEN_LOAD, user,
                blenderItem.getTimeStarted(),
                blenderItem.getItemName(),
                blenderItem.getAmount(),
                getCraftTime(blenderItem)
        );
    }

    @MessageHandler(ModTransferChannel.BLENDER_CRAFT_START)
    public void onUserStartCraft(@Sender User user, String itemName, long amount) {
        var craftingItem = getCraftingItem(itemName);
        if (getTotal(user, craftingItem) < amount) return;

        userRepository.changeItemAmount(user, craftingItem.price(), -1 * amount);
        user.setBlenderItem(new BlenderItem(itemName, amount));
        ModTransferManager.get().send(ModTransferChannel.BLENDER_IS_CRAFT_SCREEN_LOADED, user);
    }

    @MessageHandler(ModTransferChannel.BLENDER_SPEED)
    public void onUserSpeedCraft(@Sender User user) {
        var blenderItem = user.getBlenderItem();
        var amount = blenderItem.getAmount();
        var userItems = user.getItems();

        if (userItems.containsKey(ItemName.TICKET) &&
                userItems.get(ItemName.TICKET).getAmount() >= amount) {
            var done = blenderItem.getTimeCompleted() / getCraftTime(blenderItem);
            end(user, amount);
            userRepository.changeItemAmount(user, ItemName.TICKET, -(amount - done));
        }
    }

    @MessageHandler(ModTransferChannel.BLENDER_END)
    public void onUserCancelCraft(@Sender User user) {
        var blenderItem = user.getBlenderItem();
        var done = blenderItem.getTimeCompleted() / getCraftTime(blenderItem);
        end(user, done);
    }

    private void end(User user, long done) {
        var blenderItem = user.getBlenderItem();
        var itemName = blenderItem.getItemName();
        userRepository.changeItemAmount(user, itemName, done);

        var rest = blenderItem.getAmount() - done;
        if (rest > 0)
            userRepository.changeItemAmount(user, getCraftingItem(itemName).price(), rest);

        user.setBlenderItem(null);

        ModTransferManager.get().send(
                ModTransferChannel.BLENDER_IS_CHOICE_SCREEN_LOADED, user);
    }

}
