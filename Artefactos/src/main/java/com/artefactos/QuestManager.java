package com.artefactos;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/**
 * Misiones de los artefactos con mision. El progreso solo avanza mientras el objeto esta en el inventario,
 * en Curios o en una mochila de RPG Backpacks:
 *  - BERSERKER (Bandera del Berserker): 3 mansiones + Warden.
 *  - CORONA (Corona de los Caidos): 1 raid en 2 aldeas distintas.
 *  - BRUJAS (Ojo del Tabu): 20 brujas + 1 raid.
 *  - BESTIA (Tomo de la Bestia): 20 pillagers + 1 raid.
 *  - TOMO (Tomo del Berserker): conseguir el Primer Tomo del Berserker.
 */
@EventBusSubscriber(modid = Artefactos.MODID)
public class QuestManager {
    public static final int MANSION_BLOCKS = 400;
    public static final double VILLAGE_DISTANCE_SQ = 200.0 * 200.0;
    public static final long DEATH_GRACE_TICKS = 6000;
    public static final int WITCH_GOAL = 20, PILLAGER_GOAL = 20;
    private static final Map<UUID, QuestSyncPayload> LAST = new ConcurrentHashMap<>();

    public static QuestData data(Player p) { return p.getData(ModAttachments.QUESTS.get()); }
    public static boolean isDone(Player p, QuestId q) { return data(p).isDone(q); }

    // ---------------- deteccion de objetos (inventario, Curios, mochila RPG Backpacks) ----------------
    public static boolean hasItem(Player p, ArtifactType t) {
        return hasMatching(p, i -> i instanceof ArtifactItem a && a.type() == t);
    }

