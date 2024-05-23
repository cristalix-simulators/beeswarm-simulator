package org.matswuuu.invoice;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.invoice.Invoice;
import ru.cristalix.core.invoice.TransactionCategory;

import java.util.Map;

public record InvoiceData(String name,
                          String localizedName,
                          TransactionCategory category,
                          Map<Integer, Integer> prices,
                          Map<Integer, Invoice> invoices,
                          String groupType,
                          String groupName) {
}
