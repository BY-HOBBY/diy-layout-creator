# Chassis Drill Plan

A printable 1:1 drilling template of a chassis or enclosure, exported the way the trace mask is,
plus hole sizes shown as the value of every hole on the canvas. Step 1 is implemented. Step 2,
the holes of mounted parts, is next (§5).

## 1. Current state

- **File > Drill Plan** has Export PDF, Export PNG and Print (Ctrl+Shift+Alt+P), like Trace Mask
  and Silkscreen. `DrillPlanDrawingProvider` (`diylc-swing`, `org.diylc.swing.plugins.file`)
  draws the Chassis layer in outline, monochrome, light-theme mode on a single page, laid out as
  on the canvas: one PDF page and one PNG file, like every other export.
- **Chassis Hole** (`ChassisHole`, Hardware, Chassis layer) is the hole for enclosures.
  - **PCB Drill Hole** is the old `DrillHole`, renamed and moved to the Boards category. Its
    class, layer, fields and Gerber output are unchanged.
  - Both draw through `HolePainter` (`org.diylc.components`): a white circle, a centre crosshair
    and the size label.
- **Enclosure `View`:** `From Inside` (the default, and what `null` from old files reads as) or
  `From Outside`. The drill plan mirrors an enclosure viewed From Inside, with the parts centred on
  it, about the enclosure's own centre, so it stays where it is on the page.
- **Size labels:** PCB Drill Hole, Chassis Hole and the three cutouts have a `Display` property
  (`Name`, `Value`, `Both`, `None`).
  - New ones show `Value`; `null` from old files reads as `None`. `Both` stacks the name above
    the size, so that the label beside a hole stays narrow.
  - Sizes read like `Ø3 mm` for a hole, `Ø22 mm` for a round elliptical cutout and `30 × 20 mm`
    for other elliptical and rectangular cutouts. A polygonal cutout has no size.
  - A cutout's canvas label follows the metric/imperial setting through `DrawingContext.isMetric()`.
    Its `getValueForDisplay()` has no context and gives millimetres. A hole keeps the unit its
    `Diameter` was entered in.
- **AI notes:** Enclosure, Dial Scale and Elliptical Cutout point to Chassis Hole, and Blank Board
  to PCB Drill Hole. `catalog_full.json`, `catalog_index.json` and `pinout-drivers.txt` are
  regenerated.
- **Tests:** `LayerFilterTest` (core), `HoleSizeLabelTest` (library), and
  `DrillPlanFilterTest` and `DrillPlanDrawingProviderTest` (swing). The provider test renders the
  page and checks that a hole near the left of an inside-viewed panel lands on the right, while
  one on an outside-viewed panel beside it stays put.

## 2. Design decisions

| # | Decision | Rationale |
|---|---|---|
| D1 | The drill plan is the Chassis layer: `LayerFilter` (`org.diylc.filter`) keeps a component when `ComponentProcessor.getZOrder` rounds to the layer, as `ComponentLayers` reads it | One rule users can see in the layer menu, with no new core interface. Building blocks of chassis parts come along. Dial Scale comes along, which is harmless: it is centred on the pot shaft. |
| D2 | Chassis Hole is a separate component on the Chassis layer, outside Gerber and the BOM | Drill Hole was used for both PCBs and chassis; a layer filter needs them apart. Step 2's hole shapes go here. |
| D3 | `DrillHole` is shown as PCB Drill Hole in Boards; only its descriptor changed | The class has shipped, and files, favourites, recent components and variants are keyed by class. |
| D4 | The two holes share drawing through `HolePainter`, not a subclass | A subclass would inherit `IGerberComponentCustom`, and chassis holes would land in the drill file. |
| D5 | Existing projects are not converted | Nothing tells a chassis Drill Hole from a PCB one reliably. The release note says how to get them into the plan. |
| D6 | In outline mode the Enclosure and the cutouts fill with `Constants.TRANSPARENT_COLOR` and draw their borders in the theme's outline colour. A hole keeps its white fill | The fill is what records the area that can be clicked, so it is kept but made invisible, as Tag Strip does. `MONOCHROMATIC` turns the light grey borders white. Gerber draws in outline mode by default (`IGerberComponent.getGerberRenderModes`) and takes the drill from the hole's fill. |
| D7 | The `View` values are `From Inside` and `From Outside` | "Outside" is an existing key belonging to Tag Strip's mount position, which Spanish translates as "Extremos". |
| D8 | One page, never split. A part belongs to the enclosure whose top panel or sides contain the centre of its control points. Parts on no enclosure are mirrored as one group about their common centre, as the default view | DIYLC is WYSIWYG and the drawing is designed as one page. Choosing parts by their centre rather than clipping keeps a hole's label near the edge whole. |
| D9 | `DrillPlanFilter` implements the core `IMirroringFilter`, which gives a mirror transform per component in drawing coordinates. `DrawingManager` applies it around the component and sets `G2DWrapper`'s `MirrorDirection`, the way the board-underside view does, so text is flipped back. `Presenter.draw` passes the mirror through the filter it wraps around the caller's | Each enclosure needs its own mirror axis, and a single draw paints the background once. Every text any component draws stays readable. The underside mirror never combines with it, because the filter draws no boards. |
| D10 | Mirroring is in place, about each enclosure's own centre | The page keeps the canvas layout, and a template still fits the panel it was drawn on. |
| D11 | Holes are no longer cached (`enableCache` off on PCB Drill Hole, not set on Chassis Hole) | The label lies outside the hole's caching bounds, and a hole is cheap to draw. |
| D12 | The page is drawn at its true size; tiling across sheets is handled downstream | Same as the trace mask. |

## 3. Verify (outstanding)

- **Regression suite:** PCB Drill Hole and the cutouts gained a serialized field, the Drill Hole
  drawing moved into a helper, and strokes now come from `ObjectCache` (round caps instead of the
  default square ones). Old files must render unchanged apart from that. `dist_layout.diy`,
  `DR18Tagstrip.diy` and the cloud files 315, 451 and 580 contain chassis parts or drill holes.
- **Gerber:** export cloud file 580, which has six drill holes, and compare the drill file with
  one from 6.13.
- **By hand:** export the drill plan of a chassis sample to PDF, print it at 100 % and measure a
  known hole and the panel size.

## 4. Changelog (6.14.0)

Two `NEW_FEATURE` entries (the Drill Plan with the `View` property, Chassis Hole) and two
`IMPROVEMENT` entries (size labels on drill holes and cutouts, the Drill Hole rename).

## 5. Step 2: holes of mounted parts

The drill plan is only complete when the parts on the chassis contribute their holes.

- **Core:** `IChassisMountComponent` with `List<HoleSpec> getChassisHoles()`. `HoleSpec` is a
  record with the centre, the shape (round, rectangular, or D-shaped for anti-rotation flats), the
  size, and optional screw holes on a radius or offsets, such as the two mounting screws of a tube
  socket.
- **One renderer:** `HolePainter` grows into the renderer for every hole shape, so the plan keeps
  one look.
- **The drill plan widens** to the Chassis layer plus the holes of mounted parts, mirrored with
  the enclosure they are centred on. The parts themselves stay on their own layers and only their holes are drawn.
- **Sourced sizes:** every hole size comes from a datasheet or a manufacturer drawing, keyed by the
  part's existing size, variant or version property. Start with what the samples use most: panel
  pots (bushing per size), 1/4" and RCA jacks, tube sockets (per base and mount), toggle switches,
  then IEC sockets and DC jacks.
- **A hole table** on the page, for example "Ø9.5 mm × 7, Ø22 mm × 5", for choosing drill and
  step-bit sizes.
