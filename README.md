# shadcn-multiplatform

[![Maven Central](https://img.shields.io/maven-central/v/com.github.jershell/shadcn-multiplatform)](https://central.sonatype.com/artifact/com.github.jershell/shadcn-multiplatform)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

shadcn/ui components for Compose Multiplatform, built on top of [compose-unstyled](https://composables.com/compose-unstyled) primitives and styled according to the shadcn/ui design system. All colors, dimensions and typography come from Figma design tokens, with light/dark theme support.

[Live web demo](https://jershell.github.io/shadcn-multiplatform/) · [Component catalog](COMPONENTS.md) · [Changelog](CHANGELOG.md)

## Features

- More than 50 Compose Multiplatform components built on compose-unstyled primitives.
- Adaptive pickers, dialogs and menus that can open as bottom sheets.
- Tables with selection, reordering and lazy tree branches, plus a weekly schedule editor.
- Light and dark themes generated from [Figma design tokens](imports/design-tokens.json).
- A searchable demo with copyable Kotlin examples and an icon catalog.

## Modules

- `:uikit` publishes Android, JVM, Wasm browser (`wasmJs`), `iosArm64` and `iosSimulatorArm64` artifacts.
  The table engine, `com.ryinex.kotlin:compose-data-table`, supports Wasm for the web. There is no plain JS target.
- `:demoApp:commonApp` contains shared demo code and platform-specific implementations.
- `:demoApp:androidApp`, `:demoApp:desktopApp` and `:demoApp:webApp` are the demo entry points.
  Open `demoApp/iosApp` in Xcode for iOS.

## Compatibility

The [version catalog](gradle/libs.versions.toml) defines the toolchain for `1.2.1`.

| Tool | Version |
|---|---|
| Kotlin | 2.5.0 |
| Compose Multiplatform | 1.13.0 |
| compose-unstyled | 2.11.0 |
| Android Gradle Plugin | 9.1.1 |
| JVM target | 17 |
| Android minSdk / compileSdk | 23 / 37 |

## Getting started

Add the library to the shared source set in a Compose Multiplatform project that uses Maven Central.
The examples below target `1.2.1`.

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("com.github.jershell:shadcn-multiplatform:1.2.1")
        }
    }
}
```

For Compose Desktop, the application supplies the native runtime for its operating system.
If your app does not already provide it, add the following dependency to its JVM source set.
For a target declared as `jvm("desktop")`, use `desktopMain` in place of `jvmMain`.

```kotlin
kotlin {
    sourceSets {
        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
        }
    }
}
```

Wrap the application content in `ShadcnUI` once at the root.

```kotlin
import androidx.compose.runtime.Composable
import com.github.jershell.shadcn.components.typography.H1
import com.github.jershell.shadcn.containers.ShadcnUI

@Composable
fun App() {
    ShadcnUI {
        H1(text = "Hello, shadcn/ui")
    }
}
```

### Upgrading from 1.2.0

Existing `ScheduleEditor` calls keep their original signature and localized prompt.
To customize the prompt, pass [`selectionHint`](#weekly-schedule-editor) to the new overload.

### Upgrading from 1.1.1-dev

- Recompile JVM modules that use `Drawer`, `Select`, `SelectItem` or `DialogSpec`.
  The new optional `DialogSpec` parameters (`dismissOnSwipe`, `maxWidth` and `scrollContent`)
  change the JVM signatures of its constructor and `copy()`, even when you use the defaults.
- For custom `Select` rows, remove the `DropdownMenuPanelScope` receiver and use
  the three parameters `item`, `selected` and `onClick` in `itemContent`. Call `SelectItem` directly inside the lambda.
- For `Drawer`, pass the body as a trailing lambda or use the named `content` argument. The new dismissal,
  keyboard and footer parameters precede the body.
- Check that the desktop application supplies its native runtime as shown above.
  The published JVM library no longer selects a runtime based on the machine that built it.

See the [changelog](CHANGELOG.md) for all changes in this version.

### Root overlays

`ShadcnUI` installs the theme and the hosts for tooltips, modals, portals, dialogs and
toasts. The default toast stack appears at the bottom end of the window. To show a column
or change the position, pass a `ToasterConfig` at the root.

```kotlin
import androidx.compose.runtime.Composable
import com.github.jershell.shadcn.components.toast.ToasterConfig
import com.github.jershell.shadcn.containers.ShadcnUI

