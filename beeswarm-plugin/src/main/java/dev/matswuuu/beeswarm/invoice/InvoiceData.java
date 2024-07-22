package dev.matswuuu.beeswarm.invoice;

import ru.cristalix.core.invoice.Invoice;
import ru.cristalix.core.invoice.TransactionCategory;

import java.util.Map;

public record InvoiceData(String name,
                          String texture,
                          String description,
                          TransactionCategory category,
                          Map<Integer, Integer> prices,
                          Map<Integer, Invoice> invoices,
                          String groupType,
                          String groupName) {
}
