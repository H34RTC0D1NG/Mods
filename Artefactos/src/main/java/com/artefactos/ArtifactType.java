package com.artefactos;

/**
 * Los 24 artefactos y sus valores por rareza (indice = ArtifactTier.ordinal()).
 * "a" = valor principal, "b" = secundario. Edita los arrays para cambiar el balance.
 */
public enum ArtifactType {
    //            id               Normal Raro Esp. Epico Leg. Div. Inm.
    FORTUNA("fortuna", v(5, 10, 15, 20, 30, 40, 50), null),
    INMORTALIDAD("inmortalidad", v(10, 20, 30, 40, 50, 60, 70), null),      // segundos
    VELOCIDAD("velocidad", v(10, 20, 30, 40, 50, 60, 70), null),
    EXPERIENCIA("experiencia", v(20, 40, 60, 80, 100, 120, 140), null),
    PARKA("parka", v(5, 10, 15, 25, 40, 60, 80), null),
    YATAN("yatan", v(10, 20, 30, 40, 60, 80, 100), null),
    ERRANTE("errante", v(5, 10, 15, 20, 40, 60, 80), v(5, 10, 15, 20, 40, 60, 80)),
    ELOCUENCIA("elocuencia", v(10, 20, 30, 40, 60, 70, 80), null),
    PILLAGERS("pillagers", v(10, 20, 30, 40, 60, 80, 100), null),
    ALDEANOS("aldeanos", v(10, 20, 30, 40, 50, 60, 70), null),
    ALBA("alba", v(10, 20, 30, 40, 60, 75, 90), null),
    // --- Mision "El Camino del Berserker": inactivo hasta completarla ---
    BERSERKER("berserker", v(100, 150, 200, 250, 400, 600, 800),            // a = % bonus de ataque
            v(20, 20, 20, 20, 10, 10, 10)),                                 // b = umbral de vida (%)
    IGNIFUGA("ignifuga", v(5, 10, 20, 40, 60, 80, 100), v(20, 20, 20, 20, 20, 20, 20)),   // % prob / segundos
    INMUNIDAD("inmunidad", v(5, 10, 20, 40, 60, 80, 100), v(20, 20, 20, 20, 20, 20, 20)), // % prob / segundos
    SINERGIA("sinergia", v(1, 1.5, 2, 2.5, 3, 4, 5), null),                 // % instakill
    // --- Mision "Liberacion del Kaos": corrompida hasta completarla ---
    CORONA("corona", v(5, 15, 25, 35, 60, 80, 100), null),                  // % prob. de mejores drops
    COPA("copa", v(5, 10, 15, 20, 40, 60, 80), null),                       // % suerte (luck = %/10)
    CRITICA("critica", v(5, 10, 15, 20, 40, 60, 80), null),                 // % prob. de critico
    DANOCRITICO("danocritico", v(40, 50, 60, 100, 200, 300, 400), null),    // % dano critico extra
    TOMOSONICO("tomosonico", v(5, 10, 15, 20, 40, 60, 80), null),           // % menos dano del disparo sonico del Warden
    // --- Mision "El Camino de las Brujas": desactivado/Maldito hasta completarla ---
    OJOTABU("ojotabu", v(5, 15, 25, 40, 60, 80, 100), null),                // % prob. de anular efectos negativos
    TOMOHERRERO("tomoherrero", v(5, 10, 20, 30, 40, 60, 80), null),         // % de durabilidad ignorada
    // --- Mision "El Camino de la Bestia": desactivado/Corrompido hasta completarla ---
    TOMOBESTIA("tomobestia", v(10, 20, 30, 50, 100, 200, 300), null),       // veces el dano recibido (parry)
    // --- Mision "El Tomo del Berserker": desactivado hasta completarla ---
    TOMOBERSERKER("tomoberserker", v(50, 100, 150, 200, 400, 600, 800),     // % defensa en modo Iracundo
            v(20, 20, 20, 20, 10, 10, 10));                                 // umbral de vida del modo Iracundo (%)

    public final String id;
    private final double[] a;
    private final double[] b;

    ArtifactType(String id, double[] a, double[] b) { this.id = id; this.a = a; this.b = b; }

    private static double[] v(double... values) { return values; }

    public double a(ArtifactTier t) { return a[t.ordinal()]; }
    public double b(ArtifactTier t) { return b == null ? 0 : b[t.ordinal()]; }

    public Object[] tooltipArgs(ArtifactTier t) {
        if (this == BERSERKER) return new Object[]{fmt(b(t)), fmt(a(t))}; // umbral, bonus
        return b == null ? new Object[]{fmt(a(t))} : new Object[]{fmt(a(t)), fmt(b(t))};
    }

    private static String fmt(double d) {
        return d == Math.floor(d) ? String.valueOf((long) d) : String.valueOf(d);
    }
}
