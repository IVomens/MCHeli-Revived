package com.ivomens.mcheli.example;

import com.ivomens.mcheli.api.client.McheliClientApi;
import net.minecraft.resources.ResourceLocation;

/**
 * The addon's client half, run only on a physical client: it adds {@link ExampleClockWidget} to MCHeli's vehicle
 * HUD through the client API. The loader's client entry point calls {@link #setup()} at client set-up.
 */
public final class ExampleAddonClient {

    /** The clock widget's id. */
    public static final ResourceLocation CLOCK = ExampleAddon.id("clock");

    private ExampleAddonClient() {
    }

    /** Client set-up, once. */
    public static void setup() {
        McheliClientApi.get().hudWidgets().register(CLOCK, new ExampleClockWidget());
    }
}
