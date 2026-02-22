package com.example.containerpeek.client;

import net.fabricmc.api.ClientModInitializer;

public class ContainerPeekClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // Shulker box peeking is handled entirely by the HandledScreenMixin
        // No keybindings or tick handlers needed
        System.out.println("[Container Peek] Loaded — hover over shulker boxes to peek inside!");
    }
}
