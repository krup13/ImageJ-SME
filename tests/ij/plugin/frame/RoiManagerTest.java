package ij.plugin.frame;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import ij.IJ;
import ij.ImagePlus;
import ij.Macro;
import ij.gui.OvalRoi;
import ij.gui.PolygonRoi;
import ij.gui.Roi;
import ij.gui.ShapeRoi;
import ij.io.RoiDecoder;
import ij.io.RoiEncoder;
import ij.process.ByteProcessor;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests that the ROI Manager keeps both the stroke color and the fill color
 * of a selection (imagej/ImageJ#269).
 */
public class RoiManagerTest {

	private RoiManager rm;
	private String savedThreadName;

	@Before
	public void setUp() {
		savedThreadName = Thread.currentThread().getName();
		rm = new RoiManager(true); // not displayed
	}

	@After
	public void tearDown() {
		Macro.setOptions(null);
		Thread.currentThread().setName(savedThreadName);
	}

	private static Roi[] areaRois() {
		return new Roi[] {
			new Roi(10, 10, 30, 30),
			new OvalRoi(10, 10, 30, 30),
			new PolygonRoi(new int[] {10, 40, 40, 10}, new int[] {10, 10, 40, 40}, 4, Roi.POLYGON),
			new ShapeRoi(new Rectangle(10, 10, 30, 30))
		};
	}

	private Roi addAndGet(Roi roi) {
		rm.addRoi(roi);
		return rm.getRoi(rm.getCount()-1);
	}

	/** Runs "Properties..." with the dialog values taken from macro options. */
	private void runPropertiesDialog(String options) {
		Thread.currentThread().setName("Run$_RoiManagerTest");
		Macro.setOptions(options);
		rm.setProperties(null, -1, null);
	}

	private static void assertColors(String message, Color stroke, Color fill, Roi roi) {
		assertEquals(message+" stroke", stroke, roi.getStrokeColor());
		assertEquals(message+" fill", fill, roi.getFillColor());
	}

	// ----- setting both colors -----

	@Test
	public void testSetPropertiesKeepsBothColorsForAllAreaRois() {
		for (Roi area : areaRois())
			addAndGet(area);
		rm.setProperties(Color.yellow, 3, Color.red);
		assertEquals(4, rm.getCount());
		for (Roi roi : rm.getRoisAsArray()) {
			assertColors(roi.getTypeAsString(), Color.yellow, Color.red, roi);
			assertEquals(3.0, roi.getStrokeWidth(), 0.0);
		}
	}

	@Test
	public void testPropertiesDialogKeepsBothColors() {
		Roi roi = addAndGet(new Roi(10, 10, 30, 30));
		runPropertiesDialog("stroke=yellow width=2 fill=red");
		assertColors("dialog", Color.yellow, Color.red, roi);
	}

	@Test
	public void testReopeningPropertiesDialogKeepsStroke() {
		Roi roi = addAndGet(new Roi(10, 10, 30, 30));
		rm.setProperties(Color.yellow, 2, Color.red);
		// the stroke field is not given, so the dialog uses the value it displays
		runPropertiesDialog("fill=red");
		assertColors("reopened", Color.yellow, Color.red, roi);
	}

	@Test
	public void testPropertiesDialogStrokeNoneRemovesStroke() {
		Roi roi = addAndGet(new Roi(10, 10, 30, 30));
		rm.setProperties(Color.yellow, 2, Color.red);
		runPropertiesDialog("stroke=none fill=red");
		assertColors("stroke=none", null, Color.red, roi);
	}

	// ----- macro commands -----

	@Test
	public void testSetFillColorCommandKeepsStroke() {
		Roi roi = addAndGet(new Roi(10, 10, 30, 30));
		assertTrue(rm.runCommand("Set Color", "yellow"));
		assertTrue(rm.runCommand("Set Line Width", "3"));
		assertTrue(rm.runCommand("Set Fill Color", "red"));
		assertColors("macro", Color.yellow, Color.red, roi);
		assertEquals(3.0, roi.getStrokeWidth(), 0.0);
	}

	@Test
	public void testSetFillColorCommandDoesNotAddStroke() {
		Roi roi = addAndGet(new Roi(10, 10, 30, 30));
		roi.setStrokeColor(null);
		rm.runCommand("Set Fill Color", "red");
		assertColors("fill only", null, Color.red, roi);
	}

	@Test
	public void testSetColorCommandStillRemovesFill() {
		Roi roi = addAndGet(new Roi(10, 10, 30, 30));
		rm.runCommand("Set Fill Color", "red");
		rm.runCommand("Set Color", "yellow");
		assertEquals(Color.yellow, roi.getStrokeColor());
		assertNull(roi.getFillColor());
	}

	@Test
	public void testRecordedCommandsReproduceBothColors() {
		addAndGet(new Roi(10, 10, 30, 30));
		Recorder recorder = new Recorder(false); // not displayed
		String recorded = null;
		rm.allowRecording(true); // as when a button is clicked
		try {
			rm.setProperties(Color.yellow, 3, Color.red);
			recorded = recorder.getText();
		} finally {
			recorder.close();
		}
		assertEquals("roiManager(\"Set Color\", \"yellow\");\n"
			+"roiManager(\"Set Line Width\", \"3\");\n"
			+"roiManager(\"Set Fill Color\", \"red\");\n", recorded);
		String result = IJ.runMacro("setBatchMode(true);\n"
			+"newImage('test', '8-bit', 50, 50, 1);\n"
			+"makeRectangle(10, 10, 30, 30);\n"
			+"roiManager('Add');\n"
			+recorded
			+"roiManager('Select', 0);\n"
			+"s=Roi.getStrokeColor; w=Roi.getStrokeWidth; f=Roi.getFillColor;\n"
			+"return s+','+w+','+f;");
		assertEquals("yellow,3,red", result);
	}

	// ----- using the result -----

	@Test
	public void testBothColorsAreDrawn() {
		for (Roi area : areaRois()) {
			rm.reset();
			Roi roi = addAndGet(area);
			rm.setProperties(Color.yellow, 3, Color.red);
			BufferedImage image = new BufferedImage(50, 50, BufferedImage.TYPE_INT_RGB);
			Graphics2D g = image.createGraphics();
			roi.setImage(new ImagePlus("test", new ByteProcessor(50, 50)));
			roi.drawOverlay(g);
			g.dispose();
			String type = roi.getTypeAsString();
			assertEquals(type+" center", Color.red.getRGB(), image.getRGB(25, 25));
			assertEquals(type+" edge", Color.yellow.getRGB(), image.getRGB(10, 25));
		}
	}

	@Test
	public void testBothColorsSurviveSaveAndOpen() {
		Roi roi = addAndGet(new Roi(10, 10, 30, 30));
		rm.setProperties(Color.yellow, 3, Color.red);
		Roi opened = RoiDecoder.openFromByteArray(RoiEncoder.saveAsByteArray(roi));
		assertColors("saved .roi", Color.yellow, Color.red, opened);
	}

}
