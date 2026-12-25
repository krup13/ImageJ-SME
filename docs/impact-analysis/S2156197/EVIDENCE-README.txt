ImageJ-SME Impact Analysis Evidence

Copy the contents of this package into:
docs/impact-analysis/S2156197/

Screenshots:
01 - AppearanceOptions.java preference handling.
02 - ImageWindow.java current opening magnification logic.
03 - ImageCanvas.java magnification API.
04 - VS Code global search results for open100Percent.
05 - jdeps class dependents of ij.Prefs.
06 - jdeps class dependents of ij.gui.ImageCanvas.
07 - jdeps class dependents of ij.gui.ImageWindow.
08 - RoiManager.java source check supporting the likely false-positive discussion.
09 - ImageWindow.java use of getMagnification().
10 - ImageCanvas.java overlay-label scaling using magnification.
11 - ImageCanvas.java ROI-label scaling using magnification.
12 - ImageCanvas.java getter/setter and zoom bounds.
13 - Prefs.java existing Boolean preference declaration.
14 - Prefs.java persistence through saveOptions().
15 - Maven default test run showing tests were skipped.

The text file contains the terminal output for source searches and both Maven test attempts.

Important: jdeps reports class-level references. Treat its results as candidate dependencies and verify functional relevance manually. It does not prove every listed class must be changed.
