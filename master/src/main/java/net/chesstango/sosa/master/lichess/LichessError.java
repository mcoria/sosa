package net.chesstango.sosa.master.lichess;

/**
 * @author Mauricio Coria
 */
public sealed interface LichessError permits LichessError.RateLimited, LichessError.RawError {
    record RateLimited(RetryIn retryIn) implements LichessError {
    }

    record RawError(String message) implements LichessError {
    }
}