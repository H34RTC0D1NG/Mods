package com.artefactos;

/** Estado de misiones del jugador local (lo rellenan los paquetes del servidor). */
public class ClientQuestState {
    public static volatile int flags = 0, mansions = 0, villages = 0, witches = 0, pillagers = 0;
    public static volatile int completeQuest = -1;
    public static volatile long completeStartMs = 0;

    public static boolean done(QuestId q) { return (flags >> q.ordinal() & 1) != 0; }
    public static boolean active(QuestId q) { return (flags >> (5 + q.ordinal()) & 1) != 0; }
    public static boolean warden() { return (flags >> 10 & 1) != 0; }
    public static boolean brujasRaid() { return (flags >> 11 & 1) != 0; }
    public static boolean bestiaRaid() { return (flags >> 12 & 1) != 0; }
    public static boolean tomoFound() { return (flags >> 13 & 1) != 0; }
}
