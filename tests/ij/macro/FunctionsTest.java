package ij.macro;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Properties;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import ij.Prefs;

public class FunctionsTest {

	private int savedOpenMagnification;
	private boolean savedOpen100Percent;
	private boolean savedOpenMagnificationPresent;
	private String savedOpenMagnificationValue;

	@Before
	public void setUp() {
		savedOpenMagnification = Prefs.openMagnification;
		savedOpen100Percent = Prefs.open100Percent;
		String key = Prefs.KEY_PREFIX+Prefs.OPEN_MAGNIFICATION;
		Properties properties = Prefs.getControlPanelProperties();
		savedOpenMagnificationPresent = properties.containsKey(key);
		savedOpenMagnificationValue = properties.getProperty(key);
	}

	@After
	public void tearDown() {
		Prefs.openMagnification = savedOpenMagnification;
		Prefs.open100Percent = savedOpen100Percent;
		String key = Prefs.KEY_PREFIX+Prefs.OPEN_MAGNIFICATION;
		Properties properties = Prefs.getControlPanelProperties();
		if (savedOpenMagnificationPresent)
			properties.put(key, savedOpenMagnificationValue);
		else
			properties.remove(key);
	}

	@Test
	public void testSaveRestoreOpeningMagnification150() {
		Prefs.setOpenMagnification(150);
		Prefs.open100Percent = false;
		Interpreter interpreter = new Interpreter();
		interpreter.run("saveSettings();");

		Prefs.setOpenMagnification(200);
		Prefs.open100Percent = true;
		interpreter.run("restoreSettings();");

		assertEquals(150, Prefs.getOpenMagnification());
		assertFalse(Prefs.open100Percent);
	}

	@Test
	public void testSaveRestoreOpeningMagnificationFitToScreen() {
		Prefs.setOpenMagnification(0);
		Prefs.open100Percent = false;
		Interpreter interpreter = new Interpreter();
		interpreter.run("saveSettings();");

		Prefs.setOpenMagnification(200);
		interpreter.run("restoreSettings();");

		assertEquals(0, Prefs.getOpenMagnification());
		assertFalse(Prefs.open100Percent);
	}

	@Test
	public void testLegacyOpen100PercentRestoredIndependently() {
		Prefs.setOpenMagnification(50);
		Prefs.open100Percent = true;
		Interpreter interpreter = new Interpreter();
		interpreter.run("saveSettings();");

		Prefs.open100Percent = false;
		Prefs.setOpenMagnification(200);
		interpreter.run("restoreSettings();");

		assertEquals(50, Prefs.getOpenMagnification());
		assertTrue(Prefs.open100Percent);
	}
}
