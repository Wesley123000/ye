package com.hayata.ultraman.network;

import com.hayata.ultraman.UltramanMod;
import com.hayata.ultraman.capability.IUltramanData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(UltramanMod.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int id = 0;

    public static void register() {
        CHANNEL.registerMessage(id++, SyncUltramanPacket.class,
                SyncUltramanPacket::encode, SyncUltramanPacket::decode, SyncUltramanPacket::handle);
        CHANNEL.registerMessage(id++, SkillActionPacket.class,
                SkillActionPacket::encode, SkillActionPacket::decode, SkillActionPacket::handle);
        CHANNEL.registerMessage(id++, VfxPacket.class,
                VfxPacket::encode, VfxPacket::decode, VfxPacket::handle);
    }

    public static void syncToPlayer(ServerPlayer player, IUltramanData data) {
        SyncUltramanPacket pkt = SyncUltramanPacket.from(player.getId(), data);
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), pkt);
    }

    public static void sendVfxAround(ServerPlayer source, int vfxType, double x, double y, double z,
                                     double tx, double ty, double tz, float scale) {
        VfxPacket pkt = new VfxPacket(vfxType, x, y, z, tx, ty, tz, scale);
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> source), pkt);
    }
}
