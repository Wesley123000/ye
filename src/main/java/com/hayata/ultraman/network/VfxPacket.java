package com.hayata.ultraman.network;

import com.hayata.ultraman.client.ClientUltramanState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class VfxPacket {
    public static final int VFX_LIGHT_PILLAR = 0;
    public static final int VFX_SHOCKWAVE = 1;
    public static final int VFX_BEAM = 2;
    public static final int VFX_IMPACT = 3;
    public static final int VFX_AFTERIMAGE = 4;
    public static final int VFX_REVERT_DISSOLVE = 5;
    public static final int VFX_RED_GLOW = 6;
    public static final int VFX_BARRIER_BURST = 7;

    public final int type;
    public final double x, y, z;
    public final double tx, ty, tz;
    public final float scale;

    public VfxPacket(int type, double x, double y, double z, double tx, double ty, double tz, float scale) {
        this.type = type;
        this.x = x;
        this.y = y;
        this.z = z;
        this.tx = tx;
        this.ty = ty;
        this.tz = tz;
        this.scale = scale;
    }

    public static void encode(VfxPacket m, FriendlyByteBuf b) {
        b.writeVarInt(m.type);
        b.writeDouble(m.x);
        b.writeDouble(m.y);
        b.writeDouble(m.z);
        b.writeDouble(m.tx);
        b.writeDouble(m.ty);
        b.writeDouble(m.tz);
        b.writeFloat(m.scale);
    }

    public static VfxPacket decode(FriendlyByteBuf b) {
        return new VfxPacket(b.readVarInt(), b.readDouble(), b.readDouble(), b.readDouble(),
                b.readDouble(), b.readDouble(), b.readDouble(), b.readFloat());
    }

    public static void handle(VfxPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientUltramanState.spawnVfx(msg)));
        ctx.setPacketHandled(true);
    }
}
