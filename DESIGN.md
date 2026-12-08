# Mirax Studio — Design System Contract (v3.0)

## Direction
**Arabic Literary Press** — grounded in physical bookbinding, fine Arabic letterpress printing, carbon inkstone, archival cotton paper, and a single bookbinder's carmine bookmark ribbon accent.

## Palette (WCAG AA >= 4.5:1 verified in both modes)

### Dark Mode — Carbon Press (Default)
- `Canvas`: `#111110` — matte carbon inkstone background (zero blue/slate tint)
- `Surface`: `#191917` — press folio surface
- `SurfaceElevated`: `#23221F` — sheets, dialogs, active controls
- `Hairline`: `#2F2E2A` — editorial divider rules
- `InkPrimary`: `#F2EFE9` — primary text (>14:1 on Canvas)
- `InkSecondary`: `#A8A49B` — secondary metadata (7.4:1 on Canvas)
- `RibbonAccent`: `#C94A38` — bookbinder's carmine ribbon (primary CTA, active indicator)
- `RibbonSoft`: `#2B1815` — subtle active surface wash
- `InkSage`: `#5EA87A` — saved / completed semantic state
- `InkCobalt`: `#6FA3D6` — worldbuilding / reference semantic accent

### Light Mode — Archival Press
- `Canvas`: `#FAF8F4` — crisp archival cotton book page
- `Surface`: `#F2EFE9` — secondary folio surface
- `SurfaceElevated`: `#FFFFFF` — dialogs, menus, active controls
- `Hairline`: `#E2DDD3` — editorial divider rules
- `InkPrimary`: `#171614` — deep printing ink (>16:1 on Canvas)
- `InkSecondary`: `#5A564E` — editorial graphite (7.1:1 on Canvas)
- `RibbonAccent`: `#B53827` — letterpress carmine (5.8:1 on Canvas)
- `RibbonSoft`: `#F7E7E4` — subtle active surface wash
- `InkSage`: `#2B7A4B` — saved / completed semantic state
- `InkCobalt`: `#2B5F96` — worldbuilding / reference semantic accent

## Typography
- **Serif**: Brand masthead, book covers, novel titles, chapter headings, long-form Arabic prose.
- **Sans-Serif**: Navigation, tabs, buttons, metadata counters, form labels.
- Strict use of `MaterialTheme.typography` scale. Minimum body/label size 12sp.

## Iconography & Accessibility
- Single icon family: `Icons.Outlined` (and `Icons.AutoMirrored.Outlined` strictly for directional icons in RTL: Back, Undo, Redo, MenuBook).
- Zero emoji used as UI icons.
- Minimum touch target: `48.dp` on all interactive controls.
- Consistent icon tokens: `18.dp` (compact), `22.dp` (standard), `24.dp` (toolbar).

## Shape & Rhythm
- 8dp spacing grid (`4 / 8 / 12 / 16 / 24 / 32.dp`).
- Hairline dividers separate structural zones instead of redundant nested cards.
- Radii: `8.dp` (books spine-edge, chips), `10.dp` (buttons, inputs, compact sheets), `14.dp` (dialogs/modals).
