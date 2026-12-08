package com.xpenchanted;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.fml.common.Mod;

@Mod(XpEnchantedMod.MOD_ID)
public class XpEnchantedMod {
    public static final String MOD_ID = "xp_enchanted";

    /** Clave del encantamiento Educación (definido en data/xp_enchanted/enchantment/education.json). */
    public static final ResourceKey<Enchantment> EDUCATION = ResourceKey.create(
            Registries.ENCHANTMENT,
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "education")
    );

    public XpEnchantedMod() {
    }
}
