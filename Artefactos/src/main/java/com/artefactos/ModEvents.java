package com.artefactos;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingUseTotemEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = Artefactos.MODID)
public class ModEvents {
    private static final String IMMORTAL_KEY = Artefactos.MODID + "_immortal_until";
    private static final String FIRE_UNTIL = Artefactos.MODID + "_fire_until", FIRE_READY = Artefactos.MODID + "_fire_ready";
    private static final String IMM_UNTIL = Artefactos.MODID + "_imm_until", IMM_READY = Artefactos.MODID + "_imm_ready";
    private static final String SYN_READY = Artefactos.MODID + "_syn_ready";
    private static final long WINDOW_COOLDOWN = 60 * 20;        // Ignifuga / Inmunidad: se reutilizan cada 60 s
    private static final long SYNERGY_COOLDOWN = 30 * 60 * 20;  // Sinergia: cada 30 minutos
    private static final Map<UUID, Integer> KEPT_XP = new ConcurrentHashMap<>();

    // ---------------- Diamante de la Fortuna ----------------
    @SubscribeEvent
    public static void onBlockDrops(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof ServerPlayer p)) return;
        double pct = ArtHelper.sumA(p, ArtifactType.FORTUNA);
        if (pct <= 0) return;
        BlockState st = event.getState();
        if (!(st.is(Tags.Blocks.ORES) || st.is(BlockTags.CROPS))) return;
        for (ItemEntity ie : event.getDrops()) {
            ItemStack s = ie.getItem();
            if (s.is(st.getBlock().asItem())) continue;
            if (s.getCount() < s.getMaxStackSize() && p.getRandom().nextDouble() * 100.0 < pct) {
                ie.setItem(s.copyWithCount(s.getCount() + 1));
            }
        }
    }

    // ---------------- Bandera de la Inmortalidad ----------------
    @SubscribeEvent
    public static void onTotem(LivingUseTotemEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        double secs = ArtHelper.maxA(p, ArtifactType.INMORTALIDAD);
        if (secs <= 0) return;
        p.getPersistentData().putLong(IMMORTAL_KEY, p.level().getGameTime() + (long) (secs * 20));
        p.displayClientMessage(Component.translatable("message." + Artefactos.MODID + ".immortal", (long) secs), true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onImmortalDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player p) || p.level().isClientSide) return;
        if (p.getPersistentData().getLong(IMMORTAL_KEY) <= p.level().getGameTime()) return;
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        event.setCanceled(true);
    }

    // ---------------- Ventanas temporales: Ignifuga e Inmunidad ----------------
    /** Devuelve true si la ventana esta activa (la activa con probabilidad pct si esta lista). */
    private static boolean proc(ServerPlayer p, String untilKey, String readyKey, double pct, double secs, String msgKey) {
        CompoundTag t = p.getPersistentData();
        long now = p.level().getGameTime();
        if (t.getLong(untilKey) > now) return true;
        if (now < t.getLong(readyKey) || pct <= 0) return false;
        if (p.getRandom().nextDouble() * 100.0 >= pct) return false;
        t.putLong(untilKey, now + (long) (secs * 20));
        t.putLong(readyKey, now + WINDOW_COOLDOWN);
        p.displayClientMessage(Component.translatable(msgKey, (long) secs), true);
        return true;
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onFireDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        if (!event.getSource().is(DamageTypeTags.IS_FIRE)) return;
        double pct = ArtHelper.maxA(p, ArtifactType.IGNIFUGA);
        boolean windowOpen = p.getPersistentData().getLong(FIRE_UNTIL) > p.level().getGameTime();
        if (pct <= 0 && !windowOpen) return;
        if (proc(p, FIRE_UNTIL, FIRE_READY, pct, ArtHelper.maxB(p, ArtifactType.IGNIFUGA), "message." + Artefactos.MODID + ".fire")) {
            event.setCanceled(true);
            p.clearFire();
        }
    }

    @SubscribeEvent
    public static void onEffectAdded(MobEffectEvent.Added event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        var eff = event.getEffectInstance().getEffect();
        if (eff != MobEffects.POISON && eff != MobEffects.WEAKNESS) return;
        proc(p, IMM_UNTIL, IMM_READY, ArtHelper.maxA(p, ArtifactType.INMUNIDAD),
                ArtHelper.maxB(p, ArtifactType.INMUNIDAD), "message." + Artefactos.MODID + ".immune");
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        if (p.getPersistentData().getLong(IMM_UNTIL) > p.level().getGameTime()) {
            p.removeEffect(MobEffects.POISON);
            p.removeEffect(MobEffects.WEAKNESS);
        }
    }

    // ---------------- Dano: Pillagers, Berserker, Sinergia ----------------
    @SubscribeEvent
    public static void onAttackDamage(LivingIncomingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof Player p)) return;
        boolean crossbow = false, melee = false;
        if (event.getSource().getDirectEntity() instanceof AbstractArrow arrow) {
            ItemStack w = arrow.getWeaponItem();
            crossbow = w != null && w.getItem() instanceof CrossbowItem;
        } else if (event.getSource().getDirectEntity() == p) {
            ItemStack w = p.getMainHandItem();
            melee = w.is(ItemTags.SWORDS) || w.is(ItemTags.AXES);
        }

        // Sinergia del Berserker: instakill (no a jefes ni jugadores), cooldown de 30 minutos
        if (p instanceof ServerPlayer sp && !(event.getEntity() instanceof Player)
                && !event.getEntity().getType().is(Tags.EntityTypes.BOSSES)) {
            double pct = ArtHelper.maxA(sp, ArtifactType.SINERGIA);
            CompoundTag t = sp.getPersistentData();
            long now = sp.level().getGameTime();
            if (pct > 0 && now >= t.getLong(SYN_READY) && sp.getRandom().nextDouble() * 100.0 < pct) {
                t.putLong(SYN_READY, now + SYNERGY_COOLDOWN);
                sp.displayClientMessage(Component.translatable("message." + Artefactos.MODID + ".instakill"), true);
                event.setAmount(1_000_000f);
                return;
            }
        }

        if (!crossbow && !melee) return; // el ARCO no recibe bonus de Pillagers ni de Berserker

        double mult = 1.0;
        if (crossbow) mult *= 1.0 + ArtHelper.sumA(p, ArtifactType.PILLAGERS) / 100.0;

        // Bandera del Berserker: solo activa tras completar "El Camino del Berserker"
        if (QuestManager.isDone(p, QuestId.BERSERKER)) {
            double ratio = p.getHealth() / p.getMaxHealth();
            double best = 0;
            for (ArtifactItem it : ArtHelper.equipped(p)) {
                if (it.type() == ArtifactType.BERSERKER && ratio <= it.b() / 100.0) best = Math.max(best, it.a());
            }
            if (best > 0) mult *= 1.0 + best / 100.0;
        }
        if (mult != 1.0) event.setAmount((float) (event.getAmount() * mult));
    }

    // ---------------- Criticos: probabilidad + dano ----------------
    @SubscribeEvent
    public static void onCrit(CriticalHitEvent event) {
        Player p = event.getEntity();
        boolean crit = event.isVanillaCritical();
        float mult = event.getDamageMultiplier();
        double chance = ArtHelper.sumA(p, ArtifactType.CRITICA);
        if (!crit && chance > 0 && p.getRandom().nextDouble() * 100.0 < chance) {
            crit = true;
            mult = 1.5f;
            event.setCriticalHit(true);
        }
        if (crit) {
            double extra = ArtHelper.sumA(p, ArtifactType.DANOCRITICO);
            if (extra > 0) mult += (float) (extra / 100.0);
            event.setDamageMultiplier(mult);
        }
    }

    // ---------------- Corona de los Caidos: mejores drops (solo con la mision completada) ----------------
    @SubscribeEvent
    public static void onMobDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof Player) return;
        if (!(event.getSource().getEntity() instanceof ServerPlayer p)) return;
        if (!QuestManager.isDone(p, QuestId.CORONA)) return;
        double pct = Math.min(100.0, ArtHelper.sumA(p, ArtifactType.CORONA));
        if (pct <= 0 || p.getRandom().nextDouble() * 100.0 >= pct) return;
        for (ItemEntity ie : event.getDrops()) {
            ItemStack s = ie.getItem();
            if (s.getCount() < s.getMaxStackSize()) ie.setItem(s.copyWithCount(s.getCount() + 1));
        }
    }

    // ---------------- Amatista de la Velocidad / Frasco de la Experiencia ----------------
    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        double pct = ArtHelper.sumA(event.getEntity(), ArtifactType.VELOCIDAD);
        if (pct > 0) event.setNewSpeed((float) (event.getNewSpeed() * (1.0 + pct / 100.0)));
    }

    @SubscribeEvent
    public static void onXpChange(PlayerXpEvent.XpChange event) {
        if (event.getAmount() <= 0) return;
        double pct = ArtHelper.sumA(event.getEntity(), ArtifactType.EXPERIENCIA);
        if (pct > 0) event.setAmount((int) Math.round(event.getAmount() * (1.0 + pct / 100.0)));
    }

    // ---------------- Bandera del Alba ----------------
    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        if (p.serverLevel().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) return;
        double pct = Math.min(100.0, ArtHelper.maxA(p, ArtifactType.ALBA));
        if (pct <= 0) return;
        int xp = (int) (p.totalExperience * pct / 100.0);
        if (xp > 0) KEPT_XP.put(p.getUUID(), xp);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.isEndConquered()) return;
        Integer xp = KEPT_XP.remove(event.getEntity().getUUID());
        if (xp != null && xp > 0) event.getEntity().giveExperiencePoints(xp);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        KEPT_XP.remove(event.getEntity().getUUID());
    }
}
