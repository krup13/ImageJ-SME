# Change Request (CR): Allow users to set a custom default magnification for newly opened images in ImageJ

**Student:** Sadiya Akter Neha  
**Student ID:** S2156197  
**Course:** WIF3005  
**Branch:** `assignment_Sadiya`  
**Repository:** `krup13/ImageJ-SME`

---

## Part A: Impact Analysis in the Maintenance Process

### A1. Describe and classify the change request

I propose adding an option that lets users choose the default magnification for images when they open them in ImageJ. At the moment, the Appearance Options menu has a checkbox called **“Open images at 100%”**. The new option would let users choose a value such as 50%, 75%, 100%, 150% or 200%, while still respecting ImageJ's zoom limits and the available screen space.

I classify this as **perfective maintenance**. The current feature already works, but it offers only one fixed magnification choice. Giving users more control would improve the existing feature and make image viewing more convenient.

### A2. Position impact analysis in the maintenance process

Impact analysis is part of the **modification request analysis** activity in the maintenance process. It is carried out before making code changes.

The starting point is the change request. I then need to look at the existing code and understand how the current option is displayed, stored and used when an image opens. The purpose of the analysis is to decide which parts may need to change, which parts should be tested again, and how much effort and risk the change may involve.

For this request, the main question is how to replace the existing yes/no preference with a percentage value without breaking the current image-opening behaviour or other features that use magnification.

### A3. Define the impact sets

| Impact set | Meaning | Example for this change request |
|---|---|---|
| **Starting Impact Set (SIS)** | The parts expected to be changed directly for the request. | `AppearanceOptions.java`, `Prefs.java`, `ImageWindow.java` and `Functions.java`. |
| **Candidate Impact Set (CIS)** | Other parts that may be affected because they use or depend on the SIS. | `JavaProperties.java`, `ImageCanvas.java`, `ArrowTool.java` and other classes that use the image window or canvas. |
| **Actual Impact Set (AIS)** | The parts confirmed to be affected after checking the code and, later, testing the change. | The direct preference-handling components and any supporting components confirmed to need a change or regression test. The final AIS would be confirmed during implementation and testing. |
| **False Positive Impact Set (FPIS)** | Parts found during the search but not relevant to this particular change. | The inspected `RoiManager` use of `ImageCanvas.getShowAllColor()`, which is about ROI colour rather than magnification. |
| **Discovered Impact Set (DIS)** | Relevant parts found after the first impact analysis. | An external macro or plugin that still expects the old Boolean preference, or existing saved preferences that need to be handled when the setting becomes numeric. These need further checking. |

### A4. Traceability versus dependency analysis

Traceability analysis follows links between requirements, design documents, source files and tests. Dependency analysis looks at how classes and methods use one another, for example through method calls or shared preferences.

I mainly used dependency analysis for this request. I did not find a complete requirement-to-code traceability map for this preference in the repository. Searching for `open100Percent`, checking where it is read and saved, and using `jdeps` gave me a more direct way to find the related code. The results still needed manual checking because not every class reference is relevant to magnification.

---

## Part B: Performing the Impact Analysis

### B1. Identify the Starting Impact Set (SIS)

Based on the source-code checks, I expect these four files to be the main places that may need changes:

| File | Relevant code | Why I included it |
|---|---|---|
| `ij/plugin/AppearanceOptions.java` | `dialogItemChanged()` | This file contains the Appearance Options interface. The current checkbox is read here, so this is where the user would choose the new percentage. |
| `ij/Prefs.java` | `open100Percent`, `loadOptions()` and `saveOptions(Properties prefs)` | This file stores and loads the current preference. A numeric value would need to be saved and restored instead of relying only on the existing Boolean flag. |
| `ij/gui/ImageWindow.java` | Image-opening magnification logic, around lines 238–244 | This code checks the current preference when an image is opened and applies the 100% behaviour. It would need to use the selected percentage. |
| `ij/macro/Functions.java` | Preference handling around lines 2929 and 2968 | This code reads and restores `Prefs.open100Percent` during macro option handling. I included it because the preference change may also affect this path. |

I found these files by searching the repository for `open100Percent`. I then opened the matching code and followed the setting from the options window to preference storage and the image-opening logic.

#### Source-code evidence

