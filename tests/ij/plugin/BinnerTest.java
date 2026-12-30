package ij.plugin;

import static org.junit.Assert.assertEquals;

import ij.ImagePlus;
import ij.ImageStack;
import ij.process.FloatProcessor;

import org.junit.Test;

/**
 * Tests for Image/Transform/Bin when the number of slices is not divisible
 * by the Z shrink factor (imagej/ImageJ#38).
 */
public class BinnerTest {

	/** Creates a 32-bit stack of 4x4 slices; every pixel of slice z has the value z. */
	private ImagePlus makeStack(int slices) {
		ImageStack stack = new ImageStack(4, 4);
		for (int z=1; z<=slices; z++) {
			FloatProcessor fp = new FloatProcessor(4, 4);
			fp.setValue(z);
			fp.fill();
			stack.addSlice("slice" + z, fp);
		}
		return new ImagePlus("test", stack);
	}

	private float pixel(ImagePlus imp, int slice) {
		return imp.getStack().getProcessor(slice).getf(0, 0);
	}

	@Test
	public void leftoverSlicesAreDiscardedByDefault() {
		ImagePlus imp2 = new Binner().shrink(makeStack(11), 1, 1, 3, Binner.AVERAGE);
		assertEquals(3, imp2.getStackSize());
	}

	@Test
	public void leftoverSlicesAreDiscardedWhenOptionIsOff() {
		ImagePlus imp2 = new Binner().shrink(makeStack(11), 1, 1, 3, Binner.AVERAGE, false);
		assertEquals(3, imp2.getStackSize());
	}

	@Test
	public void keepLeftoverGivesOneExtraSlice() {
		ImagePlus imp2 = new Binner().shrink(makeStack(11), 1, 1, 3, Binner.AVERAGE, true);
		assertEquals(4, imp2.getStackSize());
	}

	@Test
	public void keepLeftoverAveragesTheLastSlices() {
		ImagePlus imp2 = new Binner().shrink(makeStack(11), 1, 1, 3, Binner.AVERAGE, true);
		assertEquals(2f, pixel(imp2, 1), 0.001f);	// (1+2+3)/3
		assertEquals(10.5f, pixel(imp2, 4), 0.001f);	// (10+11)/2
	}

	@Test
	public void keepLeftoverDoesNotChangeTheFullGroups() {
		ImagePlus imp2 = new Binner().shrink(makeStack(11), 1, 1, 3, Binner.AVERAGE, true);
		assertEquals(2f, pixel(imp2, 1), 0.001f);
		assertEquals(5f, pixel(imp2, 2), 0.001f);	// (4+5+6)/3
		assertEquals(8f, pixel(imp2, 3), 0.001f);	// (7+8+9)/3
	}

	@Test
	public void keepLeftoverUsesTheChosenMethodForTheLastSlice() {
		assertEquals(21f, pixel(new Binner().shrink(makeStack(11), 1, 1, 3, Binner.SUM, true), 4), 0.001f);
		assertEquals(11f, pixel(new Binner().shrink(makeStack(11), 1, 1, 3, Binner.MAX, true), 4), 0.001f);
		assertEquals(10f, pixel(new Binner().shrink(makeStack(11), 1, 1, 3, Binner.MIN, true), 4), 0.001f);
	}

	@Test
	public void keepLeftoverChangesNothingWhenSlicesDivideEvenly() {
		ImagePlus imp2 = new Binner().shrink(makeStack(9), 1, 1, 3, Binner.AVERAGE, true);
		assertEquals(3, imp2.getStackSize());
		assertEquals(8f, pixel(imp2, 3), 0.001f);
	}

	@Test
	public void keepLeftoverWorksWhenThereAreFewerSlicesThanTheFactor() {
		ImagePlus imp2 = new Binner().shrink(makeStack(2), 1, 1, 3, Binner.AVERAGE, true);
		assertEquals(1, imp2.getStackSize());
		assertEquals(1.5f, pixel(imp2, 1), 0.001f);
	}

	@Test
	public void keepLeftoverStillBinsXandY() {
		ImagePlus imp2 = new Binner().shrink(makeStack(11), 2, 2, 3, Binner.AVERAGE, true);
		assertEquals(4, imp2.getStackSize());
		assertEquals(2, imp2.getWidth());
		assertEquals(2, imp2.getHeight());
	}
}
