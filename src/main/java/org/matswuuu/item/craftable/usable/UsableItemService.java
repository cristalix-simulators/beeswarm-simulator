package org.matswuuu.item.craftable.usable;

import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.matswuuu.item.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Autowired))
public class UsableItemService {

    ItemService itemService;

    @PostConstruct
    public void init() {
//        AdvancedModTransfer.registerUserChannel("bss:usable_activate", (u, data) -> {
//            val itemName = data.readString();
//            val item = (UsableItem) itemService.getItem(itemName);
//
//            if (!u.getItems().containsKey(item)) return;
//
//            new UserActivateUsableItemEvent(u, item).callEvent();
//        });
    }

}
