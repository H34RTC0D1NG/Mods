package com.espadasrpg.event;

import com.espadasrpg.ArtefactosBridge;
import com.espadasrpg.EspadasRpg;
import com.espadasrpg.item.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingUseTotemEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Habilidades de las armas.
 * Las duraciones de los buffs de tótem (20 s) son una suposición: el documento no las indica.
 */
public class CombatEvents {
    private static final long BUFF_TICKS = 20L * 20L;

    private static final ResourceLocation IRACUNDO = EspadasRpg.id("hacha_iracundo");
    private static final ResourceLocation HACHA_ORBE = EspadasRpg.id("hacha_orbe_totem");
    private static final ResourceLocation ESPADA_TOTEM = EspadasRpg.id("espada_totem_velocidad");
    private static final ResourceLocation ESPADA_ORBE_MOV = EspadasRpg.id("espada_orbe_movimiento");
    private static final ResourceLocation ESPADA_ORBE_ATK = EspadasRpg.id("espada_orbe_ataque");

    /** Hasta cuándo dura el buff de tótem de cada jugador (tick del juego). */
    private final Map<UUID, Long> axeOrbUntil = new HashMap<>();
    private final Map<UUID, Long> fallenTotemUntil = new HashMap<>();

    @SubscribeEvent
    public void onTotemUsed(LivingUseTotemEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        long now = player.level().getGameTime();
        ItemStack held = player.getMainHandItem();
        if (held.is(ModItems.HACHA_DEL_BERSERKER.get())) {
            axeOrbUntil.put(player.getUUID(), now + BUFF_TICKS);
        }
        if (held.is(ModItems.ESPADA_DE_LOS_CAIDOS.get())) {
            fallenTotemUntil.put(player.getUUID(), now + BUFF_TICKS);
        }
    }

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        long now = player.level().getGameTime();
        ItemStack held = player.getMainHandItem();
        boolean axe = held.is(ModItems.HACHA_DEL_BERSERKER.get());
        boolean sword = held.is(ModItems.ESPADA_DE_LOS_CAIDOS.get());
        float hp = player.getHealth() / player.getMaxHealth();

        // Hacha — activa: al 10% de vida o menos, estado Iracundo (+800% fuerza)
        setModifier(player, Attributes.ATTACK_DAMAGE, IRACUNDO, 8.0, axe && hp <= 0.10f);
        // Hacha — orbe: +120% ataque mientras dure el buff de tótem
        setModifier(player, Attributes.ATTACK_DAMAGE, HACHA_ORBE, 1.2,
                axe && now < axeOrbUntil.getOrDefault(player.getUUID(), 0L));

        // Espada — activa: +60% velocidad de ataque durante el buff de tótem
        setModifier(player, Attributes.ATTACK_SPEED, ESPADA_TOTEM, 0.6,
                sword && now < fallenTotemUntil.getOrDefault(player.getUUID(), 0L));
        // Espada — orbe: +80% velocidad y velocidad de ataque al 20% de vida o menos
        setModifier(player, Attributes.MOVEMENT_SPEED, ESPADA_ORBE_MOV, 0.8, sword && hp <= 0.20f);
        setModifier(player, Attributes.ATTACK_SPEED, ESPADA_ORBE_ATK, 0.8, sword && hp <= 0.20f);
    }

    @SubscribeEvent
    public void onDamage(LivingDamageEvent.Pre event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer attacker)) return;
        if (!event.getSource().is(DamageTypes.PLAYER_ATTACK)) return;

        ItemStack held = attacker.getMainHandItem();
        float damage = event.getNewDamage();

        if (held.is(ModItems.HACHA_DEL_BERSERKER.get())) {
            // Pasiva: con La Bandera del Berserker equipada, +10 de ataque base
            if (ArtefactosBridge.isEquipped(attacker, "la_bandera_del_berserker")) {
                damage += 10f;
            }
        }

        if (held.is(ModItems.ESPADA_DE_LOS_CAIDOS.get())) {
            // Pasiva: +10 de ataque solo con la Corona de los Caídos
            if (ArtefactosBridge.isEquipped(attacker, "corona_de_los_caidos")) {
                damage += 10f;
            }
            // Activa: durante el buff de tótem, crítico con 100% de probabilidad y +100% de daño
            if (attacker.level().getGameTime() < fallenTotemUntil.getOrDefault(attacker.getUUID(), 0L)) {
                damage *= 2f;
            }
        }

        event.setNewDamage(damage);
    }

    private static void setModifier(LivingEntity entity, Holder<Attribute> attribute,
                                    ResourceLocation id, double amount, boolean active) {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance == null) return;
        if (active) {
            if (!instance.hasModifier(id)) {
                instance.addTransientModifier(
                        new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        } else {
            instance.removeModifier(id);
        }
    }
}
