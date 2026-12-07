package com.artefactos;

import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Artefactos.MODID);

    public static final Supplier<AttachmentType<QuestData>> QUESTS = ATTACHMENTS.register("quests",
            () -> AttachmentType.serializable(QuestData::new).copyOnDeath().build());
}
