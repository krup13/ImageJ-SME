# Change Request (CR): Let users choose how many files appear in File -> Open Recent, which is currently fixed at 15.

**Student:** Oi Zhen Hau (S2111927)\
**Branch:** `assignment_OiZhenHau`\
**Codebase:** ImageJ 1.54u9 (fork `krup13/ImageJ-SME`)


## Part A: Impact Analysis in the Maintenance Process

### A1. Describe and classify the CR

**CR:** In ImageJ the *File -> Open Recent* submenu always keeps the last **15** files, because the limit is a hard-coded constant (`Menus.MAX_OPEN_RECENT_ITEMS = 15`). The change adds an **"Open Recent items"** field to *Edit -> Options -> Misc...*, so users can choose how many recent files to keep, without being limited by a fixed number of files. The value is saved between sessions.


**Classification: Perfective** (ISO/IEC 14764).
- Perfective maintenance makes *improvements* to a working system, such as to **user experience**, processing efficiency or maintainability. This CR improves the user experience of *File -> Open Recent*, so that the users who open many files can keep a longer history, and others can shows fewer files in the File -> Open Recent list.
- It is **not corrective**. The 15-item menu is not a processing or performance *failure*, because it works exactly as designed.
- It is also **not adaptive**. This is because nothing in ImageJ's data or processing environment such as Operating System (OS), Java version, hardware has changed.
- It is also **not preventive**, because it doesn't modify the code to prevent future problems.


- As you can see from the image below, the *Open Recent* only consist a list of 15 file, which are blobs.tif, blobs**1**.tif, blobs**2**.tif, ..., blobs**N - 1**.tif file, where *N* is an integer ranging from N >= 1 and N <= 14.

