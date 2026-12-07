package com.espadasrpg.item;

import com.espadasrpg.EspadasRpg;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/**
 * Convierte los valores del documento (DMG, SPD, alcance) en modificadores de atributo.
 * El jugador tiene 1 de daño base, 4 de velocidad de ataque base y 3 de alcance base,
 * así que se restan esos valores para que el total mostrado coincida con el documento.
 */
public final class WeaponStats {
    private WeaponStats() {}

    public static ItemAttributeModifiers create(float damage, float attackSpeed, float reach) {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(EspadasRpg.id("base_damage"), damage - 1.0, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED,
                        new AttributeModifier(EspadasRpg.id("base_speed"), attackSpeed - 4.0, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ENTITY_INTERACTION_RANGE,
                        new AttributeModifier(EspadasRpg.id("reach"), reach - 3.0, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .build()
                .withTooltip(false);
    }
}
