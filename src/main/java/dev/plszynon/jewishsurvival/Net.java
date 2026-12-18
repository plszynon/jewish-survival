package dev.plszynon.jewishsurvival;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public final class Net {
    /** Server to client: journal contents as JSON. */
    public record JournalPayload(String json) implements CustomPacketPayload {
        public static final Type<JournalPayload> TYPE = new Type<>(JewishSurvival.id("journal"));
        public static final StreamCodec<RegistryFriendlyByteBuf, JournalPayload> CODEC =
                StreamCodec.composite(ByteBufCodecs.STRING_UTF8, JournalPayload::json, JournalPayload::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** Client to server: a settings action such as "toggle:MINING". */
    public record ActionPayload(String action) implements CustomPacketPayload {
        public static final Type<ActionPayload> TYPE = new Type<>(JewishSurvival.id("action"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ActionPayload> CODEC =
                StreamCodec.composite(ByteBufCodecs.STRING_UTF8, ActionPayload::action, ActionPayload::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public static void register() {
        PayloadTypeRegistry.playS2C().register(JournalPayload.TYPE, JournalPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ActionPayload.TYPE, ActionPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ActionPayload.TYPE, (payload, context) -> {
            ServerPlayer p = context.player();
            p.level().getServer().execute(() -> {
                Journal.apply(p, payload.action());
                openJournal(p);
            });
        });
    }

    public static void openJournal(ServerPlayer p) {
        ServerPlayNetworking.send(p, new JournalPayload(Journal.snapshotJson(p)));
    }
}
