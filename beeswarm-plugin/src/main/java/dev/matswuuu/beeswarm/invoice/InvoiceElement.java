package dev.matswuuu.beeswarm.invoice;

import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.invoice.Invoice;
import ru.cristalix.core.invoice.TransactionCategory;

import java.util.TreeMap;


@Builder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class InvoiceElement {

    String name;
    String texture;
    String localizedName;
    String description;
    String tooltip;
    TransactionCategory category;
    String invoiceDescription;
    String humanDescription;
    TreeMap<Integer, Integer> prices;
    int limit;

    public Invoice getInvoice(int price) {
        return Invoice.builder()
                .price(price)
                .category(category)
                .allowBonuses(true)
                .description(invoiceDescription)
                .humanDescription(humanDescription)
                .build();
    }

}