@Composable
fun BoardRoot(content: @Composable () -> Unit) {
    ShadcnUI(toasterConfig = ToasterConfig(stacked = false), content = content)
}
```

The **Toast** demo changes all six positions and switches layouts while notifications
are visible. Switching layouts preserves the time remaining on each notification.

The optional `toastHost` and `dialogHost` slots replace their respective defaults.
Omit either parameter to keep the default or pass `null` to skip rendering that host.
The application content still has access to tooltips, popovers and local dialogs.

```kotlin
import androidx.compose.runtime.Composable
import com.github.jershell.shadcn.components.dialog.DialogHost
import com.github.jershell.shadcn.components.dialog.DialogManager
import com.github.jershell.shadcn.components.toast.ToastHost
import com.github.jershell.shadcn.components.toast.ToastManager
import com.github.jershell.shadcn.containers.ShadcnUI

@Composable
fun WindowRoot(messages: ToastManager, dialogs: DialogManager, content: @Composable () -> Unit) {
    ShadcnUI(
        toastHost = { config -> ToastHost(manager = messages, config = config) },
        dialogHost = { DialogHost(manager = dialogs) },
        content = content,
    )
}
```

Send messages to the manager being rendered. `Toast(...)` and `Dialogs.*` always target
their global queues. Replacing or disabling a host leaves those queues intact. When using
a private dialog queue, pass the same manager to `AdaptiveDialog` for coordinated forms.
Use `ShadcnTheme` on its own if the application manages all overlay hosts.

## Adaptive pickers

The host application chooses the presentation. Provide it above the content that uses pickers,
including modal forms. Without a provider, DatePicker and Select keep their desktop popups.

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.github.jershell.shadcn.components.picker.LocalPickerPresentation
import com.github.jershell.shadcn.components.picker.PickerPresentation
import com.github.jershell.shadcn.containers.ShadcnUI

@Composable
fun App(isMobile: Boolean, content: @Composable () -> Unit) {
    val presentation = if (isMobile) {
        PickerPresentation.BottomSheet(
            showCloseButton = true,
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            dismissOnSwipe = true,
        )
    } else PickerPresentation.Popup

    CompositionLocalProvider(LocalPickerPresentation provides presentation) {
        ShadcnUI { content() }
    }
}
```

DatePicker and Select accept a per-field `presentation` override. The sheet uses the full
width and ignores `panelWidth` and `panelModifier` intended for desktop popups. Single choice
and date selection close by default. Multiple choice stays open and reports each change.
Set `closeOnSelect` to override either behavior. Long dropdowns scroll within the available
window height. Sheets with all dismissal options disabled and no footer show a Done button.

DateTimePicker and ScheduleEditor use the same local for their editing dialogs. Apply commits
a draft. Cancel and dismissal discard it. Editing the date preserves the original time,
including seconds and fractions, even when the time wheel uses a larger minute step.
TimeTicker accepts inclusive bounds and a minute step that restarts at each hour.

The demo uses sheets on phones in either orientation and in windows narrower than 600 dp. The **Use bottom sheet** switch on picker
pages lets you preview either mode at any window width.

### Weekly schedule editor

`ScheduleEditor` treats the end of each interval as exclusive. Use `00:00` to start a day
and `24:00` to end it. An interval from `23:59` to `24:00` lasts exactly one minute.
Sunday at `24:00` corresponds to Monday at `00:00` on the weekly grid.
`WorkPeriod` stores both endpoints in minutes from Monday at midnight.
An end before the start wraps into the next week. Equal endpoints cover the full week.

Pass a localized string to `selectionHint` to explain how to create a shift. The hint wraps
above the grid. Hovering over a cell or selecting a range shows the corresponding times
in the same space. Omit the argument or pass `null` to use the built-in translation.

