package et.tame.statusdock;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Map;
import org.junit.Test;

public class AppRulesTest {
    @Test
    public void ignoresMalformedRules() {
        Map<String, int[]> rules = AppRules.parse(
                "com.example.good|1|123456\n"
                        + "bad\n"
                        + "com.example.mode|7|123456\n"
                        + "com.example.color|2|16777216\n");

        assertEquals(1, rules.size());
        assertEquals(1, rules.get("com.example.good")[0]);
        assertEquals(123456, rules.get("com.example.good")[1]);
    }

    @Test
    public void serializeAndParsePreservesAutoAndFixedRules() {
        Map<String, int[]> original = AppRules.parse(
                "com.example.fixed|1|2316169\ncom.example.auto|2|0");
        Map<String, int[]> restored = AppRules.parse(AppRules.serialize(original));

        assertTrue(restored.containsKey("com.example.fixed"));
        assertEquals(1, restored.get("com.example.fixed")[0]);
        assertEquals(2316169, restored.get("com.example.fixed")[1]);
        assertTrue(restored.containsKey("com.example.auto"));
        assertEquals(2, restored.get("com.example.auto")[0]);
    }
}
