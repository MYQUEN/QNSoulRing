package org.quen.qnsoulring.runnable;

import eos.moe.dragoncore.api.SlotAPI;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.quen.qnsoulring.Config;
import org.quen.qnsoulring.util.MessageUtil;
import org.quen.qnsoulring.util.WorldTextureUtil;

import java.util.*;

public class SummonRunnable extends BukkitRunnable {
    public static Map<Player, List<String>> removeList = new HashMap<>();
    public static Map<Player, Map<String, String>> soulRingAnimation = new HashMap<>();
    public static Map<Player, Double> cooling = new HashMap<>();
    private Player player;
    private String key;

    public static void refreshKeyMap(Player player) {
        try {
            for (String key : removeList.get(player)) {
                WorldTextureUtil.removeWorldTexture(key);
            }
        } catch (Exception ignored) {
        }
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public void setKey(String key) {
        this.key = key;
    }

    // 槽位判断
    public void conjure(Player player, Set<String> slots) throws InterruptedException {
        for (String slot : slots) {
            ItemStack itemStack = SlotAPI.getCacheSlotItem(player, Config.config.getConfigurationSection("slots").getString(slot));
            if (Config.config.getBoolean("lore")) {
                for (String lore : itemStack.getItemMeta().getLore()) {
                    for (String key : Config.config.getConfigurationSection("soulRing").getKeys(true)) {
                        if (lore.contains(key)) {
                            removeList.get(player).add(player.getName() + slot);
                            String soulRing_Animation = Config.config.getConfigurationSection("soulRing").getConfigurationSection(key).getString("animation");
                            ConfigurationSection config = Config.config.getConfigurationSection("soulRingAnimation").getConfigurationSection(soulRing_Animation);
                            WorldTextureUtil worldTextureUtil = new WorldTextureUtil();
                            worldTextureUtil.setWorldTexturEentity(player.getUniqueId());
                            worldTextureUtil.setWorldTextureGlow(config.getBoolean("glow"));
                            worldTextureUtil.setWorldTextureFollowPlayerEyes(config.getBoolean("followPlayerEyes"));
                            worldTextureUtil.setWorldTextureFollowEntityDirection(config.getBoolean("followEntityDirection"));
                            worldTextureUtil.setWorldTextureTranslateX((float) config.getConfigurationSection("initialPosition").getDouble("translateX"));
                            worldTextureUtil.setWorldTextureTranslateY((float) config.getConfigurationSection("initialPosition").getDouble("translateY"));
                            worldTextureUtil.setWorldTextureTranslateZ((float) config.getConfigurationSection("initialPosition").getDouble("translateZ"));
                            worldTextureUtil.setWorldTextureRotateX((float) config.getConfigurationSection("initialPosition").getDouble("rotateX"));
                            worldTextureUtil.setWorldTextureRotateY((float) config.getConfigurationSection("initialPosition").getDouble("rotateY"));
                            worldTextureUtil.setWorldTextureRotateZ((float) config.getConfigurationSection("initialPosition").getDouble("rotateZ"));
                            worldTextureUtil.setWorldTextureWidth((float) config.getConfigurationSection("initialPosition").getDouble("width"));
                            worldTextureUtil.setWorldTextureHeight((float) config.getConfigurationSection("initialPosition").getDouble("height"));
                            worldTextureUtil.setWorldTexturePath(Config.config.getConfigurationSection("soulRing").getConfigurationSection(key).getString("path"));
                            soulRingAnimation.get(player).computeIfAbsent(soulRing_Animation, k -> String.valueOf(0));
                            for (String animation : config.getConfigurationSection("animation").getConfigurationSection(soulRingAnimation.get(player).get(soulRing_Animation)).getConfigurationSection("animation").getKeys(true)) {
                                if (!animation.contains(".")) {
                                    worldTextureUtil.addRotateAnimation(config.getConfigurationSection("animation").getConfigurationSection(soulRingAnimation.get(player).get(soulRing_Animation)).getConfigurationSection("animation").getConfigurationSection(animation));
                                    worldTextureUtil.addTranslateAnimation(config.getConfigurationSection("animation").getConfigurationSection(soulRingAnimation.get(player).get(soulRing_Animation)).getConfigurationSection("animation").getConfigurationSection(animation));
                                    worldTextureUtil.addScaleAnimation(config.getConfigurationSection("animation").getConfigurationSection(soulRingAnimation.get(player).get(soulRing_Animation)).getConfigurationSection("animation").getConfigurationSection(animation));
                                    worldTextureUtil.addAlphaAnimation(config.getConfigurationSection("animation").getConfigurationSection(soulRingAnimation.get(player).get(soulRing_Animation)).getConfigurationSection("animation").getConfigurationSection(animation));
                                }
                            }
                            worldTextureUtil.createWorldTexture(player.getName() + slot);
                            soulRingAnimation.get(player).put(soulRing_Animation, String.valueOf((Integer.parseInt(soulRingAnimation.get(player).get(soulRing_Animation)) + 1)));
                            Thread.sleep((long) Config.config.getDouble("delaySummon"));
                            break;
                        }
                    }
                    if (lore.contains(key)) {
                        break;
                    }
                }
            } else {
                for (String key : Config.config.getConfigurationSection("soulRing").getKeys(true)) {
                    if (itemStack.getItemMeta().getDisplayName().contains(key)) {
                        removeList.get(player).add(player.getName() + slot);
                        String soulRing_Animation = Config.config.getConfigurationSection("soulRing").getConfigurationSection(key).getString("animation");
                        ConfigurationSection config = Config.config.getConfigurationSection("soulRingAnimation").getConfigurationSection(soulRing_Animation);
                        WorldTextureUtil worldTextureUtil = new WorldTextureUtil();
                        worldTextureUtil.setWorldTexturEentity(player.getUniqueId());
                        worldTextureUtil.setWorldTextureGlow(config.getBoolean("glow"));
                        worldTextureUtil.setWorldTextureFollowPlayerEyes(config.getBoolean("followPlayerEyes"));
                        worldTextureUtil.setWorldTextureFollowEntityDirection(config.getBoolean("followEntityDirection"));
                        worldTextureUtil.setWorldTextureTranslateX((float) config.getConfigurationSection("initialPosition").getDouble("translateX"));
                        worldTextureUtil.setWorldTextureTranslateY((float) config.getConfigurationSection("initialPosition").getDouble("translateY"));
                        worldTextureUtil.setWorldTextureTranslateZ((float) config.getConfigurationSection("initialPosition").getDouble("translateZ"));
                        worldTextureUtil.setWorldTextureRotateX((float) config.getConfigurationSection("initialPosition").getDouble("rotateX"));
                        worldTextureUtil.setWorldTextureRotateY((float) config.getConfigurationSection("initialPosition").getDouble("rotateY"));
                        worldTextureUtil.setWorldTextureRotateZ((float) config.getConfigurationSection("initialPosition").getDouble("rotateZ"));
                        worldTextureUtil.setWorldTextureWidth((float) config.getConfigurationSection("initialPosition").getDouble("width"));
                        worldTextureUtil.setWorldTextureHeight((float) config.getConfigurationSection("initialPosition").getDouble("height"));
                        worldTextureUtil.setWorldTexturePath(Config.config.getConfigurationSection("soulRing").getConfigurationSection(key).getString("path"));
                        soulRingAnimation.get(player).computeIfAbsent(soulRing_Animation, k -> String.valueOf(0));
                        for (String animation : config.getConfigurationSection("animation").getConfigurationSection(soulRingAnimation.get(player).get(soulRing_Animation)).getConfigurationSection("animation").getKeys(true)) {
                            if (!animation.contains(".")) {
                                worldTextureUtil.addRotateAnimation(config.getConfigurationSection("animation").getConfigurationSection(soulRingAnimation.get(player).get(soulRing_Animation)).getConfigurationSection("animation").getConfigurationSection(animation));
                                worldTextureUtil.addTranslateAnimation(config.getConfigurationSection("animation").getConfigurationSection(soulRingAnimation.get(player).get(soulRing_Animation)).getConfigurationSection("animation").getConfigurationSection(animation));
                                worldTextureUtil.addScaleAnimation(config.getConfigurationSection("animation").getConfigurationSection(soulRingAnimation.get(player).get(soulRing_Animation)).getConfigurationSection("animation").getConfigurationSection(animation));
                                worldTextureUtil.addAlphaAnimation(config.getConfigurationSection("animation").getConfigurationSection(soulRingAnimation.get(player).get(soulRing_Animation)).getConfigurationSection("animation").getConfigurationSection(animation));
                            }
                        }
                        worldTextureUtil.createWorldTexture(player.getName() + slot);
                        soulRingAnimation.get(player).put(soulRing_Animation, String.valueOf((Integer.parseInt(soulRingAnimation.get(player).get(soulRing_Animation)) + 1)));
                        Thread.sleep((long) Config.config.getDouble("delaySummon"));
                        break;
                    }
                }
            }
        }
    }

    // 主手判断
    public void conjure(Player player) throws InterruptedException {
        ItemStack itemStack = player.getItemInHand();
        int i = 0;
        for (String lore : itemStack.getItemMeta().getLore()) {
            for (String key : Config.config.getConfigurationSection("soulRing").getKeys(true)) {
                if (lore.contains(key)) {
                    removeList.get(player).add(player.getName() + i);
                    String soulRing_Animation = Config.config.getConfigurationSection("soulRing").getConfigurationSection(key).getString("animation");
                    ConfigurationSection config = Config.config.getConfigurationSection("soulRingAnimation").getConfigurationSection(soulRing_Animation);
                    WorldTextureUtil worldTextureUtil = new WorldTextureUtil();
                    worldTextureUtil.setWorldTexturEentity(player.getUniqueId());
                    worldTextureUtil.setWorldTextureGlow(config.getBoolean("glow"));
                    worldTextureUtil.setWorldTextureFollowPlayerEyes(config.getBoolean("followPlayerEyes"));
                    worldTextureUtil.setWorldTextureFollowEntityDirection(config.getBoolean("followEntityDirection"));
                    worldTextureUtil.setWorldTextureTranslateX((float) config.getConfigurationSection("initialPosition").getDouble("translateX"));
                    worldTextureUtil.setWorldTextureTranslateY((float) config.getConfigurationSection("initialPosition").getDouble("translateY"));
                    worldTextureUtil.setWorldTextureTranslateZ((float) config.getConfigurationSection("initialPosition").getDouble("translateZ"));
                    worldTextureUtil.setWorldTextureRotateX((float) config.getConfigurationSection("initialPosition").getDouble("rotateX"));
                    worldTextureUtil.setWorldTextureRotateY((float) config.getConfigurationSection("initialPosition").getDouble("rotateY"));
                    worldTextureUtil.setWorldTextureRotateZ((float) config.getConfigurationSection("initialPosition").getDouble("rotateZ"));
                    worldTextureUtil.setWorldTextureWidth((float) config.getConfigurationSection("initialPosition").getDouble("width"));
                    worldTextureUtil.setWorldTextureHeight((float) config.getConfigurationSection("initialPosition").getDouble("height"));
                    worldTextureUtil.setWorldTexturePath(Config.config.getConfigurationSection("soulRing").getConfigurationSection(key).getString("path"));
                    soulRingAnimation.get(player).computeIfAbsent(soulRing_Animation, k -> String.valueOf(0));
                    for (String animation : config.getConfigurationSection("animation").getConfigurationSection(soulRingAnimation.get(player).get(soulRing_Animation)).getConfigurationSection("animation").getKeys(true)) {
                        if (!animation.contains(".")) {
                            worldTextureUtil.addRotateAnimation(config.getConfigurationSection("animation").getConfigurationSection(soulRingAnimation.get(player).get(soulRing_Animation)).getConfigurationSection("animation").getConfigurationSection(animation));
                            worldTextureUtil.addTranslateAnimation(config.getConfigurationSection("animation").getConfigurationSection(soulRingAnimation.get(player).get(soulRing_Animation)).getConfigurationSection("animation").getConfigurationSection(animation));
                            worldTextureUtil.addScaleAnimation(config.getConfigurationSection("animation").getConfigurationSection(soulRingAnimation.get(player).get(soulRing_Animation)).getConfigurationSection("animation").getConfigurationSection(animation));
                            worldTextureUtil.addAlphaAnimation(config.getConfigurationSection("animation").getConfigurationSection(soulRingAnimation.get(player).get(soulRing_Animation)).getConfigurationSection("animation").getConfigurationSection(animation));
                        }
                    }
                    worldTextureUtil.createWorldTexture(player.getName() + i);
                    soulRingAnimation.get(player).put(soulRing_Animation, String.valueOf((Integer.parseInt(soulRingAnimation.get(player).get(soulRing_Animation)) + 1)));
                    Thread.sleep((long) Config.config.getDouble("delaySummon"));
                    i++;
                    break;
                }
            }
        }
    }

    @Override
    public void run() {
        if (cooling.get(player) == null || cooling.get(player) <= 0) {
            if (Config.config.getInt("conjure") == 0) {
                try {
                    if (!Config.config.getBoolean("summonItem") || player.getInventory().getItemInHand().getItemMeta().getLore().contains(Config.config.getString("summonItemLore"))) {
                        if (removeList.get(player) == null || removeList.get(player).isEmpty() || soulRingAnimation.get(player) == null || soulRingAnimation.get(player).isEmpty()) {
                            cooling.put(player, Config.config.getDouble("cooling"));
                            removeList.computeIfAbsent(player, main -> new ArrayList<>());
                            soulRingAnimation.computeIfAbsent(player, main -> new HashMap<>());
                            if (Config.config.getInt("type") == 0) {
                                conjure(player, Config.config.getConfigurationSection("slots").getKeys(true));
                            } else if (Config.config.getInt("type") == 1) {
                                conjure(player);
                            }
                        } else {
                            refreshKeyMap(player);
                            removeList.get(player).clear();
                            soulRingAnimation.get(player).clear();
                        }
                    }
                } catch (Exception ignored) {
                }
            } else if (Config.config.getInt("conjure") == 1) {
                if (key.equals(Config.config.getString("key"))) {
                    try {
                        if (!Config.config.getBoolean("summonItem") || player.getInventory().getItemInHand().getItemMeta().getLore().contains(Config.config.getString("summonItemLore"))) {
                            if (removeList.get(player) == null || removeList.get(player).isEmpty() || soulRingAnimation.get(player) == null || soulRingAnimation.get(player).isEmpty()) {
                                cooling.put(player, Config.config.getDouble("cooling"));
                                removeList.computeIfAbsent(player, main -> new ArrayList<>());
                                soulRingAnimation.computeIfAbsent(player, main -> new HashMap<>());
                                if (Config.config.getInt("type") == 0) {
                                    conjure(player, Config.config.getConfigurationSection("slots").getKeys(true));
                                } else if (Config.config.getInt("type") == 1) {
                                    conjure(player);
                                }
                            } else {
                                refreshKeyMap(player);
                                removeList.get(player).clear();
                                soulRingAnimation.get(player).clear();
                            }
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
        } else if (Config.config.getInt("conjure") == 0) {
            if (Config.message.getBoolean("shield")) {
                MessageUtil.sendRawMessage(player, Config.message.getString("cooling").replace("<v>", String.valueOf(cooling.get(player))));
            }
        } else if (Config.config.getInt("conjure") == 1) {
            try {
                if (key.equals(Config.config.getString("key"))) {
                    if (!Config.config.getBoolean("summonItem") || player.getInventory().getItemInHand().getItemMeta().getLore().contains(Config.config.getString("summonItemLore"))) {
                        if (Config.message.getBoolean("shield")) {
                            MessageUtil.sendRawMessage(player, Config.message.getString("cooling").replace("<v>", String.valueOf(cooling.get(player))));
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }
    }
}