```kotlin
import androidx.compose.runtime.*
import com.github.jershell.shadcn.components.scheduleeditor.ScheduleEditor
import com.github.jershell.shadcn.components.scheduleeditor.WorkPeriod

@Composable
fun OpeningHours() {
    var periods by remember { mutableStateOf(listOf(WorkPeriod(9 * 60, 17 * 60))) }
    ScheduleEditor(
        periods = periods,
        onPeriodsChange = { periods = it },
        selectionHint = "Select the first and last empty cells of a shift.",
    )
}
```

### Calendar and date fields

For the date and time examples, add
`implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.8.0")` to `commonMain.dependencies`
if your project does not already declare it.

Provide `LocalCalendarDefaults` once for a screen or the app. Supply month and weekday
names in `CalendarLocale` from your own translations. A field's `locale` and `dateFormatter`
override the corresponding defaults independently. With no provider the calendar uses
English names and Sunday first. Without a shared formatter, DatePicker uses the short
month name from its locale and DateTimePicker keeps its numeric day-month-year format.

```kotlin
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.*
import com.github.jershell.shadcn.components.calendar.*
import com.github.jershell.shadcn.components.datepicker.*
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format.char

@Composable
fun ReportPeriod(locale: CalendarLocale) {
    val defaults = remember(locale) {
        CalendarDefaults(
            locale = locale.copy(firstDayOfWeek = DayOfWeek.MONDAY),
            dateFormatter = datePickerFormatter {
                day()
                char('.')
                monthNumber()
                char('.')
                year()
            },
        )
    }
    var start by remember { mutableStateOf<LocalDate?>(null) }
    var end by remember { mutableStateOf<LocalDate?>(null) }
    CompositionLocalProvider(LocalCalendarDefaults provides defaults) {
        Column {
            DatePicker(start, { start = it })
            DatePicker(
                end, { end = it },
                disabledDates = { day -> start?.let { day < it } == true },
            )
        }
    }
}
```

Moving the start past the end clears the end field. Both DatePicker and DateTimePicker
report `null` once if their value is unavailable, including on initial display. Handle
that value in your callback. To let users enter both dates and validate the period
afterwards, omit `disabledDates`. A disabled DateTimePicker draft cannot be applied.

A standalone calendar takes `disabledDates` in `rememberCalendarState`. Changing the
predicate keeps the displayed month. Multiple selection drops only unavailable dates.
A range normally requires two available endpoints. Set `allowDisabledDatesInRange = false`
to prevent crossing a disabled day in either direction. A range that becomes invalid
is cleared in full.

```kotlin
import androidx.compose.runtime.Composable
import com.github.jershell.shadcn.components.calendar.*
import kotlinx.datetime.DayOfWeek

@Composable
fun WeekdayRange() {
    val state = rememberCalendarState(
        mode = CalendarSelectionMode.Range,
        allowDisabledDatesInRange = false,
        disabledDates = { it.dayOfWeek == DayOfWeek.SUNDAY },
    )
    Calendar(state)
}
```

### Select by model key

Use `Select` with a nullable selected key for a single value and `MultiSelect` with a set
of keys for multiple values. Keys must be stable and unique. Reordering or filtering the
options keeps the selection. A row with a null key can represent an explicit empty choice.

```kotlin
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.*
import com.github.jershell.shadcn.components.select.MultiSelect
import com.github.jershell.shadcn.components.select.Select

data class Group(val id: Long, val name: String, val enabled: Boolean)

@Composable
fun GroupFields(groups: List<Group>) {
    var groupId by remember { mutableStateOf<Long?>(null) }
    var groupIds by remember { mutableStateOf(emptySet<Long>()) }

    Column {
        Select(
            items = groups,
            selected = groupId,
            onSelectedChange = { groupId = it },
            itemKey = Group::id,
            itemLabel = { it.name },
            itemEnabled = Group::enabled,
            searchable = true,
        )

        MultiSelect(
            items = groups,
            selected = groupIds,
            onSelectedChange = { groupIds = it },
            itemKey = Group::id,
            itemLabel = { it.name },
            itemEnabled = Group::enabled,
        )
    }
}
```

