package com.artefactos;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = Artefactos.MODID, bus = EventBusSubscriber.Bus.MOD)
public class ModNetwork {
    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar r = event.registrar("1");
        r.playToClient(QuestSyncPayload.TYPE, QuestSyncPayload.CODEC, (p, ctx) -> {
            ClientQuestState.flags = p.flags();
            ClientQuestState.mansions = p.mansions();
            ClientQuestState.villages = p.villages();
            ClientQuestState.witches = p.witches();
            ClientQuestState.pillagers = p.pillagers();
        });
        r.playToClient(QuestCompletePayload.TYPE, QuestCompletePayload.CODEC, (p, ctx) -> {
            ClientQuestState.completeQuest = p.quest();
            ClientQuestState.completeStartMs = System.currentTimeMillis();
        });
    }
}
