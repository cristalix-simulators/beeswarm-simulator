package org.matswuuu.invoice;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.GsonDeserializer;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.invoice.IInvoiceService;
import ru.cristalix.core.invoice.Invoice;
import ru.cristalix.core.invoice.InvoiceService;
import ru.cristalix.core.invoice.TransactionCategory;
import ru.cristalix.core.network.ISocketClient;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@GsonDeserializer(clazz = InvoiceData.class, files = {"invoice"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class InvoiceManager implements InitializableManager, JsonDeserializer<InvoiceData> {

    IInvoiceService invoiceService = new InvoiceService(ISocketClient.get());
    List<InvoiceData> invoices = new ArrayList<>();
    GsonManager gsonManager;

    @Override
    public void initialize() {
        CoreApi.get().registerService(IInvoiceService.class, invoiceService);

        invoices.addAll(gsonManager.getGsonList("invoice.json"));

        AdvancedModTransfer.registerUserChannel("bss:donate", this::donate);
        AdvancedModTransfer.registerUserChannel("bss:request_invoice", this::loadInvoiceMenu);
        AdvancedModTransfer.registerUserChannel("bss:urequest_invoice", this::updateInvoiceMenu);
    }

    private void loadInvoiceMenu(User user, AdvancedModTransfer data) {
        val outData = new AdvancedModTransfer();

        for (val invoiceData : invoices) {
            val name = invoiceData.name();

            outData.writeString(String.valueOf(invoiceData.category()))
                    .writeString(name)
                    .writeString(invoiceData.localizedName())
                    .writeMap(invoiceData.prices())
                    .writeBoolean(user.getPurchasedInvoices().contains(name));
        }

        outData.send("bss:load_invoice_menu", user);
    }

    private void updateInvoiceMenu(User user, AdvancedModTransfer data) {
        invoiceService.getBalanceData(user.getUuid()).thenAccept(balanceData -> {
            val outData = new AdvancedModTransfer().writeInt(balanceData.getTotalCrystals());

            for (val invoiceData : invoices) {
                val name = invoiceData.name();

                outData.writeString(name)
                        .writeBoolean(user.getPurchasedInvoices().contains(name));
            }

            outData.send("bss:update_invoice_menu", user);
        });
    }

    private void donate(User user, AdvancedModTransfer data) {
        val uuid = user.getUuid();
        val id = data.readInt();
//        val invoice = invoices.get(id);

//        invoiceService.bill(uuid, invoice).thenAccept(result -> {
//
//        });
    }

    @Override
    public InvoiceData deserialize(JsonElement json, Type type,
                               JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();
        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val category = TransactionCategory.valueOf(
                jsonObject.get("category").getAsString());
        val description = jsonObject.get("description").getAsString();
        val humanDescription = jsonObject.get("humanDescription").getAsString();
        Map<Integer, Integer> prices = GsonUtility.getGsonMap(jsonObject.get("prices"),
                new TypeToken<Map<Integer, Integer>>(){}.getType());

        val invoices = new HashMap<Integer, Invoice>();
        for (val e : prices.entrySet()) {
            val invoice = Invoice.builder()
                    .price(e.getValue())
                    .category(category)
                    .allowBonuses(true)
                    .description(description)
                    .humanDescription(humanDescription)
                    .build();

            invoices.put(e.getKey(), invoice);
        }

        return new InvoiceData(name, localizedName, category, prices, invoices);
    }

}
