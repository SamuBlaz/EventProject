package com.EventProject.Entity;

/**
 * Enum con los deportes disponibles y el máximo de jugadores por tipo.
 */
public enum ESport {
    FUTBOL(14),
    PADEL(4),
    BALONCESTO(10),
    FUTBOL_SALA(10),
    TENIS(4),
    GIMNASIO(5);

    private final int maxPlayers;

    ESport(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }
}
