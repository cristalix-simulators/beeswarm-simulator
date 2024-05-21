package org.matswuuu.invoice;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.user.User;
import org.matswuuu.utils.AdvancedModTransfer;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.invoice.IInvoiceService;
import ru.cristalix.core.invoice.Invoice;
import ru.cristalix.core.invoice.InvoiceService;
import ru.cristalix.core.invoice.TransactionCategory;
import ru.cristalix.core.network.ISocketClient;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class InvoiceManager implements InitializableManager, JsonDeserializer<Invoice> {

    IInvoiceService invoiceService = new InvoiceService(ISocketClient.get());
    List<Invoice> invoices = new ArrayList<>();

    @Override
    public void initialize() {
        CoreApi.get().registerService(IInvoiceService.class, invoiceService);

        AdvancedModTransfer.registerUserChannel("bss:donate", this::donate);
    }

    private void donate(User user, AdvancedModTransfer data) {
        val uuid = user.getUuid();
        val id = data.readInt();
        val invoice = invoices.get(id);

        invoiceService.bill(uuid, invoice).thenAccept(result -> {

        });
    }

    @Override
    public Invoice deserialize(JsonElement json, Type type,
                               JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();
        val price = jsonObject.get("price").getAsInt();
        val category = TransactionCategory.valueOf(
                jsonObject.get("category").getAsString());
        val description = jsonObject.get("description").getAsString();
        val humanDescription = jsonObject.get("humanDescription").getAsString();

        return Invoice.builder()
                .price(price)
                .category(category)
                .allowBonuses(true)
                .description(description)
                .humanDescription(humanDescription)
                .build();
    }

}
