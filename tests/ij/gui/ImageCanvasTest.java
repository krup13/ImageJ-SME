package ij.gui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.awt.Rectangle;

import org.junit.Test;

import ij.ImagePlus;
import ij.process.ByteProcessor;

public class ImageCanvasTest {

	private static final int IMAGE_WIDTH = 2000;
	private static final int IMAGE_HEIGHT = 1500;

	private ImageCanvas createCanvas() {
		ImagePlus imp = new ImagePlus("ViewportTest",
			new ByteProcessor(IMAGE_WIDTH, IMAGE_HEIGHT));
		return new ImageCanvas(imp);
	}

	@Test
	public void testSupportedMagnifications() {
		double[] magnifications = {0.5, 0.75, 1.0, 1.5, 2.0};
		for (double magnification : magnifications) {
			ImageCanvas canvas = createCanvas();
			canvas.configureMagnifiedViewport(magnification, 1200, 900, 0, 0);
			assertEquals(magnification, canvas.getMagnification(), 0.000001);
			assertValidViewport(canvas);
			assertDestinationMatchesSource(canvas);
			assertDestinationFitsViewport(canvas, 1200, 900);
		}
	}
    @Test
        public void testTopLeftOrigin() {
                ImageCanvas canvas = createCanvas();
                canvas.configureMagnifiedViewport(2.0, 1200, 900, 0, 0);
                assertEquals(0, canvas.getSrcRect().x);
                assertEquals(0, canvas.getSrcRect().y);
        }
	 @Test
        public void testMinimumViewportPreservesMagnification() {
                double[] magnifications = {1.5, 2.0};

                for (double magnification : magnifications) {
                        ImageCanvas canvas = createCanvas();
                        canvas.configureMagnifiedViewport(magnification, 1, 1, 0, 0);

                        assertEquals(magnification, canvas.getMagnification(), 0.000001);
                        assertEquals(1, canvas.getSrcRect().width);
                        assertEquals(1, canvas.getSrcRect().height);
                        assertEquals((int)(magnification+0.5), canvas.dstWidth);
                        assertEquals((int)(magnification+0.5), canvas.dstHeight);
                }
    }
	@Test
	public void testOversizedOriginIsClampedToBottomRight() {
		ImageCanvas canvas = createCanvas();
		canvas.configureMagnifiedViewport(2.0, 1200, 900, Integer.MAX_VALUE, Integer.MAX_VALUE);
		Rectangle src = canvas.getSrcRect();
		assertEquals(IMAGE_WIDTH-src.width, src.x);
		assertEquals(IMAGE_HEIGHT-src.height, src.y);
	}

	@Test
	public void testFixedViewportResizePreservesMagnification() {
		ImageCanvas canvas = createCanvas();
		canvas.configureMagnifiedViewport(2.0, 1200, 900, 0, 0);
		canvas.resizeCanvas(400, 300);
		assertEquals(2.0, canvas.getMagnification(), 0.000001);
		assertValidViewport(canvas);
		assertDestinationMatchesSource(canvas);
		assertTrue(canvas.dstWidth<=400);
		assertTrue(canvas.dstHeight<=300);
	}

	@Test
	public void testScrollPanningAndBoundaries() {
		ImageCanvas canvas = createCanvas();
		canvas.configureMagnifiedViewport(2.0, 1200, 900, 0, 0);

		canvas.setupScroll(0, 0);
		canvas.scroll(-1000, -750);
		assertEquals(500, canvas.getSrcRect().x);
		assertEquals(375, canvas.getSrcRect().y);
		assertEquals(2.0, canvas.getMagnification(), 0.000001);
		assertValidViewport(canvas);

		canvas.setupScroll(500, 375);
		canvas.scroll(-2800, -2100);
		Rectangle bottomRight = canvas.getSrcRect();
		assertEquals(IMAGE_WIDTH-bottomRight.width, bottomRight.x);
		assertEquals(IMAGE_HEIGHT-bottomRight.height, bottomRight.y);
		assertEquals(2.0, canvas.getMagnification(), 0.000001);
		assertValidViewport(canvas);

		canvas.setupScroll(bottomRight.x, bottomRight.y);
		canvas.scroll(bottomRight.x*2, bottomRight.y*2);
		assertEquals(0, canvas.getSrcRect().x);
		assertEquals(0, canvas.getSrcRect().y);
		assertEquals(2.0, canvas.getMagnification(), 0.000001);
		assertValidViewport(canvas);
	}

	@Test
	public void testSetMagnificationExitsFixedMode() {
		ImageCanvas canvas = createCanvas();
		canvas.configureMagnifiedViewport(2.0, 800, 600, 0, 0);
		canvas.setMagnification(1.0);
		canvas.resizeCanvas(400, 300);
		assertEquals(1.0, canvas.getMagnification(), 0.000001);
		assertValidViewport(canvas);
	}

	@Test
	public void testSetSourceRectExitsFixedMode() {
		ImageCanvas canvas = createCanvas();
		canvas.configureMagnifiedViewport(2.0, 800, 600, 0, 0);
		canvas.setSourceRect(new Rectangle(0, 0, 100, 100));
		double magnification = canvas.getMagnification();
		canvas.resizeCanvas(400, 300);
		assertEquals(magnification, canvas.getMagnification(), 0.000001);
		assertValidViewport(canvas);
	}

	private void assertValidViewport(ImageCanvas canvas) {
		Rectangle src = canvas.getSrcRect();
		assertTrue(src.width>0);
		assertTrue(src.height>0);
		assertTrue(src.x>=0);
		assertTrue(src.y>=0);
		assertTrue(src.x+src.width<=IMAGE_WIDTH);
		assertTrue(src.y+src.height<=IMAGE_HEIGHT);
		assertTrue(canvas.dstWidth>0);
		assertTrue(canvas.dstHeight>0);
	}

	private void assertDestinationMatchesSource(ImageCanvas canvas) {
		double magnification = canvas.getMagnification();
		assertEquals((int)(canvas.getSrcRect().width*magnification+0.5),
			canvas.dstWidth);
		assertEquals((int)(canvas.getSrcRect().height*magnification+0.5),
			canvas.dstHeight);
	}

	private void assertDestinationFitsViewport(ImageCanvas canvas, int maxWidth, int maxHeight) {
        Rectangle src = canvas.getSrcRect();
        assertTrue("Destination width exceeds viewport without minimum source size",
                canvas.dstWidth<=maxWidth || src.width==1);
        assertTrue("Destination height exceeds viewport without minimum source size",
                canvas.dstHeight<=maxHeight || src.height==1);
}
}
