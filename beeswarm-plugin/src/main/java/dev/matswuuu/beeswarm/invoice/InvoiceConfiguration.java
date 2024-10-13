package dev.matswuuu.beeswarm.invoice;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ConfigurationProperties("donate")
@Configuration
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class InvoiceConfiguration {

    List<InvoiceGroup> groups;

    @Bean
    public List<InvoiceGroup> invoiceGroups() {
        return groups;
    }

    @Bean
    public Map<String, InvoiceElement> invoiceElements() {
        var map = new HashMap<String, InvoiceElement>();
        for (var group : groups) {
            var m = group.elements().stream()
                    .collect(Collectors.toMap(InvoiceElement::name, e -> e));
            map.putAll(m);
        }
        return map;
    }

}
