package net.chesstango.sosa.master.events;

/**
 * @author Mauricio Coria
 */
public record LichessTooManyExpired(ExpirationType expirationType) {
    public enum ExpirationType {
        REQUESTS,
        GAMES
    }
}
