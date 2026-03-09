package org.quen.qnsoulring.manager;

import org.bukkit.entity.Player;
import org.quen.qnsoulring.runnable.SummonRunnable;

import java.util.HashMap;
import java.util.Map;

public class SummonManager {
    public static SummonManager summonManager = new SummonManager();

    private final Map<Player, SummonRunnable> summonRunnableMap = new HashMap<>();

    public void setSummonRunnable(Player player) {
        this.summonRunnableMap.put(player, new SummonRunnable());
    }

    public SummonRunnable getSummonRunnable(Player player) {
        this.setSummonRunnable(player);
        this.summonRunnableMap.get(player).setPlayer(player);
        return this.summonRunnableMap.get(player);
    }

    public SummonRunnable getSummonRunnable(Player player, String key) {
        this.setSummonRunnable(player);
        this.summonRunnableMap.get(player).setPlayer(player);
        this.summonRunnableMap.get(player).setKey(key);
        return this.summonRunnableMap.get(player);
    }
}
