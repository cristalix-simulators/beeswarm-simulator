package dev.matswuuu.beeswarm.invoice;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.List;

public record InvoiceGroup(String name,
                           GroupType groupType,
                           List<InvoiceElement> elements) {

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @RequiredArgsConstructor
    public enum GroupType {
        SMALL(4),
        MEDIUM(2),
        LARGE(2);

        int columns;
    }

}
