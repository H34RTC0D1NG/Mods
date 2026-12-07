package com.artefactos;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.common.util.INBTSerializable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Progreso de misiones de un jugador (attachment, se conserva al morir). */
public class QuestData implements INBTSerializable<CompoundTag> {
    private static final int N = QuestId.values().length;
    public final boolean[] done = new boolean[N];
    public final long[] grace = new long[N];        // tick hasta el que un objeto "caido" tras morir no cuenta como perdido

    public boolean wardenKilled, brujasRaid, bestiaRaid, tomoFound;
    public int witches, pillagers;
    public final List<Long> mansions = new ArrayList<>();
    public final Map<Long, Integer> mansionBlocks = new HashMap<>();
    public final List<Long> villages = new ArrayList<>();
    public final List<Long> raidsCounted = new ArrayList<>();      // raidId * 8 + ordinal de la mision

    public boolean isDone(QuestId q) { return done[q.ordinal()]; }
    public void setDone(QuestId q) { done[q.ordinal()] = true; }
    public long grace(QuestId q) { return grace[q.ordinal()]; }
    public void setGrace(QuestId q, long t) { grace[q.ordinal()] = t; }

    public boolean hasProgress(QuestId q) {
        return switch (q) {
            case BERSERKER -> wardenKilled || !mansions.isEmpty() || !mansionBlocks.isEmpty();
            case CORONA -> !villages.isEmpty();
            case BRUJAS -> witches > 0 || brujasRaid;
            case BESTIA -> pillagers > 0 || bestiaRaid;
            case TOMO -> false;
        };
    }

    public void reset(QuestId q) {
        switch (q) {
            case BERSERKER -> { wardenKilled = false; mansions.clear(); mansionBlocks.clear(); }
            case CORONA -> villages.clear();
            case BRUJAS -> { witches = 0; brujasRaid = false; }
            case BESTIA -> { pillagers = 0; bestiaRaid = false; }
            case TOMO -> tomoFound = false;
        }
        raidsCounted.removeIf(v -> v % 8 == q.ordinal());
        setGrace(q, 0);
    }

    private static long[] arr(List<Long> l) { return l.stream().mapToLong(Long::longValue).toArray(); }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag t = new CompoundTag();
        int[] d = new int[N]; for (int i = 0; i < N; i++) d[i] = done[i] ? 1 : 0;
        t.putIntArray("done", d); t.putLongArray("grace", grace);
        t.putBoolean("warden", wardenKilled); t.putBoolean("bRaid", brujasRaid);
        t.putBoolean("tRaid", bestiaRaid); t.putBoolean("tome", tomoFound);
        t.putInt("witches", witches); t.putInt("pillagers", pillagers);
        t.putLongArray("mansions", arr(mansions)); t.putLongArray("villages", arr(villages));
        t.putLongArray("raids", arr(raidsCounted));
        long[] ids = new long[mansionBlocks.size()]; int[] counts = new int[mansionBlocks.size()]; int i = 0;
        for (var e : mansionBlocks.entrySet()) { ids[i] = e.getKey(); counts[i++] = e.getValue(); }
        t.putLongArray("mbIds", ids); t.putIntArray("mbCounts", counts);
        return t;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag t) {
        int[] d = t.getIntArray("done"); long[] g = t.getLongArray("grace");
        for (int i = 0; i < N; i++) { done[i] = i < d.length && d[i] == 1; grace[i] = i < g.length ? g[i] : 0; }
        wardenKilled = t.getBoolean("warden"); brujasRaid = t.getBoolean("bRaid");
        bestiaRaid = t.getBoolean("tRaid"); tomoFound = t.getBoolean("tome");
        witches = t.getInt("witches"); pillagers = t.getInt("pillagers");
        mansions.clear(); villages.clear(); raidsCounted.clear(); mansionBlocks.clear();
        for (long v : t.getLongArray("mansions")) mansions.add(v);
        for (long v : t.getLongArray("villages")) villages.add(v);
        for (long v : t.getLongArray("raids")) raidsCounted.add(v);
        long[] ids = t.getLongArray("mbIds"); int[] counts = t.getIntArray("mbCounts");
        for (int i = 0; i < ids.length && i < counts.length; i++) mansionBlocks.put(ids[i], counts[i]);
    }
}
