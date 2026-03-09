package org.quen.qnsoulring.listener;

import eos.moe.dragoncore.api.event.KeyReleaseEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.quen.qnsoulring.Config;
import org.quen.qnsoulring.QNSoulRing;
import org.quen.qnsoulring.manager.SummonManager;
import org.quen.qnsoulring.runnable.SummonRunnable;
import java.util.HashMap;
import java.util.Map;

public class SummonListener implements Listener {
    public static final Map<String, Map<String, Boolean>> entitiesDisplayed = new HashMap<>();

    @EventHandler
    public void onPlayerQuitEvent(PlayerQuitEvent event) {
        entitiesDisplayed.remove(event.getPlayer().getUniqueId().toString());
    }

    @EventHandler
    public void onPlayerItemHeldEvent(PlayerItemHeldEvent event) {
        if (Config.config.getInt("conjure") == 1) {
            SummonRunnable.refreshKeyMap(event.getPlayer());
            SummonRunnable.removeList.remove(event.getPlayer());
            SummonRunnable.soulRingAnimation.remove(event.getPlayer());
        }
    }

    @EventHandler
    public void onKeyReleaseEvent(KeyReleaseEvent event) {
        if (Config.config.getInt("conjure") == 1) {
            SummonManager.summonManager.getSummonRunnable(event.getPlayer(), event.getKey()).runTaskAsynchronously(QNSoulRing.main);
        }
    }
}
