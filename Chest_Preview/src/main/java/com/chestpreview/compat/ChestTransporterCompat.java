package com.chestpreview.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Method;
import java.util.List;

/**
 * Lee el contenido de un cofre transportado por Chest Transporter (chesttransporter 2.8.8, 1.21.1).
 *
 * El ítem transportador guarda el bloque en el componente "chesttransporter:contenido",
 * un record ContenidoCofre(ResourceLocation bloque, CompoundTag datos). "datos" es el NBT
 * del BlockEntity, que tiene la lista "Items" con los slots del cofre.
 *
 * Se accede por reflexión para no depender del jar de Chest Transporter al compilar.
 */
public final class ChestTransporterCompat {
    private static final ResourceLocation CONTENIDO_ID =
            ResourceLocation.fromNamespaceAndPath("chesttransporter", "contenido");
    private static final int SLOTS = 27; // cofre, barril y cofre trampa

    private ChestTransporterCompat() {}

    /** Ítems del cofre transportado, o null si este ítem no tiene un cofre dentro. */
    public static List<ItemStack> contentsOf(ItemStack stack) {
        CompoundTag datos = datosOf(stack);
        if (datos == null || !datos.contains("Items")) return null;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return null;

        int size = slotsFor(datos);
        NonNullList<ItemStack> items = NonNullList.withSize(size, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(datos, items, mc.level.registryAccess());
        return items;
    }

    /** 27 por defecto; los cofres de Iron Chests son más grandes, así que se usa el slot más alto guardado. */
    private static int slotsFor(CompoundTag datos) {
        int max = -1;
        ListTag list = datos.getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            max = Math.max(max, list.getCompound(i).getByte("Slot") & 0xFF);
        }
        int needed = ((max + 1 + 8) / 9) * 9;
        return Math.max(SLOTS, needed);
    }

    private static CompoundTag datosOf(ItemStack stack) {
        DataComponentType<?> type = BuiltInRegistries.DATA_COMPONENT_TYPE.getOptional(CONTENIDO_ID).orElse(null);
        if (type == null) return null;
        Object value = stack.get(type);
        if (value == null) return null;
        try {
            Method m = value.getClass().getMethod("datos");
            return (CompoundTag) m.invoke(value);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }
}
