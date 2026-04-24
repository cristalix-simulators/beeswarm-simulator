package dev.matswuuu.beeswarm.world;

import dev.matswuuu.beeswarm.WorldName;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.world.configuration.BeeSwarmWorldConfiguration;
import dev.matswuuu.guide.GuideService;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import dev.matswuuu.sprukkit.util.WorldUtil;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.block.BlockState;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.SequencedMap;
import java.util.Spliterator;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeSwarmWorldService {

    GameWorldService gameWorldService;
    BeeSwarmWorldConfiguration worldConfiguration;
    GuideService guideService;

    @PostConstruct
    public void initialize() {
        WorldUtil.disableWorld("world");
        try {
            WorldUtil.unloadWorld("world_nether");
            WorldUtil.unloadWorld("world_the_end");
        } catch (Exception ignored) {

        }

        Bukkit.getWorlds().forEach(w -> {
            var craftWorld = ((CraftWorld) w);
            craftWorld.getHandle().fullSavingDisabled = true;
            var nmsWorld = WorldUtil.getNMSWorld(w);
            nmsWorld.capturedBlockStates = new CapturedBlockStateList();
        });
    }

    public BeeSwarmWorld getBeeSwarmWorld(String name) {
        return worldConfiguration.getWorlds().values().stream()
                .filter(v -> v.getName().equals(name) || v.getMapName().equals(name))
                .findFirst()
                .orElse(null);
    }

    public BeeSwarmWorld getBeeSwarmWorld(World world) {
        return worldConfiguration.getWorlds().values().stream()
                .filter(w -> gameWorldService.getGameWorld(w.getMapName()).getWorld().equals(world))
                .findFirst()
                .orElse(null);
    }

    public SequencedMap<String, BeeSwarmWorld> getWorlds() {
        return worldConfiguration.getWorlds();
    }

    public boolean teleportToSpawn(User user, BeeSwarmWorld beeSwarmWorld) {
        if (beeSwarmWorld == null) return false;

        var player = user.getPlayer();
        var amount = user.getBees().getAmount();

        if (amount >= beeSwarmWorld.getBeesRequired()) {
            gameWorldService.teleportToSpawn(player, beeSwarmWorld.getMapName());

            if (!beeSwarmWorld.getName().equals(WorldName.START)) {
                guideService.completeRequirement(user, "teleport-to-world", 1);
            }

            return true;
        }

        return false;
    }

    public boolean teleportToSpawn(User user, String worldName) {
        return teleportToSpawn(user, getBeeSwarmWorld(worldName));
    }

    public boolean teleportToSpawn(Player player, String worldName) {
        return teleportToSpawn(player.getBungeePlayer(), getBeeSwarmWorld(worldName));
    }

    public List<BeeSwarmWorld> getAccessibleWorlds(User user) {
        var beesAmount = user.getBees().getAmount();
        return worldConfiguration.getWorlds().values().stream()
                .filter(w -> w.getBeesRequired() <= beesAmount)
                .toList();
    }

    private static final class CapturedBlockStateList extends ArrayList<BlockState> {

        private final CopyOnWriteArrayList<BlockState> delegate = new CopyOnWriteArrayList<>();

        private boolean hasSameLocation(BlockState blockState) {
            for (var existing : delegate) {
                if (existing.getLocation().equals(blockState.getLocation())) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public BlockState get(int index) {
            return delegate.get(index);
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return delegate.contains(o);
        }

        @Override
        public @NotNull Iterator<BlockState> iterator() {
            return new RemovableCopyOnWriteArrayIterator<>(delegate);
        }

        @Override
        public @NotNull Object[] toArray() {
            return delegate.toArray();
        }

        @Override
        public @NotNull <T> T[] toArray(@NotNull T[] a) {
            return delegate.toArray(a);
        }

        @Override
        public boolean add(BlockState blockState) {
            if (hasSameLocation(blockState)) {
                return false;
            }
            return delegate.add(blockState);
        }

        @Override
        public void add(int index, BlockState element) {
            if (!hasSameLocation(element)) {
                delegate.add(index, element);
            }
        }

        @Override
        public boolean addAll(@NotNull Collection<? extends BlockState> c) {
            var modified = false;
            for (var blockState : c) {
                modified |= add(blockState);
            }
            return modified;
        }

        @Override
        public boolean addAll(int index, @NotNull Collection<? extends BlockState> c) {
            var modified = false;
            var currentIndex = index;
            for (var blockState : c) {
                if (hasSameLocation(blockState)) {
                    continue;
                }
                delegate.add(currentIndex++, blockState);
                modified = true;
            }
            return modified;
        }

        @Override
        public BlockState remove(int index) {
            return delegate.remove(index);
        }

        @Override
        public boolean remove(Object o) {
            return delegate.remove(o);
        }

        @Override
        public boolean removeAll(@NotNull Collection<?> c) {
            return delegate.removeAll(c);
        }

        @Override
        public boolean retainAll(@NotNull Collection<?> c) {
            return delegate.retainAll(c);
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public BlockState set(int index, BlockState element) {
            var existing = delegate.get(index);
            if (!existing.getLocation().equals(element.getLocation()) && hasSameLocation(element)) {
                return existing;
            }
            return delegate.set(index, element);
        }

        @Override
        public int indexOf(Object o) {
            return delegate.indexOf(o);
        }

        @Override
        public int lastIndexOf(Object o) {
            return delegate.lastIndexOf(o);
        }

        @Override
        public @NotNull ListIterator<BlockState> listIterator() {
            return new RemovableCopyOnWriteArrayIterator<>(delegate);
        }

        @Override
        public @NotNull ListIterator<BlockState> listIterator(int index) {
            if (index < 0 || index > delegate.size()) {
                throw new IndexOutOfBoundsException(index);
            }
            var iterator = new RemovableCopyOnWriteArrayIterator<>(delegate);
            for (int i = 0; i < index; i++) {
                iterator.next();
            }
            return iterator;
        }

        @Override
        public @NotNull List<BlockState> subList(int fromIndex, int toIndex) {
            return delegate.subList(fromIndex, toIndex);
        }

        @Override
        public @NotNull Spliterator<BlockState> spliterator() {
            return delegate.spliterator();
        }
    }

}