**1. Appearance Options – current checkbox**

![Appearance Options preference](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Sadiya/docs/impact-analysis/S2156197/screenshots/01_appearance_options_preference.webp)

**2. ImageWindow – current opening magnification logic**

![ImageWindow opening magnification logic](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Sadiya/docs/impact-analysis/S2156197/screenshots/02_imagewindow_open_magnification_logic.webp)

**3. ImageCanvas – existing magnification methods**

![ImageCanvas magnification API](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Sadiya/docs/impact-analysis/S2156197/screenshots/03_imagecanvas_magnification_api.webp)

**4. Prefs – current Boolean preference**

![Prefs Boolean preference](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Sadiya/docs/impact-analysis/S2156197/screenshots/13_prefs_boolean_preference.webp)

**5. Prefs – saving the preference**

![Prefs save options](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Sadiya/docs/impact-analysis/S2156197/screenshots/14_prefs_save_options.webp)

### B2. Dependency analysis using tools

I used two techniques to look for dependencies: the global search in VS Code and the Java `jdeps` tool.

#### Technique 1: VS Code global search

I searched the whole project for `open100Percent`. The search showed about 16 matches in five Java files:

- `ij/Prefs.java`
- `ij/gui/ImageWindow.java`
- `ij/macro/Functions.java`
- `ij/plugin/AppearanceOptions.java`
- `ij/plugin/JavaProperties.java`

This helped me see where the setting is declared, used by the options window, saved, restored and displayed. It was useful for following the preference through the code.

**Strength:** It is quick and makes it easy to find direct uses of a known variable.  
**Limitation:** A text search can miss indirect uses, and a matching line does not always mean that the code will be affected by this change.

**VS Code global search evidence**

![VS Code global search for open100Percent](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Sadiya/docs/impact-analysis/S2156197/screenshots/04_vscode_global_search_open100percent.webp)

#### Technique 2: jdeps static dependency analysis

I also used `jdeps` on the compiled classes with this command:

```bash
jdeps -verbose:class -filter:none target/classes
```

I checked the results for `ij.Prefs`, `ij.gui.ImageWindow` and `ij.gui.ImageCanvas`. The ImageCanvas output listed classes such as `ArrowTool`, `BrushTool`, `OverlayBrushTool`, `PixelInspectionTool`, `PixelInspector`, `RoiRotationTool`, `RoiManager`, `SyncWindows` and `LutWindow`. The ImageWindow output also listed classes including `ParticleAnalyzer`, `PlugInFilterRunner`, `ContrastAdjuster`, `RoiManager`, `SyncWindows`, `PixelInspector`, `ImageConverter` and `TextPanel`.

These results gave me more classes to check than the text search alone. However, `jdeps` reports class-level references. It does not tell me whether every listed class uses the magnification behaviour, so I treated the results as candidates and checked relevant source code manually.

**Strength:** It can show class relationships that are not obvious from searching for one preference name.  
**Limitation:** It works at class level and may include references that are unrelated to this change. The output needs manual inspection.

**jdeps results for Prefs**

![jdeps Prefs dependents](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Sadiya/docs/impact-analysis/S2156197/screenshots/05_jdeps_prefs_dependents.webp)

**jdeps results for ImageCanvas**

![jdeps ImageCanvas dependents](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Sadiya/docs/impact-analysis/S2156197/screenshots/06_jdeps_imagecanvas_dependents.webp)

**jdeps results for ImageWindow**

![jdeps ImageWindow dependents](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Sadiya/docs/impact-analysis/S2156197/screenshots/07_jdeps_imagewindow_dependents.webp)

### B3. Candidate Impact Set (CIS) and ripple levels

I used the source search and `jdeps` results to make the following candidate list. Level 1 means a direct relationship with a component in the SIS. Level 2 means the candidate is connected through a Level 1 component. Where the relationship comes only from the class-level `jdeps` output, I have marked it as a candidate because its functional relevance still needs checking.

