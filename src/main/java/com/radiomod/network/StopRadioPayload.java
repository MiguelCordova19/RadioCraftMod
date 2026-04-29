package com.radiomod.network;

import com.radiomod.RadioMod;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record StopRadioPayload(BlockPos pos) implements CustomPacketPayload {
    
    public static final CustomPacketPayload.Type<StopRadioPayload> TYPE = 
        new CustomPacketPayload.Type<>(RadioNetworking.STOP_RADIO_PACKET);
    
    public static final StreamCodec<RegistryFriendlyByteBuf, StopRadioPayload> CODEC = StreamCodec.composite(
        BlockPos.STREAM_CODEC,
        StopRadioPayload::pos,
        StopRadioPayload::new
    );
    
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
