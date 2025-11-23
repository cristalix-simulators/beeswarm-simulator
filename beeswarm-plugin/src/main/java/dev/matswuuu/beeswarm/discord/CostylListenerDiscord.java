package dev.matswuuu.beeswarm.discord;

import dev.matswuuu.sprukkit.resourcepack.configuration.ResourcePackProperties;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.hooks.SubscribeEvent;
import org.apache.commons.lang3.StringUtils;
import org.bson.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import ru.cristalix.core.account.IAccountService;

import java.text.DecimalFormat;
import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CostylListenerDiscord {

    ResourcePackProperties resourcePackProperties;

    @NonFinal
    int i;

//    MongoTemplate mongoTemplate;
//
//    @SubscribeEvent
//    public void onRp(SlashCommandInteractionEvent event) {
//        if (!event.getName().equals("rp")) return;
//
//        event.deferReply()
//                .setEphemeral(true)
//                .queue();
//
//        var url = resourcePackProperties.getUrl();
//        event.getHook()
//                .setEphemeral(true)
//                .editOriginal(StringUtils.isEmpty(url) ? "null" : url)
//                .queue();
//    }
//
//    @SubscribeEvent
//    public void ohHeyAMessage(SlashCommandInteractionEvent event) {
//        if (!event.getName().equals("top")) return;
//
//        var interaction = event.getInteraction();
//        if (!interaction.getUser().getId().equals("376700477041016843")) return;
//
//        event.deferReply()
//                .setEphemeral(true)
//                .queue();
//
//        var option = interaction.getOption("key").getAsString();
//        var key = "leaderboardData.%s".formatted(option);
//        var collectionName = interaction.getOption("col").getAsString();
//        var limit = interaction.getOption("limit").getAsInt();
//        var mode = interaction.getOption("mode").getAsInt();
//
//        var query = new Query()
//                .addCriteria(Criteria.where(key).exists(true))
//                .with(Sort.by(Sort.Direction.DESC, key))
//                .limit(limit);
//
//        var documents = mongoTemplate.find(query, Document.class, collectionName);
//
//        i = 1;
//
//        var b = new StringBuilder();
//        var g = new ArrayList<String>();
//
//        var serv = IAccountService.get();
//
//        if (mode == 0) {
//            for (var document : documents) {
//                var id = document.get("_id", UUID.class);
//                var v = serv.getNameByUuid(id).join();
//
//                var value = document.get("leaderboardData", Document.class)
//                        .get(option, Number.class).doubleValue();
//                b.append("%s %s - %s\n".formatted(i++, v, new DecimalFormat("#,###").format(value)));
//                g.add(id.toString());
//            }
//        } else if (mode == 1) {
//            b.append("```\n");
//            var gradation = List.of(1, 1, 1, 1, 7, 15, 25);
//
//            var adf = 0;
//            var index = 0;
//
//
//            for (var document : documents) {
//                var amount = gradation.get(index);
//                adf += 1;
//
//                if (adf == amount) {
//                    b.append("\n\n");
//                    adf = 0;
//                    index++;
//                }
//
//                var id = document.get("_id", UUID.class);
//                var v = serv.getNameByUuid(id).join();
//
//                b.append("`%s`, ".formatted(v));
//                g.add(id.toString());
//            }
//
//            b.append("```");
//        } else if (mode == 2) {
//            b.append("```").append("/special give-bonus ");
//
//            var fghsf = Map.of(
//                    1, 2000,
//                    2, 1500,
//                    3, 1000,
//                    4, 400,
//                    11, 250,
//                    26, 150
//            );
//            var gradation = new TreeMap<>(fghsf);
//
//            var index = 0;
//            for (var document : documents) {
//                index++;
//
//                var bonuses = gradation.floorEntry(index).getValue();
//                var id = document.get("_id", UUID.class);
//                var v = serv.getNameByUuid(id).join();
//                b.append("%s:%s,".formatted(v, bonuses));
//            }
//
//            b.append("```");
//        }  else if (mode == 3) {
//            b.append("```");
//
//            var gradation = List.of(1, 1, 1, 1, 7, 15, 25);
//            var adf = 0;
//            var index = 0;
//
//            for (var document : documents) {
//                var amount = gradation.get(index);
//                adf += 1;
//
//                if (adf == amount) {
//                    b.append("\n\n/p13n add ");
//                    adf = 0;
//                    index++;
//                }
//
//                var id = document.get("_id", UUID.class);
//                var v = serv.getNameByUuid(id).join();
//                b.append("%s,".formatted(v));
//            }
//
//            b.append("```");
//        }
//
//
//
////        CompletableFuture.allOf(f.toArray(new CompletableFuture[0])).join();
//
//        event.getChannel().sendMessage(b.toString()).queue();
//        event.getHook()
//                .setEphemeral(true)
//                .editOriginal(String.join(", ", g))
//                .queue();
//    }

}
