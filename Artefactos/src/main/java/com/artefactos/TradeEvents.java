package com.artefactos;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Llave de la Elocuencia (descuento) y Bandera Gracia de los Aldeanos (ofertas raras). */
@EventBusSubscriber(modid = Artefactos.MODID)
public class TradeEvents {
    private record Applied(MerchantOffer offer, int amount) { }

    private static final Map<UUID, List<Applied>> APPLIED = new ConcurrentHashMap<>();
    private static final String ROLLED_KEY = Artefactos.MODID + "_rolled_level";

    // ---------- Descuento: se aplica al abrir el menu (antes de enviar las ofertas) y se revierte al cerrar ----------
    @SubscribeEvent
    public static void onMenuOpen(PlayerContainerEvent.Open event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        if (!(event.getContainer() instanceof MerchantMenu menu)) return;
        double pct = Math.min(90.0, ArtHelper.sumA(p, ArtifactType.ELOCUENCIA));
        if (pct <= 0 || APPLIED.containsKey(p.getUUID())) return;
        MerchantOffers offers = menu.getOffers();
        List<Applied> done = new ArrayList<>();
        for (MerchantOffer offer : offers) {
            int base = offer.getBaseCostA().getCount();
            int reduction = (int) Math.round(base * pct / 100.0);
            if (reduction > 0) {
                offer.addToSpecialPriceDiff(-reduction);
                done.add(new Applied(offer, reduction));
            }
        }
        APPLIED.put(p.getUUID(), done);
    }

    @SubscribeEvent
    public static void onMenuClose(PlayerContainerEvent.Close event) {
        if (!(event.getContainer() instanceof MerchantMenu)) return;
        revert(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        revert(event.getEntity().getUUID());
    }

    private static void revert(UUID id) {
        List<Applied> done = APPLIED.remove(id);
        if (done == null) return;
        for (Applied a : done) a.offer().addToSpecialPriceDiff(a.amount());
    }

    // ---------- Aldeanos: 1 tirada por nivel de aldeano; si sale, se anade una oferta rara ----------
    @SubscribeEvent
    public static void onInteractVillager(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        if (!(event.getTarget() instanceof Villager v) || v.isBaby()) return;
        double pct = Math.min(100.0, ArtHelper.sumA(p, ArtifactType.ALDEANOS));
        if (pct <= 0) return;
        int level = v.getVillagerData().getLevel();
        var data = v.getPersistentData();
        if (data.getInt(ROLLED_KEY) >= level) return;
        data.putInt(ROLLED_KEY, level);
        MerchantOffers offers = v.getOffers();
        if (offers.isEmpty()) return;
        if (p.getRandom().nextDouble() * 100.0 >= pct) return;

        List<Holder.Reference<Enchantment>> all = p.level().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT).listElements().toList();
        if (all.isEmpty()) return;
        Holder.Reference<Enchantment> ench = all.get(p.getRandom().nextInt(all.size()));
        var book = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(ench, ench.value().getMaxLevel()));
        int price = 24 + p.getRandom().nextInt(25);
        offers.add(new MerchantOffer(new ItemCost(Items.EMERALD, price), Optional.of(new ItemCost(Items.BOOK)),
                book, 1, 15, 0.2F));
        p.displayClientMessage(Component.translatable("message." + Artefactos.MODID + ".rare_offer"), true);
    }

    // ---------- Comerciante ambulante: 40% de ofrecer el Primer Tomo (una tirada por jugador y comerciante) ----------
    private static final String TOME_KEY = Artefactos.MODID + "_tome_rolled";

    @SubscribeEvent
    public static void onInteractTrader(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        if (!(event.getEntity() instanceof ServerPlayer p) || !(event.getTarget() instanceof WanderingTrader trader)) return;
        if (!QuestManager.isDone(p, QuestId.BERSERKER)) return;          // se desbloquea al completar El Camino del Berserker
        CompoundTag data = trader.getPersistentData();
        ListTag rolled = data.getList(TOME_KEY, Tag.TAG_STRING);
        String id = p.getUUID().toString();
        for (Tag t : rolled) if (t.getAsString().equals(id)) return;
        rolled.add(StringTag.valueOf(id));
        data.put(TOME_KEY, rolled);
        if (p.getRandom().nextDouble() >= 0.40) return;
        MerchantOffers offers = trader.getOffers();
        for (MerchantOffer o : offers) if (o.getResult().is(ModItems.PRIMER_TOMO.get())) return;
        offers.add(new MerchantOffer(new ItemCost(Items.EMERALD, 30), new ItemStack(ModItems.PRIMER_TOMO.get()), 1, 20, 0.05F));
    }
}
