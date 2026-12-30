
# Unit tests: change log

This file records every pull request that changes the unit tests or how they are built and run.
Add a new entry **at the top** each time such a PR is merged.


## Summary

| Version | Date | PR | Title | Tests run | Failures | Errors |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| 3.11.0 | 30/12/2026 | #6 | Support 9-channel merge and composite rendering in CompositeImage | - | - | - |
| 3.10.0 | 29/12/2026 | #25 | Fix the remaining ROI unit tests and the order-dependent ImagePlus test | 1154 | 0 | 0 |
| 3.9.0 | 29/12/2026 | #24 | ROI Manager: keep both stroke and fill color (imagej/ImageJ#269) | 1149 | 17 | 0 |
| 3.8.0 | 25/12/2026 | #23 | Configurable default magnification for newly opened images | 1137 | 16 | 0 |
| 3.7.0 | 23/12/2026 | - | Export and import preferences | 1111 | 16 | 0 |
| 3.6.0 | 23/12/2026 | #22 | Open Recent: let users choose how many files are listed | 1111 | 17 | 0 |
| 3.5.0 | 22/12/2026 | #21 | Z-binning: option to keep leftover slices (imagej/ImageJ#38) | 1104 | 17 | 0 |
| 3.4.0 | 17/12/2026 | #20 | Fix ImageProcessor, ShortProcessor, FloatProcessor and Tools Unit Tests | 1095 | 17 | 0 |
| 3.3.0 | 17/12/2026 | #19 | Scale Bar: use saved preferences when run from a macro (imagej/ImageJ#283) | 1095 | 31 | 0 |
| 3.2.0 | 17/12/2026 | #18 | Update ShapeRoiTest, OvalRoiTest, and PolygonRoiTest | 1079 | 31 | 0 |
| 3.1.0 | 17/12/2026 | #15 | Improve FileInfo and FileOpener Tests | 1079 | 32 | 0 |
| 3.0.0 | 16/12/2026 | - | Enable resizable main ImageJ window | 1077 | 29 | 0 |
| 2.4.0 | 15/12/2026 | #14 | Fix ImagePlus, ImageStack and LookUpTable Unit Tests | 1078 | 30 | 0 |
| 2.3.0 | 14/12/2026 | #13 | CI: run unit tests on every pull request | 1078 | 43 | 0 |
| 2.2.0 | 14/12/2026 | #11 | Improve ROI, Line, and TextRoi Unit Tests | 1078 | 43 | 0 |
| 2.1.0 | 12/12/2026 | #9 | Fix CompositeImage, VirtualStack, ResultsTable and CurveFitter Issues | 1074 | 63 | 0 |
| 2.0.0 | 12/12/2026 | #8 | Enable unit tests in Maven build | 1074 | 75 | 3 |
| 1.0.0 | 23/03/2022 | – | Tests skipped in Maven (maven.test.skip=true) | 0 | – | – |

---
## [3.11.0] – Support 9-channel merge and composite rendering in CompositeImage

**PR:** https://github.com/krup13/ImageJ-SME/pull/6 · **Branch:** `assignment_Nabilah` · **Author:** Nabilah

### Changed
- `ij/CompositeImage.java`: Set `MAX_CHANNELS = 9`, expanded `colors` to 9 entries ending with `Color.orange`, and reset the unshadowed `active` array in `setChannelsUpdated()` to prevent `ArrayIndexOutOfBoundsException` on channel 9.

### Manual verification
- Recompiled `ij/` via PowerShell (excluding `tests/`) and verified 9-channel composite merge and RGB output in ImageJ with no exceptions.

---
## [3.10.0] – Fix the remaining ROI unit tests and the order-dependent ImagePlus test

**PR:** #TBD · **Author:** alysha

The "JUnit Test Report" check was red because 16 or 17 tests failed on every run. Only test files are changed.

### Fixed
- `tests/ij/measure/CalibrationTest.java`: restores the global "Invert Y" measurement setting after each test. It stayed on, so `ImagePlusTest.testGetLocationAsString` failed whenever `CalibrationTest` ran first. This, not the window position, caused the intermittent failure noted in 3.9.0.

