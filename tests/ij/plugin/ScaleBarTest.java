package ij.plugin;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import ij.Prefs;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for the settings "Scale Bar..." uses when it is run from a macro
 * (imagej/ImageJ#283).
 */
public class ScaleBarTest {

	private static final String[] PREFS = {
		ScaleBar.PREF_OVERLAY, ScaleBar.PREF_BOLD, ScaleBar.PREF_FONT_SIZE,
		ScaleBar.PREF_THICKNESS, ScaleBar.PREF_MACRO_PERSISTENT
	};

	@Before
	public void setUp() {
		clearPrefs();
		ScaleBar.resetPersistedConfiguration();
	}

	@After
	public void tearDown() {
		clearPrefs();
		ScaleBar.resetPersistedConfiguration();
	}

	private static void clearPrefs() {
		for (String key : PREFS)
			Prefs.set(key, (String)null);
	}

	// ----- built-in values (no preferences set) -----

	@Test
	public void testMenuDefaultsUseOverlayAndBold() {
		ScaleBar.ScaleBarConfiguration config = new ScaleBar.ScaleBarConfiguration();
		assertTrue(config.useOverlay);
		assertTrue(config.boldText);
		assertEquals(14, config.fontSize);
		assertEquals(4, config.barThicknessInPixels);
	}

	@Test
	public void testMacroDefaultsTurnOffOverlayAndBold() {
		ScaleBar.ScaleBarConfiguration config = ScaleBar.macroConfiguration();
		assertFalse(config.useOverlay);
		assertFalse(config.boldText);
		assertEquals(14, config.fontSize);
		assertEquals(4, config.barThicknessInPixels);
	}

	@Test
	public void testMacroDefaultsKeepOtherBuiltInValues() {
		ScaleBar.ScaleBarConfiguration config = ScaleBar.macroConfiguration();
		assertTrue(config.showHorizontal);
		assertFalse(config.showVertical);
		assertEquals("Lower Right", config.location);
		assertEquals("White", config.color);
		assertEquals("None", config.bcolor);
		assertFalse(config.hideText);
		assertFalse(config.serifFont);
		assertFalse(config.labelAll);
	}

	// ----- scalebar.* preferences -----

	@Test
	public void testOverlayPreferenceIsUsed() {
		Prefs.set(ScaleBar.PREF_OVERLAY, true);
		assertTrue(ScaleBar.macroConfiguration().useOverlay);
	}

	@Test
	public void testBoldPreferenceIsUsed() {
		Prefs.set(ScaleBar.PREF_BOLD, true);
		assertTrue(ScaleBar.macroConfiguration().boldText);
	}

	@Test
	public void testFalsePreferencesKeepOverlayAndBoldOff() {
		Prefs.set(ScaleBar.PREF_OVERLAY, false);
		Prefs.set(ScaleBar.PREF_BOLD, false);
		ScaleBar.ScaleBarConfiguration config = ScaleBar.macroConfiguration();
		assertFalse(config.useOverlay);
		assertFalse(config.boldText);
	}

	@Test
	public void testFontSizePreferenceIsUsed() {
		Prefs.set(ScaleBar.PREF_FONT_SIZE, 20);
		assertEquals(20, ScaleBar.macroConfiguration().fontSize);
	}

	@Test
	public void testThicknessPreferenceIsUsed() {
		Prefs.set(ScaleBar.PREF_THICKNESS, 8);
		assertEquals(8, ScaleBar.macroConfiguration().barThicknessInPixels);
	}

	@Test
	public void testUnusableNumbersFallBackToBuiltInValues() {
		String[] bad = {"abc", "0", "-3", "2.5", ""};
		for (String value : bad) {
			Prefs.set(ScaleBar.PREF_FONT_SIZE, value);
			Prefs.set(ScaleBar.PREF_THICKNESS, value);
			ScaleBar.ScaleBarConfiguration config = ScaleBar.macroConfiguration();
			assertEquals("font size for '"+value+"'", 14, config.fontSize);
			assertEquals("thickness for '"+value+"'", 4, config.barThicknessInPixels);
		}
	}

	@Test
	public void testPreferencesDoNotChangeMenuDefaults() {
		Prefs.set(ScaleBar.PREF_OVERLAY, false);
		Prefs.set(ScaleBar.PREF_BOLD, false);
		Prefs.set(ScaleBar.PREF_FONT_SIZE, 20);
		ScaleBar.ScaleBarConfiguration config = new ScaleBar.ScaleBarConfiguration();
		assertTrue(config.useOverlay);
		assertTrue(config.boldText);
		assertEquals(14, config.fontSize);
	}

	// ----- scalebar.macroPersistent -----

	private static ScaleBar.ScaleBarConfiguration chosenInDialog() {
		ScaleBar.ScaleBarConfiguration chosen = new ScaleBar.ScaleBarConfiguration();
		chosen.fontSize = 30;
		chosen.color = "Red";
		chosen.useOverlay = true;
		chosen.boldText = false;
		return chosen;
	}

	@Test
	public void testWithoutMacroPersistentLastValuesAreIgnored() {
		ScaleBar.persistConfiguration(chosenInDialog());
		ScaleBar.ScaleBarConfiguration config = ScaleBar.macroStartConfiguration();
		assertEquals(14, config.fontSize);
		assertEquals("White", config.color);
		assertFalse(config.useOverlay);
	}

	@Test
	public void testMacroPersistentReusesLastValues() {
		Prefs.set(ScaleBar.PREF_MACRO_PERSISTENT, true);
		ScaleBar.persistConfiguration(chosenInDialog());
		ScaleBar.ScaleBarConfiguration config = ScaleBar.macroStartConfiguration();
		assertEquals(30, config.fontSize);
		assertEquals("Red", config.color);
		assertTrue(config.useOverlay);
		assertFalse(config.boldText);
	}

	@Test
	public void testMacroPersistentWithNothingChosenUsesPreferences() {
		Prefs.set(ScaleBar.PREF_MACRO_PERSISTENT, true);
		Prefs.set(ScaleBar.PREF_OVERLAY, true);
		ScaleBar.ScaleBarConfiguration config = ScaleBar.macroStartConfiguration();
		assertTrue(config.useOverlay);
		assertFalse(config.boldText);
		assertEquals(14, config.fontSize);
	}

	// ----- Recorder: which values are left out of recorded commands -----

	private static final String RECORDED =
		"width=50 height=50 thickness=4 font=14 color=White background=None location=[Lower Right] horizontal bold overlay ";

	@Test
	public void testRecorderDropsBuiltInDefaults() {
		assertEquals("width=50 height=50 bold overlay ", ScaleBar.removeDefaultMacroOptions(RECORDED));
	}

	@Test
	public void testRecorderKeepsValuesThatDifferFromPreferences() {
		Prefs.set(ScaleBar.PREF_FONT_SIZE, 20);
		Prefs.set(ScaleBar.PREF_THICKNESS, 8);
		assertEquals("width=50 height=50 thickness=4 font=14 bold overlay ",
			ScaleBar.removeDefaultMacroOptions(RECORDED));
	}

	@Test
	public void testRecorderDropsValuesEqualToPreferences() {
		Prefs.set(ScaleBar.PREF_FONT_SIZE, 20);
		Prefs.set(ScaleBar.PREF_THICKNESS, 8);
		String recorded = "width=50 height=50 thickness=8 font=20 color=White background=None location=[Lower Right] horizontal ";
		assertEquals("width=50 height=50 ", ScaleBar.removeDefaultMacroOptions(recorded));
	}
}
