package com.example.orbital;

import com.example.orbital.item.OrbitalRemoteItem;
import com.example.orbital.strike.StrikeScheduler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class OrbitalMod implements ModInitializer {
    public static final String MOD_ID = "orbital";
    public static final StrikeScheduler STRIKES = new StrikeScheduler();

    public static final Item ORBITAL_REMOTE = Registry.register(
        Registries.ITEM,
        Identifier.of(MOD_ID, "orbital_remote"),
        new OrbitalRemoteItem(new Item.Settings().maxCount(1))
    );

    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(STRIKES::tick);
    }
}
