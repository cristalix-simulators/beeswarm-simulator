package dev.matswuuu.beeswarm.screen.donate;

import dev.matswuuu.beeswarm.hud.bind.BindElement;
import dev.matswuuu.beeswarm.hud.bind.overlay.bottomright.BottomRightBind;
import dev.matswuuu.beeswarm.hud.bind.overlay.bottomright.BottomRightBindElement;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.lwjgl.input.Keyboard;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InvoiceManager implements Manager, BottomRightBind {

//    Map<String, List<AbstractInvoiceElement>> invoices = new HashMap<>();
//    Map<String, InvoiceGroup> groups = new HashMap<>();
//
//    @Override
//    public void registerChannels(ModTransferManager modTransferManager) {
//        modTransferManager.registerChannel("bss:load_invoice_menu", this::load);
//        modTransferManager.registerChannel("bss:update_invoice_menu", this::update);
//    }
//
//    private void load(AdvancedModTransfer data) {
//        while (data.isReadable()) {
//            val groupType = data.readString();
//            val groupName = data.readString();
//            val name = data.readString();
//            val texture = data.readString();
//            val description = data.readString();
//            val prices = new TreeMap<>(data.readMap(int.class, int.class));
//            val state = data.readBoolean();
//
//            val elements = new ArrayList<AbstractInvoiceElement>();
//            InvoiceGroup group;
//            switch (groupType) {
//                case "SMALL": {
//                    group = new InvoiceGroup(groupName, 1, new GridLayout(LayoutPriority.HORIZONTAL, 1, 0, 20));
//                    for (val e : prices.entrySet())
//                        elements.add(new SmallInvoiceElement(name, texture, description, e.getKey(), e.getValue()));
//                    break;
//                }
//                case "MEDIUM": {
//                    group = new InvoiceGroup(groupName, 2, new GridLayout(LayoutPriority.HORIZONTAL, 0, 2, 20));
//                    val price = prices.get(1);
//                    elements.add(new MediumInvoiceElement(name, texture, description, price, state));
//                    break;
//                }
//                case "LARGE": {
//                    group = new InvoiceGroup(groupName, 0, new GridLayout(LayoutPriority.HORIZONTAL, 0, 2, 20));
//                    elements.add(new LargeInvoiceElement(name, texture, description, prices));
//                    break;
//                }
//                default:
//                    throw new IllegalStateException("Unexpected value: " + groupType);
//            }
//
//            groups.putIfAbsent(groupName, group);
//            groups.get(groupName).addInvoices(elements);
//            invoices.put(name, elements);
//        }
//
//        new AdvancedModTransfer().send("bss:urequest_invoice");
//    }
//
//    private void update(AdvancedModTransfer data) {
//        val balance = data.readInt();
//
//        while (data.isReadable()) {
//            val name = data.readString();
//            val state = data.readBoolean();
//
//            val elements = invoices.get(name);
//            for (val e : elements)
//                ((MediumInvoiceElement) e).setState(state);
//        }
//
//        new InvoiceScreen(balance, groups.values()).open();
//    }
//
//    public void open() {
//        Utils.sendCommand("donate", invoices.isEmpty());
//    }


    @Override
    public BindElement getElement() {
        return new BottomRightBindElement(2, "beeswarm.hud.donate", "I");
    }

    @Override
    public int getKey() {
        return Keyboard.KEY_I;
    }

    @Override
    public void onPress() {
        // open
    }

}
