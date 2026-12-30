package com.hayata.ultraman.network;

import com.hayata.ultraman.skill.SkillHandler;
import com.hayata.ultraman.skill.SkillType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SkillActionPacket {
    public enum Action {
        SKILL_PRESS,
        SKILL_RELEASE,
        BLOCK_START,
        BLOCK_END,
        PUNCH_COMBO,
        TOGGLE_FLIGHT
    }

    private final Action action;
    private final int skillOrdinal;

    public SkillActionPacket(Action action, int skillOrdinal) {
        this.action = action;
        this.skillOrdinal = skillOrdinal;
    }

    public static void encode(SkillActionPacket msg, FriendlyByteBuf buf) {
        buf.writeEnum(msg.action);
        buf.writeVarInt(msg.skillOrdinal);
    }

    public static SkillActionPacket decode(FriendlyByteBuf buf) {
        return new SkillActionPacket(buf.readEnum(Action.class), buf.readVarInt());
    }

    public static void handle(SkillActionPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null) return;
            switch (msg.action) {
                case SKILL_PRESS -> SkillHandler.onSkillPress(player, SkillType.byOrdinal(msg.skillOrdinal));
                case SKILL_RELEASE -> SkillHandler.onSkillRelease(player, SkillType.byOrdinal(msg.skillOrdinal));
                case BLOCK_START -> SkillHandler.setBlocking(player, true);
                case BLOCK_END -> SkillHandler.setBlocking(player, false);
                case PUNCH_COMBO -> SkillHandler.performPunchCombo(player);
                case TOGGLE_FLIGHT -> SkillHandler.toggleFlight(player);
            }
        });
        ctx.setPacketHandled(true);
    }
}
