package org.matswuuu.invoice;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@AllArgsConstructor
public enum InvoiceGroupType {
    SUBSCRIPTION("beeswarm.invoice.group.subscription"),
    EGG("beeswarm.invoice.group.egg"),
    CURRENCY("beeswarm.invoice.group.currency"),
    OTHER("beeswarm.invoice.group.other");

    String name;

}
