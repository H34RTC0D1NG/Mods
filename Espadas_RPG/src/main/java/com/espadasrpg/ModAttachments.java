package com.espadasrpg;

import com.mojang.serialization.Codec;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

public final class ModAttachments {
    private ModAttachments() {}

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, EspadasRpg.MODID);

    /** Ids de las armas (p. ej. "espadas_rpg:hacha_del_berserker") que el jugador ya desbloqueó. */
    public static final Supplier<AttachmentType<Set<String>>> UNLOCKED_WEAPONS = ATTACHMENTS.register(
            "unlocked_weapons",
            () -> AttachmentType.builder(() -> (Set<String>) new HashSet<String>())
                    .serialize(Codec.STRING.listOf().<Set<String>>xmap(
                            list -> new HashSet<>(list),
                            set -> new ArrayList<>(set)))
                    .copyOnDeath()
                    .build());
}
