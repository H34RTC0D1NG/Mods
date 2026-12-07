package com.artefactos;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Efectos de los tomos: Sonico, Ojo del Tabu, Herrero y Bestia. (El Tomo del Berserker va en ArtifactItem.) */
@EventBusSubscriber(modid = Artefactos.MODID)
public class TomoEvents {
    private static final int PARRY_WINDOW = 10;       // ticks tras el bloqueo para soltar el escudo
    private static final int PARRY_COOLDOWN = 100;    // 5 s de recarga del escudo si el parry funciono

    // ---------------- Tomo Sonico ----------------
    @SubscribeEvent
    public static void onSonicBoom(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player p) || p.level().isClientSide) return;
        if (!event.getSource().is(DamageTypes.SONIC_BOOM)) return;
        double pct = Math.min(100.0, ArtHelper.sumA(p, ArtifactType.TOMOSONICO));
        if (pct > 0) event.setAmount((float) (event.getAmount() * (1.0 - pct / 100.0)));
    }

    // ---------------- Ojo del Tabu: anula efectos negativos (solo con "El Camino de las Brujas" completa) ----------------
    private static final Map<UUID, List<Holder<MobEffect>>> PENDING = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onHarmfulEffect(MobEffectEvent.Added event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        Holder<MobEffect> eff = event.getEffectInstance().getEffect();
        if (eff.value().getCategory() != MobEffectCategory.HARMFUL) return;
        if (!QuestManager.isDone(p, QuestId.BRUJAS)) return;
        double pct = Math.min(100.0, ArtHelper.maxA(p, ArtifactType.OJOTABU));
        if (pct > 0 && p.getRandom().nextDouble() * 100.0 < pct) {
            PENDING.computeIfAbsent(p.getUUID(), k -> new ArrayList<>()).add(eff);   // se quita en el siguiente tick
        }
    }

    // ---------------- Tomo de la Bestia: parry con escudo ----------------
    private record Parry(long tick, float damage, UUID attacker, Item shield) { }
    private static final Map<UUID, Parry> PARRIES = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onShieldBlock(LivingShieldBlockEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        if (!QuestManager.isDone(p, QuestId.BESTIA) || ArtHelper.sumA(p, ArtifactType.TOMOBESTIA) <= 0) return;
        Entity attacker = event.getDamageSource().getEntity();
        if (!(attacker instanceof LivingEntity)) return;
        PARRIES.put(p.getUUID(), new Parry(p.level().getGameTime(), event.getBlockedDamage(),
                attacker.getUUID(), p.getUseItem().getItem()));
    }

    // ---------------- Tomo del Herrero: ignorar durabilidad ----------------
    private record Snap(ItemStack stack, int damage) { }
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND,
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final Map<UUID, Snap[]> SNAPS = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        UUID id = p.getUUID();
        long now = p.level().getGameTime();

        // Ojo del Tabu: retirar efectos marcados
        List<Holder<MobEffect>> pending = PENDING.remove(id);
        if (pending != null) for (Holder<MobEffect> h : pending) p.removeEffect(h);

        // Tomo de la Bestia: ventana de parry
        Parry pr = PARRIES.get(id);
        if (pr != null) {
            if (now - pr.tick() > PARRY_WINDOW) {
                PARRIES.remove(id);
            } else if (now > pr.tick() && !p.isBlocking()) {      // solto el boton de proteger
                PARRIES.remove(id);
                Entity att = ((ServerLevel) p.level()).getEntity(pr.attacker());
                double mult = ArtHelper.maxA(p, ArtifactType.TOMOBESTIA);
                if (att instanceof LivingEntity le && le.isAlive() && mult > 0) {
                    le.hurt(p.damageSources().playerAttack(p), (float) (pr.damage() * mult));
                    p.getCooldowns().addCooldown(pr.shield(), PARRY_COOLDOWN);   // recarga solo si funciono
                }
            }
        }

        // Tomo del Herrero: devolver durabilidad perdida con probabilidad X% por punto
        double pct = Math.min(100.0, ArtHelper.sumA(p, ArtifactType.TOMOHERRERO));
        if (pct <= 0) { SNAPS.remove(id); return; }
        Snap[] arr = SNAPS.computeIfAbsent(id, k -> new Snap[SLOTS.length]);
        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack s = p.getItemBySlot(SLOTS[i]);
            if (s.isEmpty() || !s.isDamageableItem()) { arr[i] = null; continue; }
            int dmg = s.getDamageValue();
            Snap old = arr[i];
            if (old != null && old.stack() == s && dmg > old.damage()) {
                int restore = 0;
                for (int k = 0; k < dmg - old.damage(); k++) if (p.getRandom().nextDouble() * 100.0 < pct) restore++;
                if (restore > 0) { dmg -= restore; s.setDamageValue(dmg); }
            }
            arr[i] = new Snap(s, dmg);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID id = event.getEntity().getUUID();
        PENDING.remove(id); PARRIES.remove(id); SNAPS.remove(id);
    }
}
