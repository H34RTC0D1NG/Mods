package com.espadasrpg;

import net.minecraft.world.entity.player.Player;

/**
 * Puente hacia el mod Artefactos.
 * TODO: implementar con la API real de Artefactos (comprobar si el jugador tiene
 * equipado un artefacto por su id). Mientras tanto siempre devuelve false,
 * así que las pasivas que dependen de artefactos no se activan.
 */
public final class ArtefactosBridge {
    private ArtefactosBridge() {}

    public static boolean isEquipped(Player player, String artifactId) {
        return false;
    }
}
