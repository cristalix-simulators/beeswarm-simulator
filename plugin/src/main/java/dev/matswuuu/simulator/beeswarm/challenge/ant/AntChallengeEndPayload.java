package dev.matswuuu.simulator.beeswarm.challenge.ant;

/**
 * The body of {@code bss:ant-chl-end}, and it is empty — which is the transcription, not an
 * omission.
 *
 * <h2>The channel already exists and no channel was added</h2>
 *
 * <p>{@link dev.matswuuu.simulator.beeswarm.BssChannel#ANT_CHALLENGE_END} is
 * {@code "bss:ant-chl-end"}, frozen in {@code commons}. The monolith's constant was
 * {@code MessageChannel.ANT_CHALLENGE_END}, the same string.
 *
 * <h2>Why a zero-component record rather than a {@code null} payload</h2>
 *
 * <p>The monolith sent the channel with no body at all:
 * {@code ModTransferManager.get().send(MessageChannel.ANT_CHALLENGE_END, gamePlayer);}. Its mod
 * handler read nothing — {@code modTransferManager.registerChannel(MessageChannel.ANT_CHALLENGE_END,
 * __ -> Overlay.remove(info))}, with no payload type and no {@code readX} call in the lambda.
 *
 * <p>{@link dev.matswuuu.message.MessageService#send(org.bukkit.entity.Player, String, Object,
 * Class)} takes the body as an {@code Object}, so {@code null} would compile. It is not what goes
 * out: the four-argument overload hands the body to a
 * {@link dev.matswuuu.message.serializer.MessageSerializer}, and this project has no reason to
 * depend on what a {@code null} serialises to in one implementation to make a payload-less notify
 * out of an empty object instead. An empty record is an empty JSON object, which a bodiless client
 * handler reads exactly as it reads nothing — and which a test can assert on.
 *
 * <p>The score is <b>not</b> here, and that is the tempting wrong answer. It is the number a client
 * would want on an end screen, but {@code AntChallengeTextInfo} was removed by
 * {@code Overlay.remove(info)} rather than repainted, so no client ever displayed it. Adding it
 * would be inventing a payload field, which is the shape {@code AGENTS.md} refuses and which
 * {@code PollenCollection}'s javadoc has already argued twice.
 */
public record AntChallengeEndPayload() {
}