Set `searchable = true` to show a search field inside the popup or bottom sheet.
Search matches the rendered label ignoring case and resets on close.
`itemLabel` can call `stringResource`. A multi-select change preserves keys missing from
the current list. Use `closeOnSelect` to change when the panel closes.

All popups default to 240 dp wide. Use `matchTriggerWidth = true` to follow the field
or `panelModifier = Modifier.width(320.dp)` for a custom width. `panelMaxHeight`
limits the scrollable popup to 384 dp by default. Mobile sheets use the available width.
The existing `Select` overload for `List<DataItem<T>>` and `Set<Int>` keeps its default sizing.

### Tabs

Horizontal tabs size themselves to their content by default. Choose `TabsLayout.Fill`
to give each tab an equal share of the remaining width. Longer labels retain their
extra space. Custom triggers can include icons and counts. Vertical tabs use the
available width in either mode.

```kotlin
import androidx.compose.runtime.*
import com.github.jershell.shadcn.components.tabs.Tabs
import com.github.jershell.shadcn.components.tabs.TabsLayout
import com.github.jershell.shadcn.components.typography.P
import com.github.jershell.shadcn.models.DataItem

@Composable
fun EditorTabs(items: List<DataItem<String>>) {
    if (items.isEmpty()) return
    var selected by remember { mutableStateOf(items.first().key) }
    Tabs(
        items = items,
        selectedKey = selected,
        onSelectedChange = { selected = it },
        layout = TabsLayout.Fill,
    ) { item ->
        P(item.data)
    }
}
```

In a bounded container both horizontal modes scroll the tab strip when it overflows.
Swipe, drag with the mouse or use the wheel. The panel stays in place. Pass
`showScrollbar = true` to show a scrollbar only on overflow. Use
`horizontalScrollState` to control or observe the offset. Selecting a tab or
resizing the strip scrolls just enough to reveal the active tab. A tab wider
than the viewport aligns to the start.

### Adaptive dropdown menus

Every `DropdownMenu` inherits `LocalPickerPresentation`, including the sheet dismissal
settings. Existing calls keep the anchored popup when the app provides no override.
Set `LocalMenuPresentation` for a subtree, or pass `presentation` directly to a menu.
Both accept `PickerPresentation.Popup` and `PickerPresentation.BottomSheet(...)`.

```kotlin
import androidx.compose.runtime.*
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Pencil
import com.github.jershell.shadcn.components.button.Button
import com.github.jershell.shadcn.components.button.ButtonText
import com.github.jershell.shadcn.components.dropdownmenu.*
import com.github.jershell.shadcn.components.typography.H4

@Composable
fun UserMenu(name: String, onEdit: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    DropdownMenu(
        expanded = open,
        onExpandedChange = { open = it },
        anchor = { Button(onClick = { open = !open }) { ButtonText("Actions") } },
        sheetHeader = { H4(name) },
    ) {
        DropdownMenuContent {
            DropdownMenuItem(onClick = onEdit) {
                DropdownMenuItemIcon(Lucide.Pencil)
                DropdownMenuItemText("Edit profile")
                DropdownMenuShortcut("Ctrl+E")
            }
        }
    }
}
```

In the sheet, the optional header scrolls with the root page. Rows keep their icons,
wrap long labels and hide keyboard hints. Each `DropdownMenuSub` opens a page in the
same sheet. Back returns one level and preserves the previous scroll position.
Close, swipe and actions with `closeOnClick = true` dismiss the whole menu.
The sheet requests dismissal before invoking the action so it can open a form.
By default, tapping the backdrop leaves the sheet open. Disabling every dismissal
option adds a Done button. Popup offsets and the `DropdownMenuContent` panel
modifier apply only to popups. The sheet supplies its own width and scrolling.

### Adaptive dialogs

