package dev.matswuuu.beeswarm.listener.construction;

import dev.matswuuu.beeswarm.event.construction.ConstructionCreatedEvent;
import dev.matswuuu.beeswarm.event.construction.ConstructionRemovedEvent;
import dev.matswuuu.beeswarm.item.shopitem.sprinkler.Sprinkler;
import dev.matswuuu.beeswarm.service.construction.WorldConstructionService;
import dev.matswuuu.beeswarm.user.data.Equipment;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.util.Vector;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ConstructionCreatedListener {

    WorldConstructionService constructionService;

    private void removeIntersectedConstructions(Collection<Vector> vectors) {
        for (var anotherConstruction : List.copyOf(constructionService.getConstructions())) {
            var intersect = vectors.stream().anyMatch(b ->
                    anotherConstruction.getVectors().contains(b));

            if (intersect) {
                new ConstructionRemovedEvent(anotherConstruction,
                        ConstructionRemovedEvent.RemoveCause.INTERSECTION).callEvent();
            }
        }
    }

    @GenericEventHandler
    public void onConstructionCreateEvent(ConstructionCreatedEvent event) {
        var construction = event.getConstruction();
        removeIntersectedConstructions(construction.getVectors());
        constructionService.addConstruction(construction);
    }

}
