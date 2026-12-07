package com.branders.spawnermod;

import com.branders.spawnermod.item.SpawnerKeyItem;
import com.branders.spawnermod.event.SpawnerBreakHandler;
import com.branders.spawnermod.network.SetSpawnerPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(SpawnerMod.MOD_ID)
public class SpawnerMod {
    public static final String MOD_ID = "spawnermod";

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);

    public static final DeferredItem<SpawnerKeyItem> SPAWNER_KEY =
            ITEMS.register("spawner_key", () -> new SpawnerKeyItem(new net.minecraft.world.item.Item.Properties().stacksTo(1)));

    public SpawnerMod(IEventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener(this::registerPayloads);
        NeoForge.EVENT_BUS.addListener(SpawnerBreakHandler::onBlockDrops);
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(
                SetSpawnerPayload.TYPE,
                SetSpawnerPayload.STREAM_CODEC,
                SetSpawnerPayload::handle);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
