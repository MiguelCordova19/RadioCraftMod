package com.radiomod.network;

import com.radiomod.RadioMod;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record PlayRadioPayload(BlockPos pos, String url) implements CustomPacketPayload {
    
    public static final CustomPacketPayload.Type<PlayRadioPayload> TYPE = 
        new CustomPacketPayload.Type<>(RadioNetworking.PLAY_RADIO_PACKET);
    
    public static final StreamCodec<RegistryFriendlyByteBuf, PlayRadioPayload> CODEC = StreamCodec.composite(
        BlockPos.STREAM_CODEC,
        PlayRadioPayload::pos,
        ByteBufCodecs.STRING_UTF8,
        PlayRadioPayload::url,
        PlayRadioPayload::new
    );
    
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
