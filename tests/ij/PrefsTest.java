package ij;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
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

	@Before
	public void setUp() throws IOException {
		savedPrefsDir = Prefs.prefsDir;
		File dir = folder.newFolder("prefs");
		Prefs.prefsDir = dir.getPath();
		prefsFile = new File(dir, Prefs.PREFS_NAME);
		Prefs.clearImportPending();
	}

	@After
	public void tearDown() {
		Prefs.set(KEY, (String)null);
		Prefs.clearImportPending();
		Prefs.prefsDir = savedPrefsDir;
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
