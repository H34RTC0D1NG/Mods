package com.custommusic.server;

import com.custommusic.network.ZonePayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Decide la zona del jugador (en el servidor, donde existen estructuras, biomas y entidades)
 * y avisa al cliente solo cuando cambia.
 */
public final class ZoneDetector {
    private ZoneDetector() {}

    private static final int CHECK_INTERVAL_TICKS = 20;
    private static final Map<UUID, String> LAST_ZONE = new HashMap<>();

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.tickCount % CHECK_INTERVAL_TICKS != 0) return;

        String zone = detect(player);
        if (!zone.equals(LAST_ZONE.get(player.getUUID()))) {
            LAST_ZONE.put(player.getUUID(), zone);
            PacketDistributor.sendToPlayer(player, new ZonePayload(zone));
        }
    }

    /** Prioridad: Warden > Boss > Dungeon > Pillager > Village > End_City > Air > Island > Cave > Sea > Night/Day. */
    public static String detect(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos pos = player.blockPosition();

        if (isNearWarden(player)) return "Warden";
        if (isNearBoss(player)) return "Boss";
        if (isInDungeon(level, pos)) return "Dungeon";
        if (isInStructure(level, pos, "minecraft", "pillager_outpost")) return "Pillager";
        if (isInVillage(level, pos)) return "Village";
        if (isInStructure(level, pos, "minecraft", "end_city")) return "End_City";
        if (player.isFallFlying() || player.getAbilities().flying) return "Air";
        if (isFloatingIsland(level, pos)) return "Island";
        if (isInCave(level, pos)) return "Cave";
        if (isAtSea(player, level, pos)) return "Sea";
        return isNight(level) ? "Night" : "Day";
    }

    /** Estructuras en las que está el jugador (aldeas, estaciones de pillagers, etc.). */
    private static List<ResourceLocation> structuresAt(ServerLevel level, BlockPos pos) {
        Registry<Structure> registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        List<ResourceLocation> keys = new ArrayList<>();
        for (Structure structure : level.structureManager().getAllStructuresAt(pos).keySet()) {
            ResourceLocation key = registry.getKey(structure);
            if (key != null) keys.add(key);
        }
        return keys;
    }

    private static boolean isInStructure(ServerLevel level, BlockPos pos, String namespace, String path) {
        for (ResourceLocation key : structuresAt(level, pos)) {
            if (key.getNamespace().equals(namespace) && key.getPath().equals(path)) return true;
        }
        return false;
    }

    /** Todas las aldeas vanilla empiezan por "village_" (plains, desert, savanna, snowy, taiga). */
    private static boolean isInVillage(ServerLevel level, BlockPos pos) {
        for (ResourceLocation key : structuresAt(level, pos)) {
            if (key.getNamespace().equals("minecraft") && key.getPath().startsWith("village_")) return true;
        }
        return false;
    }

    /** Un Warden a menos de 40 bloques. */
    private static boolean isNearWarden(ServerPlayer player) {
        AABB area = player.getBoundingBox().inflate(40.0);
        return !player.serverLevel().getEntitiesOfClass(LivingEntity.class, area,
                e -> e.isAlive() && e.getType() == EntityType.WARDEN).isEmpty();
    }

    /** Aproximación: hay un enemigo con 100 o más de vida a 40 bloques. */
    private static boolean isNearBoss(ServerPlayer player) {
        AABB area = player.getBoundingBox().inflate(40.0);
        return !player.serverLevel().getEntitiesOfClass(LivingEntity.class, area,
                e -> e instanceof Enemy && e.isAlive() && e.getMaxHealth() >= 100.0F).isEmpty();
    }

    /** Dentro de una estructura del mod Dungeon Crawl (namespace "dungeoncrawl"). */
    private static boolean isInDungeon(ServerLevel level, BlockPos pos) {
        for (ResourceLocation key : structuresAt(level, pos)) {
            if (key.getNamespace().equals("dungeoncrawl")) return true;
        }
        return false;
    }

    /**
     * Aproximación de isla flotante: estar parado sobre un suelo (a 4 bloques o menos de los pies),
     * a altura 90 o más, y que debajo de ese suelo haya al menos 30 bloques de aire seguidos.
     */
    private static boolean isFloatingIsland(ServerLevel level, BlockPos pos) {
        if (pos.getY() < 90) return false;
        int x = pos.getX();
        int z = pos.getZ();
        int minY = level.getMinBuildHeight();

        // 1) Suelo bajo los pies (la isla)
        int surface = Integer.MIN_VALUE;
        for (int y = pos.getY() - 1; y >= pos.getY() - 4; y--) {
            if (!level.getBlockState(new BlockPos(x, y, z)).isAir()) {
                surface = y;
                break;
            }
        }
        if (surface == Integer.MIN_VALUE) return false;

        // 2) Bajar por la masa de la isla hasta encontrar aire
        int limit = Math.max(minY, surface - 60);
        int y = surface;
        while (y > limit && !level.getBlockState(new BlockPos(x, y, z)).isAir()) {
            y--;
        }

        // 3) Debajo de la isla debe haber 30 bloques de aire seguidos
        int airBlocks = 0;
        for (; y > limit && airBlocks < 30; y--) {
            if (!level.getBlockState(new BlockPos(x, y, z)).isAir()) return false;
            airBlocks++;
        }
        return airBlocks >= 30;
    }

    /** Bajo tierra: sin ver el cielo y por debajo de la altura 60. */
    private static boolean isInCave(ServerLevel level, BlockPos pos) {
        return pos.getY() < 60 && !level.canSeeSky(pos);
    }

    /** En el océano, nadando o navegando en bote. */
    private static boolean isAtSea(ServerPlayer player, ServerLevel level, BlockPos pos) {
        boolean onWaterOrBoat = player.isInWater() || player.getVehicle() instanceof Boat;
        return onWaterOrBoat && level.getBiome(pos).is(BiomeTags.IS_OCEAN);
    }

    /** Noche vanilla: 13000 a 23000 ticks del ciclo de 24000. El resto es día. */
    private static boolean isNight(ServerLevel level) {
        long time = level.getDayTime() % 24000L;
        return time >= 13000L && time < 23000L;
    }
}
