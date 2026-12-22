---
name: is-lab1 Labworks
description: A live gate board of labworks with each object read as a segmented boarding pass, in the dark.
colors:
  ground: "#0e1012"
  panel: "#16191c"
  raised: "#1d2125"
  rule: "#262b30"
  perforation: "#3a4046"
  control-line: "#646b73"
  ink: "#e8e6e1"
  steel: "#9aa1a8"
  faint: "#858c93"
  created: "#8ccb9f"
  created-ground: "#17241c"
  alert: "#f0b44c"
  alert-ground: "#2a2317"
  danger: "#e5848a"
  danger-ground: "#2a191b"
  on-light: "#111315"
typography:
  figure:
    fontFamily: "JetBrains Mono, ui-monospace, monospace"
    fontSize: "2.25rem"
    fontWeight: 500
    lineHeight: 1.2
    letterSpacing: "-0.03em"
    fontFeature: "tnum"
  headline:
    fontFamily: "Hanken Grotesk, system-ui, sans-serif"
    fontSize: "1.75rem"
    fontWeight: 650
    lineHeight: 1.15
    letterSpacing: "-0.02em"
  title-pass:
    fontFamily: "Hanken Grotesk, system-ui, sans-serif"
    fontSize: "1.375rem"
    fontWeight: 650
    lineHeight: 1.2
  title:
    fontFamily: "Hanken Grotesk, system-ui, sans-serif"
    fontSize: "1.125rem"
    fontWeight: 600
    lineHeight: 1.25
    letterSpacing: "-0.01em"
  body:
    fontFamily: "Hanken Grotesk, system-ui, sans-serif"
    fontSize: "0.9375rem"
    fontWeight: 400
    lineHeight: 1.45
  ui:
    fontFamily: "Hanken Grotesk, system-ui, sans-serif"
    fontSize: "0.875rem"
    fontWeight: 400
    lineHeight: 1.45
  caption:
    fontFamily: "Hanken Grotesk, system-ui, sans-serif"
    fontSize: "0.8125rem"
    fontWeight: 400
    lineHeight: 1.45
  label:
    fontFamily: "Hanken Grotesk, system-ui, sans-serif"
    fontSize: "0.75rem"
    fontWeight: 600
    lineHeight: 1.45
    letterSpacing: "0.08em"
  mono:
    fontFamily: "JetBrains Mono, ui-monospace, monospace"
    fontSize: "0.93em"
    fontWeight: 400
    letterSpacing: "-0.01em"
    fontFeature: "tnum"
rounded:
  control: "6px"
  container: "10px"
spacing:
  xxs: "0.25rem"
  xs: "0.375rem"
  sm: "0.5rem"
  md: "0.75rem"
  ml: "0.875rem"
  lg: "1rem"
  xl: "1.25rem"
  xxl: "1.5rem"
  gutter: "clamp(1rem, 0.5rem + 1.5vw, 2rem)"
