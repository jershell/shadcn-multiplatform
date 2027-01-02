# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.2.1] - 2027-01-02

### Added

- `ScheduleEditor` accepts a custom `selectionHint` above the weekly grid. Long instructions
  wrap and keep the grid in place when a time range replaces the hint. The original overload
  retains its localized prompt and JVM signature, including support for a trailing `canStoreCopy` lambda.
- The [weekly schedule example](README.md#weekly-schedule-editor) and the interactive demo
  show how to customize the prompt.

### Changed

- The Android, desktop and iOS demo packages follow the SDK version. Android and iOS
  use build number 2 for this release.

### Fixed

- The iOS demo uses the `SharedUI` framework from `:demoApp:commonApp`. The Xcode build
  phase runs Gradle from the repository root, and the app initializes Koin before rendering
  the first screen.

## [1.2.0] - 2026-12-26

### Added

- `LocalPickerPresentation` switches pickers between popups and bottom sheets. Each field can
  override the presentation and configure the close button, Back, swipe and outside taps.
- `TimeTicker` lets users choose hours and minutes with a configurable step and time bounds.
  `DateTimePicker` combines the time wheel with a calendar and keeps edits in a draft until Apply.
- `ScheduleEditor` edits weekly `WorkPeriod` intervals, including overnight shifts and the
  Sunday-to-Monday boundary. It supports minute-level edits, copying to the next day,
  replacement confirmation and custom validation.
- `TreeTable` supports expandable groups, lazy children with loading and retry states, cell
  actions and subtree moves. `TreeTableSelection` handles partial groups and selects children
  loaded after their parent was checked. `TableSelectAllCheckbox` supports partial selection
  on a single page of a flat table.
- `AdaptiveDialog` supports scrollable forms with pinned actions. `Dialogs.confirmNested`
  opens a confirmation over a form while ordinary messages wait in the queue.
- `Select` and `MultiSelect` accept application models with stable keys, custom labels,
  disabled options and optional search. The `DataItem` overload remains available.
- `LocalCalendarDefaults` supplies shared calendar labels, week start and date formatting.
  Range selection can optionally reject disabled dates between the endpoints.
- `TabsLayout.Fill` distributes extra space across tabs. Overflowing horizontal tabs scroll
  and reveal the selected tab when the selection or window size changes.

### Changed

- **Upgrade from 1.1.1-dev.** Recompile JVM modules that call `Drawer`, `Select`, `SelectItem`,
  the `DialogSpec` constructor or `DialogSpec.copy()`. Their binary signatures changed.
  Custom select rows now use a three-argument lambda without a
  `DropdownMenuPanelScope` receiver. `Drawer` adds dismissal controls, a keyboard offset and
  a bottom sheet footer before its content parameter.
- Desktop applications supply their own native runtime. See the [setup instructions](README.md#getting-started).
- `DropdownMenu` follows the picker presentation by default. In a bottom sheet, submenus
  open as pages with back navigation. `LocalMenuPresentation` and `LocalDialogPresentation`
  allow separate overrides for menus and adaptive dialogs.
- `ShadcnUI` accepts a `ToasterConfig` and lets applications replace or disable the toast
  and dialog hosts independently.
- DemoApp adds sidebar search, copyable Kotlin examples with syntax highlighting, feedback
  when copying an icon and updated charts using HDCharts 3.2.0.
- Updated Kotlin to 2.5.0, Compose Multiplatform to 1.13.0 and compose-unstyled to 2.11.0.

### Fixed

- JVM releases no longer pull in the native desktop runtime of the build machine.
  Removed the duplicate `compose-data-table` dependency declaration.
- Empty toast stacks no longer intercept clicks. Changing the toast layout preserves
  the remaining display time.
- Calendar and date fields clear selections that become unavailable. Changing date
  restrictions preserves the month being viewed.

## [1.1.1-dev] - 2026-11-29

### Fixed

- `Popover` (and everything built on it — `Combobox`, `Command`, `DatePicker`, and the
  `DropdownMenu`/`ContextMenu`/`Menubar`/`NavigationMenu` sub-panels) stopped opening after the
  compose-unstyled 2.10 upgrade: `ModalHost` no longer registers a default-keyed `PortalHost`,
  so the panel portal resolved to nowhere. `ShadcnUI` now wraps the app content in a dedicated
  `PortalHost`, restoring the panels.

## [1.1.0-dev] - 2026-11-28

### Added

- `BottomNavBar` + `BottomNavBarItem`: a bottom navigation bar of icon + label items (shared
  width, evenly weighted), with a count badge (`badgeCount`, capped at `+99`) or a dot
  (`showDot`) over the icon, press-scale feedback, and selection/hover tinting. Selection is
  controlled by the caller. Registered in the demo as `DemoBottomNavBar`.
- Theme color-scheme transition: `colorSchemeTransitionSpec` parameter on `ShadcnTheme` and
  `ShadcnUI` (default `tween(300)` via `DefaultColorSchemeTransitionSpec`). Switching
  light/dark now animates all color tokens and the default content color. Pass `null` for the
  default, or `snap()` to disable the animation.

### Changed

- Toolchain: Compose Multiplatform `1.11.1` → `1.12.0`, compose-unstyled `2.9.0` → `2.10.2`,
  AGP `9.1.0` → `9.1.1`, compose-uri-painter `1.1.0` → `1.2.0`. Kotlin stays `2.4.0`.
- Theme: the theme definition now uses `buildThemeV2 {}` with `ColorScheme.Light` /
  `ColorScheme.Dark` (light/dark declared as named schemes) instead of a hand-rolled
  `LocalThemeIsDark` palette swap. Token access (`Theme[ColorProps][ColorTokens.*]`) and the
  generated token files are unchanged.
- `ShadcnUI`: added a `TooltipHost` (compose-unstyled 2.10+ renders tooltips through a
  dedicated `TooltipHost`; without it tooltips would not appear).

## [1.0.4-dev] - 2026-10-24

### Added

- `Separator`: `style` parameter (`Solid` default, `Dash`, `Dot`) — dashed/dotted lines
  drawn via `PathEffect` (`Dash` 4×/4×, `Dot` round cap + 2× gap).
- `Dialog`: `maxWidth` parameter (was hardcoded `sm:max-w-lg` = 512dp) on
  `Dialog`/`DialogPanelBox`.
- `Sidebar`: `height: Dp?` and `maxLines: Int` on menu `Button`/sub-`Button` — two-line
  labels now possible; text still ellipsizes beyond `maxLines`.
- `Table`: `onRowClick`/`onCellClick` (tap detected on the cell itself — the library's
  disabled cell wrapper consumes the down, so a body-level detector never fires) and a
  `dataTableConfig` escape hatch for tuning the underlying `compose-data-table`
  `DataTableConfig` (applied reactively via `setConfig`).
- Demo: `GithubButton` (Tabler `BrandGithub`) opens the repository; added to the `ToolBar`
  and the sidebar `Footer`. The demo `BuildConfig` now exposes `SDK_VERSION` (from
  `libs.versions.toml`).

### Fixed

- `Table`: column widths are snapped to whole pixels; the rounding remainder is spread
  across columns (largest first) so no stray pixel of horizontal scroll appears.
- `Resizable`: `onDrag` is read via `rememberUpdatedState` (was captured once and could
  go stale across recompositions).

## [1.0.3-dev] - 2026-10-08

### Added

- `Table`: rewritten on top of `com.ryinex.kotlin:compose-data-table` (replaces `lazytable`,
  which is removed as a dependency and exposed as `api` for its own types).
- `ScrollArea` / scrollbars: hover-reveal for the thumb, coalesced scrollbar state
  (`rememberCoalescedScrollbarState` — thumb drags applied once per frame, no lag on heavy
  lazy lists), configurable thumb visibility (`ThumbVisibility.AlwaysVisible`) and size
  (`thumbWidth`/`thumbHeight`), and `minThumbSize` so the thumb stays grabbable on long content.
- `Toast`: `selectable` option — title/description can be selected and copied.
- `Checkbox`: `accessibilityLabel` parameter for icon-only checkboxes (e.g. table row
  selection) without a visible label.

### Changed

- `Pagination`: the ellipsis icon is now tinted with the `foreground` token (was black outside
  a `Button`).
- `Sidebar`: the scrollbar now uses `rememberCoalescedScrollbarState`.
- `README`: added a `Compatibility` section (Kotlin 2.4.0 / Compose Multiplatform 1.11.1 /
  AGP 9.1.0 / JVM 17) to prevent consumption with older toolchains.

### Fixed

- Text selection highlight made the selected text invisible: `primary` and `foreground` have
  the same lightness in each theme (black-on-black in light, white-on-white in dark). The
  selection background is now a translucent `primary` (`alpha 0.3`); Compose cannot tint the
  selected text itself, so a solid fill would keep hiding it.

## [1.0.2-dev] - 2026-09-25

### Added

- `ExtraSmall` typography component; expanded the Typography demo (scale section).
