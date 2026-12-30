package com.hayata.ultraman.capability;

import com.hayata.ultraman.skill.SkillType;
import net.minecraft.nbt.CompoundTag;

public interface IUltramanData {
    int MAX_TIMER_TICKS = 3600; // 3 minutes at 20 TPS
    int RED_TIMER_THRESHOLD = 600; // last 30 seconds

    boolean isTransformed();
    void setTransformed(boolean transformed);

    int getTimerTicks();
    void setTimerTicks(int ticks);

    boolean isGiant();
    void setGiant(boolean giant);

    boolean isBlocking();
    void setBlocking(boolean blocking);

    boolean isSpaciumActive();
    void setSpaciumActive(boolean active);

    boolean isYatsuzakiCharging();
    void setYatsuzakiCharging(boolean charging);

    int getYatsuzakiChargeTicks();
    void setYatsuzakiChargeTicks(int ticks);

    int getTransformAnimTicks();
    void setTransformAnimTicks(int ticks);

    int getCrouchLandTicks();
    void setCrouchLandTicks(int ticks);

    int getRevertAnimTicks();
    void setRevertAnimTicks(int ticks);

    int getSizeAnimTicks();
    void setSizeAnimTicks(int ticks);

    int getActionAnimId();
    void setActionAnimId(int id);

    int getActionAnimTicks();
    void setActionAnimTicks(int ticks);

    int getComboStep();
    void setComboStep(int step);

    int getComboResetTicks();
    void setComboResetTicks(int ticks);

    boolean isFlightActive();
    void setFlightActive(boolean active);

    int getCooldown(SkillType skill);
    void setCooldown(SkillType skill, int ticks);
    int[] getAllCooldowns();
    void setAllCooldowns(int[] cooldowns);

    int getBeepCounter();
    void setBeepCounter(int ticks);

    int getStepSoundTicks();
    void setStepSoundTicks(int ticks);

    boolean isTimerRed();
    boolean isTimerBlinkVisible(long gameTime);

    void resetForTransform();
    void resetForRevert();

    void saveNBT(CompoundTag tag);
    void loadNBT(CompoundTag tag);
    void copyFrom(IUltramanData other);
}
