package com.hayata.ultraman.client;

import com.hayata.ultraman.capability.IUltramanData;
import com.hayata.ultraman.skill.SkillType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public class HudOverlay {
    public static final IGuiOverlay ULTRAMAN_HUD = (gui, gfx, partialTick, width, height) -> {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        IUltramanData data = ClientUltramanState.getLocalPlayerState();
        if (!data.isTransformed()) return;

        Font font = mc.font;
        long gameTime = mc.level != null ? mc.level.getGameTime() : 0;

        // ---- COLOR TIMER BAR (Top Center) ----
        int barW = 140;
        int barH = 10;
        int bx = (width - barW) / 2;
        int by = 14;

        float ratio = data.getTimerTicks() / (float) IUltramanData.MAX_TIMER_TICKS;
        int fillW = (int) (barW * Math.max(0.0F, Math.min(1.0F, ratio)));

        boolean isRed = data.isTimerRed();
        boolean blinkOn = data.isTimerBlinkVisible(gameTime);
        int timerColor = isRed ? (blinkOn ? 0xFFFF2A2A : 0xFF660000) : 0xFF28D5FF;

        gfx.fill(bx - 2, by - 2, bx + barW + 2, by + barH + 2, 0xBB101418);
        gfx.fill(bx, by, bx + fillW, by + barH, timerColor);

        int secs = data.getTimerTicks() / 20;
        int mm = secs / 60;
        int ss = secs % 60;
        String label = String.format("Color Timer %d:%02d%s", mm, ss, data.isGiant() ? " [12m]" : "");
        gfx.drawCenteredString(font, label, width / 2, by + barH + 4, isRed && blinkOn ? 0xFFFF5555 : 0xFFFFFFFF);

        // ---- YATSUZAKI KOURIN 2s CHARGE BAR ----
        if (data.isYatsuzakiCharging()) {
            int cw = 120;
            int ch = 6;
            int cx = (width - cw) / 2;
            int cy = by + 30;
            float cr = Math.min(1.0F, data.getYatsuzakiChargeTicks() / 40.0F);
            gfx.fill(cx - 1, cy - 1, cx + cw + 1, cy + ch + 1, 0xCC000000);
            gfx.fill(cx, cy, cx + (int) (cw * cr), cy + ch, cr >= 1.0F ? 0xFFFFFFFF : 0xFFFFD84D);
            gfx.drawCenteredString(font, cr >= 1.0F ? "READY — Release H!" : "Charging Yatsuzaki Kourin...", width / 2, cy + 8, 0xFFFFE57F);
        }

        // ---- 8 SKILL COOLDOWN HUD (Bottom Left) ----
        SkillType[] skills = SkillType.values();
        int boxW = 36;
        int boxH = 26;
        int gap = 3;
        int totalW = skills.length * (boxW + gap) - gap;
        int startX = (width - totalW) / 2;
        int startY = height - 62;

        for (int i = 0; i < skills.length; i++) {
            SkillType skill = skills[i];
            int x = startX + i * (boxW + gap);
            int y = startY;
            int cd = data.getCooldown(skill);
            float cdRatio = skill.getCooldownTicks() > 0 ? Math.min(1.0F, cd / (float) skill.getCooldownTicks()) : 0.0F;

            gfx.fill(x, y, x + boxW, y + boxH, 0xBB101418);
            gfx.fill(x, y, x + boxW, y + 2, skill.getHudColor());

            if (cd > 0) {
                int overlayH = (int) ((boxH - 2) * cdRatio);
                gfx.fill(x, y + boxH - overlayH, x + boxW, y + boxH, 0xAA000000);
                String cdStr = String.format("%.1f", cd / 20.0F);
                gfx.drawCenteredString(font, cdStr, x + boxW / 2, y + 14, 0xFFFF9999);
            } else {
                gfx.drawCenteredString(font, "OK", x + boxW / 2, y + 14, 0xFF99FFCC);
            }
            gfx.drawCenteredString(font, "[" + skill.getDefaultKeyLabel() + "]", x + boxW / 2, y + 4, skill.getHudColor());
        }
    };
}
