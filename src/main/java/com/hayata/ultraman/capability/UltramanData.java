package com.hayata.ultraman.capability;

import com.hayata.ultraman.skill.SkillType;
import net.minecraft.nbt.CompoundTag;

public class UltramanData implements IUltramanData {
    private boolean transformed = false;
    private int timerTicks = MAX_TIMER_TICKS;
    private boolean giant = false;
    private boolean blocking = false;
    private boolean spaciumActive = false;
    private boolean yatsuzakiCharging = false;
    private int yatsuzakiChargeTicks = 0;
    private int transformAnimTicks = 0;
    private int crouchLandTicks = 0;
    private int revertAnimTicks = 0;
    private int sizeAnimTicks = 0;
    private int actionAnimId = 0;
    private int actionAnimTicks = 0;
    private int comboStep = 0;
    private int comboResetTicks = 0;
    private boolean flightActive = false;
    private int[] cooldowns = new int[SkillType.values().length];
    private int beepCounter = 0;
    private int stepSoundTicks = 0;

    @Override
    public boolean isTransformed() { return transformed; }

    @Override
    public void setTransformed(boolean transformed) { this.transformed = transformed; }

    @Override
    public int getTimerTicks() { return timerTicks; }

    @Override
    public void setTimerTicks(int ticks) { this.timerTicks = Math.max(0, Math.min(MAX_TIMER_TICKS, ticks)); }

    @Override
    public boolean isGiant() { return giant; }

    @Override
    public void setGiant(boolean giant) { this.giant = giant; }

    @Override
    public boolean isBlocking() { return blocking; }

    @Override
    public void setBlocking(boolean blocking) { this.blocking = blocking; }

    @Override
    public boolean isSpaciumActive() { return spaciumActive; }

    @Override
    public void setSpaciumActive(boolean active) { this.spaciumActive = active; }

    @Override
    public boolean isYatsuzakiCharging() { return yatsuzakiCharging; }

    @Override
    public void setYatsuzakiCharging(boolean charging) { this.yatsuzakiCharging = charging; }

    @Override
    public int getYatsuzakiChargeTicks() { return yatsuzakiChargeTicks; }

    @Override
    public void setYatsuzakiChargeTicks(int ticks) { this.yatsuzakiChargeTicks = Math.max(0, ticks); }

    @Override
    public int getTransformAnimTicks() { return transformAnimTicks; }

    @Override
    public void setTransformAnimTicks(int ticks) { this.transformAnimTicks = Math.max(0, ticks); }

    @Override
    public int getCrouchLandTicks() { return crouchLandTicks; }

    @Override
    public void setCrouchLandTicks(int ticks) { this.crouchLandTicks = Math.max(0, ticks); }

    @Override
    public int getRevertAnimTicks() { return revertAnimTicks; }

    @Override
    public void setRevertAnimTicks(int ticks) { this.revertAnimTicks = Math.max(0, ticks); }

    @Override
    public int getSizeAnimTicks() { return sizeAnimTicks; }

    @Override
    public void setSizeAnimTicks(int ticks) { this.sizeAnimTicks = Math.max(0, ticks); }

    @Override
    public int getActionAnimId() { return actionAnimId; }

    @Override
    public void setActionAnimId(int id) { this.actionAnimId = id; }

    @Override
    public int getActionAnimTicks() { return actionAnimTicks; }

    @Override
    public void setActionAnimTicks(int ticks) { this.actionAnimTicks = Math.max(0, ticks); }

    @Override
    public int getComboStep() { return comboStep; }

    @Override
    public void setComboStep(int step) { this.comboStep = step; }

    @Override
    public int getComboResetTicks() { return comboResetTicks; }

    @Override
    public void setComboResetTicks(int ticks) { this.comboResetTicks = Math.max(0, ticks); }

    @Override
    public boolean isFlightActive() { return flightActive; }

    @Override
    public void setFlightActive(boolean active) { this.flightActive = active; }

    @Override
    public int getCooldown(SkillType skill) {
        return cooldowns[skill.ordinal()];
    }

    @Override
    public void setCooldown(SkillType skill, int ticks) {
        cooldowns[skill.ordinal()] = Math.max(0, ticks);
    }

    @Override
    public int[] getAllCooldowns() { return cooldowns; }

    @Override
    public void setAllCooldowns(int[] cooldowns) {
        if (cooldowns != null && cooldowns.length == this.cooldowns.length) {
            System.arraycopy(cooldowns, 0, this.cooldowns, 0, this.cooldowns.length);
        }
    }

    @Override
    public int getBeepCounter() { return beepCounter; }

    @Override
    public void setBeepCounter(int ticks) { this.beepCounter = Math.max(0, ticks); }

