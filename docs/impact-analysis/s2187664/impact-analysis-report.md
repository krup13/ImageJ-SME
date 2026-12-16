# Impact Analysis: Keep Both Stroke and Fill Colour in ROI Manager

**Course:** WIF3005 – Software Maintenance and Evolution  
**Group:** Java Coffee (Group 15)  
**Name:** Aysheh Ahmad  
**Matric Number:** s2187664  
**Repository:** [ImageJ-SME](https://github.com/krup13/ImageJ-SME)  
**Branch:** `assignment_Aysheh`

---

## Part A: Impact Analysis in the Maintenance Process

### A1. Describe and Classify the Change Request

**Change Request:** ROI Manager should keep both the stroke colour and the fill colour of a selection.

**CR Source:** [imagej/ImageJ#269 – In ROI manager, stroke color and fill color cannot be set at the same time](https://github.com/imagej/ImageJ/issues/269) (open issue).

When a user sets both a stroke colour and a fill colour in **ROI Manager → Properties…**, ImageJ silently discards the stroke colour. After the change, both colours should be kept, so the selection is drawn filled and outlined, and reopening *Properties…* shows both values.

**Classification:** Corrective Maintenance (ISO/IEC 14764)

This CR is corrective because it fixes a fault in existing behaviour. The Properties dialog already offers both colour fields, and the drawing code already supports a fill with an outline, but a value entered by the user is lost. The change makes the system behave as its own interface promises rather than adding a new feature.

#### Supporting Evidence

![Figure 1 - Issue 269](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Aysheh/docs/impact-analysis/s2187664/01-issue-269.png)

*Figure 1: Issue #269 in the original ImageJ repository.*

The fault was reproduced using the Blobs sample image: a rectangle was added to the ROI Manager, and *Properties…* was used to set the stroke to yellow and the fill to red.

![Figure 2 - Setting both colours](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Aysheh/docs/impact-analysis/s2187664/02-set-colours.png)

*Figure 2: Both colours entered in the Properties dialog.*

![Figure 3 - Stroke colour lost](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Aysheh/docs/impact-analysis/s2187664/03-stroke-lost.png)

*Figure 3: After clicking OK and reopening the dialog, the stroke colour is "none" and no outline is drawn.*

---

### A2. Position Impact Analysis in the Maintenance Process

In **IEEE 1219**, impact analysis takes place in the **Analysis** phase, after problem identification and before design. In **ISO/IEC 14764**, it belongs to the **Problem and Modification Analysis** activity.

#### Input

- The validated modification request (issue #269 and the reproduction in Figures 2 and 3).
- The ImageJ-SME source code and its Git history.
- The limited existing documentation (`release-notes.html`, `functions.html` and Javadoc comments).

#### Decision Supported

For this CR, the analysis supports three decisions:

1. Whether the CR should be approved.
2. Which implementation option to choose: removing the "fill clears stroke" rule in `Roi.setFillColor()`, or correcting the order of the colour calls inside the ROI Manager and Properties dialog only.
3. How much regression testing is needed and how risky the change is (Section B5).

---

### A3. Define the Impact Sets

| Impact Set | Definition | For This CR |
|---|---|---|
| **SIS** – Starting Impact Set | The components expected to change, identified before dependency analysis. | `RoiManager.setProperties()`, `RoiProperties.showDialog()` and `Roi.setFillColor()`. |
| **CIS** – Candidate Impact Set | The SIS plus all components that dependency analysis suggests may be affected. | The SIS plus callers and data users such as `RoiManager.runCommand()`, the macro `roiManager()` function, `OverlayCommands`, the ROI `draw()` methods and `RoiEncoder`/`RoiDecoder`. |
| **AIS** – Actual Impact Set | The components that actually change when the CR is implemented. | Expected to be `RoiManager.setProperties()` and `RoiProperties.showDialog()`. |
| **FPIS** – False Positive Impact Set | CIS items that turn out not to need a change (CIS − AIS). | For example `ImagesToStack`, and `Roi.setFillColor()` if the localized fix is chosen. |
| **DIS** – Discovered Impact Set | Items that are affected but were missed by the CIS (AIS − CIS). | Possibly recorded macros, user `.ijm` macros and previously saved `.roi` files. |

---

### A4. Traceability versus Dependency Analysis

#### Traceability Analysis

Traceability analysis follows links between artefacts at different levels, such as requirements, design, code and tests, to find what is affected when a requirement changes.

#### Dependency Analysis

Dependency analysis follows links inside the source code, such as method calls, field reads and writes, inheritance and configuration, to find what depends on the code being changed.

#### Selected Approach and Justification

This analysis mainly relies on **dependency analysis**. ImageJ 1.x is a legacy system without a requirements specification, design documents or traceability matrix. The only description of the required behaviour is issue #269. The source code and its Git history are therefore the only complete and reliable artefacts.

---

## Part B: Performing the Impact Analysis

### B1. Identify the Starting Impact Set (SIS)

The SIS was identified by tracing from the user interface to the code that handles it. The search started from the `"Properties..."` button label and followed the method calls into the ROI class.

#### B1.1 – Starting Impact Set Table

| ID | File Path | Component | Expected Modification | Identification Method |
|---|---|---|---|---|
| S1 | `ij/plugin/frame/RoiManager.java` | `setProperties()` (lines 1508–1640) | Apply the fill colour before the stroke colour, and record macro commands in the same order. | UI trace from the `"Properties..."` button (lines 224–225). |
| S2 | `ij/gui/RoiProperties.java` | `showDialog()` (lines 256–289) | Use the same order in the "apply to overlay" loop. | Opened from `RoiManager.java:1536` while tracing S1. |
| S3 | `ij/gui/Roi.java` | `setFillColor()` (lines 2018–2022) | Examine the rule that clears the stroke colour. | Stepping into the call at `RoiManager.java:1573`, plus keyword search. |

#### B1.2 – Source Code Evidence

In `Roi.setFillColor()`, line 2021 sets `strokeColor=null` whenever an area ROI receives a fill colour. `RoiManager.setProperties()` calls `setStrokeColor()` at line 1570 and then `setFillColor()` at line 1573, so the stroke colour is cleared immediately after being set. The same pattern appears at lines 1531–1535, 1604–1606 and `RoiProperties.java:285–289`.

![Figure 4 - SIS source lines](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Aysheh/docs/impact-analysis/s2187664/04-sis-source-lines.png)

*Figure 4: The source lines that cause the stroke colour to be lost.*

![Figure 5 - Keyword search](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Aysheh/docs/impact-analysis/s2187664/05-keyword-trace-ui-to-code.png)

*Figure 5: Keyword search from the "Properties..." label to the handling code.*

---

### B2. Dependency Analysis with Tools

Three techniques were used: static bytecode analysis, data dependency search and version history analysis.

#### B2.1 – Static Analysis Using javac and javap

All 355 source files were compiled with JDK 22 and the resulting 472 classes were disassembled with `javap -c -p`. A short awk script then listed every method containing a call to the target method. This gives an exact call graph of the Java code.

**Roi.setFillColor()** is called by **23 methods in 16 classes**, including `RoiManager`, `RoiProperties`, `RoiDecoder`, `Overlay`, `ImagePlus`, `ImageCanvas`, the macro `Functions` class, `OverlayCommands`, `ScaleBar` and `PlotWindow`. Changing the rule inside `setFillColor()` would therefore change the behaviour of all of these callers.

![Figure 6 - javap callers](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Aysheh/docs/impact-analysis/s2187664/06-javap-callers-setFillColor.png)

*Figure 6: Every method that calls Roi.setFillColor(), found by javap.*

The same search was repeated for the Level 1 items. `setProperties()` is called by the button handler and three times by `runCommand()`, which is called by the macro `roiManager()` function. `RoiProperties` is created by `OverlayCommands`, `Selection` and `RoiManager`.

![Figure 7 - javap level 2](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Aysheh/docs/impact-analysis/s2187664/07-javap-level2-callers.png)

*Figure 7: Callers of the Level 1 items, giving ripple Level 2.*

#### B2.2 – Data Dependency Using Git Grep

`git grep` was used to find where the `fillColor` and `strokeColor` fields are read. They are read by the `draw()` methods of `Roi`, `OvalRoi`, `PolygonRoi` and `ShapeRoi`, and stored in the `.roi` file format by `RoiEncoder` (lines 298–301) and `RoiDecoder` (lines 430–435).

Inspection showed that these draw methods already draw an outline when both colours are set, and the file format already stores both colours. They are therefore retest-only items.

![Figure 8 - data dependency](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Aysheh/docs/impact-analysis/s2187664/08-data-dependency-fill-stroke.png)

*Figure 8: Reads of the fillColor and strokeColor fields and the .roi file constants.*

#### B2.3 – Version History Using Git Log

`git log -L` on lines 2018–2022 of `Roi.java` shows that the "fill clears stroke" rule was added in commit **`6b7ee85b`** (2023-04-10, "Fill and outline ROIs").

![Figure 9 - git log -L](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Aysheh/docs/impact-analysis/s2187664/09-git-log-L-setFillColor.png)

*Figure 9: History of Roi.setFillColor().*

The same commit also changed `OvalRoi.java`, `PolygonRoi.java` and `RoiProperties.java`, so these files co-change with the SIS. `CompositeConverter.java` and `PNG_Writer.java` were in the same commit but are unrelated, because ImageJ commits bundle a whole daily build.

![Figure 10 - co-change](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Aysheh/docs/impact-analysis/s2187664/10-git-cochange-6b7ee85b.png)

*Figure 10: Files changed together with the rule in commit 6b7ee85b.*

---

### B3. Build the Candidate Impact Set (CIS) with Ripple Levels

#### B3.1 – Candidate Impact Set Table

| ID | Component and File Path | Dependency Type | Ripple Level | How It Was Identified | Action |
|---|---|---|---:|---|---|
| S1 | `RoiManager.setProperties()` – `ij/plugin/frame/RoiManager.java` | N/A – SIS | 0 | UI trace (Figures 4, 5) | Modify |
| S2 | `RoiProperties.showDialog()` – `ij/gui/RoiProperties.java` | N/A – SIS | 0 | UI trace (Figure 4) | Modify |
| S3 | `Roi.setFillColor()` – `ij/gui/Roi.java` | N/A – SIS | 0 | UI trace (Figure 4) | Examine |
| L1-A | "Properties..." button handler `actionPerformed()` – `RoiManager.java:224` | Call | 1 | javap (Figure 7) | Retest only |
| L1-B | `runCommand()` – "set color" / "set fill color" – `RoiManager.java:2358–2366` | Call | 1 | javap (Figure 7) | Retest only |
| L1-C | `OverlayCommands.addSelection()` / `options()` – `ij/plugin/OverlayCommands.java` | Call | 1 | javap (Figures 6, 7) | Retest only |
| L1-D | `Selection.setProperties()` – `ij/plugin/Selection.java` | Call | 1 | javap (Figure 7) | Retest only |
| L1-E | `draw()` of `Roi`, `OvalRoi`, `PolygonRoi`, `ShapeRoi` – `ij/gui/` | Data, inheritance | 1 | Git grep (Figure 8) | Retest only |
| L1-F | `RoiEncoder` / `RoiDecoder` – `ij/io/` | Data (.roi file) | 1 | Git grep, javap (Figures 6, 8) | Retest only |
| L1-G | Macro functions `overlayAddSelection()`, `overlaySetFillColor()`, `doRoi()` – `ij/macro/Functions.java` | Call | 1 | javap (Figure 6) | Retest only |
| L1-H | `Overlay.setFillColor()`, `ImagePlus.setOverlay()`, `ImageCanvas.drawRoi()` | Call | 1 | javap (Figure 6) | Retest only |
| L1-I | `OvalRoi.java`, `PolygonRoi.java`, `RoiProperties.java` | Co-change | 1 | Git log (Figure 10) | Retest only |
| L1-J | `ScaleBar`, `PlotWindow`, `CalibrationBar`, `ParticleAnalyzer`, `RectToolOptions`, `Text` | Call | 1 | javap (Figure 6) | Retest only if S3 changes |
| L1-K | `ImagesToStack` – `ij/plugin/ImagesToStack.java` | Data (text match) | 1 | Git grep (Figure 8) | None – false positive |
| L2-A | Macro `roiManager()` function – `Functions.java:3079, 3131` | Call | 2 | javap (Figure 7) | Retest only |
| L2-B | Menu entry `selection14` – `IJ_Props.txt:83` | Configuration | 2 | Git grep (Figure 13). AI-assisted suggestion. | Retest only |
| L2-C | Image window repaint – `ImageCanvas.paint()` | Call | 2 | Manual inspection | Retest only |
| L2-D | ROI Manager Open/Save via `RoiDecoder.getRoi()` | Call | 2 | javap (Figure 7) | Retest only |
| L2-E | Macro dispatcher `Functions.doOverlay()` | Call | 2 | javap (Figure 7) | Retest only |

Two components are proposed for modification. `Roi.setFillColor()` is examined but expected to stay unchanged (see B4.3).

#### B3.2 – Ripple Impact Graph

![Figure 11 - Ripple graph](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Aysheh/docs/impact-analysis/s2187664/11-ripple-graph.png)

*Figure 11: Ripple effect from the SIS outward. Arrows point from the dependent item to the item it depends on; colours show the dependency type; dashed lines mark likely false positives and possible DIS items.*

---

### B4. Check Your Estimate

#### B4.1 – Manual Dependency Trace: Macro "set fill color"

The path from the SIS to a Level 2 item was traced by hand for the macro command `roiManager("set fill color", "red")` on a ROI with a yellow stroke:

1. **Level 2:** `Functions.java:3131` – the macro `roiManager()` function calls `rm.runCommand(cmd, path)`.
2. **Level 1:** `RoiManager.java:2363–2365` – `"set fill color"` calls `setProperties(null, -1, fillColor)`.
3. **SIS (S1):** `RoiManager.java:1569–1573` – `color` is null, so the stroke is not reapplied, and `roi.setFillColor(fillColor)` is called.
4. **SIS (S3):** `Roi.java:2020–2021` – the ROI is an area, so `strokeColor=null`.
5. **Level 1:** `OvalRoi.java:249–281` – on repaint, only the fill is drawn because `strokeColor` is null.

This confirms the path predicted by javap in Figure 7.

![Figure 12 - Hand trace](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Aysheh/docs/impact-analysis/s2187664/12-hand-trace-level2.png)

*Figure 12: Source lines along the manually traced path.*

#### B4.2 – Potential False Positive Impact Set (FPIS)

- **`ImagesToStack` (L1-K):** it appears in the Git grep results only because it has its own local field named `fillColor` (line 35). javap confirms that it never calls `Roi.setFillColor()`.
- **`ScaleBar`, `PlotWindow` and similar callers (L1-J):** they do not set a stroke colour before the fill on the same ROI, so the localized fix does not affect them.

#### B4.3 – Roi.setFillColor() as a False Positive

Changing the rule inside `Roi.setFillColor()` would affect all 23 calling methods, including the macro `Overlay.addSelection()` (`Functions.java:7052–7058`), whose behaviour depends on it. Correcting the order of calls in S1 and S2 instead leaves S3 unchanged, so S3 is likely to move to the FPIS.

#### B4.4 – Potential Discovered Impact Set (DIS)

- **Recorded macros:** `RoiManager.java:1634` records `"Set Fill Color"` before line 1637 records `"Set Color"`. When such a macro is replayed, the second command calls `setFillColor(null)` and removes the fill. This dependency exists only in generated text, so static tools cannot detect it.
- **Menu configuration:** *Edit › Selection › Properties* is reached through the string `ij.plugin.Selection("properties")` in `IJ_Props.txt:83`, which is loaded by reflection.
- **User macros and saved files:** macros such as `macros/Label_Tool.txt` and `macros/Overlay Editing Tools.txt` use `Overlay.addSelection`, and older `.roi` files may rely on "fill replaces stroke".

![Figure 13 - DIS evidence](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_Aysheh/docs/impact-analysis/s2187664/13-possible-DIS-evidence.png)

*Figure 13: Recorder lines, menu configuration and macro files that are not linked by a call graph.*

---

### B5. Effort, Risk and Tool Reflection

#### B5.1 – Estimated Size and Effort of the Change

| Category | Estimated Number | Required Action |
|---|---:|---|
| Starting Impact Set (Level 0) | 2 (+1 examined) | Modify |
| Direct Candidate Impacts (Level 1) | 9 | Retest only |
| Indirect Candidate Impacts (Level 2) | 5 | Retest only |
| **Total** | **16** | **2 modification areas and 14 regression testing groups** |

The implementation effort is estimated to be small to moderate: about 15–25 changed lines in two methods. Most of the effort is regression testing of the ROI Manager, overlays, macros and ROI files. If the alternative fix in `Roi.setFillColor()` were chosen instead, all 23 calling methods would have to be retested.

#### B5.2 – Risk Assessment

**Overall Risk Rating: Medium**

| Potential Risk | Possible Consequence | Proposed Mitigation |
|---|---|---|
| Changed drawing of filled ROIs | Existing overlays gain an outline they did not have before. | Visually retest all area ROI types with and without a stroke colour. |
| Changed macro behaviour | Existing macros produce different results. | Retest `roiManager("set color")`, `roiManager("set fill color")` and `Overlay.addSelection()`. |
| Recorder order | Recorded macros lose the fill when replayed. | Record "Set Color" before "Set Fill Color" and retest replay. |
| Saved ROI files | Old `.roi`/`.zip` files display differently. | Open files saved before the change and compare. |

The risk is not low because the ROI Manager and overlays are among the most used features of ImageJ, and there is no automated test for `RoiManager`. The only related unit tests (`tests/ij/gui/RoiTest.java:993–1009`) test the two colours separately. The risk is not high because the code change is small, local to two methods and does not alter the file format.

#### B5.3 – Tool Reflection

| Tool | Strength | Limitation |
|---|---|---|
| javac + javap (static analysis) | Exact and complete for Java method calls; it correctly excluded `ImagesToStack`. | Requires the project to compile; cannot see reflection, menu strings or macro code. |
| Git grep (data dependency) | Fast, needs no build, and also searches configuration and macro files. | Text matching only, so it produces false positives such as `ImagesToStack`. |
| Git log (version history) | Explains why the rule exists and which files change with it. | ImageJ commits are whole daily builds, so co-change results are noisy. |
| AI coding assistant | Speeds up reading large classes and suggests non-obvious dependencies. | Can be wrong; every suggestion had to be checked against the source code. |

---

## AI Assistance Disclosure

**AI Tool Used:** Anthropic Claude (Claude Code)

### Purpose of AI Assistance

Claude Code was used as a supplementary tool to assist with:

- Structuring, drafting and reviewing this impact analysis report.
- Creating and refining the ripple impact graph (Figure 11).
- Suggesting some of the commands used in the analysis, such as the awk script for filtering the javap output.

### Representative Prompts Used (Edited for Clarity)

1. "Guide me step by step through the impact analysis assignment for my CR on the ImageJ ROI Manager."
2. "Help me draw a ripple impact graph from the SIS outward, with the dependency type on each edge."
3. "Review my impact analysis report against the assignment requirements and help me structure it like a clear PR description."

### Verification of AI Findings

AI suggestions were treated as preliminary findings. Each item was checked against the source lines quoted in this report and the tool output in Figures 4–13. CIS items first suggested by the AI rather than found by a tool are marked "AI-assisted suggestion" in Section B3.1.

### Scope of Work

This report presents a pre-implementation impact analysis. The proposed modifications and the actual impact set remain subject to implementation and verification.
