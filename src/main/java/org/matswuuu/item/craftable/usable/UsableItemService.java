package org.matswuuu.item.craftable.usable;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.event.item.UserActivateUsableItemEvent;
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
