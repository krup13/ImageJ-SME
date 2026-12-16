package ij.plugin;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Tests for the settings "Scale Bar..." uses when it is run from a macro
 * (imagej/ImageJ#283).
 */
public class ScaleBarTest {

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
}
