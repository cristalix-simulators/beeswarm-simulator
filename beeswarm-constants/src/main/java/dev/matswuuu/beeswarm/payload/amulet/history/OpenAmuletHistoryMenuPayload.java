package dev.matswuuu.beeswarm.payload.amulet.history;

import dev.matswuuu.beeswarm.data.item.amulet.Amulet;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class OpenAmuletHistoryMenuPayload {

    List<Amulet> amulets;
    int price;
    double discount;

}
