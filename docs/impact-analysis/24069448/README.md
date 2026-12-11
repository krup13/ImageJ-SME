# Impact Analysis: File -> Open Recent Configurable Count
* **Matric No:** 24069448
* **Branch:** assignment_Nabilah
* **CR:** Let users choose how many files appear in File -> Open Recent (currently fixed at 15) via Edit -> Options -> Misc.

## Artefacts Stored in This Folder
* Ripple-effect graph (Chapter 6 style, showing SIS -> Level 1 -> Level 2)
* Screenshot 1: `ij/plugin/Options.java` (`run("misc")` and `miscOptions()`)
* Screenshot 2: `ij/Menus.java` (`public static final int MAX_OPEN_RECENT_ITEMS = 15;`)
* Screenshot 3: `ij/Menus.java` (`addOpenRecentSubMenu(Menu)`)

## Summary of Findings (Full Report in Pull Request Description)
* **SIS:** `ij/plugin/Options.java` (`miscOptions()`) and `ij/Menus.java` (`MAX_OPEN_RECENT_ITEMS` and `addOpenRecentSubMenu(Menu)`)
* **Ripple Level 1:** `ij/Menus.java` (`addMenuBar()`) and `ij/Prefs.java` (`recent..` preference entries)
* **Ripple Level 2:** `ij/ImageJ.java` (`ij` action listener on Open Recent menu items)
