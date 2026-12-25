package ij;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

/**
 * Tests for exporting and importing preferences (Edit/Options). The preferences
 * directory is redirected to a temporary folder, so the real IJ_Prefs.txt is
 * not touched.
 */
public class PrefsTest {

	private static final String KEY = "prefstest.value";
	private static final String FILE_KEY = Prefs.KEY_PREFIX + KEY;

	@Rule
	public TemporaryFolder folder = new TemporaryFolder();

	private String savedPrefsDir;
	private File prefsFile;
	private boolean savedOpenMagnificationPresent;
	private String savedOpenMagnificationValue;
	private boolean savedOptionsPresent;
	private String savedOptionsValue;
	private boolean savedTestKeyPresent;
	private String savedTestKeyValue;
	private int savedOpenMagnification;
	private boolean savedOpen100Percent;

	@Before
	public void setUp() throws IOException {
		savedPrefsDir = Prefs.prefsDir;
		File dir = folder.newFolder("prefs");
		Prefs.prefsDir = dir.getPath();
		prefsFile = new File(dir, Prefs.PREFS_NAME);
		Prefs.clearImportPending();
		savedOpenMagnificationPresent = Prefs.ijPrefs.containsKey(Prefs.KEY_PREFIX+Prefs.OPEN_MAGNIFICATION);
		savedOpenMagnificationValue = Prefs.ijPrefs.getProperty(Prefs.KEY_PREFIX+Prefs.OPEN_MAGNIFICATION);
		savedOptionsPresent = Prefs.ijPrefs.containsKey(Prefs.OPTIONS);
		savedOptionsValue = Prefs.ijPrefs.getProperty(Prefs.OPTIONS);
		savedTestKeyPresent = Prefs.ijPrefs.containsKey(Prefs.KEY_PREFIX+KEY);
		savedTestKeyValue = Prefs.ijPrefs.getProperty(Prefs.KEY_PREFIX+KEY);
		savedOpenMagnification = Prefs.openMagnification;
		savedOpen100Percent = Prefs.open100Percent;
		Prefs.ijPrefs.remove(Prefs.KEY_PREFIX+Prefs.OPEN_MAGNIFICATION);
		Prefs.ijPrefs.remove(Prefs.OPTIONS);
		Prefs.ijPrefs.remove(Prefs.KEY_PREFIX+KEY);
		Prefs.openMagnification = 0;
		Prefs.open100Percent = false;
	}

	@After
	public void tearDown() {
		restoreProperty(Prefs.KEY_PREFIX+Prefs.OPEN_MAGNIFICATION,
			savedOpenMagnificationPresent, savedOpenMagnificationValue);
		restoreProperty(Prefs.OPTIONS, savedOptionsPresent, savedOptionsValue);
		restoreProperty(Prefs.KEY_PREFIX+KEY, savedTestKeyPresent, savedTestKeyValue);
		Prefs.openMagnification = savedOpenMagnification;
		Prefs.open100Percent = savedOpen100Percent;
		Prefs.clearImportPending();
		Prefs.prefsDir = savedPrefsDir;
	}

	private void restoreProperty(String key, boolean present, String value) {
		if (present)
			Prefs.ijPrefs.put(key, value);
		else
			Prefs.ijPrefs.remove(key);
	}

	@Test
	public void testValidOpenMagnificationValues() {
		int[] values = {0, 50, 75, 100, 150, 200};
		for (int value : values) {
			Prefs.setOpenMagnification(value);
			assertEquals(value, Prefs.getOpenMagnification());
		}
	}

	@Test
	public void testInvalidOpenMagnificationFallsBackToFit() {
		Prefs.setOpenMagnification(150);
		Prefs.setOpenMagnification(49);
		assertEquals(0, Prefs.getOpenMagnification());
		assertEquals("0", Prefs.ijPrefs.getProperty(Prefs.KEY_PREFIX+Prefs.OPEN_MAGNIFICATION));
	}

	@Test
	public void testOpenMagnificationIsSaved() throws IOException {
		Prefs.setOpenMagnification(150);
		Prefs.savePreferences();
		Properties prefs = read(prefsFile);
		assertEquals("150", prefs.getProperty(Prefs.KEY_PREFIX+Prefs.OPEN_MAGNIFICATION));
	}

	@Test
	public void testExplicitSavedZeroIsPresent() throws IOException {
		Prefs.setOpenMagnification(0);
		Prefs.savePreferences();
		assertEquals("0", read(prefsFile).getProperty(Prefs.KEY_PREFIX+Prefs.OPEN_MAGNIFICATION));
		assertTrue(Prefs.ijPrefs.containsKey(Prefs.KEY_PREFIX+Prefs.OPEN_MAGNIFICATION));
	}

