package com.cloudmon;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public final class Net {
    /** Сервер -> клиент: что показать на экране. */
    public record State(NbtCompound data) implements CustomPayload {
        public static final CustomPayload.Id<State> ID = new CustomPayload.Id<>(Identifier.of("cloudmon", "state"));
        public static final PacketCodec<RegistryByteBuf, State> CODEC =
            PacketCodec.tuple(PacketCodecs.NBT_COMPOUND, State::data, State::new);
        @Override public CustomPayload.Id<State> getId() { return ID; }
    }

    /** Клиент -> сервер: нажатие кнопки или клавиши. */
    public record Action(String type, int arg) implements CustomPayload {
        public static final CustomPayload.Id<Action> ID = new CustomPayload.Id<>(Identifier.of("cloudmon", "action"));
        public static final PacketCodec<RegistryByteBuf, Action> CODEC =
            PacketCodec.tuple(PacketCodecs.STRING, Action::type, PacketCodecs.VAR_INT, Action::arg, Action::new);
        @Override public CustomPayload.Id<Action> getId() { return ID; }
    }
}
