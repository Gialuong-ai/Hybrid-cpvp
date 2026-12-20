package com.hybridcpvp.base.modules;

import com.hybridcpvp.base.core.Module;

public class Velocity extends Module {
    private boolean cancelVelocity = true;
    private boolean antiPushOut = true;
    private double horizontal = 0.0;
    private double vertical = 0.0;

    public Velocity() {
        super("velocity", "Velocity", "Reduces knockback and block push-out for Phase.");
    }

    public boolean shouldCancelVelocity() {
        return isEnabled() && cancelVelocity;
    }

    public boolean shouldCancelPushOut() {
        return isEnabled() && antiPushOut;
    }

    public double getHorizontal() {
        return horizontal;
    }

    public double getVertical() {
        return vertical;
    }

    public void setCancelVelocity(boolean cancelVelocity) {
        this.cancelVelocity = cancelVelocity;
    }

    public void setAntiPushOut(boolean antiPushOut) {
        this.antiPushOut = antiPushOut;
    }

    public void setHorizontal(double horizontal) {
        this.horizontal = Math.max(0.0, Math.min(1.0, horizontal));
    }

    public void setVertical(double vertical) {
        this.vertical = Math.max(0.0, Math.min(1.0, vertical));
    }
}
