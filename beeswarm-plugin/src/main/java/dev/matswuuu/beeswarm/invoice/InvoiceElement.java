package dev.matswuuu.beeswarm.invoice;

import ru.cristalix.core.invoice.Invoice;
import ru.cristalix.core.invoice.TransactionCategory;

import java.util.TreeMap;

public record InvoiceElement(String name,
                             String texture,
                             String localizedName,
                             String description,
                             String tooltip,
                             TransactionCategory category,
                             String invoiceDescription,
                             String humanDescription,
                             TreeMap<Integer, Integer> prices) {

    public Invoice getInvoice(int amount) {
        return Invoice.builder()
                .price(prices.get(amount))
                .category(category)
                .allowBonuses(true)
                .description(invoiceDescription)
                .humanDescription(humanDescription)
                .build();
    }

}