`AdaptiveDialog` uses a centered panel with popup pickers and a bottom sheet with
sheet pickers. Use `LocalDialogPresentation` for a subtree or pass `presentation`
to a single form. `Dialog`, `Dialogs.alert`, `Dialogs.confirm` and `Dialogs.show`
keep their centered layout in both modes.

```kotlin
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.*
import com.github.jershell.shadcn.components.button.Button
import com.github.jershell.shadcn.components.button.ButtonText
import com.github.jershell.shadcn.components.dialog.AdaptiveDialog
import com.github.jershell.shadcn.components.dialog.Dialogs
import com.github.jershell.shadcn.components.input.Input

@Composable
fun EditNote() {
    var open by remember { mutableStateOf(false) }
    Button(onClick = { open = true }) { ButtonText("Edit note") }
    if (open) {
        val note = rememberTextFieldState()
        AdaptiveDialog(
            title = "Order note",
            onDismissRequest = {
                if (note.text.isBlank()) open = false
                else Dialogs.confirmNested(
                    title = "Discard your note?",
                    confirmLabel = "Discard",
                    cancelLabel = "Keep editing",
                    isDestructive = true,
                    onConfirm = { open = false },
                )
            },
            actions = {
                Button(onClick = { open = false }) { ButtonText("Done") }
            },
        ) { Input(note) }
    }
}
```

Keep the draft outside the panel so a window resize can change its presentation safely.
The caller closes the form by setting `open` to false or removing the form. The close
button, Escape or Back and a downward swipe on sheets request dismissal. A tap on
the backdrop is ignored by default. Configure these independently with
`DialogDismissPolicy`, or use `DialogDismissPolicy.Locked` during an operation.
Supply an action or close the form programmatically when dismissal is locked.

Actions wrap and stay visible while the body scrolls. For a `LazyColumn` or table,
set `scrollContent = false` so the child receives a bounded height and owns scrolling.
The Dialog demo includes a sample order form and a presentation switch.

Ordinary calls wait for earlier forms and messages. `Dialogs.confirmNested` opens
above the current form in the same presentation. Cancelling it returns to the
existing form. To use a custom manager, pass it to both `DialogHost` and
`AdaptiveDialog` and call `manager.showNested(DialogSpec(...))` for a child.

## Tables

For a flat `Table`, put `TableSelectAllCheckbox` in the selection column's header.
Pass the keys on the current page as `rowKeys` and the full selection as `selectedKeys`.
A minus indicates partial selection. Clicking it selects the rest of the page.
Clicking a checked box clears only that page. An empty page disables the checkbox.

### TreeTable

Give each node a stable key unique across the tree. The caller owns `expandedKeys`.
By default, rows with children have an expansion button. Supply `isExpandable` to show
the button on empty groups and fetch their children on demand. A collapsed group keeps
the expansion state of its descendants.

```kotlin
import androidx.compose.runtime.*
import com.github.jershell.shadcn.components.table.*
import com.github.jershell.shadcn.components.treetable.*

data class MenuRow(val id: Long, val name: String, val isGroup: Boolean, val price: String = "")

@Composable
fun LazyMenuTree(
    groups: List<MenuRow>,
    childrenById: Map<Long, List<MenuRow>>,
    loadingIds: Set<Long>,
    failedIds: Set<Long>,
    loadIfNeeded: (Long) -> Unit,
    retry: (Long) -> Unit,
    editPrice: (MenuRow) -> Unit,
    openDetails: (MenuRow) -> Unit,
    moveSubtree: (MenuRow, MenuRow, TableDropPosition) -> Unit,
) {
    var expanded by remember { mutableStateOf(emptySet<Long>()) }
    val columns = listOf(
        DataTableColumn<MenuRow>("name", "Name", weight = 1f) { it.name },
        DataTableColumn<MenuRow>("price", "Price") { it.price },
    )
    TreeTable(
        roots = groups,
        columns = columns,
        nodeKey = { it.id },
        isExpandable = { it.isGroup },
        children = { childrenById[it.id].orEmpty() },
        expandedKeys = expanded,
        onExpandedKeysChange = { keys ->
            val opened = keys - expanded
            expanded = keys
            opened.forEach { loadIfNeeded(it) }
        },
        childrenState = { row ->
            when (row.id) {
                in loadingIds -> TreeChildrenState.Loading
                in failedIds -> TreeChildrenState.Failed { retry(row.id) }
                else -> TreeChildrenState.Ready
            }
        },
        onCellClick = { column, row ->
            val edit = column.key == "price" && !row.isGroup
            if (edit) editPrice(row)
            edit
        },
        onRowClick = openDetails,
        config = TableConfig(reorderRows = true, rowDragHandle = TableRowDragHandle.Row),
        onNodeDrop = moveSubtree,
    )
}
```

