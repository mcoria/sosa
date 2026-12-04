package net.chesstango.sosa.master.events;

import net.chesstango.sosa.master.lichess.RetryIn;

/**
 * @author Mauricio Coria
 */
public record LichessTooManyGamesPlayed(RetryIn retryIn) {
}
