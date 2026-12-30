package ij;

import static org.junit.Assert.assertEquals;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Tests for the Open Recent list size setting
 * (Menus.getMaxOpenRecentItems and Menus.setMaxOpenRecentItems).
 */
public class MenusTest {

	// The preference key that Menus uses to save the list size.
	private static final String KEY = "recent.max";

	@Before
	public void setUp() {
		Prefs.set(KEY, (String)null);
	}

	@After
	public void tearDown() {
		// Remove the setting so it does not affect other tests.
		Prefs.set(KEY, (String)null);
	}

	@Test
	public void testDefaultIs15() {
		assertEquals(15, Menus.MAX_OPEN_RECENT_ITEMS);
		assertEquals(15, Menus.getMaxOpenRecentItems());
	}

	@Test
	public void testSavedValueIsUsed() {
		Menus.setMaxOpenRecentItems(30);
		assertEquals(30, Menus.getMaxOpenRecentItems());
		assertEquals(30, (int)Prefs.get(KEY, 0));
	}

	@Test
	public void testLimitsAreAccepted() {
		Menus.setMaxOpenRecentItems(1);
		assertEquals(1, Menus.getMaxOpenRecentItems());
		Menus.setMaxOpenRecentItems(100);
		assertEquals(100, Menus.getMaxOpenRecentItems());
	}

	@Test
	public void testTooSmallBecomes1() {
		Menus.setMaxOpenRecentItems(0);
		assertEquals(1, Menus.getMaxOpenRecentItems());
		Menus.setMaxOpenRecentItems(-5);
		assertEquals(1, Menus.getMaxOpenRecentItems());
	}

	@Test
	public void testTooLargeBecomes100() {
		Menus.setMaxOpenRecentItems(500);
		assertEquals(100, Menus.getMaxOpenRecentItems());
	}

	@Test
	public void testBadSavedValueIsLimited() {
		// A value edited by hand in IJ_Prefs.txt is still kept within 1-100.
		Prefs.set(KEY, 250);
		assertEquals(100, Menus.getMaxOpenRecentItems());
		Prefs.set(KEY, 0);
		assertEquals(1, Menus.getMaxOpenRecentItems());
	}

	@Test
	public void testSetWorksWithoutMenu() {
		// Without the ImageJ window there is no Open Recent menu.
		// Changing the size must still work and not crash.
		Menus.setMaxOpenRecentItems(20);
		assertEquals(20, Menus.getMaxOpenRecentItems());
	}

}
