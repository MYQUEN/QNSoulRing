package org.quen.qnsoulring.worldtexture.animation;

import eos.moe.dragoncore.api.worldtexture.animation.Animation;

public class AlphaAnimation implements Animation {
    public int delay = 0;
    public float fromAlpha = 0.0F;
    public float toAlpha = 1.0F;
    public int duration = 0;
    public int cycleCount = 0;
    public boolean fixed = false;
    public int resetTime = 0;

    public String toData() {
        return "alpha#" + this.delay + "#" + this.fromAlpha + "#" + this.toAlpha + "#" + this.duration + "#" + this.cycleCount + "#" + this.fixed + "#" + this.resetTime;
    }

    public String toString() {
        return "AlphaAnimation{delay=" + this.delay + ", fromAlpha=" + this.fromAlpha + ", toAlpha=" + this.toAlpha + ", duration=" + this.duration + ", cycleCount=" + this.cycleCount + ", fixed=" + this.fixed + ", resetTime=" + this.resetTime + '}';
    }
}