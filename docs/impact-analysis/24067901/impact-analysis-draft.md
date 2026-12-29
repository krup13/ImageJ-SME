# Impact Analysis: Resizable ImageJ Main Window

**Course:** WIF3005 – Software Maintenance and Evolution  
**Group:** Java Coffee (Group 15)  
**Name:** Shaif Ahmad Bin Tufail Ahmad  
**Matric Number:** 24067901  
**Repository:** [ImageJ-SME](https://github.com/krup13/ImageJ-SME)  
**Branch:** `assignment_shaif`

---

## Part A: Impact Analysis in the Maintenance Process

### A1. Describe and Classify the Change Request

**Change Request:** Enable Resizable Main Application Window in ImageJ

**CR Source:** Self-proposed change request based on the existing ImageJ user interface limitations.

The proposed change request is to allow users to resize and maximize the ImageJ main application window while maintaining the functionality and positioning of the toolbar, status bar and progress bar. The application should preserve user-selected window dimensions when custom tools are added or removed, while ensuring sufficient space for the toolbar components.

**Classification:** Perfective Maintenance (ISO/IEC 14764)

This change request is classified as perfective maintenance because it improves the usability and flexibility of the existing application. The current fixed-size window restricts users from adjusting the interface according to their preferences and screen sizes. The proposed change enhances the user experience without altering the core image processing functionality.

#### Supporting Evidence

The resizing restriction is explicitly defined by `setResizable(false)` in `ij/ImageJ.java` at line 200, as shown in Figure 1.

![Figure 1 - Main window resizing restriction](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_shaif/docs/impact-analysis/24067901/01-main-window.png)

*Figure 1: Existing main window resizing restriction in ImageJ.java.*

The running ImageJ application also displays a disabled maximize button, demonstrating the existing window restriction.

![Figure 15 - Existing application behaviour](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_shaif/docs/impact-analysis/24067901/15-existing-behaviour.png)

*Figure 15: Existing ImageJ main window with a disabled maximize button.*

---

### A2. Position Impact Analysis in the Maintenance Process

According to the IEEE 1219 software maintenance process, impact analysis takes place during the **Analysis Phase**, after the change request has been identified and before the design and implementation phases.

#### Input

The input to this phase is the proposed change request to enable resizing and maximizing of the ImageJ main application window, together with the existing source code, available system documentation and current application behaviour.

Relevant source files include:

- `ij/ImageJ.java`
- `ij/gui/Toolbar.java`
- `ij/gui/ProgressBar.java`

#### Purpose of Impact Analysis

The purpose of impact analysis is to identify the components that may be affected by the proposed change, examine their dependencies, and estimate the implementation effort and potential regression risks before modifying the source code.

#### Decision Supported

The analysis supports the decision on whether the proposed change is technically feasible and whether its expected usability benefits justify the required effort and risks.

It also helps determine which components require modification and which components require regression testing to ensure that the toolbar, status bar and progress bar remain functional after resizing is enabled.

---

### A3. Define the Impact Sets

Impact sets help identify and evaluate the software components that may be affected by a proposed change request before implementation.

| Impact Set | Definition | Application to the Proposed CR |
|---|---|---|
| Starting Impact Set (SIS) | The initial set of components identified as starting points for impact analysis and expected to require direct modification. | Main window initialization in `ImageJ.java` and the `addTool()` and `removeTools()` methods in `Toolbar.java`, as identified in Section B1. |
| Candidate Impact Set (CIS) | The set of components predicted to be affected by the proposed change through impact analysis. | The SIS and additional candidates involving toolbar sizing, status bar and progress bar layout, macro installation, plugin installation and toolbar event handling, as presented in Section B3. |
| Actual Impact Set (AIS) | The set of components that are actually affected by the change, as established through implementation and verification. | Components confirmed to be affected by enabling window resizing and modifying the toolbar repacking behaviour. |
| False Positive Impact Set (FPIS) | Components included in the CIS that are later found not to be affected by the change. | The internal initialization logic of `ProgressBar.java` is a potential false positive if it remains unaffected by the proposed resizing behaviour. |
| Discovered Impact Set (DIS) | Components actually affected by the change but not originally identified in the CIS. | Potentially overlooked macros, third-party plugins or other components that depend on the original fixed-size window behaviour. |

Since this analysis is conducted before implementation, the SIS and CIS represent estimated impacts. The AIS, FPIS and DIS cannot be conclusively established without further verification of the implemented change.

The detailed SIS is presented in Section B1, the CIS and ripple impact graph in Section B3, and potential false positives and undiscovered impacts in Section B4.

---

### A4. Traceability versus Dependency Analysis

#### Traceability Analysis

Traceability analysis identifies relationships between software artefacts, such as requirements, design documents, source code and test cases. It helps determine which artefacts may need to be updated when a requirement or system behaviour changes.

#### Dependency Analysis

Dependency analysis examines relationships between software components, including method calls, shared data and class dependencies. It helps identify how a modification to one component may affect other components through ripple effects.

#### Selected Approach and Justification

Dependency analysis is the primary approach for this change request because ImageJ is a legacy system with limited and inconsistent design documentation.

Although the repository provides a README file and API documentation, detailed architectural and requirement-to-code traceability documentation is limited, as identified in the group's previous legacy system assessment.

Examining the actual source code therefore provides a more direct basis for identifying relationships between the main window initialization in `ImageJ.java`, toolbar methods in `Toolbar.java` and other potentially affected components.

Static reference analysis, repository-wide source code searches and Git history analysis are used to investigate these relationships. The techniques and findings are presented in Section B2.

---

## Part B: Performing the Impact Analysis

### B1. Identify the Starting Impact Set (SIS)

The Starting Impact Set was identified by inspecting the existing ImageJ source code, searching for window resizing restrictions and examining how the main window and toolbar components are initialized and resized.

Three proposed modification areas across two Java source files were identified.

#### B1.1 – Starting Impact Set Table

| ID | File Path | Component | Expected Modification | Identification Method |
|---|---|---|---|---|
| S1 | `ij/ImageJ.java` | Main window initialization (lines 165–187 and 200–211) | Enable manual resizing and maximizing while maintaining an appropriate minimum window size and functional layout. | Keyword search for `setResizable` and inspection of the main window layout. |
| S2 | `ij/gui/Toolbar.java` | `addTool(String toolTip)` (lines 1743–1764) | Adjust window repacking behaviour to preserve user-selected dimensions while accommodating additional custom tools. | Inspection of toolbar sizing methods and the `IJ.getInstance().pack()` call. |
| S3 | `ij/gui/Toolbar.java` | `removeTools()` (lines 1573–1587) | Adjust window repacking behaviour to prevent unnecessary resetting of window dimensions when custom tools are removed. | Repository-wide keyword search for `IJ.getInstance().pack()` and inspection of the surrounding method. |

#### B1.2 – S1: Main Window Initialization

**File:** `ij/ImageJ.java`

The main window initialization was identified as the primary modification target because `setResizable(false)` at line 200 explicitly prevents users from resizing the application window, as shown in Figure 1 under Section A1.

Further inspection revealed that the main window uses `BorderLayout` to position the toolbar in the center and the status bar at the bottom. The status bar contains the status line and progress bar.

![Figure 2 - Main window layout](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_shaif/docs/impact-analysis/24067901/02-window-layout.png)

*Figure 2: Existing main window layout and component initialization in ImageJ.java.*

The resizing restriction and layout behaviour must be reviewed together to ensure that enabling resizing does not introduce component clipping, incorrect positioning or unusable window dimensions.

#### B1.3 – S2: Adding Custom Toolbar Tools

**File:** `ij/gui/Toolbar.java`

**Method:** `addTool(String toolTip)`

The toolbar sizing methods were examined to determine how the toolbar responds to changes in window dimensions.

Both `getPreferredSize()` and `getMinimumSize()` return the shared dimension variable `ps`.

![Figure 3 - Toolbar sizing methods](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_shaif/docs/impact-analysis/24067901/03-toolbar-sizing.png)

*Figure 3: Preferred and minimum toolbar sizing methods.*

Further inspection revealed that `ps` is recalculated when additional toolbar space is required.

![Figure 4 - Toolbar dimension calculation](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_shaif/docs/impact-analysis/24067901/04-toolbar-dimensions.png)

*Figure 4: Recalculation of toolbar dimensions when extra tools are added.*

Within `addTool(String toolTip)`, line 1761 recalculates the toolbar dimensions, while line 1762 calls `IJ.getInstance().pack()` to repack the main application window.

![Figure 5 - Adding custom toolbar tools](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_shaif/docs/impact-analysis/24067901/05-toolbar-addtool.png)

*Figure 5: The addTool() method recalculates toolbar dimensions and repacks the main window.*

This behaviour could override user-selected window dimensions after resizing is enabled.

Therefore, `addTool()` is included in the SIS as an expected modification target. The proposed modification should preserve the user's selected dimensions where possible while ensuring sufficient space for newly added tools.

#### B1.4 – S3: Removing Custom Toolbar Tools

**File:** `ij/gui/Toolbar.java`

**Method:** `removeTools()`

A repository-wide keyword search for `IJ.getInstance().pack()` identified another occurrence within the `removeTools()` method.

When extra tools are removed, the method resets the number of extra tools, recalculates the toolbar dimensions and calls `IJ.getInstance().pack()` at line 1585.

![Figure 7 - Removing custom toolbar tools](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_shaif/docs/impact-analysis/24067901/07-toolbar-removetools.png)

*Figure 7: The removeTools() method recalculates toolbar dimensions and repacks the main window.*

Similar to `addTool()`, this behaviour could override user-selected window dimensions. Therefore, `removeTools()` is included in the SIS to maintain consistent resizing behaviour when custom tools are removed.

#### B1.5 – SIS Summary

The proposed SIS consists of three modification areas across two Java source files:

- `ij/ImageJ.java` – Main window initialization.
- `ij/gui/Toolbar.java` – `addTool(String toolTip)`.
- `ij/gui/Toolbar.java` – `removeTools()`.

The toolbar sizing methods and other interface components are not currently identified as direct modification targets. Instead, they are considered additional candidates for inspection and regression testing in Section B3.

No application source code has been modified as part of this pre-implementation impact analysis.

---

### B2. Dependency Analysis with Tools

Three analysis techniques were used to investigate the dependencies of the SIS:

1. Static reference analysis using Antigravity.
2. Repository-wide source code searches using Git grep.
3. Version history analysis using Git log.

AI assistance and manual source code inspection were used as supplementary techniques.

#### B2.1 – Static Analysis Using Find All References

**Tool:** Antigravity IDE – Find All References

The Find All References feature was used to identify methods that call or reference the `addTool()` and `removeTools()` methods in `ij/gui/Toolbar.java`.

**Analysis of addTool(String toolTip)**

The static analysis identified four references, consisting of the method declaration and three call sites.

![Figure 10 - Static analysis of addTool](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_shaif/docs/impact-analysis/24067901/10-static-analysis-addtool.png)

*Figure 10: Find All References results for the addTool() method.*

The identified call sites correspond to the following candidate calling components:

| Calling Component | File Path | Call Site |
|---|---|---|
| `addMacroTool()` – first overload | `ij/gui/Toolbar.java` | Line 1845 |
| `addMacroTool()` – second overload | `ij/gui/Toolbar.java` | Line 1866 |
| `addPlugInTool()` | `ij/gui/Toolbar.java` | Line 1929 |

These methods depend directly on `addTool()` when installing macro tools and plugin tools.

Modifying the window repacking behaviour within `addTool()` may therefore affect these methods and their associated workflows. The identified callers are included as Level 1 regression testing candidates in the CIS.

**Analysis of removeTools()**

The Find All References feature was also used to investigate the `removeTools()` method.

![Figure 11 - Static analysis of removeTools](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_shaif/docs/impact-analysis/24067901/11-static-analysis-removetools.png)

*Figure 11: Find All References results for the removeTools() method.*

The analysis identified three references, consisting of the method declaration and two calls from `itemStateChanged(ItemEvent e)`.

| Calling Component | Line | Associated Functionality |
|---|---|---|
| `Toolbar.itemStateChanged()` | 1518 | Remove Custom Tools |
| `Toolbar.itemStateChanged()` | 1520 | Restore Startup Tools |

Both user actions depend on `removeTools()` through the event handler. Changes to its window repacking behaviour may therefore affect these operations.

The `itemStateChanged()` method is included as a Level 1 regression testing candidate.

#### B2.2 – Source Code and Dependency Search Using Git Grep

**Tool:** Git grep

A repository-wide keyword search was performed to locate explicit calls to `IJ.getInstance().pack()`, which repack the main ImageJ application window.

The following command was executed:

```powershell
git --no-pager grep -n -F "IJ.getInstance().pack()" -- ij
```

![Figure 6 - Window repacking dependency search](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_shaif/docs/impact-analysis/24067901/06-pack-dependency-search.png)

*Figure 6: Repository-wide search for explicit main window repacking calls.*

The search identified two matching locations:

| File Path | Method | Line |
|---|---|---|
| `ij/gui/Toolbar.java` | `removeTools()` | 1585 |
| `ij/gui/Toolbar.java` | `addTool(String toolTip)` | 1762 |

These findings support the inclusion of both methods in the SIS because their window repacking behaviour could override user-selected window dimensions.

The search only establishes occurrences of the specified expression and does not guarantee that every possible window repacking operation has been identified.

Additional searches were performed to investigate direct and indirect method-call dependencies:

```powershell
git grep -n "addTool(" -- ij/gui/Toolbar.java
git grep -n "addMacroTool(" -- ij/plugin/MacroInstaller.java
git grep -n "addPlugInTool(" -- ij/plugin/tool/PlugInTool.java
```

![Figure 16 - Additional dependency verification](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_shaif/docs/impact-analysis/24067901/16-dependency-verification.png)

*Figure 16: Verification of additional method-call sites in the local repository.*

The search results identified the following call sites:

| File Path | Method Call | Line |
|---|---|---|
| `ij/gui/Toolbar.java` | `addTool(name)` | 1845 |
| `ij/gui/Toolbar.java` | `addTool(name)` | 1866 |
| `ij/gui/Toolbar.java` | `instance.addTool(nameAndIcon)` | 1929 |
| `ij/plugin/MacroInstaller.java` | `tb.addMacroTool(...)` | 169 |
| `ij/plugin/MacroInstaller.java` | `tb.addMacroTool(...)` | 176 |
| `ij/plugin/tool/PlugInTool.java` | `Toolbar.addPlugInTool(this)` | 11 |

Manual inspection of the enclosing method declarations confirmed the following relationships:

- `MacroInstaller.install()` is declared at line 70 and calls the `Toolbar.addMacroTool()` overloads at lines 169 and 176.
- The `Toolbar.addMacroTool()` overloads call `addTool(name)` at lines 1845 and 1866.
- `PlugInTool.run(String)` is declared at line 10 and calls `Toolbar.addPlugInTool(this)` at line 11.
- `Toolbar.addPlugInTool(PlugInTool)` is declared at line 1925 and calls `instance.addTool(nameAndIcon)` at line 1929.

These findings support the following candidate ripple paths:

- `Toolbar.addTool()` → `Toolbar.addMacroTool()` → `MacroInstaller.install()`.
- `Toolbar.addTool()` → `Toolbar.addPlugInTool()` → `PlugInTool.run(String)`.

The arrows represent outward impact propagation rather than the actual direction of method execution.

These paths indicate that the proposed changes may indirectly affect macro and plugin installation workflows.

The method declarations and call sites were manually inspected to verify the relationships. Git grep was used to locate the relevant expressions, while source code inspection established their enclosing methods and context.

#### B2.3 – Version History Analysis Using Git Log

**Tool:** Git log

Version history analysis was performed to investigate whether `ImageJ.java` and `Toolbar.java` had previously been modified together.

The following command was executed:

```powershell
git --no-pager log -5 --oneline --name-only -- ij/ImageJ.java ij/gui/Toolbar.java
```

![Figure 12 - Git version history analysis](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_shaif/docs/impact-analysis/24067901/12-git-history.png)

*Figure 12: Five recent commits affecting the selected SIS files.*

The five displayed commits listed changes to `ij/ImageJ.java`, while none listed changes to `ij/gui/Toolbar.java` within the path-filtered results.

Therefore, no historical co-change between the two files was established within this limited sample.

However, this does not demonstrate that the files are independent. Source code inspection identified runtime interactions between the toolbar and the main application window through calls to `IJ.getInstance().pack()`.

Git history analysis was therefore used as supplementary evidence. No additional CIS components were included solely on the basis of the five displayed commits.

#### B2.4 – Summary of Dependency Analysis Findings

| Analysis Technique | Main Findings |
|---|---|
| Find All References | Identified direct references and call sites associated with `addTool()` and `removeTools()`. |
| Git grep | Located window repacking calls and additional macro and plugin installation call sites. |
| Git log | No historical co-change was established between the selected files within the five-commit sample. |
| Manual source code inspection | Provided context for toolbar sizing, conditional repacking, enclosing method declarations and event listener relationships. |

The combined findings indicate that the proposed change may affect toolbar sizing, custom tool management, macro installation, plugin installation and event-driven toolbar operations.

These findings are used to construct the CIS and ripple impact graph in Section B3.

AI assistance was used to suggest potential dependencies and organize the analysis. Suggested call sites were checked against repository search results and source code inspection. AI-assisted candidates are identified in the CIS table, and the prompts used are documented in the AI Assistance Disclosure section.

---

### B3. Build the Candidate Impact Set (CIS) with Ripple Levels

The Candidate Impact Set was constructed using the findings from source code inspection, static reference analysis and repository-wide keyword searches presented in Sections B1 and B2.

The consolidated impact table includes the SIS starting points and the additional components predicted to be affected by the proposed change.

The ripple levels are defined as follows:

- **Level 0:** SIS components expected to require direct modification.
- **Level 1:** Components directly dependent on or affected by the SIS.
- **Level 2:** Components indirectly affected through Level 1 dependencies.

#### B3.1 – SIS and Candidate Impact Set Table

| ID | Component and File Path | Dependency Type | Ripple Level | How It Was Identified | Action |
|---|---|---|---:|---|---|
| S1 | Main window initialization in `ij/ImageJ.java` | N/A – SIS starting point | 0 | Inspection of the resizing restriction and window layout (Figures 1 and 2). AI-assisted analysis. | Modify |
| S2 | `addTool(String toolTip)` in `ij/gui/Toolbar.java` | N/A – SIS starting point | 0 | Inspection of toolbar dimension recalculation and window repacking (Figures 4 and 5). AI-assisted suggestion. | Modify |
| S3 | `removeTools()` in `ij/gui/Toolbar.java` | N/A – SIS starting point | 0 | Git grep and manual inspection of window repacking (Figures 6 and 7). AI-assisted suggestion. | Modify |
| L1-A | Status bar and status line layout in `ij/ImageJ.java`; `ij/gui/ProgressBar.java` | Configuration (UI layout) | 1 | Inspection of BorderLayout and progress bar sizing methods (Figures 2, 8 and 9). AI-assisted suggestion. | Retest only |
| L1-B | `getPreferredSize()` and `getMinimumSize()` in `ij/gui/Toolbar.java` | Data | 1 | Both methods read the shared dimension variable `ps`, which is updated by the SIS methods (Figures 3, 5 and 7). AI-assisted suggestion. | Retest only |
| L1-C | `addMacroTool()` overloads in `ij/gui/Toolbar.java` | Call | 1 | Find All References and Git grep identified calls to `addTool()` at lines 1845 and 1866 (Figures 10 and 16). AI-assisted suggestion. | Retest only |
| L1-D | `addPlugInTool()` in `ij/gui/Toolbar.java` | Call | 1 | Find All References and Git grep identified the call to `instance.addTool()` at line 1929 (Figures 10 and 16). AI-assisted suggestion. | Retest only |
| L1-E | `itemStateChanged(ItemEvent e)` in `ij/gui/Toolbar.java` | Call | 1 | Find All References identified two calls to `removeTools()` at lines 1518 and 1520 (Figures 11 and 13). AI-assisted suggestion. | Retest only |
| L2-A | `install()` in `ij/plugin/MacroInstaller.java` | Call | 2 | Git grep identified calls to the `addMacroTool()` overloads at lines 169 and 176 (Figure 16). Manual inspection confirmed the enclosing method declaration at line 70. AI-assisted suggestion. | Retest only |
| L2-B | `run(String)` in `ij/plugin/tool/PlugInTool.java` | Call | 2 | Git grep identified the call to `Toolbar.addPlugInTool(this)` at line 11 (Figure 16). Manual inspection confirmed the enclosing method declaration at line 10. AI-assisted suggestion. | Retest only |
| L2-C | Remove Custom Tools and Restore Startup Tools menu actions in `ij/gui/Toolbar.java` | Call (event callback) | 2 | Inspection of the event handler and listener registration through `addItem()` at line 1411 (Figures 13 and 14). AI-assisted suggestion. | Retest only |

The three Level 0 components are proposed modification targets, while the eight additional Level 1 and Level 2 candidate groups are classified as retest only based on the available evidence.

The layout-related components represent UI regression testing candidates rather than direct method-call dependencies. The menu actions represent indirect event-driven impacts rather than ordinary Java method calls.

The macro and plugin installation paths were manually checked by inspecting their enclosing method declarations and relevant call sites. This confirms the relationships between the SIS methods and the Level 2 candidate components.

#### B3.2 – Progress Bar Dependency Analysis

The progress bar was investigated because it is contained within the status bar of the main application window and may be affected by changes to the window dimensions.

The `getPreferredSize()` method in `ij/gui/ProgressBar.java` returns a dimension based on `canvasWidth` and `canvasHeight`.

![Figure 8 - Progress bar sizing](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_shaif/docs/impact-analysis/24067901/08-progressbar-sizing.png)

*Figure 8: The getPreferredSize() method defines the preferred dimensions of the progress bar.*

Further inspection of the constructor and `init()` method revealed that the progress bar dimensions are assigned during initialization.

![Figure 9 - Progress bar initialization](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_shaif/docs/impact-analysis/24067901/09-progressbar-initialization.png)

*Figure 9: Initialization of the progress bar dimensions.*

The proposed change does not require the progress bar itself to stretch dynamically. Therefore, `ProgressBar.java` is included as a regression testing candidate rather than a direct modification target.

Regression testing should verify that the progress bar remains visible, correctly positioned and functional when the main application window is resized or maximized.

#### B3.3 – Ripple Effect Analysis

The dependency analysis identified five main candidate ripple paths.

**Path 1 – Toolbar Sizing**

`Toolbar.addTool()` / `Toolbar.removeTools()` → `getPreferredSize()` and `getMinimumSize()`

Both SIS methods update the shared dimension variable `ps`, which is read by the toolbar sizing methods.

**Path 2 – Macro Installation**

`Toolbar.addTool()` → `Toolbar.addMacroTool()` → `MacroInstaller.install()`

Changes to the window repacking behaviour in `addTool()` may indirectly affect the macro installation workflow.

**Path 3 – Plugin Installation**

`Toolbar.addTool()` → `Toolbar.addPlugInTool()` → `PlugInTool.run(String)`

Plugin installation depends indirectly on `addTool()` through `addPlugInTool()`. Therefore, plugin installation should be retested following the proposed modification.

**Path 4 – Custom Tool Management**

`Toolbar.removeTools()` → `Toolbar.itemStateChanged()` → Tool-switch menu actions

The removal of custom tools and restoration of startup tools may be affected through event-driven toolbar operations.

**Path 5 – Main Window Layout**

Main window initialization in `ImageJ.java` → Status bar, status line and progress bar layout

Enabling window resizing may affect the positioning and visibility of components managed by the main window layout.

#### B3.4 – Ripple Impact Graph

The following ripple impact graph illustrates the predicted propagation of impact from the three SIS modification areas to the Level 1 and Level 2 candidate components.

![Figure 17 - Ripple impact graph](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_shaif/docs/impact-analysis/24067901/17-ripple-impact-graph.png)

*Figure 17: Ripple impact graph for the proposed resizable ImageJ main application window.*

The arrows represent outward propagation of potential impact rather than the runtime execution direction of method calls.

Solid arrows represent call or shared data dependencies, while dashed arrows represent layout or event-driven impacts.

The graph distinguishes proposed modification targets from components requiring regression testing.

#### B3.5 – Impact Set Summary

| Category | Number of Component Groups | Proposed Action |
|---|---:|---|
| Level 0 – Starting Impact Set | 3 | Modify |
| Level 1 – Direct Impact | 5 | Retest only |
| Level 2 – Indirect Impact | 3 | Retest only |
| **Total** | **11** | **3 modification groups and 8 regression testing groups** |

The analysis predicts three direct modification areas and eight additional regression testing groups.

Some groups contain multiple methods or UI components. Therefore, these figures represent grouped analysis targets rather than individual method or file counts.

The estimates remain provisional because the proposed change has not been implemented.

---

### B4. Check Your Estimate

The estimated impact sets were reviewed using source code inspection and repository search results to evaluate the identified dependency relationships and potential limitations in the CIS.

#### B4.1 – Manual Dependency Trace: Plugin Installation

The plugin installation workflow was selected to investigate a dependency path from a Starting Impact Set component to a Level 2 candidate.

| Ripple Level | Component | File Path | Source Code Evidence |
|---|---|---|---|
| Level 0 (SIS) | `addTool(String toolTip)` | `ij/gui/Toolbar.java` | Lines 1761–1762 recalculate toolbar dimensions and repack the main window. |
| Level 1 | `addPlugInTool(PlugInTool)` | `ij/gui/Toolbar.java` | Method declaration at line 1925; line 1929 calls `instance.addTool(nameAndIcon)`. |
| Level 2 | `run(String)` | `ij/plugin/tool/PlugInTool.java` | Method declaration at line 10; line 11 calls `Toolbar.addPlugInTool(this)`. |

**Predicted outward impact path:**

`Toolbar.addTool()` → `Toolbar.addPlugInTool()` → `PlugInTool.run(String)`

**Runtime call direction:**

`PlugInTool.run(String)` → `Toolbar.addPlugInTool()` → `Toolbar.addTool()`

The repository search results in Figure 16 establish the relevant call sites. Manual source code inspection confirmed the enclosing method declarations.

Within `addTool()`, the toolbar dimensions are recalculated and the main window is repacked when additional toolbar space is required and the relevant condition is satisfied.

Consequently, modifying the repacking behaviour may indirectly affect plugin installation. Both Level 1 and Level 2 components should undergo regression testing to ensure that plugin tools remain correctly installed, displayed and functional.

#### B4.2 – Manual Dependency Trace: Macro Installation

The macro installation workflow was also inspected to verify another dependency path from the SIS to a Level 2 candidate.

| Ripple Level | Component | File Path | Source Code Evidence |
|---|---|---|---|
| Level 0 (SIS) | `addTool(String toolTip)` | `ij/gui/Toolbar.java` | Lines 1761–1762 recalculate toolbar dimensions and repack the main window. |
| Level 1 | `addMacroTool()` overloads | `ij/gui/Toolbar.java` | The overloads call `addTool(name)` at lines 1845 and 1866. |
| Level 2 | `install()` | `ij/plugin/MacroInstaller.java` | Method declaration at line 70; calls `tb.addMacroTool(...)` at lines 169 and 176. |

**Predicted outward impact path:**

`Toolbar.addTool()` → `Toolbar.addMacroTool()` → `MacroInstaller.install()`

**Runtime call direction:**

`MacroInstaller.install()` → `Toolbar.addMacroTool()` → `Toolbar.addTool()`

Manual source inspection confirmed that `MacroInstaller.install()` is declared at line 70 and contains the macro-tool registration calls at lines 169 and 176.

This establishes the relationship between macro installation and the toolbar registration methods. Changes to the toolbar repacking behaviour may therefore affect macro-tool installation and should be included in regression testing.

#### B4.3 – Additional Event-Driven Dependency Verification

An additional manual investigation was performed to examine the relationship between `removeTools()` and toolbar menu events.

Source code inspection revealed that `itemStateChanged(ItemEvent e)` calls `removeTools()` at lines 1518 and 1520 when the user selects Remove Custom Tools or Restore Startup Tools.

![Figure 13 - Manual dependency trace](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_shaif/docs/impact-analysis/24067901/13-manual-dependency-trace.png)

*Figure 13: The itemStateChanged() method calls removeTools() for custom tool management operations.*

Further inspection identified that the `addItem(String name)` method registers the toolbar as an item listener through `item.addItemListener(this)` at line 1411.

![Figure 14 - Event listener registration](https://raw.githubusercontent.com/krup13/ImageJ-SME/assignment_shaif/docs/impact-analysis/24067901/14-event-listener.png)

*Figure 14: Registration of the toolbar event listener through the addItem() method.*

This supports the following event-driven impact path:

`Toolbar.removeTools()` → `Toolbar.itemStateChanged()` → Tool-switch menu actions

Unlike the plugin and macro installation paths, this relationship involves an event callback rather than a conventional sequence of direct method calls.

The findings support the inclusion of custom tool removal and startup tool restoration in the CIS.

#### B4.4 – Potential False Positive Impact Set (FPIS)

**Component:** Progress bar initialization logic

**File:** `ij/gui/ProgressBar.java`

**Method:** `init()`

The progress bar was included as part of the Level 1 layout regression testing group because it is positioned within the main application window.

However, source code inspection in Figures 8 and 9 shows that its preferred dimensions are based on values assigned during initialization. The proposed change does not require the progress bar itself to resize dynamically.

Therefore, its internal initialization logic may be unaffected by the proposed change and represents a likely false positive.

The progress bar should remain a regression testing candidate until testing confirms that its positioning, visibility and functionality remain correct.

#### B4.5 – Potential Discovered Impact Set (DIS)

**Component:** External macro and third-party plugin implementations

External macros or third-party plugins may contain assumptions about the original fixed-size ImageJ main window or may interact with its dimensions through the ImageJ API.

These dependencies may not be detected by Find All References or Git grep because external plugin implementations are not necessarily contained within the analysed repository.

Although macro and plugin installation methods are included in the CIS, individual external macro and plugin implementations have not been enumerated.

These external implementations represent possible DIS candidates if compatibility issues are identified during implementation or testing.

#### B4.6 – Evaluation of the Impact Estimate

The available source code evidence supports the predicted toolbar sizing and event-driven dependencies. Repository search results and manual source inspection also support the proposed macro and plugin installation paths.

However, static analysis and keyword searches cannot guarantee that every runtime dependency has been identified.

The potential FPIS and DIS candidates demonstrate that the estimated CIS may contain unnecessary testing targets while overlooking dependencies outside the repository.

As no implementation has been performed, the FPIS and DIS remain provisional rather than confirmed impact sets.

---

### B5. Effort, Risk and Tool Reflection

#### B5.1 – Estimated Size and Effort of the Change

Based on the SIS identified in Section B1 and the consolidated impact table presented in Section B3, the proposed change is estimated to require three direct modification areas across two Java source files and eight regression testing groups.

| Category | Estimated Number | Required Action |
|---|---:|---|
| Starting Impact Set (Level 0) | 3 | Modify |
| Direct Candidate Impacts (Level 1) | 5 | Retest only |
| Indirect Candidate Impacts (Level 2) | 3 | Retest only |
| **Total** | **11** | **3 modification areas and 8 regression testing groups** |

The implementation effort is estimated to be moderate.

Although enabling window resizing involves a relatively small change to `ImageJ.java`, additional modifications are expected in the `addTool()` and `removeTools()` methods to preserve user-selected window dimensions.

Further effort is required to verify toolbar sizing, status bar layout, progress bar functionality, macro installation, plugin installation and custom tool management.

These estimates represent grouped analysis targets rather than individual Java files or methods, consistent with the impact table and ripple impact graph in Section B3.

#### B5.2 – Risk Assessment

**Overall Risk Rating: Medium**

The proposed change is classified as medium risk because it affects the main application window and its interactions with several dependent UI components and tool installation workflows.

| Potential Risk | Possible Consequence | Proposed Mitigation |
|---|---|---|
| Incorrect minimum window dimensions | Toolbar components may become clipped or inaccessible. | Test different window dimensions and establish an appropriate minimum size. |
| Existing window repacking behaviour | User-selected dimensions may be overridden when custom tools are added or removed. | Test the `addTool()` and `removeTools()` workflows after resizing. |
| Incorrect UI component positioning | The status line or progress bar may become incorrectly positioned or partially hidden. | Perform visual and functional regression testing at different window sizes. |
| Macro and plugin compatibility | External tools may behave unexpectedly following changes to window management. | Retest macro and plugin installation workflows. |
| Platform-specific behaviour | Window resizing and maximizing may behave differently across operating systems. | Perform compatibility testing on supported operating systems where available. |

The risk is not considered low because the dependency analysis identified multiple direct and indirect impacts beyond the main window initialization.

The group's previous legacy system assessment also identified that automated tests were disabled in the Maven build configuration examined during that assessment. This increases the importance of manual regression testing if the current configuration remains unchanged.

Furthermore, the successful Maven build recorded during this analysis used the `-DskipTests` option. Therefore, the successful build establishes that the existing application can be built and launched, but does not establish that the proposed change or affected workflows have passed regression testing.

The risk is not considered high because the proposed change is primarily limited to UI and window management behaviour rather than a major architectural redesign or modification of core image processing algorithms.

#### B5.3 – Tool Reflection

The analysis techniques described in Section B2 were evaluated according to their strengths and limitations.

| Tool or Technique | Strength | Limitation |
|---|---|---|
| Antigravity – Find All References | Identifies source code references to specific methods, helping locate direct callers and establish method-level dependencies. | May not identify all indirect runtime relationships, dynamically loaded plugins or external dependencies. |
| Git grep | Quickly searches the repository for specific source code expressions and provides file paths and line numbers. | Text-based matches do not establish complete semantic relationships or execution paths without manual inspection. |
| Git log | Provides historical evidence of changes to selected files and helps investigate potential co-change relationships. | Historical changes do not necessarily represent current dependencies, and the five-commit sample is limited. |
| Manual Source Code Inspection | Allows dependency relationships, conditional behaviour and event listener registration to be examined in context. | Time-consuming and dependent on the analyst's understanding of the source code. |
| ChatGPT (AI-assisted analysis) | Helps suggest potential dependencies, organize impact sets and interpret source code findings. | May suggest incorrect or incomplete relationships, requiring independent verification against the repository. |

Using multiple techniques improves the reliability of the impact analysis because the limitations of one technique can be addressed through another.

For example, Find All References identified method references, Git grep confirmed specific call sites, and manual inspection provided additional context for understanding dependency relationships.

#### B5.4 – Overall Assessment

The proposed change appears technically feasible based on the available source code evidence.

The analysis estimates three direct modification areas and eight additional regression testing groups, with an overall medium risk rating.

However, these findings remain provisional because the proposed change has not been implemented or tested. The Actual Impact Set, False Positive Impact Set and Discovered Impact Set require further verification.

The impact analysis provides a structured basis for planning the proposed maintenance activity and reducing the likelihood of unexpected regression issues.

---

## AI Assistance Disclosure

**AI Tool Used:** OpenAI ChatGPT

### Purpose of AI Assistance

ChatGPT was used as a supplementary tool to assist with:

- Identifying potential source code dependencies.
- Suggesting components for the SIS and CIS.
- Interpreting source code screenshots and Git command outputs.
- Organizing ripple levels and dependency relationships.
- Refining the editable Draw.io ripple impact graph.
- Structuring, drafting and reviewing the impact analysis report.

### Representative Prompts Used (Edited for Clarity)

The following are representative examples of prompts used to support the impact analysis. They have been edited for clarity and are not presented as verbatim conversation transcripts.

1. "Guide me through the individual impact analysis assignment. I have forked and cloned the ImageJ repository in Antigravity, created a separate branch, and selected the resizable main application window as my proposed change request. Explain the required tasks and recommend a suitable workflow."

2. "Review the proposed Draw.io ripple impact graph and suggest improvements to its structure, readability, and accuracy based on the identified source code dependencies."

3. "Review the complete impact analysis report against the assignment requirements. Identify missing information, weaknesses in the analysis, and specific areas that require improvement."

### Verification of AI Findings

AI-generated suggestions were treated as preliminary findings rather than automatically accepted as correct.

Potential dependencies were investigated using Antigravity Find All References, Git grep, Git log and manual source code inspection.

AI-assisted candidates are identified in the CIS table in Section B3. The relevant repository search results and source code evidence are included in the report.

### Limitations of AI Assistance

AI-generated suggestions may contain incorrect assumptions, incomplete dependency paths or inaccurate interpretations of source code.

Therefore, repository evidence and independent source code verification were used as the primary basis for the impact analysis.

ChatGPT was used as a supplementary tool and not as the sole dependency analysis technique.

### Scope of Work

This report presents a pre-implementation impact analysis. All proposed source code modifications, regression testing activities and actual impact sets remain subject to further implementation and verification.

No application source code was modified as part of this analysis.