Use `headerContent` for custom headers such as a select-all checkbox. Set `treeColumnKey`
when the disclosure belongs in a different column. Return `true` from `onCellClick` to
handle a click, or `false` to pass it to `onRowClick`.

#### Tree selection

Use the same `TreeTableSelection` for the selection column and its header.
Give it the root keys and all known child keys, including collapsed rows.
Reading child keys should never start a network request.

```kotlin
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import com.github.jershell.shadcn.components.checkbox.Checkbox
import com.github.jershell.shadcn.components.table.DataTableColumn
import com.github.jershell.shadcn.components.treetable.TreeTable
import com.github.jershell.shadcn.components.treetable.TreeTableSelection
import com.github.jershell.shadcn.components.typography.Small
import com.github.jershell.shadcn.theme.BaseTokens

@Composable
fun MenuTree() {
    val names = mapOf(
        1 to "Drinks", 2 to "Coffee", 3 to "Espresso",
        4 to "Cappuccino", 5 to "Tea", 6 to "Desserts", 7 to "Tart",
    )
    val roots = listOf(1, 6)
    val children = mapOf(1 to listOf(2, 5), 2 to listOf(3, 4), 6 to listOf(7))
    var expanded by remember { mutableStateOf(setOf(1, 2)) }
    var checked by remember { mutableStateOf(emptySet<Int>()) }
    val selection = remember(roots, children, checked) {
        TreeTableSelection(roots, checked) { children[it].orEmpty() }
    }

    TreeTable(
        roots = roots,
        nodeKey = { it },
        children = { children[it].orEmpty() },
        expandedKeys = expanded,
        onExpandedKeysChange = { expanded = it },
        treeColumnKey = "name",
        columns = listOf(
            DataTableColumn("check", "", BaseTokens.token56, alignment = Alignment.Center),
            DataTableColumn("name", "Name", weight = 1f) { names.getValue(it) },
        ),
        headerContent = { column ->
            if (column.key == "check") {
                Checkbox(
                    state = selection.state,
                    onClick = { checked = selection.toggleAll() },
                    accessibilityLabel = "Select all",
                )
            } else Small(column.header)
        },
        cellContent = { column, id ->
            if (column.key == "check") {
                Checkbox(
                    state = selection.stateOf(id),
                    onClick = { checked = selection.toggle(id) },
                    accessibilityLabel = names.getValue(id),
                )
            } else Small(names.getValue(id))
        },
    )
}
```

Selecting the last remaining child checks the group. A minus means some descendants
are selected. Pressing it selects the rest, and pressing the check clears that branch.
The header follows the same rules across all roots. The stored set contains selected
leaves and groups awaiting children. A selected group passes its selection to children
when they load. Use `selection.checkedKeys` for the complete set of checked rows,
including fully selected parents.

#### Moving rows

With `onNodeDrop`, the outer 15% at each edge of a group gives `TableDropPosition.Before`
or `After` the entire branch. The middle gives `Inside`, including for collapsed groups.
Adjust `groupDropEdgeFraction` between 0 and 0.5, exclusive. Leaves use the top and bottom
halves. The table rejects drops onto the source or its descendants and cancels a drag
if the visible keys change. Use a side-effect-free `canDrop` predicate for application
rules. Apply the move in `onNodeDrop`. The two-argument `onRowMoved` keeps the original
flat reorder behavior when `onNodeDrop` is omitted.