| Component | Dependency type | Ripple level | How I found it | Proposed action |
|---|---|---:|---|---|
| `ij/plugin/JavaProperties.java` | Data | 1 | The source search found that it displays `Prefs.open100Percent` around line 100. | Retest the displayed preference; modify only if the new value is not reported correctly. |
| `ij/gui/ImageCanvas.java` | Call / magnification use | 1 candidate | `ImageWindow` uses the canvas magnification and zoom methods when opening an image. | Retest the selected magnification and existing zoom limits. |
| `ij/plugin/tool/ArrowTool.java` | Call | 2 candidate | `jdeps` lists it as an ImageCanvas dependent; source inspection shows calls to `offScreenX()` and `offScreenY()`. | Retest coordinate behaviour at different magnifications. |
| `ij/plugin/tool/BrushTool.java` | Class-level reference | 2 candidate | Listed in the ImageCanvas dependency output. | Retest if its behaviour is affected. |
| `ij/plugin/tool/OverlayBrushTool.java` | Class-level reference | 2 candidate | Listed in the ImageCanvas dependency output. | Retest if its behaviour is affected. |
| `ij/plugin/tool/PixelInspectionTool.java` | Class-level reference | 2 candidate | Listed in the ImageCanvas dependency output. | Retest if its behaviour is affected. |
| `ij/plugin/tool/PixelInspector.java` | Class-level reference | 2 candidate | Listed in the ImageCanvas dependency output. | Retest if its behaviour is affected. |
| `ij/plugin/tool/RoiRotationTool.java` | Class-level reference | 2 candidate | Listed in the ImageCanvas dependency output. | Retest if its behaviour is affected. |
| `ij/plugin/frame/SyncWindows.java` | Class-level reference | 2 candidate | Listed in the ImageCanvas dependency output. | Retest if its behaviour is affected. |
| `ij/plugin/filter/LutWindow.java` | Class-level reference | 2 candidate | Listed in the ImageCanvas dependency output. | Retest if its behaviour is affected. |
| `ij/plugin/frame/RoiManager.java` | Class-level reference | 2 candidate | Listed in the ImageCanvas dependency output, but the inspected call is about ROI colour. | Likely false positive for this change; no modification expected. |

The table is a candidate list, not a statement that every class must be changed. Most are listed for possible regression testing only.

#### Ripple-effect graph

The graph below summarises the preference path and the classes selected for further checking. The full graph is also saved in `docs/impact-analysis/S2156197/ripple-graph.md`.

```mermaid
flowchart TD
    A["AppearanceOptions.java (SIS)"] --> B["Prefs.java (SIS)"]
    B --> C["ImageWindow.java (SIS)"]
    B --> D["Functions.java (SIS)"]
    B --> E["JavaProperties.java (Level 1 candidate)"]
    C --> F["ImageCanvas.java (Level 1 candidate)"]
    F --> G["ArrowTool.java (Level 2 candidate)"]
    F --> H["BrushTool.java (Level 2 candidate)"]
    F --> I["OverlayBrushTool.java (Level 2 candidate)"]
    F --> J["PixelInspector.java (Level 2 candidate)"]
```

### B4. Check the estimate by tracing the code

I checked one possible path from the preference to a tool that uses the image canvas.

1. **AppearanceOptions to Prefs:** In `AppearanceOptions.java`, `dialogItemChanged()` reads the “Open images at 100%” checkbox and updates `Prefs.open100Percent`.
2. **Prefs to ImageWindow:** In `ImageWindow.java`, the image-opening code checks `Prefs.open100Percent`. When the option is enabled and the image is below 100%, it calls `ic.zoomIn()` until the magnification reaches 100%.
3. **ImageWindow and ImageCanvas:** The image window uses the canvas methods to read and change magnification. The canvas also applies the existing zoom limits.
4. **ImageCanvas and ArrowTool:** `ArrowTool.java` calls `ic.offScreenX()` and `ic.offScreenY()` to convert screen positions to image coordinates. Since the displayed magnification changes the relationship between screen and image coordinates, this tool is worth retesting at the new default values.

This gives the path:

`AppearanceOptions → Prefs → ImageWindow → ImageCanvas → ArrowTool`

The `jdeps` result and source inspection support the class relationships, but the effect on ArrowTool should still be confirmed through regression testing after implementation.

**ImageWindow magnification usage**

![ImageWindow magnification usage](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Sadiya/docs/impact-analysis/S2156197/screenshots/09_imagewindow_magnification_usage.webp)

**ImageCanvas overlay scaling**

