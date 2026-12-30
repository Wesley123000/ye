package com.hayata.ultraman.skill;

public enum SkillType {
    SPACIUM_BEAM("Spacium Beam", "R", 60, 0xFF4FD8FF),
    ULTRA_SLASH("Ultra Slash", "G", 50, 0xFFB8F0FF),
    YATSUZAKI_KOURIN("Yatsuzaki Kourin", "H", 240, 0xFFFFE066),
    ULTRA_CHOP("Ultra Chop", "C", 25, 0xFFFF9966),
    CATCH_RINGS("Catch Rings", "X", 90, 0xFFFFD147),
    ULTRA_BARRIER("Ultra Barrier", "B", 100, 0xFF66E0FF),
    TELEPORT("Teleport", "V", 70, 0xFFD9A6FF),
    SIZE_CHANGE("Size Change", "N", 40, 0xFFFF5E62);

    private final String displayName;
    private final String defaultKeyLabel;
    private final int cooldownTicks;
    private final int hudColor;

    SkillType(String displayName, String defaultKeyLabel, int cooldownTicks, int hudColor) {
        this.displayName = displayName;
        this.defaultKeyLabel = defaultKeyLabel;
        this.cooldownTicks = cooldownTicks;
        this.hudColor = hudColor;
    }

    public String getDisplayName() { return displayName; }
    public String getDefaultKeyLabel() { return defaultKeyLabel; }
    public int getCooldownTicks() { return cooldownTicks; }
    public int getHudColor() { return hudColor; }

    public static SkillType byOrdinal(int ordinal) {
        SkillType[] vals = values();
        if (ordinal < 0 || ordinal >= vals.length) return SPACIUM_BEAM;
        return vals[ordinal];
    }
}
