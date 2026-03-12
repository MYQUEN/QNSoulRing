package org.quen.qnsoulring;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.quen.qnsoulring.api.CirculateApi;
import org.quen.qnsoulring.listener.SummonListener;
import org.quen.qnsoulring.network.Client;
import org.quen.qnsoulring.runnable.SummonRunnable;
import org.quen.qnsoulring.util.WorldTextureUtil;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class QNSoulRing extends JavaPlugin {
    public static QNSoulRing main;

    @Override
    public void onEnable() {
        main = this;
        Config.reload();
        if (!Client.authorization(main, "Mc80.starmc.cn", 42657, Config.config.getString("user"), Config.config.getString("authorization"))) {
            getLogger().severe("===================================");
            getLogger().severe(main.getName() + "插件授权失败！");
            getLogger().severe("===================================");
            main.getServer().getPluginManager().disablePlugin(this);
            return;
        } else {
            getLogger().info("§a§l" + main.getName() + "插件授权成功");
        }
        main.loadCommand();
        main.loadListener();
        CirculateApi.runTaskTimerAsynchronously(main, main::processor, 20);
    }

    private void processor() {
        double visibleDistance = Config.config.getDouble("visibleDistance", 50.0);
        ConfigurationSection soulRingSection = Config.config.getConfigurationSection("soulRingEntity");

        if (soulRingSection == null) {
            return;
        }

        // 预编译soulRing实体配置
        List<SoulRingConfig> soulRingConfigs = compileSoulRingConfigs(soulRingSection);

        for (Player player : CirculateApi.getPlayers().values()) {
            processPlayerCooling(player);
            processPlayerSoulRings(player, visibleDistance, soulRingConfigs);
            cleanupDisplayedEntities(player);
        }
    }

    private List<SoulRingConfig> compileSoulRingConfigs(ConfigurationSection soulRingSection) {
        List<SoulRingConfig> configs = new ArrayList<>();

        for (String soulRingEntity : soulRingSection.getKeys(false)) {
            ConfigurationSection entitySection = soulRingSection.getConfigurationSection(soulRingEntity);
            if (entitySection == null) {
                continue;
            }

            String name = entitySection.getString("name");
            List<Map<?, ?>> soulRingMaps = entitySection.getMapList("soulRing");

            if (name != null && !name.isEmpty() && !soulRingMaps.isEmpty()) {
                configs.add(new SoulRingConfig(name, entitySection, compileAnimationConfigs(soulRingMaps)));
            }
        }

        return configs;
    }

    private List<AnimationConfig> compileAnimationConfigs(List<Map<?, ?>> soulRingMaps) {
        List<AnimationConfig> animationConfigs = new ArrayList<>();
        ConfigurationSection animationRootSection = Config.config.getConfigurationSection("soulRingAnimation");

        if (animationRootSection == null) {
            return animationConfigs;
        }

        for (int i = 0; i < soulRingMaps.size(); i++) {
            Map<?, ?> map = soulRingMaps.get(i);
            String animationKey = (String) map.get("animation");
            String texturePath = (String) map.get("path");

            if (animationKey == null || texturePath == null) {
                continue;
            }

            ConfigurationSection animationSection = animationRootSection.getConfigurationSection(animationKey);
            if (animationSection != null) {
                animationConfigs.add(new AnimationConfig(i, texturePath, animationSection));
            }
        }

        return animationConfigs;
    }

    private void processPlayerCooling(Player player) {
        Map<Player, Double> coolingMap = SummonRunnable.cooling;
        Double coolingTime = coolingMap.get(player);

        if (coolingTime != null) {
            if (coolingTime > 0) {
                coolingMap.put(player, coolingTime - 1);
            }
        } else {
            coolingMap.put(player, 0.0);
        }
    }

    private void processPlayerSoulRings(Player player, double visibleDistance, List<SoulRingConfig> soulRingConfigs) {
        Location playerLocation = player.getLocation();
        World world = playerLocation.getWorld();
        Map<String, Boolean> displayedMap = SummonListener.entitiesDisplayed.computeIfAbsent(player.getUniqueId().toString(), k -> new ConcurrentHashMap<>());
        try {
            Collection<Entity> entities = new ArrayList<>(world.getNearbyEntities(playerLocation, visibleDistance + 10, visibleDistance + 10, visibleDistance + 10));
            for (Entity entity : entities) {
                // 距离检查
                if (playerLocation.distance(entity.getLocation()) > visibleDistance) {
                    continue;
                }

                // 跳过已显示的实体
                if (displayedMap.containsKey(entity.getUniqueId().toString())) {
                    continue;
                }

                // 尝试为实体创建灵魂环
                if (tryCreateSoulRingForEntity(entity, soulRingConfigs)) {
                    displayedMap.put(entity.getUniqueId().toString(), false);
                }
            }
        } catch (NoSuchElementException ignored) {
        }
    }

    private boolean tryCreateSoulRingForEntity(Entity entity, List<SoulRingConfig> soulRingConfigs) {
        for (SoulRingConfig config : soulRingConfigs) {
            if (matchesEntityName(entity, config.entityName)) {
                createSoulRingAnimation(entity, config.animationConfigs);
                return true;
            }
        }
        return false;
    }

    private boolean matchesEntityName(Entity entity, String targetName) {
        try {
            if (entity instanceof Item) {
                Item item = (Item) entity;
                ItemMeta meta = item.getItemStack().getItemMeta();
                return meta != null && meta.hasDisplayName() &&
                        meta.getDisplayName().contains(targetName);
            } else {
                return entity.getName().contains(targetName);
            }
        } catch (NullPointerException e) {
            return false;
        }
    }

    private void createSoulRingAnimation(Entity entity, List<AnimationConfig> animationConfigs) {
        for (AnimationConfig animConfig : animationConfigs) {
            ConfigurationSection configSection = animConfig.animationSection;
            ConfigurationSection initialPosition = configSection.getConfigurationSection("initialPosition");

            if (initialPosition == null) {
                continue;
            }

            WorldTextureUtil worldTextureUtil = new WorldTextureUtil();

            // 设置基础属性
            worldTextureUtil.setWorldTexturEentity(entity.getUniqueId());
            worldTextureUtil.setWorldTextureGlow(configSection.getBoolean("glow", false));
            worldTextureUtil.setWorldTextureFollowPlayerEyes(configSection.getBoolean("followPlayerEyes", false));
            worldTextureUtil.setWorldTextureFollowEntityDirection(configSection.getBoolean("followEntityDirection", false));

            // 设置初始位置
            worldTextureUtil.setWorldTextureTranslateX((float) initialPosition.getDouble("translateX", 0));
            worldTextureUtil.setWorldTextureTranslateY((float) initialPosition.getDouble("translateY", 0));
            worldTextureUtil.setWorldTextureTranslateZ((float) initialPosition.getDouble("translateZ", 0));
            worldTextureUtil.setWorldTextureRotateX((float) initialPosition.getDouble("rotateX", 0));
            worldTextureUtil.setWorldTextureRotateY((float) initialPosition.getDouble("rotateY", 0));
            worldTextureUtil.setWorldTextureRotateZ((float) initialPosition.getDouble("rotateZ", 0));
            worldTextureUtil.setWorldTextureWidth((float) initialPosition.getDouble("width", 1));
            worldTextureUtil.setWorldTextureHeight((float) initialPosition.getDouble("height", 1));

            // 设置纹理路径
            worldTextureUtil.setWorldTexturePath(animConfig.texturePath);

            // 添加动画
            ConfigurationSection animationRoot = configSection.getConfigurationSection("animation");
            if (animationRoot != null) {
                ConfigurationSection animationIndexSection = animationRoot.getConfigurationSection(String.valueOf(animConfig.index));
                if (animationIndexSection != null) {
                    ConfigurationSection animationDetailSection = animationIndexSection.getConfigurationSection("animation");
                    if (animationDetailSection != null) {
                        for (String animationKey : animationDetailSection.getKeys(false)) {
                            ConfigurationSection animDetail = animationDetailSection.getConfigurationSection(animationKey);
                            if (animDetail != null) {
                                worldTextureUtil.addRotateAnimation(animDetail);
                                worldTextureUtil.addTranslateAnimation(animDetail);
                                worldTextureUtil.addScaleAnimation(animDetail);
                                worldTextureUtil.addAlphaAnimation(animDetail);
                            }
                        }
                    }
                }
            }

            // 创建世界纹理
            worldTextureUtil.createWorldTexture(entity.getUniqueId().toString() + animConfig.index);
        }
    }

    private void cleanupDisplayedEntities(Player player) {
        String playerUuid = player.getUniqueId().toString();
        Map<String, Map<String, Boolean>> displayedMap = SummonListener.entitiesDisplayed;

        Map<String, Boolean> playerDisplayed = displayedMap.get(playerUuid);
        if (playerDisplayed == null || playerDisplayed.isEmpty()) {
            return;
        }

        // 收集需要移除的实体UUID
        Set<String> entitiesToRemove = new HashSet<>();
        Set<String> existingEntityUuids = getExistingEntityUuids(player);

        for (String displayedUuid : playerDisplayed.keySet()) {
            if (!existingEntityUuids.contains(displayedUuid)) {
                entitiesToRemove.add(displayedUuid);
            }
        }

        // 移除不存在的实体
        for (String uuidToRemove : entitiesToRemove) {
            playerDisplayed.remove(uuidToRemove);
        }
    }

    private Set<String> getExistingEntityUuids(Player player) {
        Set<String> uuids = new HashSet<>();
        try {
            Collection<Entity> entities = new ArrayList<>(player.getWorld().getNearbyEntities(player.getLocation(), Config.config.getDouble("visibleDistance") + 10, Config.config.getDouble("visibleDistance") + 10, Config.config.getDouble("visibleDistance") + 10));
            for (Entity entity : entities) {
                uuids.add(entity.getUniqueId().toString());
            }
        } catch (NoSuchElementException ignored) {
        }
        return uuids;
    }

    // 配置辅助类
    private static class SoulRingConfig {
        final String entityName;
        final ConfigurationSection entitySection;
        final List<AnimationConfig> animationConfigs;

        SoulRingConfig(String entityName, ConfigurationSection entitySection, List<AnimationConfig> animationConfigs) {
            this.entityName = entityName;
            this.entitySection = entitySection;
            this.animationConfigs = animationConfigs;
        }
    }

    private static class AnimationConfig {
        final int index;
        final String texturePath;
        final ConfigurationSection animationSection;

        AnimationConfig(int index, String texturePath, ConfigurationSection animationSection) {
            this.index = index;
            this.texturePath = texturePath;
            this.animationSection = animationSection;
        }
    }

    @Override
    public void onDisable() {
        CirculateApi.unloadedTimeRun(main);
    }

    public void loadCommand() {
        main.getServer().getPluginCommand("SoulRing").setExecutor(new Commands());
    }

    public void loadListener() {
        main.getServer().getPluginManager().registerEvents(new SummonListener(), main);
    }
}