components:
  button:
    backgroundColor: "{colors.raised}"
    textColor: "{colors.ink}"
    typography: "{typography.ui}"
    rounded: "{rounded.control}"
    padding: "0 0.875rem"
    height: "2.25rem"
  button-primary:
    backgroundColor: "{colors.ink}"
    textColor: "{colors.on-light}"
    rounded: "{rounded.control}"
    padding: "0 0.875rem"
    height: "2.25rem"
  button-danger:
    backgroundColor: "{colors.danger}"
    textColor: "{colors.on-light}"
    rounded: "{rounded.control}"
    padding: "0 0.875rem"
    height: "2.25rem"
  button-danger-quiet:
    backgroundColor: "{colors.raised}"
    textColor: "{colors.danger}"
    rounded: "{rounded.control}"
    padding: "0 0.875rem"
    height: "2.25rem"
  button-danger-quiet-hover:
    backgroundColor: "{colors.danger-ground}"
  button-disabled:
    backgroundColor: "{colors.panel}"
    textColor: "{colors.faint}"
  icon-button:
    textColor: "{colors.steel}"
    rounded: "{rounded.control}"
    size: "2rem"
  icon-button-hover:
    backgroundColor: "{colors.raised}"
    textColor: "{colors.ink}"
  input:
    backgroundColor: "{colors.ground}"
    textColor: "{colors.ink}"
    typography: "{typography.ui}"
    rounded: "{rounded.control}"
    padding: "0.375rem 0.75rem"
    height: "2.25rem"
  input-invalid:
    backgroundColor: "{colors.danger-ground}"
    textColor: "{colors.ink}"
  nav-link:
    textColor: "{colors.steel}"
    typography: "{typography.ui}"
    padding: "0 0.875rem"
    height: "3.25rem"
  nav-link-active:
    textColor: "{colors.ink}"
  table-head:
    backgroundColor: "{colors.panel}"
    textColor: "{colors.steel}"
    typography: "{typography.label}"
    padding: "0 0.75rem"
    height: "2.75rem"
  table-row:
    backgroundColor: "{colors.panel}"
    textColor: "{colors.ink}"
    typography: "{typography.ui}"
    padding: "0 0.75rem"
    height: "2.875rem"
  table-row-selected:
    backgroundColor: "{colors.raised}"
    borderLeft: "2px {colors.ink}"
  table-row-created:
    backgroundColor: "{colors.created-ground}"
    textColor: "{colors.ink}"
  table-row-updated:
    backgroundColor: "{colors.alert-ground}"
    textColor: "{colors.alert}"
  table-row-gone:
    backgroundColor: "{colors.danger-ground}"
    textColor: "{colors.danger}"
  pass:
    backgroundColor: "{colors.panel}"
    textColor: "{colors.ink}"
    rounded: "{rounded.container}"
    padding: "1.125rem 1.25rem 1.25rem"
    width: "24rem"
  pass-segment-title:
    textColor: "{colors.steel}"
    typography: "{typography.label}"
  dialog:
    backgroundColor: "{colors.panel}"
    textColor: "{colors.ink}"
    rounded: "{rounded.container}"
    padding: "1rem 1.5rem 1.5rem"
    width: "30rem"
  dialog-wide:
    width: "42rem"
  toast:
    backgroundColor: "{colors.raised}"
    textColor: "{colors.ink}"
    rounded: "{rounded.control}"
    padding: "0.75rem 0.875rem"
  toast-mark:
    backgroundColor: "{colors.alert}"
    textColor: "{colors.on-light}"
    width: "2.75rem"
  toast-mark-created:
    backgroundColor: "{colors.created}"
  toast-mark-deleted:
    backgroundColor: "{colors.danger}"
  banner:
    backgroundColor: "{colors.alert-ground}"
    textColor: "{colors.ink}"
    rounded: "{rounded.control}"
    padding: "0.75rem 0.875rem"
  banner-danger:
    backgroundColor: "{colors.danger-ground}"
  result:
    backgroundColor: "{colors.ground}"
    textColor: "{colors.ink}"
    rounded: "{rounded.control}"
    padding: "0.875rem 1rem"
  filter-bar:
    backgroundColor: "{colors.panel}"
    rounded: "{rounded.container}"
    padding: "0.75rem 0.875rem"
  tag:
    textColor: "{colors.steel}"
    typography: "{typography.caption}"
    rounded: "3px"
    padding: "0 0.375rem"
    height: "1.25rem"
  action-locked:
    backgroundColor: "{colors.panel}"
    textColor: "{colors.faint}"
  file-drop:
    backgroundColor: "{colors.ground}"
    textColor: "{colors.ink}"
    rounded: "{rounded.control}"
    padding: "0.875rem 1rem"
---

# Design System: is-lab1 Labworks

## Overview

**Creative North Star: "The Gate Board and the Boarding Pass"**

Every list is a departures board read in a dark hall: a real table on a slate panel, hairline rules between rows, small uppercase column heads, figures set in a monospaced face so they line up like flight numbers. Rows keep their identity. When something changes, the row does not vanish and come back. It reranks in place and stays tinted by its change, green for created and amber for updated, until someone looks at it. A deleted row stays where it was, rose and struck through, before it leaves. What happened and who did it is told by a notice in the same tint.

