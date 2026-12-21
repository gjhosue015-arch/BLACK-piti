package com.blackclover.client;

import net.minecraft.client.Minecraft;

public class ClientHooks {
    public static void openRaceScreen() {
        Minecraft.getInstance().setScreen(new RaceSelectScreen());
    }
}
