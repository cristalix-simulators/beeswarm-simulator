package org.matswuuu.invoice;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.invoice.element.AbstractInvoiceElement;
import org.matswuuu.invoice.element.LargeInvoiceElement;
import org.matswuuu.invoice.element.MediumInvoiceElement;
import org.matswuuu.invoice.element.SmallInvoiceElement;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.Utils;
import ru.cristalix.enginex.element.GridLayout;
import ru.cristalix.enginex.util.LayoutPriority;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InvoiceManager implements InitializableManager {

    Map<String, List<AbstractInvoiceElement>> invoices = new HashMap<>();
    Map<String, InvoiceGroup> groups = new HashMap<>();

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:load_invoice_menu", this::load);
        AdvancedModTransfer.registerChannel("bss:update_invoice_menu", this::update);
    }

    private void load(AdvancedModTransfer data) {
        while (data.isReadable()) {
            val groupType = data.readString();
            val groupName = data.readString();
            val name = data.readString();
            val texture = data.readString();
            val localizedName = data.readString();
            val prices = new TreeMap<>(data.readMap(int.class, int.class));
            val state = data.readBoolean();

            val elements = new ArrayList<AbstractInvoiceElement>();
            InvoiceGroup group;
            switch (groupType) {
                case "SMALL": {
                    group = new InvoiceGroup(groupName, 1, new GridLayout(LayoutPriority.HORIZONTAL, 1, 0, 20));
                    for (val e : prices.entrySet())
                        elements.add(new SmallInvoiceElement(name, texture, localizedName, e.getKey(), e.getValue()));
                    break;
                }
                case "MEDIUM": {
                    group = new InvoiceGroup(groupName, 2, new GridLayout(LayoutPriority.HORIZONTAL, 0, 2, 20));
                    val price = prices.get(1);
                    elements.add(new MediumInvoiceElement(name, texture, localizedName, price, state));
                    break;
                }
                case "LARGE": {
                    group = new InvoiceGroup(groupName, 0, new GridLayout(LayoutPriority.HORIZONTAL, 0, 2, 20));
                    elements.add(new LargeInvoiceElement(name, texture, localizedName, prices));
                    break;
                }
                default:
                    throw new IllegalStateException("Unexpected value: " + groupType);
            }

            groups.putIfAbsent(groupName, group);
            groups.get(groupName).addInvoices(elements);
            invoices.put(name, elements);
        }

        new AdvancedModTransfer().send("bss:urequest_invoice");
    }

    private void update(AdvancedModTransfer data) {
        val balance = data.readInt();

        while (data.isReadable()) {
            val name = data.readString();
            val state = data.readBoolean();

            val elements = invoices.get(name);
            for (val e : elements)
                ((MediumInvoiceElement) e).setState(state);
        }

        new InvoiceScreen(balance, groups.values()).open();
    }

    public void open() {
        Utils.openWaitingScreen();

        val channel = invoices.isEmpty() ? "bss:request_invoice" : "bss:urequest_invoice";
        new AdvancedModTransfer().send(channel);
    }

}
