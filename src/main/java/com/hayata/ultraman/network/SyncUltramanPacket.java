package com.hayata.ultraman.network;

import com.hayata.ultraman.capability.IUltramanData;
import com.hayata.ultraman.client.ClientUltramanState;
import com.hayata.ultraman.skill.SkillType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncUltramanPacket {
    private final int entityId;
    private final CompoundTag tag;

    public SyncUltramanPacket(int entityId, CompoundTag tag) {
        this.entityId = entityId;
        this.tag = tag;
    }

    public static SyncUltramanPacket from(int entityId, IUltramanData data) {
        CompoundTag tag = new CompoundTag();
        data.saveNBT(tag);
        return new SyncUltramanPacket(entityId, tag);
    }

    public static void encode(SyncUltramanPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.entityId);
        buf.writeNbt(msg.tag);
    }

    public static SyncUltramanPacket decode(FriendlyByteBuf buf) {
        return new SyncUltramanPacket(buf.readVarInt(), buf.readNbt());
    }

    public static void handle(SyncUltramanPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientUltramanState.applySync(msg.entityId, msg.tag)));
        ctx.setPacketHandled(true);
    }
}