![ImageCanvas overlay scaling](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Sadiya/docs/impact-analysis/S2156197/screenshots/10_imagecanvas_overlay_scaling.webp)

**ImageCanvas ROI label scaling**

![ImageCanvas ROI label scaling](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Sadiya/docs/impact-analysis/S2156197/screenshots/11_imagecanvas_roi_label_scaling.webp)

**ImageCanvas zoom limits**

![ImageCanvas zoom limits](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Sadiya/docs/impact-analysis/S2156197/screenshots/12_imagecanvas_get_set_zoom_limits.webp)

#### Possible false positive

`RoiManager.java` appeared in the ImageCanvas dependency results. I checked the relevant use around line 442 and found a call to `ImageCanvas.getShowAllColor()`. This is related to the colour used to show ROIs, not to the image's default magnification. For that reason, I treat this as a likely false positive for the current change request.

![RoiManager false positive check](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Sadiya/docs/impact-analysis/S2156197/screenshots/08_roimanager_false_positive_check.webp)

#### Possible missing dependency (DIS)

One area that may not appear in the search is an external macro or plugin that uses the old Boolean preference. Such a plugin may not be included in the repository search. Another point to check is how existing saved preferences will be handled if the setting changes from a Boolean to a numeric value. These are possible missing impacts and would need to be checked during implementation.

### B5. Effort, risk and tool reflection

#### Estimated effort

I expect four main files to need changes: `AppearanceOptions.java`, `Prefs.java`, `ImageWindow.java` and `Functions.java`. Other components are mainly candidates for regression testing rather than confirmed modification points. At least six to ten supporting classes may need to be checked, depending on which class-level references prove relevant.

The work looks moderate in size because the change is mainly about the preference interface, saving the selected value and applying it when an image opens. The existing ImageCanvas magnification methods may be reusable, so a redesign of the image display system should not be necessary.

#### Risk: Medium

I rated the risk as medium. The change affects a preference that is used in more than one place, and changing it from a Boolean to a number could affect saved settings and macro option handling.

The main things I would test are:

- Whether the selected percentage is applied when a new image opens.
- Whether the selection is still saved after restarting ImageJ.
- Whether very small and very large images still open properly.
- Whether the existing zoom and screen-size limits are respected.
- Whether macros and tools that use image coordinates still work as expected.

#### Tool strengths and limitations

| Tool | What worked well | Limitation |
|---|---|---|
| VS Code global search | It quickly showed where `open100Percent` was used and helped me trace the preference through the code. | It only finds matching text, so it may miss indirect dependencies. |
| `jdeps` | It showed class-level relationships and gave me more candidates to inspect. | Some results may be unrelated to magnification, so I had to check the source code before including them as relevant impacts. |

#### Test execution

I also checked whether the existing tests covered this preference. Searches in the `tests` folder did not find direct references to `open100Percent`, `AppearanceOptions` or `Magnification`.

The normal `mvn test` command reported `BUILD SUCCESS`, but the build log showed that test resources were not copied, test sources were not compiled and tests were skipped. The `pom.xml` contains `maven.test.skip=true`.

I then tried to override the skip setting with:

```bash
mvn -Dmaven.test.skip=false -DskipTests=false test
```

Maven reached the test compilation step but stopped with this error from the Maven Compiler Plugin:

```text
For input string: ""
```

So I could not confirm the feature through an automated test run. This is a limitation of the current test setup and the attempted test compilation; it does not mean that the repository has no tests.

![Maven test execution skipped](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Sadiya/docs/impact-analysis/S2156197/screenshots/15_maven_tests_skipped_default.webp)

If the change is implemented later, I would test the selected magnification, preference saving and loading, different image sizes, zoom limits, macro handling and coordinate-based tools such as ArrowTool.

## Conclusion

From the files I checked, the main changes would be in the preference interface, preference storage, image-opening logic and macro preference handling. The other classes are mostly candidates for retesting. The main risks are keeping the selected value correctly and making sure image tools continue to behave properly at different magnifications. The automated tests could not be run successfully during this analysis, so that remains a limitation to address during implementation.

## Evidence files

The screenshots, ripple graph and terminal output are committed in `docs/impact-analysis/S2156197/` on the `assignment_Sadiya` branch. No ImageJ implementation code was changed as part of this impact analysis.