Every single object is a boarding pass. The pass is a panel cut into segments, one for the object and one for each linked object, joined by dashed perforations with half-round notches at the edges where the pass would tear. The object's number is the largest figure on it. The object's own fields sit in a field strip: cells divided by hairlines, a small uppercase label over a larger value. Next to the board the pass is a column; on its own page, or when the board is too narrow to keep it alongside, the pass is laid out sideways with its segments side by side.

The interface is dense and quiet. It is a dark neutral room with one ink and a steel grey, and only three colours carry meaning: green means "this has just been created", amber means "this has just changed", rose means "this destroys or failed". Nothing else in the interface is coloured. Motion only reports state and stays between 80 and 240 ms.

**Key Characteristics:**
- Neutral near-black ground with slate panels; depth comes from tone and hairlines, not shadow.
- One ink (#e8e6e1) for content and the primary action; steel for everything secondary.
- Green is reserved for creation, amber for change, rose for destruction and errors.
- Hanken Grotesk for the interface, JetBrains Mono with tabular figures for IDs, numbers, coordinates and dates in data.
- Dashed perforations with edge notches divide the parts of one object; solid hairlines divide rows and cells.
- Two radii: 6px for controls, 10px for containers.

## Colors

A cool neutral dark ramp with one warm off-white ink and three signal colours that are never used for decoration.

### Primary
- **Paper Ink** (`ink`): all primary text, the active tab underline, the live dot, the focus ring, text selection, and the fill of the primary button (with on-light text). It is the only "brand" colour; the system has no decorative accent.

### Secondary
- **Departure Amber** (`alert`): something has just changed. Changed cells and pass values (set bold), the mark of an update notice, the stale-result warning, banner icons and links, change hints under form fields. Pair it with **Amber Ground** (`alert-ground`) as the background of an updated row and of a change banner.
- **Arrival Green** (`created`): something has just been created. The ID of a created row (set bold) and the mark of a create notice. Pair it with **Green Ground** (`created-ground`) as the background of a created row.

### Tertiary
- **Stamp Rose** (`danger`): destruction and failure. The delete confirm button fill, the quiet delete action's text, field errors, the invalid-field border, the mark of a delete notice, a deleted row, the "Offline" live state, the cascade head in the delete dialog. Pair it with **Rose Ground** (`danger-ground`) behind invalid inputs, deleted rows, danger banners and the quiet delete hover.

### Neutral
- **Hall Floor** (`ground`): the page, input fields, operation results, the cascade list, and the notches cut into the pass.
- **Slate Panel** (`panel`): every container surface (board, pass, filter bar, dialogs, operations) and the disabled button.
- **Raised Slate** (`raised`): the default button, row hover and the selected row, toasts, field tips, skeleton bars.
- **Hairline** (`rule`): container borders, row dividers, field-strip dividers, notch outlines, the sticky-column edge.
- **Perforation** (`perforation`): the dashed lines between pass segments, operations and dialog footers; the line under column heads; inline link underlines; the scrollbar.
- **Control Line** (`control-line`): the 1px border of buttons and inputs at rest.
- **Steel** (`steel`): secondary text: tabs at rest, column heads, field labels in pairs, hints, row actions, counts, the long-text "fill" column.
- **Faint Steel** (`faint`): placeholders, disabled text, struck-through deleted rows, the ID of a linked segment, result timestamps.
- **On Light** (`on-light`): text on ink, amber and rose fills.

### Named Rules
**The One Meaning Rule.** Green means "created a moment ago", amber means "changed a moment ago" and rose means "destroys or failed", and nothing else. None of them may decorate, brand, or mark a primary action.

**The Ink Is the Accent Rule.** The primary action, the active tab and the live dot are ink on dark. Green belongs to creation only: there is no green "online" and no blue "primary".

**The Lit Until Noticed Rule.** A created or changed row, or a changed value, keeps its tint until the pointer or focus reaches it. It does not fade on a timer.

**The QR Ground Exception.** The preview of an import file keeps the white ground and black modules of the PNG itself (`#fff`, `#000`), since a QR code is read dark on light. It is the only place where colours outside the palette appear.

## Typography

**Display Font:** Hanken Grotesk (with system-ui, sans-serif), self-hosted from `/fonts`, variable weight 400–700
**Body Font:** Hanken Grotesk
**Label/Mono Font:** JetBrains Mono (with ui-monospace, monospace), self-hosted, weight 400–600

**Character:** A plain, slightly warm grotesk for the interface, with a monospaced face for every machine value, so that IDs, figures and coordinates read like a printed timetable. Weights stay between 400 and 650. Mid weights (550, 650) do the hierarchy work instead of large size jumps.

### Hierarchy
- **Figure** (JetBrains Mono 500, 2.25rem; 2.75rem on an object's own page; -0.03em): the object number "#1" at the head of a pass. It is the largest type in the system.
- **Headline** (650, 1.75rem, 1.15, -0.02em): the page title, followed by the count in steel body text ("12 in total"). It is also used for the name on a page-sized pass and for mono operation results.
- **Title, pass** (650, 1.375rem, 1.2): the object name next to its number on a pass, and text operation results.
- **Title** (600, 1.125rem, 1.25, -0.01em): dialog titles.
- **Strip value** (550, 1.125rem, 1.3): the values in an object's own field strip.
- **Body** (400, 0.9375rem, 1.45): base text and pass descriptions (max 65ch).
- **UI** (0.875rem): table cells, buttons (550), inputs, tabs (500; 600 when active), pager and toasts (550).
- **Caption** (0.8125rem): field labels (550, ink), hints and errors under fields, pair labels on linked segments, row actions, the live status.
- **Label** (600, 0.75rem, uppercase, 0.08em): pass segment titles and the filter bar title. Column heads use the same face at 0.06em, tightening to 0.04em and wrapping to two lines below 1600px.
- **Mono** (JetBrains Mono, 0.93em of its context, tabular figures, -0.01em): IDs, numbers, coordinates and data dates, wherever they appear.

### Named Rules
**The Machine Values Rule.** Anything a machine counts or locates (IDs, numbers, coordinates, passport IDs, results) is set in mono with tabular figures. Names and prose never are.

**The Small Caps Heads Rule.** Uppercase is used only for small structural labels: column heads, pass segment titles, field-strip labels and the filter bar title. It is never used for headings, buttons or sentences.

## Layout

The frame is a sticky top bar (tabs on the left, live status on the right, a 1px hairline below) above a single main column with a fluid gutter (`spacing.gutter`, 1–2rem). There is no sidebar. A page head carries the title and count on the left and the actions on the right (Open by ID, then the primary New button). Below it, a full-width filter bar sits on a panel. Below that, the board layout is a two-column grid: the board takes the remaining width and the selected object's pass sits in a fixed column on the right (24rem, gap 1.25rem). The pass column is sticky under the top bar and scrolls inside itself when it is taller than the screen, with a thin scrollbar placed in the gutter. The pager sits under the board. On the Operations page each operation is one row of a single panel, laid out in three columns (about 20rem, flexible, 22rem): description, controls, result. Dashed perforations separate the rows.

Spacing works in small rem steps (0.25, 0.375, 0.5, 0.75, 0.875, 1, 1.25, 1.5). Rows are 2.875rem tall and controls are 2.25rem. Containers pad 1–1.5rem.

Responsive behavior, in the order it happens as the window narrows:
- **Below 1600px:** the pass narrows to 20rem (19rem between 1280 and 1599px) and the ID column narrows. The board tightens: cell padding drops to 0.5rem, long text clips harder, two-word column heads wrap to two lines and sort icons shrink to 12px.
- **Below 1280px:** the long-text column caps at 9rem. Operations drop to two columns, with the description spanning both.
- **Below 1100px:** the pass moves under the board at full width and lays its segments side by side. A perforation and notches run under its head. A page-sized pass drops from three columns to two. While the pass is out of sight, its **stub** floats at the bottom left: a raised slate bar with a perforation border, the 10px radius and the toast lift, holding the mono number, the name cut to one line, a "Show" link that scrolls to the pass and an Edit button. It rises 8px and fades in over 180ms.
- **Below 900px:** the filter title and filter actions take their own lines, operations stack to one column, and the live status drops its sync time.
- **Below 600px:** table rows become cards (10px radius, panel, hairline border), each holding "column: value" lines with the label in steel on the left. Column heads are hidden. A card keeps the states of its row: the 2px ink mark of the chosen one and the green, amber or rose ground of a created, updated or deleted one. The "View" row action appears, but only here. The tab strip fades out at its right edge, the live status shows only the dot, and forms drop to one column.
- **Between 600 and 1100px** the table stays a real table: it scrolls sideways, and the ID and Name columns stay pinned.
- **At every width above 600px** the row-actions column is pinned to the right edge of the board behind a hairline, so Edit and Delete never need a sideways scroll.

### Named Rules
**The Real Table Rule.** The board stays a table with pinned ID and Name and horizontal scroll down to 600px. Rows become cards only on a phone.

## Elevation & Depth

The system is flat and uses tonal layering. Ground, panel and raised are three steps of the same cool neutral, and hairlines (`rule`) outline every container. Selection and hover lift a row by tone (to `raised`), never by shadow. Shadows appear only on the three layers that float above the page. They are tokens in `main.css` (`--lift-dialog`, `--lift-toast`, `--lift-tip`, `--backdrop`).

### Shadow Vocabulary
- **Dialog lift** (`box-shadow: 0 24px 64px rgb(0 0 0 / 0.5)`): modal dialogs, over a backdrop of `rgb(6 7 8 / 0.72)`.
- **Toast lift** (`box-shadow: 0 12px 32px rgb(0 0 0 / 0.45)`): change and error notices stacked at the bottom right.
- **Tip lift** (`box-shadow: 0 8px 24px rgb(0 0 0 / 0.4)`): the rules tip of a form field.

Inset 1px and 2px box-shadows are used as lines, not as depth: the active tab underline (`inset 0 -2px 0 ink`), the mark at the start of the selected row (`inset 2px 0 0 ink`) and the edges of pinned columns, the row actions included (`inset ±1px 0 0 rule`).

### Named Rules
**The Flat Board Rule.** Nothing that sits on the page casts a shadow. Only dialogs, toasts, the pass stub and field tips, which float over it, do.

## Shapes

Corners are gently rounded on two radii: `rounded.control` (6px) for buttons, inputs, toasts, banners and result wells, and `rounded.container` (10px) for the board, the pass, the filter bar, dialogs, the operations panel and phone row cards. Borders are always 1px. Solid hairlines divide equal parts (rows, field-strip cells, containers). Dashed perforations divide the parts of one object or one sequence (pass segments, dialog footers, operation rows, empty states). Where a pass segment meets the edge of the pass, a 0.875rem half-circle notch in the ground colour, outlined in hairline, is cut into each side. Skeleton bars use a 3px radius (`--radius-bar`), half of the control radius for their 10px height. The live dot is the only full circle. Icons are drawn with a 1.5px round-capped stroke on a 16px grid.

### Named Rules
**The Perforation Rule.** A dashed line means "torn from the same object". Use solid hairlines between independent items, and dashed perforations, with notches where they meet an edge, between the parts of one pass.

## Components

### Buttons
Quiet, compact and tactile, with a 1px press.
- **Shape:** gently rounded (6px), 2.25rem tall, 0 0.875rem padding, UI type at weight 550, 16px icons at a 0.375rem gap.
- **Default:** raised slate with a control-line border and ink text. On hover the fill mixes 20% toward ink. On press it moves down 1px.
- **Primary:** an ink fill and border with on-light text. On hover it mixes 14% toward ground. Use one primary per view: New, Create, Save changes. The Operations page has none: its five operations are equal, so their buttons are default ones.
- **Danger:** a rose fill with on-light text, used only as the final confirm in the delete dialog.
- **Danger quiet:** the default button with rose text and a rose-ground hover. Delete in a pass head.
- **Ready:** the default button with an ink border. Apply filters uses it when the draft differs from the applied filters.
- **Disabled:** a panel fill, hairline border and faint text, with no press.
- **Locked:** an action on another user's object stays in its place with `aria-disabled`, looks disabled and has a `not-allowed` cursor; its title says why ("Owned by anna. Only the owner or an administrator can change it."). A locked row action is faint mixed 55% toward the panel, clearly dimmer than the steel of an available one. A double click on a locked row only chooses it.
- **Tag:** a small label (1.25rem tall, 3px radius, perforation border, steel caption type at weight 600), not uppercase: "Admin" in the top bar. Its quiet form, faint text with no border, marks own objects ("you") after an owner's name.
- **Icon button:** 2rem square, transparent, steel; on hover it takes a raised fill and ink. Used to close dialogs and toasts.
- **Text actions:** row actions (Edit and Delete, plus View on phones) are steel text links that turn ink on hover; a 5px padding (taken back by a negative margin) makes their hit area 29px tall; Delete turns rose. A click on a row shows the object in the pass (the ID cell is its keyboard button); a double click opens the edit window, as the Edit link does (its title says so). Every edit button reads just "Edit". Create buttons read just "New" in a page head and "Create" in an empty state and a dialog footer. Inline links and strong links (the result of an operation) are ink, underlined in the perforation colour at a 0.2em offset.

### Inputs / Fields
- **Style:** a ground fill (darker than the panel it sits on), a 1px control-line border, 6px radius, 2.25rem tall. Placeholders are faint and the caret is ink. Selects use a custom steel chevron.
- **Hover / Focus:** the border turns steel on hover. Focus shows the global 2px ink outline at a 2px offset. A filter that holds a value keeps an ink border.
- **Error:** a rose border, rose-ground fill, and a caption-size rose message underneath that names the field and the rule ("Minimal point must be a number, e.g. 12.5."). The dialog footer counts what is wrong ("2 fields need a fix.").
- **Required:** a rose asterisk right after the label of every required field (`aria-required` on the input). Optional fields carry no mark.
- **Tips:** the other rules of a field ("Whole number, greater than −249.", "Number, greater than 0. For example, 12.5.", "Must not be blank.") sit in a tip under the input: one compact line (0.25rem by 0.5rem padding, 4px below the input), raised fill, perforation border, 6px radius, soft shadow, ink caption text. The form grid keeps a 2.25rem row gap so the tip fits between the rows and covers no label below. The tip of a short field on the Operations page grows to the left. It appears after 120ms while the input is hovered or focused. A field with an error hides its tip, since the error states the rule. A hidden tip is `display: none`, so it never widens the page. It is linked to the input with `aria-describedby`. A field with no rule beyond being required has no tip. If another user changed the edited object, an amber note appears under the field.

### Navigation
A sticky top bar of text tabs: 3.25rem tall, steel UI text at weight 500. Hover turns a tab ink. The active tab is ink at weight 600 with a 2px ink underline drawn as an inset shadow. The live status sits on the right: an ink dot with "Live · synced 17:46" in steel. While connected, a thin ink ring keeps leaving the dot (2.4s cycle) to show the board is listening. When the connection drops, the dot becomes a static rose ring and the text reads "Offline · reconnecting". Only the state word is a live region; the sync time is not announced. On phones the tab strip scrolls and fades at its right edge, and only the dot remains.
After the live status, past a full-height hairline, sits the account: the username in ink at weight 550, an "Admin" tag for an administrator, and a "Sign out" text action. Below 1100px the live status keeps only its dot (its words stay for screen readers), the tabs tighten to 0.625rem padding, the strip fades at its right edge and the tab of the open page is scrolled into view. Administrators get one more tab, Cache, at the end.

### Board (table)
A real table on a 10px slate panel. Column heads use the uppercase label style in steel, have a perforation line beneath them and sort with a chevron pair. Cells are UI type, and numbers are mono and right-aligned. ID and Name are pinned when the board scrolls sideways, and the row actions are always pinned at its right edge. Rows are 2.875rem tall with hairline dividers. Hover and selection lift a row to raised slate; the selected row also gets a 2px ink mark at its start, and its ID turns ink and bold. A **created row** has a green-ground background and its ID in bold green. An **updated row** has an amber-ground background and bold amber text in its changed cells. A **gone row** has a rose-ground background and rose, struck-through text for 8 seconds. Rows carry no note line: the notice says what happened and who did it. Moved rows slide to their new rank (240ms). Every board ends with an Owner column (not sortable, since the server does not sort by it), with "you" in a quiet tag on own rows.

### Pass (signature component)
A 10px slate panel, 24rem wide beside the board.
- **Head:** the mono number figure and the name in pass-title type, with a steel owner line under them ("Owned by you"; "Owned by admin · only the owner or an administrator can change it" when the user may not). The actions sit in the head (Open page, Edit, Delete) so they stay in view however long the pass gets. A deleted object shows a rose status line instead of its actions.
- **Segments:** each segment is separated by a dashed perforation with notches at both edges. Its title is an uppercase steel label with a link arrow, and linked segments show their mono ID in faint on the right.
- **Own segment:** the object's own fields form a field strip. Labels are uppercase (the description label too), values are 1.125rem at weight 550, and hairlines divide the cells. Linked segments use plain label/value pairs in a two-up grid. A mono value longer than 12 characters (9007199254740991) takes the whole line instead of breaking.
- **Dependents:** each list of objects deleted along with this one forms its own segment, with a mono count.
- **Changes:** changed values turn bold amber until the pass is hovered or focused. On a deleted pass, values are faint and struck through.
- **Page-sized pass:** on an object's own page, the head runs across the full width, the segments sit side by side in three columns, and the own segment spans two of them.

### Dialogs
A native modal dialog: 30rem wide (42rem for forms), a 10px slate panel with a hairline border and the dialog lift. It hangs from a fixed line near the top (`min(10vh, 5rem)`) rather than in the middle, so it grows downwards and does not jump when errors appear. It rises 8px and fades in over 220ms. The title-size head carries an icon-button close. The body is a two-column form grid that becomes one column on phones. The footer sits above a dashed perforation and stays at the bottom of a window that scrolls: the error count in rose on the left, Cancel and the primary or danger action on the right. Titles read in a sentence: "New labwork", "Edit labwork #2 · Parcel tracking", "Delete labwork #2 · Parcel tracking?". The delete dialog lists the cascade in a ground-colour well under a rose head, with each object's mono ID in steel. Under it a steel line names the linked objects that stay ("The author, coordinates and discipline it refers to stay."), so the direction of the cascade is plain. A cascaded object of another user carries its owner after its name, rose when the user may not delete it; then a danger banner says the deletion is refused ("One of these objects belongs to another user, so you cannot delete this person. Only an administrator can.") and the confirm is disabled.

### Notices
- **Toast:** at the bottom right, as wide as the pass. A raised slate body tinted 7% toward its signal colour, a border mixed 30% toward it, and the toast lift. A 2.75rem mark column in the signal colour holds an on-light icon: a plus in green for a creation, a pencil in amber for an update, a bin in rose for a deletion. The text reads in UI type at weight 550 with a steel meta line saying who made the change ("By you · 17:46", "By another user · 17:46"). "You" is this window. A created object names its owner, who created it ("By anna · 17:46", "By you in another window · 17:46"); for an update or a deletion from elsewhere only "another user" is known. The objects created by one import make one notice ("3 labworks created, together with 3 coordinates, 2 disciplines, 3 persons and 2 locations"). Toasts enter and leave with a 10px rise over 220ms.
- **Banner:** an amber-ground strip (rose-ground for danger) inside dialogs. The icon and action link are in the signal colour; the text stays ink.

### Operation result
Before the first run it is an outlined slot (dashed perforation, no fill) with faint text that says what the operation still needs ("Choose a person to count their labworks."), which also explains its disabled button. After a run it is a ground-colour well (6px radius) that holds the value in pass-title type, or mono headline type for figures, with the run time in faint caption text below. A long quoted description scrolls inside the well after about seven lines (10.5rem). When data has changed since the run, the value turns faint and an amber line offers to run it again.

### Sign-in pass
The sign-in page has no menu. Under a 2.25rem "Labworks" heading and a steel line on who may change what, one slate pass is torn in two by a vertical perforation with notches at its top and bottom edges: "Sign in" on the left with the one primary button, "Create an account" on the right with a default one. The fields use the form grid's 2.25rem row gap so the tips fit. A notice of an ended session sits above the pass in a dashed outline. Below 700px the halves stack and the perforation runs across.

### Imports
- **Upload:** an operation row (about, controls, result). The file chooser is an outlined slot: a dashed control-line border on the ground; it takes a dropped file (solid ink border on a raised fill while a file is over it) and turns rose for a file over 2 MB. Import is the page's one primary button.
- **Refused file:** the result well leads with a rose line ("Nothing was imported: the file has 4 errors.") and lists every error as its mono steel path (`labWorks[0].author.passportID`) over the server's sentence, scrolling after 14rem; a faint line names the failed import of the history.
- **History:** a board like the others, with the pass of the chosen import next to it. Status reads "Succeeded" in ink, "Failed" in rose and "In progress" in steel; green is not used for success. A new row is green until noticed, with no cells lit, since an import is recorded at its start and finished a moment later; a later change lights its cells amber.
- **File maker:** a panel in three columns (about, the JSON editor, the PNG). The editor is a mono textarea that keeps its lines and scrolls sideways, under "Insert an example" and "Format"; a steel status line counts the records and the compressed bytes of the 2953 one QR code holds, and turns rose for a JSON syntax error or an overfull code. The PNG preview is a square on the QR's own white ground (see the QR Ground Exception), or a dashed slot before the JSON is valid.

## Do's and Don'ts

### Do:
- **Do** keep green (`created`) for "created a moment ago", amber (`alert`) for "changed a moment ago" and rose (`danger`) for destruction and errors, each paired with its own ground tint.
- **Do** set every ID, number, coordinate and result figure in JetBrains Mono with tabular figures, and right-align numbers in tables.
- **Do** divide the parts of one object with a dashed `perforation` line and edge notches, and divide independent rows and cells with a solid `rule` hairline.
- **Do** use 6px corners on controls and 10px on containers, with 1px borders throughout.
- **Do** keep a created or changed row tinted until the pointer or focus reaches it, and leave a deleted row in place, rose and struck through, before it leaves.
- **Do** mark required fields with a rose asterisk, keep the other rules in the hover/focus tip, and name the field and rule in the error.
- **Do** keep motion between 80 and 240ms on the `cubic-bezier(0.16, 1, 0.3, 1)` ease, use it only for state (the one loop is the live ring), and collapse it under reduced motion.

### Don't:
- **Don't** add a decorative accent colour, a green "online" state or a coloured primary button; the accent is ink, and green means creation only.
- **Don't** put shadows on anything that sits on the page. Only dialogs and toasts float.
- **Don't** take away column resizing: every column head but ID has a 16px handle on its right edge (drag or arrow keys; double-click or Enter resets), and the widths are kept per table in the browser, by the column's sort key. A resized cell shows its full text in a title.
- **Don't** turn the board into cards above 600px. Between 600 and 1100px it scrolls sideways with ID and Name pinned.
- **Don't** use uppercase for headings, buttons or sentences. It belongs only to small structural labels.
- **Don't** load fonts from an external host. Both faces are served from `/fonts`.
- **Don't** use icon fonts or glyph characters as icons. Draw icons as inline SVG with a 1.5px stroke on a 16px grid.
