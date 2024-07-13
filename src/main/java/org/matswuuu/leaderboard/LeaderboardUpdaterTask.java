package org.matswuuu.leaderboard;

import dev.matswuuu.scheduler.Scheduler;
import org.springframework.stereotype.Component;

@Scheduler(period = 20 * 60 * 60)
@Component
public class LeaderboardUpdaterTask implements Runnable {

    @Override
    public void run() {
//        for (var data : boards) {
//            var board = data.board();
//            var key = data.key();
//            board.clearContent();
//
//            var publisher = collection.find()
//                    .sort(Sorts.descending(key))
//                    .limit(500);
//            // todo: service.getPermissionContextList(listOfPlayersIds);
//            Flux.from(publisher)
//                    .collectList()
//                    .subscribe(result -> {
//                        var content = new HashMap<String, Double>();
//                        var futures = new ArrayList<CompletableFuture<Void>>();
//                        for (var document : result) {
//                            var uuid = UUID.fromString(document.get("id").toString());
//                            var amount = document.get(key);
//                            if (amount == null) continue;
//
//                            var future = permissionService.getPermissionContext(uuid).thenAccept(context ->
//                                    content.put(context.toDisplayName(), (double) amount));
//                            futures.add(future);
//                        }
//
//                        var array = futures.toArray(CompletableFuture[]::new);
//                        CompletableFuture.allOf(array).thenAccept(_ -> {
//                            content.entrySet().stream()
//                                    .sorted(Collections.reverseOrder(Map.Entry.comparingByValue()))
//                                    .forEach(e -> board.addContent(e.getKey(), Utils.formatNumber(e.getValue())));
//
//                            board.updateContent();
//                            log.info("leaderboard '{}' updated", key);
//                        });
//                    });
//        }
    }

}