	@Test
	public void testLegacyOpen100MigratesTo100() throws IOException {
		loadOpenMagnification(true, null);
		assertEquals(100, Prefs.getOpenMagnification());
		assertEquals("100", Prefs.ijPrefs.getProperty(Prefs.KEY_PREFIX+Prefs.OPEN_MAGNIFICATION));
	}

	@Test
	public void testLegacyOpenNot100MigratesToFit() throws IOException {
		loadOpenMagnification(false, null);
		assertEquals(0, Prefs.getOpenMagnification());
		assertEquals("0", Prefs.ijPrefs.getProperty(Prefs.KEY_PREFIX+Prefs.OPEN_MAGNIFICATION));
	}

	@Test
	public void testNewOpenMagnificationTakesPriorityOverLegacy() throws IOException {
		loadOpenMagnification(true, "75");
		assertEquals(75, Prefs.getOpenMagnification());
	}

	@Test
	public void testMalformedOpenMagnificationFallsBackToFit() throws IOException {
		loadOpenMagnification(false, "49");
		assertEquals(0, Prefs.getOpenMagnification());
		assertEquals("0", Prefs.ijPrefs.getProperty(Prefs.KEY_PREFIX+Prefs.OPEN_MAGNIFICATION));
	}

	private void loadOpenMagnification(boolean legacyOpen100, String magnification) throws IOException {
		Properties prefs = new Properties();
		prefs.put(Prefs.OPTIONS, legacyOpen100?"8":"0");
		if (magnification!=null)
			prefs.put(Prefs.KEY_PREFIX+Prefs.OPEN_MAGNIFICATION, magnification);
		Prefs.savePrefs(prefs, prefsFile.getPath());
		Prefs.loadPrefs(prefsFile.getPath());
		Prefs.open100Percent = legacyOpen100;
		Prefs.loadOpenMagnification();
	}

	@Test
	public void testExportWritesCurrentSettings() throws IOException {
		Prefs.set(KEY, "hello");
		File exported = new File(folder.getRoot(), "exported.txt");
		Prefs.exportPreferences(exported.getPath());
		Properties prefs = read(exported);
		assertEquals("hello", prefs.getProperty(FILE_KEY));
		assertNotNull(prefs.getProperty(Prefs.OPTIONS));
	}

	@Test
	public void testImportReplacesPrefsFile() throws IOException {
		Prefs.set(KEY, "exported");
		File exported = new File(folder.getRoot(), "exported.txt");
		Prefs.exportPreferences(exported.getPath());
		Prefs.set(KEY, "changed later");
		Prefs.savePreferences();
		Prefs.importPreferences(exported.getPath());
		assertEquals("exported", read(prefsFile).getProperty(FILE_KEY));
	}

	@Test
	public void testSaveDoesNotOverwriteImportedFile() throws IOException {
		File source = writePrefs("imported.txt", "imported");
		Prefs.set(KEY, "in memory");
		Prefs.importPreferences(source.getPath());
		Prefs.savePreferences();
		assertEquals("imported", read(prefsFile).getProperty(FILE_KEY));
	}

	@Test
	public void testSaveWritesSettingsWhenNothingWasImported() throws IOException {
		Prefs.set(KEY, "in memory");
		Prefs.savePreferences();
		assertEquals("in memory", read(prefsFile).getProperty(FILE_KEY));
	}

	@Test
	public void testImportRejectsOtherFiles() throws IOException {
		Prefs.set(KEY, "original");
		Prefs.savePreferences();
		File other = folder.newFile("notes.txt");
		assertImportFails(other);
		assertEquals("original", read(prefsFile).getProperty(FILE_KEY));
		// a failed import must not stop later saves
		Prefs.set(KEY, "saved again");
		Prefs.savePreferences();
		assertEquals("saved again", read(prefsFile).getProperty(FILE_KEY));
	}

	@Test
	public void testImportRejectsMissingFile() {
		assertImportFails(new File(folder.getRoot(), "missing.txt"));
		assertFalse(prefsFile.exists());
	}

	@Test
	public void testResetAfterImportDeletesPrefsFile() throws IOException {
		File source = writePrefs("imported.txt", "imported");
		Prefs.importPreferences(source.getPath());
		Prefs.resetPreferences();
		Prefs.savePreferences();
		assertFalse(prefsFile.exists());
	}

	private File writePrefs(String name, String value) throws IOException {
		Properties prefs = new Properties();
		prefs.put(Prefs.OPTIONS, "0");
		prefs.put(FILE_KEY, value);
		File file = new File(folder.getRoot(), name);
		Prefs.savePrefs(prefs, file.getPath());
		return file;
	}

	private static void assertImportFails(File file) {
		try {
			Prefs.importPreferences(file.getPath());
			fail("expected an IOException for " + file);
		} catch (IOException e) {
			// expected
		}
	}

	private static Properties read(File file) throws IOException {
		Properties prefs = new Properties();
		InputStream in = new FileInputStream(file);
		try {
			prefs.load(in);
		} finally {
			in.close();
		}
		return prefs;
	}
}
