package com.hayata.ultraman.client;

import com.hayata.ultraman.capability.IUltramanData;
import com.hayata.ultraman.capability.UltramanData;
import com.hayata.ultraman.network.VfxPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

public class ClientUltramanState {
    private static final Map<Integer, IUltramanData> PLAYER_STATES = new HashMap<>();
    private static final Map<Integer, UltramanGeoAnimatable> ANIMATABLES = new HashMap<>();

    public static final DustParticleOptions BEAM_CORE =
            new DustParticleOptions(new Vector3f(0.95F, 0.99F, 1.0F), 1.5F);
    public static final DustParticleOptions BEAM_GLOW =
            new DustParticleOptions(new Vector3f(0.25F, 0.85F, 1.0F), 2.1F);
    public static final DustParticleOptions RED_TIMER_DUST =
            new DustParticleOptions(new Vector3f(1.0F, 0.12F, 0.12F), 1.6F);
    public static final DustParticleOptions BARRIER_DUST =
            new DustParticleOptions(new Vector3f(0.45F, 0.92F, 1.0F), 1.3F);

    public static void applySync(int entityId, CompoundTag tag) {
        if (tag == null) return;
        IUltramanData data = PLAYER_STATES.computeIfAbsent(entityId, k -> new UltramanData());
        data.loadNBT(tag);
    }

    public static IUltramanData getState(int entityId) {
        return PLAYER_STATES.getOrDefault(entityId, new UltramanData());
    }

    public static IUltramanData getLocalPlayerState() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return new UltramanData();
        return getState(mc.player.getId());
    }

    public static UltramanGeoAnimatable getAnimatable(int entityId) {
        return ANIMATABLES.computeIfAbsent(entityId, UltramanGeoAnimatable::new);
    }

    public static void spawnVfx(VfxPacket msg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        var level = mc.level;

        switch (msg.type) {
            case VfxPacket.VFX_LIGHT_PILLAR -> {
                for (int i = 0; i < 60; i++) {
                    double yOff = i * 0.28;
                    double angle = i * 0.5;
                    double r = 0.6 + (i % 3) * 0.2;
                    level.addParticle(ParticleTypes.END_ROD,
                            msg.x + Math.cos(angle) * r, msg.y + yOff, msg.z + Math.sin(angle) * r,
                            0, 0.12, 0);
                    level.addParticle(ParticleTypes.FLASH, msg.x, msg.y + 1.5, msg.z, 0, 0, 0);
                }
            }
            case VfxPacket.VFX_SHOCKWAVE -> {
                int count = 36;
                for (int i = 0; i < count; i++) {
                    double angle = (i / (double) count) * Math.PI * 2.0;
                    double speed = 0.28 * msg.scale;
                    level.addParticle(ParticleTypes.CLOUD,
                            msg.x, msg.y, msg.z,
                            Math.cos(angle) * speed, 0.04, Math.sin(angle) * speed);
                    level.addParticle(ParticleTypes.ELECTRIC_SPARK,
                            msg.x, msg.y + 0.1, msg.z,
                            Math.cos(angle) * speed * 1.15, 0.06, Math.sin(angle) * speed * 1.15);
                }
            }
            case VfxPacket.VFX_BEAM -> {
                int steps = 28;
                for (int i = 0; i <= steps; i++) {
                    double t = i / (double) steps;
                    double bx = msg.x + (msg.tx - msg.x) * t;
                    double by = msg.y + (msg.ty - msg.y) * t;
                    double bz = msg.z + (msg.tz - msg.z) * t;
                    level.addParticle(BEAM_CORE, bx, by, bz, 0, 0, 0);
                    level.addParticle(BEAM_GLOW,
                            bx + (Math.random() - 0.5) * 0.25 * msg.scale,
                            by + (Math.random() - 0.5) * 0.25 * msg.scale,
                            bz + (Math.random() - 0.5) * 0.25 * msg.scale,
                            0, 0, 0);
                }
            }
            case VfxPacket.VFX_IMPACT -> {
                level.addParticle(ParticleTypes.EXPLOSION_EMITTER, msg.x, msg.y, msg.z, 0, 0, 0);
                for (int i = 0; i < 16; i++) {
                    level.addParticle(ParticleTypes.ELECTRIC_SPARK,
                            msg.x, msg.y, msg.z,
                            (Math.random() - 0.5) * 0.5, Math.random() * 0.4, (Math.random() - 0.5) * 0.5);
                }
            }
            case VfxPacket.VFX_AFTERIMAGE -> {
                for (int i = 0; i < 20; i++) {
                    double t = i / 20.0;
                    double ax = msg.x + (msg.tx - msg.x) * t;
                    double ay = msg.y + (msg.ty - msg.y) * t;
                    double az = msg.z + (msg.tz - msg.z) * t;
                    level.addParticle(ParticleTypes.END_ROD, ax, ay, az, 0, 0.03, 0);
                    level.addParticle(BEAM_GLOW, ax, ay + 0.5, az, 0, 0, 0);
                }
            }
            case VfxPacket.VFX_REVERT_DISSOLVE -> {
                for (int i = 0; i < 45; i++) {
                    level.addParticle(ParticleTypes.END_ROD,
                            msg.x + (Math.random() - 0.5) * 1.4,
                            msg.y + (Math.random() - 0.5) * 2.4,
                            msg.z + (Math.random() - 0.5) * 1.4,
                            0, 0.14, 0);
                }
            }
            case VfxPacket.VFX_RED_GLOW -> {
                for (int i = 0; i < 10; i++) {
                    level.addParticle(RED_TIMER_DUST,
                            msg.x + (Math.random() - 0.5) * 0.4 * msg.scale,
                            msg.y + (Math.random() - 0.5) * 0.4 * msg.scale,
                            msg.z + (Math.random() - 0.5) * 0.4 * msg.scale,
                            0, 0.02, 0);
                }
            }
            case VfxPacket.VFX_BARRIER_BURST -> {
                for (int i = 0; i < 30; i++) {
                    level.addParticle(BARRIER_DUST,
                            msg.x + (Math.random() - 0.5) * 3.0,
                            msg.y + (Math.random() - 0.5) * 2.6,
                            msg.z + (Math.random() - 0.5) * 1.2,
                            0, 0.04, 0);
                }
            }
        }
    }
}
