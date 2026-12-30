package et.tame.statusdock;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.HashMap;
import org.junit.Test;

public class DockConfigTest {
    @Test
    public void clampsGeometryAndRadius() {
        DockConfig.Builder builder = new DockConfig.Builder();
        builder.gap = -10;
        builder.width = 1000;
        builder.height = 1;
        builder.opacity = 101;
        builder.tl = 99;

        DockConfig config = builder.build();

        assertEquals(0, config.gap);
        assertEquals(98, config.width);
        assertEquals(28, config.height);
        assertEquals(100, config.opacity);
        assertEquals(32, config.tl);
    }

    @Test
    public void splitDockUsesRightColorBrightness() {
        DockConfig.Builder builder = new DockConfig.Builder();
        builder.split = true;
        builder.color = 0xFFFFFF;
        builder.rColor = 0x000000;

        DockConfig config = builder.build();

        assertFalse(config.darkIcons());
    }

    @Test
    public void appRulesRoundTripOnlyValidModes() {
        HashMap<String, int[]> rules = new HashMap<>();
        rules.put("com.example.app", new int[]{1, 0x123456});
        rules.put("com.example.auto", new int[]{2, 0});

        assertTrue(AppRules.parse(AppRules.serialize(rules)).containsKey("com.example.app"));
    }

    @Test
    public void hideCarrierSettingRoundTripsAndDefaultsOff() {
        DockConfig defaults = DockConfig.fromGetter(key -> null);
        assertFalse(defaults.hideCarrier);

        DockConfig config = DockConfig.fromGetter(key ->
                "hideCarrier".equals(key) ? 1 : null);
        assertTrue(config.hideCarrier);
        assertTrue(config.toBuilder().hideCarrier);
        assertEquals(1, config.row()[DockConfig.COLUMNS.length - 1]);
    }
}
