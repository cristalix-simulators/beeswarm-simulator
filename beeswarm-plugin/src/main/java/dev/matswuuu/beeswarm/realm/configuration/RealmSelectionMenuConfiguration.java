package dev.matswuuu.beeswarm.realm.configuration;

import dev.matswuuu.beeswarm.utils.Range;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@ConfigurationProperties("beeswarm.realm.selection-menu")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RealmSelectionMenuConfiguration {

    List<Integer> publicRange;

    public boolean isPublic(int realmId) {
        if (publicRange.size() == 2) {
            return publicRange.getFirst() <= realmId && realmId <= publicRange.getLast();
        } else {
            return publicRange.contains(realmId);
        }
    }

}
