package com.radiomod.client;

import com.radiomod.block.RadioBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

public class RadioScreenHandler {
    public static void openScreen(RadioBlockEntity radioEntity, BlockPos pos) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.setScreen(new RadioScreen(radioEntity, pos, minecraft.screen));
    }
}
