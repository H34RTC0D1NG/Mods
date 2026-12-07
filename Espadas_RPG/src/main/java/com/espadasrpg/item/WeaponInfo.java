package com.espadasrpg.item;

import java.util.List;

/** Datos mostrados en el tooltip (HUD) de un arma. */
public record WeaponInfo(
        String rarity,
        int rarityColor,
        int stars,
        List<String> description,
        float damage,
        float speed,
        float reach,
        int durability,
        String activeName,
        String activeMode,
        List<String> activeEffects,
        String passiveName,
        List<String> passiveEffects,
        String orbName,
        int orbColor,
        List<String> orbEffects,
        List<String> missions,
        String achievement) {}
