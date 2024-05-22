package org.matswuuu.invoice;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.invoice.category.AbstractInvoiceElement;
import org.matswuuu.invoice.category.ItemInvoiceElement;
import org.matswuuu.invoice.category.SubscriptionInvoiceElement;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.Utils;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InvoiceManager implements InitializableManager {

    Map<String, AbstractInvoiceElement> invoices = new HashMap<>();
    Map<InvoiceGroupType, InvoiceGroup> groups = new LinkedHashMap<>();

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:load_invoice_menu", this::load);
        AdvancedModTransfer.registerChannel("bss:update_invoice_menu", this::update);
    }

    private void load(AdvancedModTransfer data) {
        while (data.isReadable()) {
            val group = InvoiceGroupType.valueOf(data.readString());
            groups.putIfAbsent(group, new InvoiceGroup(group));

            val name = data.readString();
            val localizedName = data.readString();
            val prices = data.readMap(int.class, int.class);
            val state = data.readBoolean();

            val element = new ItemInvoiceElement(name, localizedName, prices, state);
            groups.get(group).addInvoice(element);
            invoices.put(name, element);
        }

        new AdvancedModTransfer().send("bss:urequest_invoice");
    }

    private void update(AdvancedModTransfer data) {
        val balance = data.readInt();

        while (data.isReadable()) {
            val name = data.readString();
            val state = data.readBoolean();

            val element = (SubscriptionInvoiceElement) invoices.get(name);
            element.setState(state);
        }

        new InvoiceScreen(balance, groups.values()).open();
    }

    public void open() {
        Utils.openWaitingScreen();

        val channel = invoices.isEmpty() ? "bss:request_invoice" : "bss:urequest_invoice";
        new AdvancedModTransfer().send(channel);
    }

}
