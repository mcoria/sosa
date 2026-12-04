package net.chesstango.sosa.master.lichess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Mauricio Coria
 */
public class LichessErrorParserTest {
    LichessErrorParser lichessErrorParser;

    @BeforeEach
    void setUp() {
        lichessErrorParser = new LichessErrorParser();
    }

    @Test
    void parseTooManyGamesTest() {
        LichessError result = lichessErrorParser.parse("""
                {
                 "error": "You played 100 games against other bots today, please wait before challenging another bot.",
                 "ratelimit":{
                    "key":"bot.vsBot.day",
                    "seconds":27594
                 }
                }
                """);

        LichessError.RateLimited rateLimited = assertInstanceOf(LichessError.RateLimited.class, result);
        assertEquals(27594L, rateLimited.retryIn().seconds());
    }


    @Test
    void parseAnyTest() {
        LichessError result = lichessErrorParser.parse("bla");

        assertEquals(new LichessError.RawError("bla"), result);
    }

    @Test
    void parseOtherRateLimitTest() {
        String payload = "{\"ratelimit\":{\"key\":\"other\",\"seconds\":10}}";
        assertEquals(new LichessError.RawError(payload), lichessErrorParser.parse(payload));
    }

    @Test
    void parseJsonWithoutRateLimitTest() {
        String payload = "{\"error\":\"Too many requests\"}";
        assertEquals(new LichessError.RawError(payload), lichessErrorParser.parse(payload));
    }
}
