package com.leon.parser.util;

import com.leon.parser.dto.model.League;
import com.leon.parser.dto.util.JsonMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class JsonMapperTest {

    @Test
    void shouldParseValidJson() {
        String json = "{ \"name\": \"Test League\", \"weight\": 1000 }";
        League league = JsonMapper.parse(json, League.class);

        Assertions.assertNotNull(league);
        Assertions.assertEquals("Test League", league.getName());
        Assertions.assertEquals(1000, league.getWeight());
    }

    @Test
    void shouldReturnNullOnInvalidJson() {
        String invalidJson = "Not a JSON";

        Assertions.assertThrows(RuntimeException.class, () -> {
            JsonMapper.parse(invalidJson, League.class);
        });
    }
}