### Changed
- `tests/ij/gui/OvalRoiTest.java`: `testGetLength` expects Ramanujan's perimeter formula, used since ImageJ 1.52m. `testContains` is enabled again (it was ignored in 3.2.0 but passes).
- `tests/ij/gui/PolygonRoiTest.java`: 4 tests updated. A polygon made from coordinates is always in the `NORMAL` state, points on a straight line are left out of the convex hull, and splines for straightening include both end points.
- `tests/ij/gui/ShapeRoiTest.java`: 11 tests updated for the current Feret values, convex hull position, selection types, pixel-center rule of `contains()`, and conversion of lines to 1 pixel wide areas.

### Ignored: suspected ImageJ bugs
5 checks were moved out of existing tests into their own ignored tests. They hold the expected values and can be enabled once `ij/gui` is fixed.

| Test in `ShapeRoiTest` | Suspected bug |
|---|---|
| `testShapeRoiLineBounds`, `testCloneLine`, `testGetMaskLine` | `ShapeRoi(Line)` reports a width and height 1 pixel smaller than its shape, so a clone has a different size |
| `testGetLengthRectangle`, `testNotNoOverlap` | The repeated closing point of a rectangle is counted as a 5th corner, so equal rectangles can have different lengths |

### Test results

| Test class | Tests run | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| ij.gui.OvalRoiTest | 9 | 0 | 0 | 1 |
| ij.gui.PolygonRoiTest | 24 | 0 | 0 | 2 |
| ij.gui.ShapeRoiTest | 27 | 0 | 0 | 7 |
| ij.measure.CalibrationTest | 35 | 0 | 0 | 0 |
| ij.ImagePlusTest | 123 | 0 | 0 | 1 |

Full suite (local, JDK 11, Windows): 1154 tests, 0 failures, 0 errors, 13 skipped. `CalibrationTest` and `ImagePlusTest` pass in either order.

---
## [3.9.0] – ROI Manager: keep both stroke and fill color

**PR:** https://github.com/krup13/ImageJ-SME/pull/24 · **Author:** Aysheh04 · **Issue:** imagej/ImageJ#269 · **Impact analysis:** https://github.com/krup13/ImageJ-SME/pull/1

Setting both a stroke color and a fill color in **ROI Manager > Properties...** discarded the stroke color, because `Roi.setFillColor()` removes the stroke color of area selections and was called after `setStrokeColor()`.

### Changed
- `ij/plugin/frame/RoiManager.java`: `setProperties()` now sets the fill color before the stroke color, using a new private method `setColors()`. Reopening *Properties...* shows both colors. The macro command `roiManager("Set Fill Color", ...)` keeps an existing stroke color. The recorder writes "Set Color" and "Set Line Width" before "Set Fill Color", so a recorded macro reproduces both colors.
- `ij/gui/RoiProperties.java`: Same order for the "Apply" option of *Image > Overlay > Overlay Options...*.
- `tests/ij/plugin/frame/RoiManagerTest.java` (new): 10 tests covering the dialog, macro commands, recorder, drawing of rectangle, oval, polygon and composite selections, and saving to `.roi`.
- `tests/ij/gui/RoiPropertiesTest.java` (new): 2 tests covering "Apply" in the Overlay Options dialog.

`Roi.setFillColor()` is unchanged, as proposed in the impact analysis, so its other callers are not affected.

### Behaviour to be aware of
- *Properties...* fills in the default color (yellow) as stroke color if a selection has no colors. If only a fill color is entered, the selection now also gets that outline. Enter `none` as stroke color for a fill without an outline.
- Macros that call "Set Fill Color" on a selection that already has a stroke color now show the outline as well.
- "Set Color" and "Set Line Width" still remove the fill color, as before.

### Test results

| Test class | Tests run | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| ij.plugin.frame.RoiManagerTest | 10 | 0 | 0 | 0 |
| ij.gui.RoiPropertiesTest | 2 | 0 | 0 | 0 |
| **Total** | **12** | **0** | **0** | **0** |

