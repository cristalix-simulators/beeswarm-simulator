package org.matswuuu.invoice;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.inventory.InventoryScreen;
import org.matswuuu.shop.singleshop.PreLoadedSingleShop;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.Utils;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InvoiceManager implements InitializableManager {

    Map<String, InvoiceElement> invoices = new HashMap<>();
    Map<String, InvoiceGroup> groups = new LinkedHashMap<>();

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:load_invoice_menu", this::load);
        AdvancedModTransfer.registerChannel("bss:update_invoice_menu", this::update);
    }

    private void load(AdvancedModTransfer data) {
        while (data.isReadable()) {
            val groupName = data.readString();
            groups.putIfAbsent(groupName, new InvoiceGroup(groupName));

            val name = data.readString();
            val localizedName = data.readString();
            val prices = data.readMap(int.class, int.class);
            val state = data.readBoolean();

            val element = new InvoiceElement(name, localizedName, prices, state);
            groups.get(groupName).addInvoice(element);
            invoices.put(name, element);
        }

        new AdvancedModTransfer().send("bss:urequest_invoice");
    }

    private void update(AdvancedModTransfer data) {
        val balance = data.readInt();

        while (data.isReadable()) {
            val name = data.readString();
            val state = data.readBoolean();

            invoices.get(name).setState(state);
        }

        new InvoiceScreen(balance, groups.values()).open();
    }

    public void open() {
        Utils.openWaitingScreen();

        val channel = invoices.isEmpty() ? "bss:request_invoice" : "bss:urequest_invoice";
        new AdvancedModTransfer().send(channel);
    }

}
