package dev.matswuuu.beeswarm.queue.data;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.UUID;

public record QueueData(UUID uuid, int priority) {

}