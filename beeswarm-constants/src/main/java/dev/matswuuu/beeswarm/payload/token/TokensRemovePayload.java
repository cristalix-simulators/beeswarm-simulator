package dev.matswuuu.beeswarm.payload.token;

import lombok.Value;

import java.util.Set;
import java.util.UUID;

@Value
public class TokensRemovePayload {

    Set<UUID> tokenIds;

}
