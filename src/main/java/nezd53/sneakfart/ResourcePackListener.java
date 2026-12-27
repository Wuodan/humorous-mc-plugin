package nezd53.sneakfart;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;
import org.bukkit.entity.Player;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ResourcePackListener implements Listener {
    private static final Set<UUID> playersWithPack = ConcurrentHashMap.newKeySet();

    public static boolean hasResourcePack(Player player) {
        // Paper does not fire PlayerResourcePackStatusEvent for resource pack
        // responses received during the configuration phase. See:
        // https://github.com/PaperMC/Paper/issues/12844
        // Use Paper's method when available; other servers use event tracking below.
        try {
            Method hasResourcePack = player.getClass().getMethod("hasResourcePack");
            return (boolean) hasResourcePack.invoke(player);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException exception) {
            return playersWithPack.contains(player.getUniqueId());
        }
    }

    @EventHandler
    public void onResourcePackStatus(PlayerResourcePackStatusEvent event) {
        if (event.getStatus() == PlayerResourcePackStatusEvent.Status.SUCCESSFULLY_LOADED) {
            addPlayer(event);
        } else {
            removePlayer(event);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        removePlayer(event);
    }

    @EventHandler
    public void onPlayerKick(PlayerKickEvent event) {
        removePlayer(event);
    }

    private static void addPlayer(PlayerEvent event) {
        playersWithPack.add(event.getPlayer().getUniqueId());
    }

    private static void removePlayer(PlayerEvent event) {
        playersWithPack.remove(event.getPlayer().getUniqueId());
    }

}
