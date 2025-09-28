package dev.matswuuu.beeswarm.stat;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import dev.matswuuu.beeswarm.data.stat.CountableStat;
import dev.matswuuu.beeswarm.data.stat.PercentageStat;
import dev.matswuuu.beeswarm.data.stat.ProgressiveStat;
import dev.matswuuu.beeswarm.data.stat.Stat;
import org.springframework.boot.jackson.JsonMixin;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = CountableStat.class, name = "countable"),
        @JsonSubTypes.Type(value = PercentageStat.class, name = "percentage"),
        @JsonSubTypes.Type(value = ProgressiveStat.class, name = "progressive")
})
@JsonMixin(Stat.class)
public abstract class StatMixin {

}
