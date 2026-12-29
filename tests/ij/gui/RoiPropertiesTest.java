package ij.gui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import ij.ImagePlus;
import ij.Macro;
import ij.WindowManager;
import ij.process.ByteProcessor;

import java.awt.Color;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests that "Apply" in the Overlay Options dialog keeps both the stroke color
 * and the fill color of the overlay elements (imagej/ImageJ#269).
 */
public class RoiPropertiesTest {

	private String savedThreadName;
	private ImagePlus imp;

	@Before
	public void setUp() {
		savedThreadName = Thread.currentThread().getName();
		Thread.currentThread().setName("Run$_RoiPropertiesTest");
		imp = new ImagePlus("test", new ByteProcessor(50, 50));
		Overlay overlay = new Overlay(new Roi(10, 10, 20, 20));
		overlay.add(new OvalRoi(20, 20, 20, 20));
		imp.setOverlay(overlay);
		WindowManager.setTempCurrentImage(imp);
	}

	@After
	public void tearDown() {
		WindowManager.setTempCurrentImage(null);
		Macro.setOptions(null);
		Thread.currentThread().setName(savedThreadName);
	}

	private void applyToOverlay(String options) {
		Macro.setOptions(options+" apply");
		assertTrue(new RoiProperties("Overlay Options", imp, new Roi(0, 0, 5, 5)).showDialog());
	}

	@Test
	public void testApplyToOverlayKeepsBothColors() {
		applyToOverlay("stroke=yellow width=2 fill=red");
		for (Roi roi : imp.getOverlay().toArray()) {
			assertEquals(Color.yellow, roi.getStrokeColor());
			assertEquals(Color.red, roi.getFillColor());
		}
	}

	@Test
	public void testApplyToOverlayFillOnly() {
		applyToOverlay("stroke=none width=1 fill=red");
		for (Roi roi : imp.getOverlay().toArray()) {
			assertEquals(null, roi.getStrokeColor());
			assertEquals(Color.red, roi.getFillColor());
		}
	}

}
