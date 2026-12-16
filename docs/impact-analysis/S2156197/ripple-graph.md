# Impact Analysis Ripple Graph

```mermaid
flowchart TD
    A["AppearanceOptions.java (SIS)"] --> B["Prefs.java (SIS)"]
    B --> C["ImageWindow.java (SIS)"]
    B --> D["Functions.java (SIS)"]
    B --> E["JavaProperties.java (Level 1)"]
    C --> F["ImageCanvas.java (Level 1)"]
    F --> G["ArrowTool.java (Level 2 candidate)"]
    F --> H["BrushTool.java (Level 2 candidate)"]
    F --> I["OverlayBrushTool.java (Level 2 candidate)"]
    F --> J["PixelInspector.java (Level 2 candidate)"]
```