## Demo

Search the sidebar by component name or registry ID. For example, `datepicker` finds
`Date Picker`. Clear the search with the × button or Escape.

Every component page includes a Kotlin example. Copy a block into a Kotlin file
and call its composable inside `ShadcnUI`. The Toast example sets up its own root.
The Charts examples use HDCharts. The chart and Markdown libraries belong to
DemoApp and are separate from the published UI kit.

When contributing a demo, use `CodeUsage` for the Usage heading, syntax highlighting
and a copy button per fenced block. Include imports, state and sample data in each
block so readers can copy it independently. See the [Select demo](demoApp/commonApp/src/commonMain/kotlin/com/github/jershell/shadcn/ui/components/demo/DemoSelect.kt)
for an example.

### Desktop

Run the desktop demo with `./gradlew :demoApp:desktopApp:run`.

### Android

Build a debug APK with `./gradlew :demoApp:androidApp:assembleDebug`.
The APK is in `demoApp/androidApp/build/outputs/apk/debug/`.
You can also run the Android app from Android Studio.

### iOS

Open `demoApp/iosApp/iosApp.xcodeproj` in Xcode and run the iOS app on an arm64 simulator
or device. The **Build SharedUI** phase builds `:demoApp:commonApp` before compiling Swift.
If Xcode blocks the Gradle script, check the project settings against the
[Kotlin direct integration guide](https://kotlinlang.org/docs/multiplatform/multiplatform-direct-integration.html).

### Web (Wasm)

Run the browser demo with `./gradlew :demoApp:webApp:wasmJsBrowserDevelopmentRun`.

Build the production site with `./gradlew :demoApp:webApp:wasmJsBrowserDistribution`.
The output goes to `demoApp/webApp/build/dist/wasmJs/productionExecutable/`.
The [Pages workflow](.github/workflows/pages.yml) deploys the [live demo](https://jershell.github.io/shadcn-multiplatform/)
separately from the library release.

### Updating package versions

Set `libversion` in [the version catalog](gradle/libs.versions.toml) and increment `demoBuild`
for a new mobile build. Android uses these values for `versionName` and `versionCode`.
The desktop package and iOS marketing version use the numeric part of the SDK version.

Run `python3 scripts/sync_ios_version.py` with Python 3.11 or newer. Keep the generated
[Version.xcconfig](demoApp/iosApp/Version.xcconfig) alongside the catalog change so both
Debug and Release use the new version and build number when opened directly in Xcode.

## Theme tokens regeneration

The theme code (`uikit/.../shadcn/theme/Generated*.kt`, `Theme.kt`, `TokenShadow.kt`) is generated — do not edit it manually. To regenerate it from the Figma export `imports/design-tokens.json`:

```bash
./gradlew importThemeFromFigmaTokens
```

## shadcn/ui reference sync

To refresh the local snapshot of the shadcn/ui reference in `imports/shadcn-reference/` (component sources `*.tsx` and `theme-globals.css`):

```bash
./gradlew syncShadcnReference
```

The reference version is pinned via the `REF` constant in `build-plugin/.../SyncShadcnReference.kt`; after updating it, `git diff` shows what changed in the reference.

## Documentation and design sources

- [shadcn/ui components](https://www.figma.com/community/file/1342715840824755935) by Sitsiilia Bergmann - A well-structured component library aligned with the shadcn component system, regularly maintained.
- [shadcn/ui design system](https://www.figma.com/community/file/1203061493325953101) by Pietro Schirano - A design companion for shadcn/ui. Each component was painstakingly crafted to perfectly match the code implementation.
- [compose-unstyled docs](https://composables.com/compose-unstyled/docs/overview)
- [compose-unstyled custom themes](https://composables.com/compose-unstyled/docs/custom-themes)
- [composables.com/icons](https://composables.com/icons)

## Components

This project implements the [shadcn/ui components](https://ui.shadcn.com/docs/components).

The component plan and status are tracked in [COMPONENTS.md](COMPONENTS.md).

## License

MIT — see [LICENSE](LICENSE).