    public static boolean hasMatching(Player p, Predicate<Item> match) {
        Inventory inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) if (stackHas(inv.getItem(i), match, 0)) return true;
        boolean[] found = {false};
        CuriosApi.getCuriosInventory(p).ifPresent(c -> {
            if (!c.findCurios(s -> stackHas(s, match, 0)).isEmpty()) found[0] = true;
        });
        return found[0];
    }

    public static boolean stackHas(ItemStack s, Predicate<Item> match, int depth) {
        if (s.isEmpty() || depth > 3) return false;
        if (match.test(s.getItem())) return true;
        if (!BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().equals("rpg_backpacks")) return false;
        ItemContainerContents c = s.get(DataComponents.CONTAINER);
        if (c != null) for (ItemStack in : c.nonEmptyItems()) if (stackHas(in, match, depth + 1)) return true;
        CustomData cd = s.get(DataComponents.CUSTOM_DATA);
        return cd != null && nbtHas(cd.copyTag(), match);
    }

    private static boolean nbtHas(Tag tag, Predicate<Item> match) {
        if (tag instanceof CompoundTag c) {
            if (c.contains("id", Tag.TAG_STRING)) {
                ResourceLocation rl = ResourceLocation.tryParse(c.getString("id"));
                if (rl != null && BuiltInRegistries.ITEM.getOptional(rl).filter(match).isPresent()) return true;
            }
            for (String k : c.getAllKeys()) if (nbtHas(c.get(k), match)) return true;
        } else if (tag instanceof ListTag l) {
            for (Tag e : l) if (nbtHas(e, match)) return true;
        }
        return false;
    }

    // ---------------- tick: avance, perdida, logros y sincronizacion ----------------
    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.tickCount % 20 != 0) return;
        QuestData d = data(p);
        long now = p.level().getGameTime();
        boolean[] active = new boolean[QuestId.values().length];
        for (QuestId q : QuestId.values()) {
            if (d.isDone(q)) continue;
            if (!hasItem(p, q.type)) {
                // objeto perdido: se reinicia, salvo que aun este "en el suelo" tras una muerte
                if (d.hasProgress(q) && now >= d.grace(q)) d.reset(q);
                continue;
            }
            d.setGrace(q, 0);
            active[q.ordinal()] = true;
            switch (q) {
                case CORONA, BRUJAS, BESTIA -> pollRaids(p, d, q);
                case TOMO -> { if (hasMatching(p, i -> i instanceof PrimerTomoItem)) d.tomoFound = true; }
                default -> { }
            }
            checkComplete(p, d, q);
        }
        Achievements.check(p);
        sync(p, d, active);
    }

    private static void pollRaids(ServerPlayer p, QuestData d, QuestId q) {
        Raid raid = p.serverLevel().getRaids().getNearbyRaid(p.blockPosition(), 9216);
        if (raid == null || !raid.isVictory()) return;
        long key = raid.getId() * 8L + q.ordinal();
        if (d.raidsCounted.contains(key)) return;
        d.raidsCounted.add(key);
        switch (q) {
            case BRUJAS -> d.brujasRaid = true;
            case BESTIA -> d.bestiaRaid = true;
            case CORONA -> {
                BlockPos c = raid.getCenter();
                for (long v : d.villages) if (BlockPos.of(v).distSqr(c) < VILLAGE_DISTANCE_SQ) return; // misma aldea
                d.villages.add(c.asLong());
                p.displayClientMessage(Component.translatable("message." + Artefactos.MODID + ".village", d.villages.size()), true);
            }
            default -> { }
        }
    }

    private static void checkComplete(ServerPlayer p, QuestData d, QuestId q) {
        boolean ok = switch (q) {
            case BERSERKER -> d.mansions.size() >= 3 && d.wardenKilled;
            case CORONA -> d.villages.size() >= 2;
            case BRUJAS -> d.witches >= WITCH_GOAL && d.brujasRaid;
            case BESTIA -> d.pillagers >= PILLAGER_GOAL && d.bestiaRaid;
            case TOMO -> d.tomoFound;
        };
        if (!ok) return;
        d.setDone(q);
        p.playNotifySound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1f, 1f);
        PacketDistributor.sendToPlayer(p, new QuestCompletePayload(q.ordinal()));
        Achievements.award(p, q.id);
        Achievements.award(p, "quest");
        LAST.remove(p.getUUID());
        sync(p, d, new boolean[QuestId.values().length]);
    }

    private static void sync(ServerPlayer p, QuestData d, boolean[] active) {
        int flags = 0;
        for (QuestId q : QuestId.values()) {
            if (d.isDone(q)) flags |= 1 << q.ordinal();
            if (active[q.ordinal()]) flags |= 1 << (5 + q.ordinal());
        }
        if (d.wardenKilled) flags |= 1 << 10;
        if (d.brujasRaid) flags |= 1 << 11;
        if (d.bestiaRaid) flags |= 1 << 12;
        if (d.tomoFound) flags |= 1 << 13;
        QuestSyncPayload pl = new QuestSyncPayload(flags, d.mansions.size(), d.villages.size(), d.witches, d.pillagers);
        if (!pl.equals(LAST.put(p.getUUID(), pl))) PacketDistributor.sendToPlayer(p, pl);
    }

    // ---------------- progreso: mansiones ----------------
    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer p) || !(event.getLevel() instanceof ServerLevel level)) return;
        QuestData d = data(p);
        if (d.isDone(QuestId.BERSERKER) || d.mansions.size() >= 3 || !hasItem(p, ArtifactType.BERSERKER)) return;
        StructureStart ss = level.structureManager().getStructureWithPieceAt(event.getPos(),
                holder -> holder.is(BuiltinStructures.WOODLAND_MANSION));
        if (!ss.isValid()) return;
        long id = ss.getChunkPos().toLong();
        if (d.mansions.contains(id)) return;
        int n = d.mansionBlocks.merge(id, 1, Integer::sum);
        if (n >= MANSION_BLOCKS) {
            d.mansions.add(id);
            d.mansionBlocks.remove(id);
            p.displayClientMessage(Component.translatable("message." + Artefactos.MODID + ".mansion", d.mansions.size()), true);
            checkComplete(p, d, QuestId.BERSERKER);
        }
    }

    // ---------------- progreso: Warden, brujas, pillagers ----------------
    @SubscribeEvent
    public static void onMobDeath(LivingDeathEvent event) {
        EntityType<?> type = event.getEntity().getType();
        if (!(event.getEntity().level() instanceof ServerLevel level)) return;
        if (type == EntityType.WARDEN) {
            for (ServerPlayer p : level.players()) {
                if (p.distanceToSqr(event.getEntity()) > 64.0 * 64.0) continue;
                QuestData d = data(p);
                if (d.isDone(QuestId.BERSERKER) || d.wardenKilled || !hasItem(p, ArtifactType.BERSERKER)) continue;
                d.wardenKilled = true;
                checkComplete(p, d, QuestId.BERSERKER);
            }
        } else if ((type == EntityType.WITCH || type == EntityType.PILLAGER)
                && event.getSource().getEntity() instanceof ServerPlayer p) {
            QuestData d = data(p);
            if (type == EntityType.WITCH && !d.isDone(QuestId.BRUJAS) && hasItem(p, ArtifactType.OJOTABU)) {
                d.witches = Math.min(WITCH_GOAL, d.witches + 1);
                checkComplete(p, d, QuestId.BRUJAS);
            } else if (type == EntityType.PILLAGER && !d.isDone(QuestId.BESTIA) && hasItem(p, ArtifactType.TOMOBESTIA)) {
                d.pillagers = Math.min(PILLAGER_GOAL, d.pillagers + 1);
                checkComplete(p, d, QuestId.BESTIA);
            }
        }
    }

    // ---------------- muerte: el objeto caido "protege" la mision hasta que desaparezca ----------------
    @SubscribeEvent
    public static void onPlayerDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        QuestData d = data(p);
        long until = p.level().getGameTime() + DEATH_GRACE_TICKS;
        for (ItemEntity ie : event.getDrops()) {
            for (QuestId q : QuestId.values()) {
                final ArtifactType t = q.type;
                if (!d.isDone(q) && stackHas(ie.getItem(), i -> i instanceof ArtifactItem a && a.type() == t, 0)) d.setGrace(q, until);
            }
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) { LAST.remove(e.getEntity().getUUID()); }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent e) { LAST.remove(e.getEntity().getUUID()); }

    @SubscribeEvent
    public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent e) { LAST.remove(e.getEntity().getUUID()); }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) { LAST.remove(e.getEntity().getUUID()); }
}
