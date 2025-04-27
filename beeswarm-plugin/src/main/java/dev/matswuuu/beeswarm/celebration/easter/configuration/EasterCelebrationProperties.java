package dev.matswuuu.beeswarm.celebration.easter.configuration;

import dev.matswuuu.beeswarm.celebration.Celebration;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@ConfigurationProperties("beeswarm.celebration.easter")
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EasterCelebrationProperties implements Celebration {

    String name;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate startDate;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate endDate;

    @Override
    public String getName() {
        return name;
    }

    @Override
    public LocalDate getStartDate() {
        return startDate;
    }

    @Override
    public LocalDate getEndDate() {
        return endDate;
    }

}
