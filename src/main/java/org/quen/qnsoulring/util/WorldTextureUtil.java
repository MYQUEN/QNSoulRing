package org.quen.qnsoulring.util;

import eos.moe.dragoncore.api.worldtexture.WorldTexture;
import eos.moe.dragoncore.api.worldtexture.animation.Animation;
import eos.moe.dragoncore.api.worldtexture.animation.RotateAnimation;
import eos.moe.dragoncore.api.worldtexture.animation.ScaleAnimation;
import eos.moe.dragoncore.api.worldtexture.animation.TranslateAnimation;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.quen.qnsoulring.worldtexture.animation.AlphaAnimation;

import java.util.Random;
import java.util.UUID;

import static eos.moe.dragoncore.api.CoreAPI.removePlayerWorldTexture;
import static eos.moe.dragoncore.api.CoreAPI.setPlayerWorldTextureItem;

/**
 * 龙之核心图像处理
 */
@SuppressWarnings("ALL")
public final class WorldTextureUtil {
    public Random random = new Random();

    public WorldTexture worldTexture = new WorldTexture();

    public void setWorldTextureWorld(String world) {
        this.worldTexture.world = world;
    }

    public void setWorldTextureTranslateX(float translateX) {
        this.worldTexture.translateX = translateX;
    }

    public void setWorldTextureTranslateY(float translateY) {
        this.worldTexture.translateY = translateY;
    }

    public void setWorldTextureTranslateZ(float translateZ) {
        this.worldTexture.translateZ = translateZ;
    }

    public void setWorldTextureRotateX(float rotateX) {
        this.worldTexture.rotateX = rotateX;
    }

    public void setWorldTextureRotateY(float rotateY) {
        this.worldTexture.rotateY = rotateY;
    }

    public void setWorldTextureRotateZ(float rotateZ) {
        this.worldTexture.rotateZ = rotateZ;
    }

    public void setWorldTextureThrough(boolean through) {
        this.worldTexture.through = through;
    }

    public void setWorldTextureRenderOnFirst(boolean renderOnFirst) {
        this.worldTexture.renderOnFirst = renderOnFirst;
    }

    public void setWorldTextureDistance(float distance) {
        this.worldTexture.distance = distance;
    }

    public void setWorldTexturePath(String path) {
        this.worldTexture.path = path;
    }

    public void setWorldTextureItemStack(ItemStack itemStack) {
        this.worldTexture.itemStack = itemStack;
    }

    public void setWorldTextureWidth(float width) {
        this.worldTexture.width = width;
    }

    public void setWorldTextureHeight(float height) {
        this.worldTexture.height = height;
    }

    public void setWorldTextureAlpha(float alpha) {
        this.worldTexture.alpha = alpha;
    }

    public void setWorldTextureGlow(boolean glow) {
        this.worldTexture.glow = glow;
    }

    public void setWorldTextureFollowPlayerEyes(boolean followPlayerEyes) {
        this.worldTexture.followPlayerEyes = followPlayerEyes;
    }

    public void setWorldTexturEentity(UUID entity) {
        this.worldTexture.entity = entity;
    }

    public void setWorldTextureFollowEntityDirection(boolean followEntityDirection) {
        this.worldTexture.followEntityDirection = followEntityDirection;
    }

    public void setWorldTextureTranslateEntityFront(float translateEntityRight) {
        this.worldTexture.translateEntityFront = translateEntityRight;
    }

    public void setWorldTextureTranslateEntityRight(float translateEntityRight) {
        this.worldTexture.translateEntityRight = translateEntityRight;
    }

    public void setWorldTextureAnimationList(Animation animation) {
        this.worldTexture.animationList.add(animation);
    }

    public void addRotateAnimation(ConfigurationSection config) {
        RotateAnimation rotateAnimation = new RotateAnimation();
        rotateAnimation.direction = config.getString("rotate_animation.direction");
        rotateAnimation.delay = config.getInt("rotate_animation.delay");
        rotateAnimation.angle = (float) config.getDouble("rotate_animation.angle");
        rotateAnimation.duration = config.getInt("rotate_animation.duration");
        rotateAnimation.cycleCount = config.getInt("rotate_animation.cycleCount");
        rotateAnimation.fixed = config.getBoolean("rotate_animation.fixed");
        rotateAnimation.resetTime = config.getInt("rotate_animation.resetTime");
        this.setWorldTextureAnimationList(rotateAnimation);
    }

    public void addTranslateAnimation(ConfigurationSection config) {
        TranslateAnimation translateAnimation = new TranslateAnimation();
        try {
            String[] strings = config.getString("translate_animation.direction").split(",");
            int i = random.nextInt(strings.length);
            translateAnimation.direction = strings[i];
        } catch (NullPointerException e) {
            translateAnimation.direction = config.getString("translate_animation.direction");
        }
        translateAnimation.delay = config.getInt("translate_animation.delay");
        try {
            String[] strings = config.getString("translate_animation.distance").split(",");
            int i = random.nextInt(strings.length);
            translateAnimation.distance = Float.parseFloat(strings[i]);
        } catch (NullPointerException e) {
            translateAnimation.distance = (float) config.getDouble("translate_animation.distance");
        }
        translateAnimation.duration = config.getInt("translate_animation.duration");
        translateAnimation.cycleCount = config.getInt("translate_animation.cycleCount");
        translateAnimation.fixed = config.getBoolean("translate_animation.fixed");
        translateAnimation.resetTime = config.getInt("translate_animation.resetTime");
        this.setWorldTextureAnimationList(translateAnimation);
    }

    public void addScaleAnimation(ConfigurationSection config) {
        ScaleAnimation scaleAnimation = new ScaleAnimation();
        scaleAnimation.delay = config.getInt("scale_animation.delay");
        scaleAnimation.fromScale = (float) config.getDouble("scale_animation.fromScale");
        scaleAnimation.toScale = (float) config.getDouble("scale_animation.toScale");
        scaleAnimation.duration = config.getInt("scale_animation.duration");
        scaleAnimation.cycleCount = config.getInt("scale_animation.cycleCount");
        scaleAnimation.fixed = config.getBoolean("scale_animation.fixed");
        scaleAnimation.resetTime = config.getInt("scale_animation.resetTime");
        this.setWorldTextureAnimationList(scaleAnimation);
    }

    public void addAlphaAnimation(ConfigurationSection config) {
        AlphaAnimation alphaAnimation = new AlphaAnimation();
        alphaAnimation.delay = config.getInt("alpha_animation.delay");
        alphaAnimation.fromAlpha = (float) config.getDouble("alpha_animation.fromAlpha");
        alphaAnimation.toAlpha = (float) config.getDouble("alpha_animation.toAlpha");
        alphaAnimation.duration =  config.getInt("alpha_animation.duration");
        alphaAnimation.cycleCount = config.getInt("alpha_animation.cycleCount");
        alphaAnimation.fixed = config.getBoolean("alpha_animation.fixed");
        alphaAnimation.resetTime = config.getInt("alpha_animation.resetTime");
        this.setWorldTextureAnimationList(alphaAnimation);
    }

    public void createWorldTexture(String key) {
        Bukkit.getOnlinePlayers().forEach((player) -> {
            setPlayerWorldTextureItem(player, key, this.worldTexture);
        });
    }

    public static void removeWorldTexture(String key) {
        Bukkit.getOnlinePlayers().forEach((player) -> {
            removePlayerWorldTexture(player, key);
        });
    }
}