    @Override
    public int getStepSoundTicks() { return stepSoundTicks; }

    @Override
    public void setStepSoundTicks(int ticks) { this.stepSoundTicks = Math.max(0, ticks); }

    @Override
    public boolean isTimerRed() {
        return timerTicks <= RED_TIMER_THRESHOLD;
    }

    @Override
    public boolean isTimerBlinkVisible(long gameTime) {
        if (!isTimerRed()) return true;
        int period = timerTicks <= 200 ? 6 : 12;
        return (gameTime % period) < (period / 2);
    }

    @Override
    public void resetForTransform() {
        this.transformed = true;
        this.timerTicks = MAX_TIMER_TICKS;
        this.giant = false;
        this.blocking = false;
        this.spaciumActive = false;
        this.yatsuzakiCharging = false;
        this.yatsuzakiChargeTicks = 0;
        this.transformAnimTicks = 32; // 1.6s rise spinning
        this.crouchLandTicks = 18;    // 0.9s crouch land after rise
        this.revertAnimTicks = 0;
        this.sizeAnimTicks = 0;
        this.actionAnimId = 0;
        this.actionAnimTicks = 0;
        this.comboStep = 0;
        this.comboResetTicks = 0;
        this.flightActive = false;
        this.beepCounter = 0;
        this.cooldowns = new int[SkillType.values().length];
    }

    @Override
    public void resetForRevert() {
        this.transformed = false;
        this.giant = false;
        this.blocking = false;
        this.spaciumActive = false;
        this.yatsuzakiCharging = false;
        this.yatsuzakiChargeTicks = 0;
        this.transformAnimTicks = 0;
        this.crouchLandTicks = 0;
        this.revertAnimTicks = 18;
        this.sizeAnimTicks = 0;
        this.actionAnimId = 0;
        this.actionAnimTicks = 0;
        this.flightActive = false;
        this.timerTicks = MAX_TIMER_TICKS;
    }

    @Override
    public void saveNBT(CompoundTag tag) {
        tag.putBoolean("Transformed", transformed);
        tag.putInt("TimerTicks", timerTicks);
        tag.putBoolean("Giant", giant);
        tag.putBoolean("Blocking", blocking);
        tag.putBoolean("SpaciumActive", spaciumActive);
        tag.putBoolean("YatsuzakiCharging", yatsuzakiCharging);
        tag.putInt("YatsuzakiChargeTicks", yatsuzakiChargeTicks);
        tag.putInt("TransformAnimTicks", transformAnimTicks);
        tag.putInt("CrouchLandTicks", crouchLandTicks);
        tag.putInt("RevertAnimTicks", revertAnimTicks);
        tag.putInt("SizeAnimTicks", sizeAnimTicks);
        tag.putInt("ActionAnimId", actionAnimId);
        tag.putInt("ActionAnimTicks", actionAnimTicks);
        tag.putInt("ComboStep", comboStep);
        tag.putInt("ComboResetTicks", comboResetTicks);
        tag.putBoolean("FlightActive", flightActive);
        tag.putIntArray("Cooldowns", cooldowns);
    }

    @Override
    public void loadNBT(CompoundTag tag) {
        transformed = tag.getBoolean("Transformed");
        timerTicks = tag.contains("TimerTicks") ? tag.getInt("TimerTicks") : MAX_TIMER_TICKS;
        giant = tag.getBoolean("Giant");
        blocking = tag.getBoolean("Blocking");
        spaciumActive = tag.getBoolean("SpaciumActive");
        yatsuzakiCharging = tag.getBoolean("YatsuzakiCharging");
        yatsuzakiChargeTicks = tag.getInt("YatsuzakiChargeTicks");
        transformAnimTicks = tag.getInt("TransformAnimTicks");
        crouchLandTicks = tag.getInt("CrouchLandTicks");
        revertAnimTicks = tag.getInt("RevertAnimTicks");
        sizeAnimTicks = tag.getInt("SizeAnimTicks");
        actionAnimId = tag.getInt("ActionAnimId");
        actionAnimTicks = tag.getInt("ActionAnimTicks");
        comboStep = tag.getInt("ComboStep");
        comboResetTicks = tag.getInt("ComboResetTicks");
        flightActive = tag.getBoolean("FlightActive");
        int[] loaded = tag.getIntArray("Cooldowns");
        if (loaded.length == cooldowns.length) {
            cooldowns = loaded;
        }
    }

    @Override
    public void copyFrom(IUltramanData other) {
        CompoundTag tmp = new CompoundTag();
        other.saveNBT(tmp);
        this.loadNBT(tmp);
    }
}
