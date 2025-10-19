package dev.matswuuu.beeswarm.token.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.payload.token.TokensRemovePayload;
import dev.matswuuu.beeswarm.token.TokenService;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TokensRemovePayloadListener
        implements PayloadListener<TokensRemovePayload> {

    TokenService tokenService;

    @Override
    public Class<TokensRemovePayload> getObjectType() {
        return TokensRemovePayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.TOKENS_REMOVE;
    }

    @Override
    public void onMessageReceived(TokensRemovePayload payload) {
        for (val tokenId : payload.getTokenIds()) {
            val token = tokenService.getToken(tokenId);
            if (token != null) {
                token.onCollect(null);
                tokenService.removeToken(tokenId);
            }
        }
    }

}
