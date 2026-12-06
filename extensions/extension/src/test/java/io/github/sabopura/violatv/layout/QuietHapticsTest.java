package io.github.sabopura.violatv.layout;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** Off leaves every vibration to Twitch; on skips each ticked kind, a notice told from a tap by Expo's table. */
public class QuietHapticsTest {
    private static final Object SUCCESS = Arrays.asList(0L, 40L, 100L, 40L);
    private static final Object LIGHT = Arrays.asList(0L, 50L);
    private static final Map<String, Object> NOTICES = new LinkedHashMap<>();

    static {
        NOTICES.put("success", SUCCESS);
        NOTICES.put("error", Arrays.asList(0L, 60L));
    }

    @Before
    @After
    public void reset() {
        Switches.reset();
    }

    @Test
    public void offLeavesEveryVibrationToTwitch() {
        assertFalse(Features.DEFAULT_ON[Features.INTERFACE_QUIET_HAPTICS]);
        assertFalse(QuietHaptics.expo(LIGHT));
        assertFalse(QuietHaptics.vibration());
    }

    @Test
    public void onSkipsTapsAndNoticesByTheirChecks() {
        Switches.set(Features.INTERFACE_QUIET_HAPTICS, true);
        // The bridge reads no table here, so every pattern counts as a tap's.
        assertTrue(QuietHaptics.expo(SUCCESS));
        assertTrue(QuietHaptics.vibration());
        assertTrue(QuietHaptics.skips(SUCCESS, NOTICES));
        assertTrue(QuietHaptics.skips(LIGHT, NOTICES));

        Switches.tick(Features.CHECK_INTERFACE_QUIET_HAPTICS_NOTICES, false);
        assertFalse(QuietHaptics.skips(SUCCESS, NOTICES));
        assertTrue(QuietHaptics.skips(LIGHT, NOTICES));
        assertTrue(QuietHaptics.skips(null, NOTICES));

        Switches.tick(Features.CHECK_INTERFACE_QUIET_HAPTICS_NOTICES, true);
        Switches.tick(Features.CHECK_INTERFACE_QUIET_HAPTICS_TAPS, false);
        assertTrue(QuietHaptics.skips(SUCCESS, NOTICES));
        assertFalse(QuietHaptics.skips(LIGHT, NOTICES));
        assertFalse(QuietHaptics.skips(LIGHT, null));
        assertFalse(QuietHaptics.expo(LIGHT));
        assertFalse(QuietHaptics.vibration());
    }

    @Test
    public void aFailureLeavesEveryVibrationToTwitch() throws ReflectiveOperationException {
        Switches.set(Features.INTERFACE_QUIET_HAPTICS, true);
        Field checked = io.github.sabopura.violatv.core.Settings.class.getDeclaredField("checked");
        checked.setAccessible(true);
        checked.set(null, new boolean[0]);
        assertFalse(QuietHaptics.expo(LIGHT));
        assertTrue(Guard.failed(Features.INTERFACE_QUIET_HAPTICS));
        Switches.reset();
        Switches.set(Features.INTERFACE_QUIET_HAPTICS, true);
        checked.set(null, new boolean[0]);
        assertFalse(QuietHaptics.vibration());
        assertTrue(Guard.failed(Features.INTERFACE_QUIET_HAPTICS));
        assertFalse(QuietHaptics.expo(LIGHT));
    }
}
