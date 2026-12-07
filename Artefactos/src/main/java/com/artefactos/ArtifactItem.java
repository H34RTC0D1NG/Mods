package com.artefactos;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.Optional;

public class ArtifactItem extends Item implements ICurioItem {
    private final ArtifactType type;
    private final ArtifactTier tier;

    public ArtifactItem(ArtifactType type, ArtifactTier tier, Properties props) {
        super(props);
        this.type = type;
        this.tier = tier;
    }

    public ArtifactType type() { return type; }
    public ArtifactTier tier() { return tier; }
    public double a() { return type.a(tier); }
    public double b() { return type.b(tier); }

    @Override
    public Component getName(ItemStack stack) {
        MutableComponent name = Component.translatable("artifact." + Artefactos.MODID + "." + type.id);
        QuestId quest = QuestId.forType(type);
        if (quest != null && !ClientQuestState.done(quest)) {
            if (type == ArtifactType.CORONA || type == ArtifactType.TOMOBESTIA) {
                name.append(Component.literal(" ")).append(Component.translatable("gui." + Artefactos.MODID + ".corrupted"));
            } else if (type == ArtifactType.OJOTABU) {
                name.append(Component.literal(" ")).append(Component.translatable("gui." + Artefactos.MODID + ".cursed"));
            }
        }
        return name.append(Component.literal(" ")).append(tier.displayName())
                .withStyle(Style.EMPTY.withColor(tier.color));
    }

    /** Brilla con rareza Divino+ o cuando su mision (Berserker / Corona) esta completada. */
    @Override
    public boolean isFoil(ItemStack stack) {
        QuestId q = QuestId.forType(type);
        return tier.ordinal() >= ArtifactTier.DIVINO.ordinal() || (q != null && ClientQuestState.done(q));
    }

    /** El contenido del tooltip lo dibuja ArtifactClientTooltip (solo cliente). */
    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        return Optional.of(new ArtifactTooltip(type, tier, this));
    }

    /** Buffs por atributos, activos solo mientras esta equipado. */
    @Override
    public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(
            SlotContext slot, ResourceLocation id, ItemStack stack) {
        Multimap<Holder<Attribute>, AttributeModifier> m = HashMultimap.create();
        double a = a(), b = b();
        switch (type) {
            case PARKA -> m.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(id, a, Operation.ADD_VALUE));
            case COPA -> m.put(Attributes.LUCK, new AttributeModifier(id, a / 10.0, Operation.ADD_VALUE)); // % -> puntos de suerte
            case YATAN -> m.put(Attributes.ARMOR, new AttributeModifier(id, a, Operation.ADD_VALUE));
            case ERRANTE -> {
                m.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(id, a / 100.0, Operation.ADD_MULTIPLIED_TOTAL));
                m.put(Attributes.ATTACK_SPEED, new AttributeModifier(id, b / 100.0, Operation.ADD_MULTIPLIED_TOTAL));
            }
            default -> { }
        }
        return m;
    }

    // ---------------- Tomo del Berserker: modo Iracundo (defensa extra con poca vida) ----------------
    private ResourceLocation rageId(SlotContext ctx) {
        return ResourceLocation.fromNamespaceAndPath(Artefactos.MODID, "iracundo_" + ctx.identifier() + "_" + ctx.index());
    }

    @Override
    public void curioTick(SlotContext ctx, ItemStack stack) {
        if (type != ArtifactType.TOMOBERSERKER) return;
        LivingEntity e = ctx.entity();
        if (e.level().isClientSide) return;
        AttributeInstance inst = e.getAttribute(Attributes.ARMOR);
        if (inst == null) return;
        ResourceLocation id = rageId(ctx);
        boolean enraged = e instanceof Player p && QuestManager.isDone(p, QuestId.TOMO)
                && e.getHealth() / e.getMaxHealth() <= b() / 100.0;
        boolean has = inst.getModifier(id) != null;
        if (enraged) {
            if (!has) inst.addTransientModifier(new AttributeModifier(id, a() / 100.0, Operation.ADD_MULTIPLIED_TOTAL));
        } else if (has) {
            inst.removeModifier(id);
        }
    }

    @Override
    public void onUnequip(SlotContext ctx, ItemStack newStack, ItemStack stack) {
        if (type != ArtifactType.TOMOBERSERKER) return;
        AttributeInstance inst = ctx.entity().getAttribute(Attributes.ARMOR);
        if (inst != null) inst.removeModifier(rageId(ctx));
    }
}
