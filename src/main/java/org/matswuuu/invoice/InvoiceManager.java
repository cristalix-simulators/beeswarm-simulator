package org.matswuuu.invoice;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import dev.matswuuu.listener.message.MessageHandler;
import dev.matswuuu.listener.message.MessageListener;
import dev.matswuuu.util.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.matswuuu.event.invoice.UserDonateEvent;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.data.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.user.mongo.UserDataService;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.MessageUtil;
import ru.cristalix.core.invoice.IInvoiceService;
import ru.cristalix.core.invoice.Invoice;
import ru.cristalix.core.invoice.TransactionCategory;

import java.lang.reflect.Type;
import java.util.*;

@Slf4j
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class InvoiceManager implements MessageListener, InitializableManager, JsonDeserializer<InvoiceData> {

    Map<String, InvoiceData> invoices = new LinkedHashMap<>();
    GsonManager gsonManager;
    UserRepository userRepository;
    UserDataService userDataService;
    IInvoiceService invoiceService;

    @Override
    public void initialize() {
        List<InvoiceData> list = gsonManager.getGsonList("donate/invoice.json", InvoiceData.class);
        for (var invoice : list)
            invoices.put(invoice.name(), invoice);
    }

    public void loadInvoiceMenu(User user) {
        var limitedItemsPurchased = user.getLimitedItemsPurchased();
        var outData = new AdvancedModTransfer();

        for (var invoiceData : invoices.values()) {
            var name = invoiceData.name();

            outData.writeString(invoiceData.groupType())
                    .writeString(invoiceData.groupName())
                    .writeString(name)
                    .writeString(invoiceData.texture())
                    .writeString(invoiceData.description())
                    .writeMap(invoiceData.prices())
                    .writeBoolean(limitedItemsPurchased.containsKey(name));
        }

        outData.send("bss:load_invoice_menu", user);
    }

    @MessageHandler(channel = "bss:urequest_invoice")
    public void updateInvoiceMenu(Player player, AdvancedModTransfer data) {
        var user = userDataService.getUser(player);

        invoiceService.getBalanceData(user.getId()).thenAccept(balanceData -> {
            var outData = new AdvancedModTransfer().writeInt(balanceData.getTotalCrystals());

            for (var invoiceData : invoices.values()) {
                var category = invoiceData.category();
                if ((category != TransactionCategory.SUBSCRIPTION) &&
                        (category != TransactionCategory.PET)) continue;

                var name = invoiceData.name();
                outData.writeString(name)
                        .writeBoolean(user.getLimitedItemsPurchased().containsKey(name));
            }

            outData.send("bss:update_invoice_menu", user);
        });
    }

    @MessageHandler(channel = "bss:donate")
    private void donate(Player player, AdvancedModTransfer data) {
        var user = userDataService.getUser(player);
        var name = data.readString();
        var amount = data.readInt();
        var invoiceData = invoices.get(name);
        if (invoiceData == null) {
            MessageUtil.sendMessage(user, "beeswarm.util.error");
            return;
        }

        var invoice = invoiceData.invoices().get(amount);
        if (invoice == null) {
            MessageUtil.sendMessage(user, "beeswarm.util.error");
            return;
        }

        new UserDonateEvent(user, invoiceData.name(), invoiceData.category(), amount).callEvent();
        MessageUtil.sendMessage(user, "beeswarm.success");

        var uuid = user.getId();
//        invoiceService.bill(uuid, invoice).thenAccept(result -> Bukkit.getScheduler().runTask(beeSwarm, () -> {
//            System.out.println(result.getError());
//            System.out.println(result.getErrorMessage());
//            System.out.println(result.getTransactionResult().getCrystalsLeft());
//
//            new UserDonateEvent(user, invoiceData.name(), invoiceData.category(), amount).callEvent();
//        }));
    }

    @EventHandler
    public void onUserDonate(UserDonateEvent event) {
        var user = event.getUser();
        var name = event.getName();
        var amount = event.getAmount();

        log.info("{}({}) bought {}:{}",
                user.getPlayer().getName(), user.getId(), name, amount);

        switch (event.getCategory()) {
            case GAME_CURRENCY -> {
                switch (name) {
                    case "honey" -> userRepository.changeHoneyAmount(user, amount);
                }
            }
            case GAME_ITEM -> userRepository.changeItemAmount(user, name, amount);
        }
    }

    @Override
    public InvoiceData deserialize(JsonElement json, Type type,
                                   JsonDeserializationContext context) {
        var jsonObject = json.getAsJsonObject();
        var name = jsonObject.get("name").getAsString();
        var texture = jsonObject.get("texture").getAsString();
        var description = jsonObject.get("description").getAsString();
        var category = TransactionCategory.valueOf(
                jsonObject.get("category").getAsString());
        var invoiceDescription = jsonObject.get("invoiceDescription").getAsString();
        var humanDescription = jsonObject.get("humanDescription").getAsString();
        Map<Integer, Integer> prices = GsonUtility.getGsonMap(jsonObject.get("prices"),
                new TypeToken<TreeMap<Integer, Integer>>(){}.getType());
        var groupType = jsonObject.get("groupType").getAsString();
        var groupName = jsonObject.get("groupName").getAsString();

        var invoices = new HashMap<Integer, Invoice>();
        for (var e : prices.entrySet()) {
            var invoice = Invoice.builder()
                    .price(e.getValue())
                    .category(category)
                    .allowBonuses(true)
                    .description(invoiceDescription)
                    .humanDescription(humanDescription)
                    .build();

            invoices.put(e.getKey(), invoice);
        }

        return new InvoiceData(name, texture, description, category, prices,
                invoices, groupType, groupName);
    }

}