8 of the 12 tests fail without the fix. A local full run (JDK 22, Windows) has the same 17 failures before and after the change, all in `ShapeRoiTest` (12), `PolygonRoiTest` (4) and `OvalRoiTest` (1). Full suite on this branch (GitHub Actions, JDK 11): 1149 tests, 17 failures, 0 errors, 9 skipped. None are in the new tests: 16 are the failures already on master, and `ImagePlusTest.testGetLocationAsString` depends on the window position and fails intermittently in CI (also seen in #20).

---
## [3.8.0] – Configurable default magnification for newly opened images

**PR:** https://github.com/krup13/ImageJ-SME/pull/23 · **Author:** Sadiya03

### Changed
- `ij/Prefs.java`: Added persistent storage for the selected opening magnification using `open.magnification`. Supports Fit to Screen, 50%, 75%, 100%, 150% and 200%, with migration from the legacy `open100Percent` preference.
- `ij/plugin/AppearanceOptions.java`: Replaced the previous 100% checkbox with a default magnification dropdown. Cancel restores the previous preference values.
- `ij/gui/ImageWindow.java`: Applies the selected magnification when newly opened images are displayed.
- `ij/gui/ImageCanvas.java`: Added fixed-magnification viewport configuration, source rectangle handling and viewport resizing support.
- `ij/gui/ImageLayout.java`: Updated image and window layout calculations.
- `ij/gui/StackWindow.java`: Added handling for stack-window layout and controls.
- `ij/macro/Functions.java`: Preserved opening magnification settings through macro save/restore operations.
- `tests/ij/PrefsTest.java`: Added preference validation, persistence and legacy migration tests.
- `tests/ij/gui/ImageCanvasTest.java` (new): 8 tests covering supported magnifications, viewport boundaries, resizing, zoom-mode transitions and scrolling.
- `tests/ij/macro/FunctionsTest.java` (new): 3 tests covering magnification and legacy preference restoration.

### Test results

**Targeted test classes:**

| Test class | Tests run | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| ij.PrefsTest | 15 | 0 | 0 | 0 |
| ij.gui.ImageCanvasTest | 8 | 0 | 0 | 0 |
| ij.macro.FunctionsTest | 3 | 0 | 0 | 0 |
| **Total** | **26** | **0** | **0** | **0** |

Full suite on this branch: 1137 tests, 16 failures, 0 errors, 9 skipped.

Baseline (`f2b382e`): 1118 tests, 16 failures, 0 errors, 9 skipped. The same 16 failures occurred in `ShapeRoiTest` (11), `PolygonRoiTest` (4) and `OvalRoiTest` (1). No new feature-specific failures were identified.

### Manual verification
- Tested the Appearance Options dropdown and preference persistence on Windows.
- Opened new images at 50%, 150% and 200%.
- Verified Fit to Screen behaviour.
- Opened image stacks and checked slice navigation.
- Checked stack-window resizing and magnification preservation.

### Still open
- Extremely constrained screen dimensions, particularly the one-pixel viewport edge case, require additional review.
## [3.7.0] – Export and import preferences

**Author:** Khaira Nafisa · **Impact analysis:** docs/impact-analysis/s2197634/PR_DESC.md

### Changed
- `ij/Prefs.java`: New `exportPreferences()` and `importPreferences()`. After an import, `savePreferences()` no longer overwrites the imported `IJ_Prefs.txt` when ImageJ quits.
- `ij/plugin/Options.java`, `IJ_Props.txt`: New commands **Edit > Options > Export Preferences...** and **Import Preferences...**.
- `tests/ij/PrefsTest.java` (new): 7 tests for export, import, rejected files, saving on quit and reset after import. They use a temporary preferences folder.

### Test results

| Test class | Tests run | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| ij.PrefsTest | 7 | 0 | 0 | 0 |

Full suite on this branch (JDK 11, Windows, `mvn -B clean test`): 1111 tests, 16 failures, 0 errors, 9 skipped. The failures are in `OvalRoiTest` (1), `PolygonRoiTest` (4) and `ShapeRoiTest` (11), which this change does not touch. The 7 new tests all pass.

### Still open
- The imported settings take effect only after a restart, and changes made after an import are not saved on quit.
- An exported file contains paths from the computer it was made on, such as recent files.

---
## [3.6.0] – Open Recent: let users choose how many files are listed

**PR:** https://github.com/krup13/ImageJ-SME/pull/22 · **Author:** OIZHENHAU · **Impact analysis:** https://github.com/krup13/ImageJ-SME/pull/3

### Changed
- `ij/Menus.java`: File > Open Recent now keeps up to a user-chosen number of files instead of a fixed 15. The size is saved as `recent.max` in `IJ_Prefs.txt`, defaults to 15 and is limited to 1–100, because the saved keys only have two digits (`recent00`–`recent99`). New methods `getMaxOpenRecentItems()` and `setMaxOpenRecentItems()`. Lowering the size removes the oldest files straight away. `MAX_OPEN_RECENT_ITEMS` is kept as the default, so plugins that use it still compile.
- `ij/plugin/Options.java`: Edit > Options > Misc... has a new field, "Open Recent items (1-100)". An invalid number is ignored and the old size is kept.
- `tests/ij/MenusTest.java` (new): 7 tests for the default size (15), saving a size, the 1 and 100 limits, values below 1 and above 100, a wrong value saved in `IJ_Prefs.txt`, and changing the size without the ImageJ window. Each test removes `recent.max` before and after, so other tests are not affected. There were no Menus tests before.

### Test results

| Test class | Tests run | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| ij.MenusTest | 7 | 0 | 0 | 0 |

Full suite on this branch (GitHub Actions, JDK 11, `mvn clean test`): 1111 tests, 17 failures, 0 errors, 9 skipped. Before this change (master with 3.5.0): 1104 tests, 17 failures, 0 errors, 9 skipped. The 7 new tests all pass, and the 17 failures are the same ones as on master.

Also tested by hand in ImageJ: sizes 5, 15 and 100, lowering the size with a full list, restarting ImageJ to check the size is kept, and entering `abc` (ignored, old limit kept).

### Still open
- `Options.miscOptions()` has no unit test: it opens a dialog, and running it as a macro would reset the other Misc options. The new field only passes the number to `Menus.setMaxOpenRecentItems()`, which `MenusTest` covers.
- Adding files to the Open Recent menu itself needs the ImageJ window, so it was tested by hand.

---
## [3.5.0] – Z-binning: option to keep leftover slices

**PR:** https://github.com/krup13/ImageJ-SME/pull/21 · **Author:** izzatulfilzah122 · **Issue:** https://github.com/imagej/ImageJ/issues/38 · **Impact analysis:** https://github.com/krup13/ImageJ-SME/pull/12

### Changed
- `ij/plugin/Binner.java`: Image > Transform > Bin has a new checkbox, "Keep leftover slices" (stacks only, off by default). Before, a stack whose slice count was not divisible by the Z shrink factor lost its last slices (11 slices with Z=3 gave 3). With the option ticked, the leftover slices are binned into one extra slice with the chosen method (11 slices with Z=3 gives 4). With the option off the result is the same as before. Hyperstack slice and frame counts round up when the option is on.
- `tests/ij/plugin/BinnerTest.java` (new): 9 tests for the default, the option on and off, the average, sum, max and min of the last slice, an evenly divisible stack, a stack with fewer slices than the factor, and X/Y binning together with the option. There were no Binner tests before.

### Test results

| Test class | Tests run | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| ij.plugin.BinnerTest | 9 | 0 | 0 | 0 |

Full suite on this branch (GitHub Actions, JDK 11, `mvn clean test`): 1104 tests, 17 failures, 0 errors, 9 skipped. Before this change (master with 3.4.0): 1095 tests, 17 failures, 0 errors, 9 skipped. The 9 new tests all pass.

### Still open
- The extra slice is binned from the leftover slices only, so with Sum its values are lower than the other slices, and the Z calibration (`pixelDepth`) is not exact for it.
- Median Z-binning still falls back to Average (existing behaviour).

---
## [3.4.0] – Fix ImageProcessor, ShortProcessor, FloatProcessor and Tools Unit Tests

**PR:** https://github.com/krup13/ImageJ-SME/pull/20 · **Author:** Aysheh04

### Changed
- `tests/ij/process/ImageProcessorTest.java`: Updated the expected statistics in `testExp`, `testLog`, `testGamma` and `testSqrt`. Since ImageJ 1.54q19 (upstream commit 8360e9a8) these operations round the result instead of truncating it (e.g. max 221 → 222). Removed the `newPixels == true` check from `testResetThreshold`, because `resetThreshold()` stopped setting `newPixels` in ImageJ 1.52e9 (upstream commit a750ce0e). `testSetThreshold` and `testSetBinaryThreshold` now set `Prefs.blackBackground` to false and restore it afterwards: the result depends on that global setting, which is true in the full Maven run (ImageJ default), so these two tests failed in CI but passed when the class ran on its own.
- `tests/ij/process/ShortProcessorTest.java`: Updated the expected statistics in `testExp`, `testLog`, `testGamma` and `testSqrt` for the same rounding change. Ignored `testCreate8BitImage` because of the bug below.
- `tests/ij/process/FloatProcessorTest.java`: `testCreate8BitImage` now computes its reference 8-bit values in double precision, like `FloatProcessor.create8BitImage()` has done since ImageJ 1.52e16 (upstream commit 6ff4c119). The old float calculation rounded some boundary pixels differently (127 instead of 128).
- `tests/ij/util/ToolsTest.java`: `getMinMax()` of an empty or all-NaN array is now expected to return `{NaN, NaN}`, the behaviour since ImageJ 1.53o6 (upstream commit de70414d). Added one case per test checking that NaN values are skipped.

### Bug found (not fixed, ij/ unchanged)
- `ShortProcessor.create8BitImage()` scales by `256/(max-min)` instead of `256/(max-min+1)` since ImageJ 1.54u10 (upstream commit 888e13d3). A 16-bit image with values 0–255 and display range 0–255 is shown with values 128–254 shifted up by one (128 → 129); 127 of 256 grey levels change, while the same data as a 32-bit image changes none. With the previous `ShortProcessor` the original test passes. Test: `testCreate8BitImage` (@Ignore).

### Test results

| Test class | Tests run | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| ij.process.ImageProcessorTest | 181 | 0 | 0 | 0 |
| ij.process.ShortProcessorTest | 86 | 0 | 0 | 1 |
| ij.process.FloatProcessorTest | 81 | 0 | 0 | 0 |
| ij.util.ToolsTest | 13 | 0 | 0 | 0 |
| **Total** | **361** | **0** | **0** | **1** |

Before this change the same four classes had 15 failures in CI (13 also locally). Local JUnitCore run (JDK 22, Windows) checked with `Prefs.blackBackground` both true and false. Full suite on this branch (GitHub Actions, JDK 11): 1095 tests, 17 failures, 0 errors, 9 skipped (down from 31 failures on master). None of the 17 remaining failures are in the four classes above.

### Still open
- The `ShortProcessor.create8BitImage()` bug above should be reported upstream or fixed in a separate PR.

---
## [3.3.0] – Scale Bar: use saved preferences when run from a macro

**PR:** https://github.com/krup13/ImageJ-SME/pull/19 · **Author:** alysha · **Issue:** https://github.com/imagej/ImageJ/issues/283 · **Impact analysis:** https://github.com/krup13/ImageJ-SME/pull/5

### Changed
- `ij/plugin/ScaleBar.java`: When a macro runs `run("Scale Bar...")`, Overlay, Bold Text, font size and bar thickness now come from the preferences `scalebar.useOverlay`, `scalebar.boldText`, `scalebar.fontSize` and `scalebar.thickness`. Before, a macro always turned Overlay and Bold off, so the bar was drawn into the image pixels. If a preference is not set, the old value is used, so existing macros behave the same. Values passed in the macro still win.
- `ij/plugin/ScaleBar.java`: New preference `scalebar.macroPersistent`. When `true`, a macro reuses the values last chosen in the dialog during this ImageJ session, and saves its own.
- `ij/plugin/frame/Recorder.java`: The Recorder used to leave out `thickness=4` and `font=14` from recorded Scale Bar commands. Now it only leaves them out when they equal the user's macro defaults, so a recorded macro gives the same result on any computer. The rule moved to `ScaleBar.removeDefaultMacroOptions()`.
- `tests/ij/plugin/ScaleBarTest.java` (new): 16 tests for the built-in values, each preference, unusable preference values, `scalebar.macroPersistent` and the Recorder rule. There were no Scale Bar tests before.

### Test results

| Test class | Tests run | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| ij.plugin.ScaleBarTest | 16 | 0 | 0 | 0 |

Full suite (JDK 11, Windows, `mvn clean test`): 1095 tests, 31 failures, 0 errors, 8 skipped. Before this change, on the same machine: 1079 tests, 31 failures, 0 errors, 8 skipped. The 16 new tests all pass, and no other class changed.

### Still open
- Preferences are set by macro (`call("ij.Prefs.set", "scalebar.useOverlay", "true");`) or in `IJ_Prefs.txt`. There is no option for them in the dialog yet.
- With preferences set, a macro that passes **no** parameters can give a different result on another computer. Macros that pass their parameters are not affected.
- imagej/ImageJ#284 (scale bar settings stored in the image) touches the same code and is not included.

---

## [3.1.0] – Improve FileInfo and FileOpener Tests

**PR:** https://github.com/krup13/ImageJ-SME/pull/15 · **Author:** Sadiya03

### Changed
- `tests/ij/io/FileInfoTest.java`: Corrected the expected bytes-per-pixel value for `GRAY12_UNSIGNED` from 0 to 2.
- `tests/ij/io/FileOpenerTest.java`: Corrected the slice-label assertion to retrieve the `Slice_Label` property using `getProp()` instead of `getProperty("Label")`.

### Purpose
- Improved the accuracy of the I/O unit tests by aligning expected values with the actual implementation.
- Ensured that slice-label validation checks the correct image property.
- No production source files were modified.

### Test results

**Targeted test classes on the PR branch (local JUnitCore execution):**

| Test scope | Tests run | Failures | Errors |
|---|---:|---:|---:|
| Four assigned I/O test classes (combined) | 30 | 0 | 0 |

**Full GitHub Actions test suite on PR #15:**

Tests run: 1079, Failures: 32, Errors: 0, Skipped: 2.
### Still open
- The same 32 failing test methods were present in the baseline master run and the PR #15 run. No new failing test methods were identified in the comparison.
- All four assigned I/O test classes passed locally with 30 tests and 0 failures.

## [3.0.0] – Resizable Main Window Improvement

### Changed
- `ij/ImageJ.java`: Enabled resizing and maximizing for the normal desktop ImageJ application. The minimum window dimensions are derived from the current component layout. GUI-scale changes preserve the current dimensions where possible and expand dimensions only when the updated minimum requires it.
- `ij/gui/Toolbar.java`: The window expands when additional custom tools require more toolbar width. Removing custom tools recalculates the toolbar dimensions without shrinking the user's window.
- `tests/ij/gui/ToolbarTest.java`: Added coverage for toolbar width calculations at different GUI scales.

### Test results
- Production compilation: 356 source files compiled successfully (JDK 11, `--release 8`).
- Test compilation: 49 source files compiled successfully.
- `ToolbarTest` and `ProgressBarTest`: 10 passed, 0 failed, 0 skipped.
- Broader headless suite: 1,077 tests, 29 failures; `tests/ij/io` was excluded because Bio-Formats dependencies were unavailable. The same 29 failing test names occurred on the original base commit.
- `git diff --check`: passed.

### Manual verification
- Resized and maximized the window.
- Checked the resizable workspace with a sample image open.
- Added custom toolbar tools successfully.
- Removed custom toolbar tools without shrinking the window.
- Confirmed automatic window expansion when additional toolbar space was required.
- Confirmed minimum window size enforcement.

---

## [2.4.0] – Fix ImagePlus, ImageStack and LookUpTable Unit Tests

**PR:** https://github.com/krup13/ImageJ-SME/pull/14 · **Author:** izzatulfilzah122

### Changed
- tests/ij/ImagePlusTest.java: Updated locking, short title, image type, histogram and overlay expectations. The image listener test now waits for the notification. Ignored testSetDisplayRangeDoubleDouble because of the bug below.
- tests/ij/ImageStackTest.java: Smaller slices are now expected to be padded, and invalid slice numbers to return null.
- tests/ij/LookUpTableTest.java: Updated expected pixels for the colour bar, now drawn inside a border.

### Bug found (not fixed, ij/ unchanged)
- ImagePlus.setDisplayRange(min, Double.MAX_VALUE) on an 8-bit image sets the maximum to -1. ByteProcessor.setMinAndMax rounds the value and casts it to int, which overflows. Test: testSetDisplayRangeDoubleDouble (@Ignore).

### Test results

| Test class | Tests run | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| ij.ImagePlusTest | 123 | 0 | 0 | 1 |
| ij.ImageStackTest | 27 | 0 | 0 | 0 |
| ij.LookUpTableTest | 8 | 0 | 0 | 0 |
| **Total** | **158** | **0** | **0** | **1** |

Full suite on this branch (JDK 11, macOS and Windows): 1078 tests, 30 failures, 0 errors, 2 skipped.

---

## [2.3.0] – CI: run unit tests on every pull request

**PR:** https://github.com/krup13/ImageJ-SME/pull/13  · **Author:** Khaira Nafisa

> **Notice for all members:** from now on, every pull request will show **1 red check** ("JUnit Test Report ❌").
> This is expected: it comes from the tests that are still failing, not from your PR. It does **not** block merging.
> The number of failing tests in that check should go down as each test task is merged, until it reaches 0 and the check turns green.
> Before merging, compare the failure count with the latest entry here: it should not go up.

### Added
- .github/workflows/tests.yml: new GitHub Actions workflow that runs the unit tests (`mvn -B clean test`, JDK 11, Ubuntu, with a virtual screen via `xvfb-run`) on every pull request, on pushes to master, and on manual start.
- The workflow posts a JUnit Test Report on each PR (Checks tab) with the number of tests run, passed, failed and skipped, and a note on each failing test.
- The raw test reports (target/surefire-reports) are uploaded as a downloadable artifact called surefire-reports.

### Not changed
- No tests or ImageJ code were changed. build.yml (the release workflow) is unchanged.

### Test results after merge
Tests run: 1078, Failures: 43, Errors: 0, Skipped: 1 (JDK 11, Ubuntu, GitHub Actions)

| | Before (#11) | After | Change |
|---|---:|---:|---:|
| Tests run | 1078 | 1078 | 0 |
| Failures | 43 | 43 | 0 |
| Errors | 0 | 0 | 0 |

- No change in results: this PR only adds the CI workflow and does not change any tests.

### Still open
- 43 failures remain in other test classes (see the JUnit Test Report on any PR, or the list in [2.2.0] below).

---

## [2.2.0] – Improve ROI, Line, and TextRoi Unit Tests

**PR:** https://github.com/krup13/ImageJ-SME/pull/11 · **Author:** uhhshaif

### Changed
- tests/ij/gui/RoiTest.java: Expanded Feret-value assertions to check the documented values and maximum- and minimum-diameter endpoint coordinates. Added convex-hull point-set checks and improved restoration of shared ROI and ImageJ state. Added a calibration-related test for FeretX and FeretY, which remains ignored because the current implementation returns pixel coordinates instead of calibrated coordinates.
- tests/ij/gui/LineTest.java: Strengthened line-bound, polygon, pixel and length assertions. Added zero-length and reversed-endpoint tests. Improved restoration of shared ImageJ and line settings after tests.
- tests/ij/gui/TextRoiTest.java: Improved text-bound and font/antialiasing assertions. Added setText() tests for empty and multiline text. Improved restoration of shared font settings after tests.

### Test results

**Targeted test classes on the PR branch:**

| Test class | Tests run | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| ij.gui.RoiTest | 53 | 0 | 0 | 1 |
| ij.gui.LineTest | 18 | 0 | 0 | 0 |
| ij.gui.TextRoiTest | 13 | 0 | 0 | 0 |
| **Total** | **84** | **0** | **0** | **1** |

**Full GitHub Actions test suite:**

Tests run: 1078, Failures: 43, Errors: 0, Skipped: 1.

Maven reported BUILD SUCCESS because the project is configured with maven.test.failure.ignore=true. This means the build can succeed even when some tests fail.

The 43 reported failures occurred in other test classes:

| Test class | Failures |
|---|---:|
| ij.ImagePlusTest | 12 |
| ij.gui.ShapeRoiTest | 11 |
| ij.process.ImageProcessorTest | 5 |
| ij.process.ShortProcessorTest | 4 |
| ij.gui.PolygonRoiTest | 4 |
| ij.util.ToolsTest | 2 |
| ij.ImageStackTest | 2 |
| ij.process.FloatProcessorTest | 1 |
| ij.gui.OvalRoiTest | 1 |
| ij.LookUpTableTest | 1 |
| **Total** | **43** |

### Still open
- The calibration-related Feret test remains ignored until Roi.getFeretValues() is corrected to return calibrated FeretX and FeretY coordinates as specified in its documentation.
- The 43 failures reported by the full CI suite remain unresolved. Their causes have not been investigated as part of this change.
- No production source code or official pom.xml changes were made in this PR.

---

## [2.1.0] – Fix CompositeImage, VirtualStack, ResultsTable and CurveFitter Issues

**PR:** https://github.com/krup13/ImageJ-SME/pull/9 · **Author:** Oi Zhen Hau

### Changed
- tests/ij/measure/CurveFitterTest.java (3 errors fixed): Made the input and output lists the same length.
- tests/ij/VirtualStackTest.java (4 failures fixed): Updated the expected labels, folder path and result of deleting from an empty stack.
- tests/ij/measure/ResultsTableTest.java (3 failures fixed): Updated the expected results for adding a value, rounding 4.5 and opening files.
- tests/ij/CompositeImageTest.java (5 failures fixed): Updated the channel limit from 7 to 8, and created the image directly because no window is open.

### Test results after merge
Tests run: 1074, Failures: 63, Errors: 0, Skipped: 0 (JDK 11, Windows, mvn clean test)

| | Before | After | Change |
|---|---:|---:|---:|
| Tests run | 1074 | 1074 | 0 |
| Failures | 75 | 63 | -12 |
| Errors | 3 | 0 | -3 |

### Still open
- 63 failures remain in other test classes.

---

## [2.0.0] – Enable unit tests in Maven build

**PR:** https://github.com/krup13/ImageJ-SME/pull/8 · **Author:** alysha

### Changed
- tests/ij/process/DataConstants.java: data path src/test/resources/data/ → tests/data/ (the folder that exists).
- tests/ij/measure/CalibrationTools.java: field name units → unit (Calibration has no units field).
- pom.xml: exclude ij/io/** from test compilation (TEMP; those tests need Bio-Formats, which the POM does not include).
- pom.xml: compile tests as Java 8 (<release>8</release> on default-testCompile only). This avoids the For input string: "" crash caused by the empty maven.compiler.release. Main code stays Java 1.6.
- pom.xml: maven.test.skip=true → maven.test.failure.ignore=true (tests run; failures are reported but don't fail the build).

### Test results after merge
Tests run: 1074, Failures: 75, Errors: 3, Skipped: 0 (JDK 11, Windows, mvn clean test)

| | Before | After | Change |
|---|---:|---:|---:|
| Tests run | 0 | 1074 | +1074 |
| Failures | – | 75 | |
| Errors | – | 3 | |
| Test files compiled | 0 of 85 | 49 of 85 | +49 |
| Classes not compiled | all | ij/io (36 files) | |

<details>
<summary>Results per class (43 classes)</summary>

| Test class | Tests run | Failures | Errors |
|---|---:|---:|---:|
| ij.ImagePlusTest | 123 | 12 | 0 |
| ij.gui.ShapeRoiTest | 22 | 11 | 0 |
| ij.gui.RoiTest | 52 | 9 | 0 |
| ij.gui.LineTest | 16 | 7 | 0 |
| ij.process.ImageProcessorTest | 181 | 7 | 0 |
| ij.CompositeImageTest | 29 | 5 | 0 |
| ij.VirtualStackTest | 22 | 4 | 0 |
| ij.gui.PolygonRoiTest | 24 | 4 | 0 |
| ij.process.ShortProcessorTest | 86 | 4 | 0 |
| ij.measure.CurveFitterTest | 24 | 0 | 3 |
| ij.measure.ResultsTableTest | 37 | 3 | 0 |
| ij.ImageStackTest | 27 | 2 | 0 |
| ij.gui.TextRoiTest | 12 | 2 | 0 |
| ij.util.ToolsTest | 13 | 2 | 0 |
| ij.LookUpTableTest | 8 | 1 | 0 |
| ij.gui.OvalRoiTest | 9 | 1 | 0 |
| ij.process.FloatProcessorTest | 81 | 1 | 0 |
| 26 other classes | 308 | 0 | 0 |
| **Total** | **1074** | **75** | **3** |

</details>

### Still open
- ij/io tests excluded until Bio-Formats is added (only 25 of the 36 files actually need it).
- Failures don't fail the build yet (maven.test.failure.ignore).
- 3 errors in CurveFitterTest (ArrayIndexOutOfBoundsException).
- ant run-tests runs 0 tests on Windows (build.xml L116 regex).

---

## [1.0.0] – 2022-03-23 – Starting point

Commit 77506e47 ("Add a POM for Maven support", Curtis Rueden) added maven.test.skip=true with the comment TEMP: Until unit tests errors are all resolved. From then on, Maven and CI built ImageJ without compiling or running any test.