![Open Recent before opening the 16th file](https://github.com/krup13/ImageJ-SME/blob/assignment_OiZhenHau/docs/impact-analysis/S2111927/screenshot/a1-before-open-recent.png?raw=true)

- When blobs**15**.tif or the 16th file was *Open*, the oldest recently open file will be removed from the list, which is **blobs.tif** file as shown in the image below.

![Process of Opening the 16th file](https://github.com/krup13/ImageJ-SME/blob/assignment_OiZhenHau/docs/impact-analysis/S2111927/screenshot/open-16th-file.png?raw=true)

![Open Recent after opening the 16th file](https://github.com/krup13/ImageJ-SME/blob/assignment_OiZhenHau/docs/impact-analysis/S2111927/screenshot/a1-after-open-recent.png?raw=true)


### A2. Position Impact Analysis in the Maintenance Process

IEEE/EIA 1219 has seven phases: Problem Identification -> **Analysis** -> Design -> Implementation -> System Test -> Acceptance Test -> Delivery.

- **Inputs:** The inputs are the **Modified Request (MR)**, which is my CR, which was described and classified in A1, the **project documents**, which is the README, Javadoc, `IJ_Props.txt` and the **repository information**, which is the ImageJ source at 1.54u9 plus its git history.
- **What the phase does:**
  - **Feasibility analysis** determines the *impact* of the change, other possible solutions, short and long-term cost, and benefits.
  - **Detailed analysis** identifies the firm modification requirements, the *software components involved*, a test strategy and an implementation plan.
- **Outputs:** The phase produces a feasibility report, a detailed analysis report, an initial modification report, a test strategy and an implementation plan. Part B of this report covers these outputs.
- **Decision it supports for my CR:**
  - It helps decide whether the CR should be approved, by checking if the change is worth its cost and risk.
  - If approved, it shows us that **which components must be modified** and **which must be regression tested** to make sure they still work.
  - It also decides how the change will be tested. Testing must be done by hand, because ImageJ's automatic unit tests are switched off.


### A3. Define the impact sets

The below shows the set type, with its definition and what it contains for my CR.

| Set | Definition | Contains in CR |
|---|---|---|
| **Starting Impact Set (SIS)** | The parts of the code we expect to change at the start, before checking what depends on them. | `Menus.java` (the constant and its 3 methods), `Options.miscOptions()`, `Prefs.java` (new preference key). |
| **Candidate Impact Set (CIS)** | The SIS plus all other components that might be affected by the change. | SIS + Opener, RecentOpener, Executer, ImageJ, IJ_Props.txt, IJ_Prefs.txt, Commands, DragAndDrop, OtherInstance, macros using `run("<path>")`. |
| **Actual Impact Set (AIS)** | The component that actually change or are affected once the change was made. | Known only after implementation. Expected: the SIS plus `IJ_Prefs.txt` format behaviour. |
| **Discovered Impact Set (DIS)** | Components that were actually affected but the analysis did not predict, which is in the AIS but not in the CIS. | The possible examples are outside plugins that still use the old fixed value `15`, and the *Edit -> Options -> Misc...* dialog, which no tool found because `Options` is only linked by text in `IJ_Props.txt`. |
| **False Positive Impact Set (FPIS)** | Items that were predicted to be affected but turned out not to be. | `ImageJ.actionPerformed()`, and `Toolbar`/`LutLoader`, which jdeps links to `Menus` only for other menus. |


### A4. Traceability versus dependency analysis

- **Traceability analysis** follows links *between artefacts* across the life cycle, which is from a requirement to the design docs, the code and the tests.
  - Gotel & Finkelstein describe it as following the life of a requirement both forwards and backwards.
  - Bohner & Arnold describe it as linking related work products, such as a requirement to its design and code.
  - It is mainly **horizontal** traceability, meaning links *between* different models. It only works if those artefacts and the links between them exist.
- **Dependency analysis** follows links *within the code itself*, such as which method calls which (**vertical** traceability). Examples are who calls a method, who reads or writes a field, and which classes use which.
  - It works on **syntactic** dependencies, using a **call graph** (A -> B means A calls B) or a **program dependency graph**, which shows which statements use the same data and which statements control whether others run.
  - It needs only the source or bytecode.


## Part B: Performing the Impact Analysis

### B1. Identify the SIS

| Number | Component (file, method or fields) | Expected To Change | How I found it |
|---|---|---|---|
| S1 | `ij/Menus.java` -> `MAX_OPEN_RECENT_ITEMS` at Line 47 | Replace the `final` constant with a value read from Prefs.java | Ctrl + Shift + F and Keyword search for `"Open Recent"` -> `Menus.java` at Line 430 -> trace the MAX_OPEN_RECENT_ITEMS constant and was located at Line 47 |
| S2 | `ij/Menus.java`: `addOpenRecentSubMenu()` between the Lines 428 and 438 | When ImageJ is opened, load up to *N* saved file paths such as `recent00`, `recent01`, and so on instead of the fixed limit of 15. | Read the code around Line 429, where the Open Recent submenu is built. |
| S3 | `ij/Menus.java`: `addOpenRecentItem()` between the Line 1463 and Line 1477 | When a file is opened, remove the oldest files until the list has fewer than *N*, then add the new file at the top. | Search `Menus.java` at Line 112, *File -> Open...* at the UI calls the `Commands.java` at Line 27 and creates `new Opener().open()` located in the `Opener.java` at Line 75, and finally it adds the file to the menu with the call of `Menus.addOpenRecentItem(path)` |
| S4 | `ij/Menus.java`: `savePreferences()`, located between Lines 1710 and 1728 | When ImageJ is closed, save at most *N* file paths. The saved names only have 2 digits, which is from `recent00` to `recent99`, so *N* cannot be more than 100. | Searched for where the `recent00`, `recent01`, ... entries are saved. |
| S5 | `ij/plugin/Options.java`: `miscOptions()`, located between Lines 33 and 93. | Add a number box called "Open Recent items" to the *Edit -> Options -> Misc…* window, and save the number the user types. | Followed *Edit -> Options -> Misc...* in the code, which located at line 108 of `IJ_Props.txt`. It links this menu item to `ij.plugin.Options("misc")`, which runs the `miscOptions()` method. |
| S6 | `ij/Prefs.java`: a new saved setting is added, for example `Prefs.get("recent.max", 15)`. | Remember the number the user chose, so it is still the same the next time ImageJ is opened. | Read how the other *Misc* options are saved when ImageJ is closed. This is done by `Prefs.savePreferences()` on Lines 491 to 520. |


### B2. Dependency analysis with tools

**Tool 1: `jdeps` (static, JDK 21), class-level dependency graph**

```bash
jdeps -verbose:class -filter:none ij.jar | grep -E "\-> ij\.(Menus|RecentOpener|io\.Opener|plugin\.Options) "
```

![Jdeps Output: Classes that depend on Menus and Opener](https://github.com/krup13/ImageJ-SME/blob/assignment_OiZhenHau/docs/impact-analysis/S2111927/screenshot/b2-jdeps-chain.png?raw=true)

![Jdeps Output: 35 classes depend on Menus, 0 depend on Options, and 24 depend on Opener](https://github.com/krup13/ImageJ-SME/blob/assignment_OiZhenHau/docs/impact-analysis/S2111927/screenshot/b2-jdeps-counts.png?raw=true)

What it shows:
- **35 classes depend on `ij.Menus`.** These include Executer, ImageJ, Opener, RecentOpener, Prefs, Toolbar, LutLoader, CommandFinder, Macro_Runner and more.
- **24 classes depend on `ij.io.Opener`.** These include Commands, DragAndDrop, OtherInstance and FolderOpener.
- **`ij.RecentOpener` is used only by `ij.ImageJ`.**
- **`ij.plugin.Options` has 0 static dependents.** No Java class calls it directly. Instead, ImageJ loads it by *reflection*, using its class name from line 108 of `IJ_Props.txt`, which says `options11="Misc...", ij.plugin.Options("misc")`. Because the link is only text in a settings file, jdeps cannot see who uses it.

jdeps only works at class level, so most of the 35 classes that depend on `Menus` use *other* parts of it, such as the LUT or plugin menus, and not Open Recent. These are false positives, so I checked them at method level with Tool 2.

**Tool 2: VS Code "Find All References" (static, method/field level) + `grep`**

Right-click -> *Find All References* on `MAX_OPEN_RECENT_ITEMS`, `addOpenRecentItem`, `getOpenRecentMenu`, `openAndAddToRecent`.

This is a **backward search on the call graph**: starting from each SIS member, I find its callers, then the callers of those callers. Together with the field reads and writes, this matches the **CUD (call/use/define)** heuristic from the change-propagation part of Chapter 6.

![Find All Reference: addOpenRecentItem](https://github.com/krup13/ImageJ-SME/blob/assignment_OiZhenHau/docs/impact-analysis/S2111927/screenshot/b2-addOpenRecentItem-reference.png?raw=true)

![Find All Reference: getOpenRecentMenu](https://github.com/krup13/ImageJ-SME/blob/assignment_OiZhenHau/docs/impact-analysis/S2111927/screenshot/b2-getOpenRecentMenu-reference.png?raw=true)


| Symbol | References found |
|---|---|
| `MAX_OPEN_RECENT_ITEMS` | It is only used inside `Menus.java`, on lines 47, 430, 1473 and 1474. |
| `addOpenRecentItem()` | It is called three times in `Opener.java`: on line 75 by `open()`, on line 219 by `openMultiple()`, and on line 313 by `openAndAddToRecent()`. |
| `getOpenRecentMenu()` | It is called on line 243 of `Executer.java`, line 366 of `ImageJ.java` and line 20 of `RecentOpener.java`. |
| `openAndAddToRecent()` | It is called on line 194 of `DragAndDrop.java` and line 50 of `OtherInstance.java`. |
| `Opener.open()` and `openMultiple()` | They are called on lines 25 and 27 of `plugin/Commands.java`, which runs when the user clicks *File -> Open*. |


**Tool 3: Data dependency, where the `recentNN` keys are read and written**

```bash
grep -rn "\"recent" ij/
```

- **Where the list or recently opened file is saved:** The method `Menus.savePreferences()` saves the list, on lines 1720 to 1725. It runs when the user closes ImageJ. `ImageJ.quit()` on line 868 calls `Prefs.savePreferences()` on line 515, which then calls it.
- **Where the list is read:** The method `Menus.addOpenRecentSubMenu()` reads the list on line 431 when ImageJ is opened.
- **Where the list is kept:** The list is kept in the file `IJ_Prefs.txt`, as lines `recent00` to `recent14`. Each line holds one file path.

![IJ_Prefs.txt with the saved Open Recent list](https://github.com/krup13/ImageJ-SME/blob/assignment_OiZhenHau/docs/impact-analysis/S2111927/screenshot/b2-list-of-open-recent-file.png?raw=true)

*The Open Recent list is saved in `IJ_Prefs.txt` as `recent00` to `recent14`, one file path per line.*


**Tool 4: Version history (`git log`), co-change**

```bash
git log --format=%h -- ij/Menus.java | head -100 | while read c; do git show --name-only --format= $c; done | grep "\.java$" | sort | uniq -c | sort -rn | head -15
git log -L '/MAX_OPEN_RECENT_ITEMS = /,+1:ij/Menus.java' -s --format="%h %ad %s" --date=short
```

![git blame: the limit of 15 was last changed in 2008](https://github.com/krup13/ImageJ-SME/blob/assignment_OiZhenHau/docs/impact-analysis/S2111927/screenshot/b2-git-blame.png?raw=true)

*The figure `git blame` shows the line `MAX_OPEN_RECENT_ITEMS = 15` was last changed by Wayne Rasband on 30 Dec 2008.*

![git log: files that changed together with Menus.java](https://github.com/krup13/ImageJ-SME/blob/assignment_OiZhenHau/docs/impact-analysis/S2111927/screenshot/b2-cochange.png?raw=true)

*The figure above shows the files that changed most often in the same commits as `Menus.java`, out of its last 100 commits.*


What it shows:
- Of the last 100 commits touching `Menus.java`, **`ImageJ.java` changed in all 100**, `macro/Functions.java` in 39, `ImagePlus.java` in 23, and `Prefs.java` in 11.
- `ImageJ.java` changes in every commit only because it holds the `VERSION`/`BUILD` strings that every release bumps. This co-change is therefore *noise*, not a real dependency.
- `Prefs.java` changed together with `Menus.java` in 11 commits, so it is a real co-change partner. This supports including it in my SIS.
- The constant line was last touched in commit `452aaa35` on **2008-12-30**, so this code has been stable for about 18 years.


### B3. Candidate Impact Set (CIS) with ripple levels

| Component | Dependency type | Ripple level | How found | Action |
|---|---|---|---|---|
| `Menus.java`: the constant and the three Open Recent methods, S1 to S4 | None, because this is part of the SIS. | 0, which is the SIS. | I searched the code for "Open Recent" and followed the *File -> Open Recent* menu into the code. | **Modify.** The fixed limit of 15 is replaced by the number chosen by the user. |
| `plugin/Options.java`: `miscOptions()` | None, because this is part of the SIS. | 0, which is the SIS. | I followed *Edit -> Options -> Misc...* through line 108 of `IJ_Props.txt` to this method. | **Modify.** A new "Open Recent items" box is added to the Misc window. |
| `Prefs.java`: a new saved setting | None, because this is part of the SIS. | 0, which is the SIS. | I read how the other Misc options are saved when ImageJ is closed. | **Modify.** The user's chosen number is saved so it is kept next time ImageJ is opened. |
| `io/Opener.java`: `open()`, `openMultiple()` and `openAndAddToRecent()` | Call | 1 | Find All References on `addOpenRecentItem()` showed it is called on lines 75, 219 and 313 of this file. jdeps also showed that `Opener` depends on `Menus`. | **Retest only.** Open files and check that they are added to Open Recent correctly. |
| `RecentOpener.java`: `run()` | Call | 1 | Find All References on `getOpenRecentMenu()` showed it is called on line 20 of this file. jdeps also showed this dependency. | **Retest only.** Choose a file from Open Recent and check that it opens. |
| `Executer.java`: `openRecent()` | Call | 1 | Find All References on `getOpenRecentMenu()` showed it is called on line 243 of this file. jdeps also showed this dependency. | **Retest only.** Check that commands that open a recent file still work. |
| `ImageJ.java`: `actionPerformed()` on line 366 | Call | 1 | Find All References on `getOpenRecentMenu()`, jdeps, and the git history all linked this file to `Menus`. | **Retest only.** This is probably a false positive, because it only checks which menu was clicked, not how many items it has. |
| `IJ_Props.txt` line 108, which links the "Misc..." menu item to `Options` | Configuration | 1 | I traced it by hand, because jdeps shows that no Java class uses `Options` directly. | **Retest only.** Check that *Edit -> Options -> Misc...* still opens the correct window. |
| `IJ_Prefs.txt`, the user's preferences file with the lines `recent00`, `recent01` and so on | Data | 1 | I used grep to find where the `recent` lines are read and written, and opened the file to see them. | **Retest only.** Check that the list is saved when ImageJ is closed and loaded again when it is opened. |
| `plugin/Commands.java`, which runs *File -> Open* | Call | 2 | jdeps showed that `Commands` depends on `Opener`, and lines 25 and 27 call `Opener.openMultiple()` and `Opener.open()`. | **Retest only.** Use *File -> Open* and check the file appears in Open Recent. |
| `plugin/DragAndDrop.java`, line 194 | Call | 2 | jdeps showed that `DragAndDrop` depends on `Opener`. Line 194 calls `openAndAddToRecent()`. | **Retest only.** Drag files onto ImageJ and check they appear in Open Recent. |
| `OtherInstance.java`, line 50 | Call | 2 | jdeps showed that `OtherInstance` depends on `Opener`. Line 50 calls `openAndAddToRecent()`. | **Retest only.** Double-click an image file while ImageJ is open and check it appears in Open Recent. |
| Macros that open a file by its path, such as `run("C:\\data\\x.tif")`. These go through `IJ.run` to `Executer.runCommand()` on line 161, and then to `openRecent()`. | Call, made through a text string | 2 | I found this by reading `Executer.java` | **Retest only.** Check that a macro can still open a file that is in the Open Recent list. |
| `gui/Toolbar.java`, `plugin/LutLoader.java` and similar classes | Call | 1 | Only jdeps showed these, because they use other parts of `Menus`. | **No action.** This is a false positive, because they do not use Open Recent. |

![Ripple effect graph](https://github.com/krup13/ImageJ-SME/blob/assignment_OiZhenHau/docs/impact-analysis/S2111927/screenshot/ripple-effect-graph.png?raw=true)

*The figure above shows the ripple effect graph was drawn using Canva.*


### B4. Check your estimate

**Manual trace from the SIS to a level-2 item, using File -> Open:**

1. **Level 2:** In `ij/plugin/Commands.java`, lines 23 to 27, when the user clicks *File -> Open*, the `run("open")` method creates a new `Opener` and calls its `open()` method.
2. **Level 1:** In `ij/io/Opener.java`, lines 68 to 75, the `open()` method shows the file dialog and joins the folder and file name into a full path. It then opens the file. If the file opens without an error, it calls `Menus.addOpenRecentItem()` to add the file to the Open Recent list.
3. **SIS:** In `ij/Menus.java`, lines 1463 to 1478, the `addOpenRecentItem()` method first removes the file from the list if it is already there. Then, on lines 1473 and 1474, it checks whether the list has reached `MAX_OPEN_RECENT_ITEMS`. If it has, it removes the oldest file. This is the exact code whose behaviour changes with my CR.

So any change to the limit can be seen from *File -> Open*, and this path must be retested.

**Likely false positive:** `ImageJ.actionPerformed()` in `ImageJ.java` at line 366 appears in jdeps, Find References and git co-change. However, it only checks `item.getParent()==Menus.getOpenRecentMenu()` to decide whether to start a `RecentOpener`. It never depends on how many items the menu has, so it should not need any change. This makes it a false positive. The same applies to `Toolbar` and `LutLoader`, which use `Menus` for other menus.

**Possible DIS that the tools missed:**
- **Reflection and configuration:** The `Options` class is never called directly in the Java code. It is only created from the text `ij.plugin.Options("misc")` in `IJ_Props.txt`, line 108. Because of this, jdeps shows that **0 classes** use `Options`. A tool that only reads the code would miss that clicking *Edit -> Options -> Misc...* opens the dialog I am changing. A macro that calls `run("Misc...")` also opens the same dialog. I only found this by following the menu click in ImageJ back to the code.


### B5. Effort, risk and tool reflection

**Size:** **3 components need to be changed**: `Menus.java`, `Options.java` and `Prefs.java`. This is about 20 to 30 lines of code. **10 components need to be retested**:
- `Opener`, which adds a file to the list when it is opened.
- `RecentOpener`, which opens a file chosen from the Open Recent menu.
- `Executer`, which opens a file from the Open Recent list when a macro or command uses its path.
- `ImageJ`, which saves the list when the user quits with File -> Quit.
- `IJ_Props.txt`, which links Edit -> Options -> Misc... to the dialog.
- `IJ_Prefs.txt`, the file where the list and the new size setting are saved.
- `Commands`, which runs File -> Open.
- `DragAndDrop`, which opens files dragged into ImageJ.
- `OtherInstance`, which opens files sent from a second ImageJ window.
- Macros that open a file in the Open Recent list by its path, such as `run("C:\\data\\x.tif")`.


**Risk: Medium.** The code change is small, but there are three risks:
1. The changed code runs **when ImageJ opens and when it closes**. If there is a bug in loading or saving the settings, the user could lose their Open Recent list or their other saved settings.
2. The project has **no working unit tests**. In `pom.xml`, lines 99 and 100 set `maven.test.skip` to `true`, which turns all tests off. This means every retest must be done by hand.
3. `MAX_OPEN_RECENT_ITEMS` is a **public constant**, so plugins written by other people may use it. Changing it could break those plugins. Also, the menu works differently on macOS, because ImageJ can put its menu bar at the top of the screen. This is controlled by the `setIJMenuBar` setting, so the change should also be tested on a Mac.


**Tool reflection:**

| Tool | Strength | Limitation |
|---|---|---|
| jdeps | It is fast and shows every class in `ij.jar` that depends on another class. It does not need an IDE. | It only works at class level, so it gives many false positives. For example, 35 classes depend on `Menus`, but most do not use Open Recent. It also misses classes created from text, so it shows 0 users for `Options`. |
| VS Code Find References | It shows exactly which methods use a method or field, with line numbers. | It can only search one name at a time. It also misses calls written as text, such as macros and the menu links in `IJ_Props.txt`. |
| grep | It finds text and setting names that the other tools ignore, such as `"recent"` and the links in `IJ_Props.txt`. | It only matches text. I had to read each result myself to tell if the code reads or writes the value, or if the match is just a comment. |
| git log co-change | It shows files that often change together, even when the code does not link them. It also showed that this code has not changed for about 18 years. | The results are noisy in ImageJ. Every release changes `ImageJ.java`, and the commit messages only contain dates, so I cannot tell why the files changed together. |
| AI coding assistant | It helped me read large classes faster and pointed out dependencies that were hard to see, such as the reflection link in `IJ_Props.txt`. | It can give wrong answers, such as a wrong line number. I had to check every suggestion against the source code myself. |



## AI Declaration

I used an AI assistant, which is the Claude to help me trace and understand the code for this CR. It helped me to understand the method `addOpenRecentItem()`, `getOpenRecentMenu()` works and the `recent00`, `recent01`, ... settings are used, and which classes call them. I checked every file, method and line number in this report by myself, by opening the code in VS Code, running jdeps, grep and git, and testing the Open Recent menu in ImageJ.
