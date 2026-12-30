# Cross-platform translation

> Hand-written companion to `SKILL.md`. Load it when the app is not built with SwiftUI, UIKit,
> or AppKit.

The references use Apple's names. Speak the user's framework.

In this repository the mobile client is uni-app with uView Next (`v3-uview-next/`), and the
admin is Vue 3 with Element Plus (`spring2+v3/ruoyi-ui/`). Prefer those names when reviewing
this project's screens or source.

## Vocabulary

| Reference says | Flutter or React Native | Tauri or Electron | uni-app or uView | Vue or Element Plus | Design meaning |
| --- | --- | --- | --- | --- | --- |
| iOS, iPadOS | Mobile, tablet | | Mini program, App, H5 | | Touch first, one-handed reach, compact width |
| macOS | | Desktop | | Admin desktop | Pointer and keyboard, multi-window, menu bar |
| SwiftUI, UIKit, AppKit | Widget tree, components | Web components | Vue page, `u-*` components | Vue SFC, Element Plus | The framework layer |
| System colors, semantic colors | ThemeData, design tokens | CSS custom properties | SCSS tokens, `uni.scss` | CSS variables, Element Plus theme | Colors named by role that adapt to light and dark |
| SF Pro, SF Compact, New York | Platform font, Roboto, custom | System UI font stack | System font stack | System UI font stack | A legible system typeface with optical sizes |
| Dynamic Type | textScaler, font scaling | Page enlargement and font-size settings | System font scale; do not lock text to a fixed `rpx` that cannot grow | Browser zoom and font-size settings | Text scales with the person's setting |
| SF Symbols | Material Icons, Lucide, custom set | Icon set | `u-icon`, one icon set | Element Plus icons, one icon set | One consistent, weight-matched icon system |
| Tab bar | BottomNavigationBar, NavigationBar, tab navigator | | `pages.json` `tabBar`, or `u-tabbar` | | Top-level sections, always visible |
| Sidebar, split view | NavigationRail plus detail | Sidebar plus content pane | | `el-menu` sidebar plus content | Two- or three-column hierarchy |
| Toolbar, navigation bar | AppBar, header | Toolbar | `u-navbar`, native navigation bar | Page header, `el-page-header` | Actions on the current view |
| Sheet, popover | Bottom sheet, modal, dialog | Dialog, panel | `u-popup`, `u-action-sheet`, `u-modal` | `el-dialog`, `el-drawer` | A temporary, focused task |
| Liquid Glass | BackdropFilter blur | backdrop-filter, system vibrancy | Backdrop blur on bars; keep text contrast | `backdrop-filter` on bars | Translucent functional layer over content |
| VoiceOver | TalkBack, Semantics, accessibilityLabel | ARIA, screen reader | Accessible names on tap targets | ARIA, labels on icon buttons | Screen reader support |
| Safe area | SafeArea, insets | Title bar and window controls | `safeAreaInsetTop`, `safeAreaInsetBottom` | | Content never hides under system UI |
| Size classes (compact, regular) | Width and height breakpoints: `LayoutBuilder`, `sizeOf` on `MediaQuery`, `useWindowDimensions` | CSS media and container queries | `rpx` plus width breakpoints | CSS media queries | Layout keyed to the space available, not to the device |
| Menu bar, Dock menu | | Native app menu, tray menu | | | Every command reachable from a menu |
| Widget, Live Activity | A native WidgetKit or ActivityKit target that shows the app's data | | | | Glanceable system surface outside the app; its views are SwiftUI, so the framework supplies data, not drawing |

## Conventions to check

Mobile (Flutter, React Native):

- Bottom tab navigation, 44 pt targets (48 dp on Material), size-class layouts, safe areas,
  system text scaling, keyboard avoidance, and swipe gestures where the platform expects them.
- When one codebase targets iOS and Android, decide per component whether to follow each
  platform's convention or one shared design, and say which. Tab bars, sheets, and back
  navigation are where people notice.

Mobile (uni-app, uView Next):

- Bottom tabs stay visible on top-level pages. Use `pages.json` `tabBar` or `u-tabbar`, not a
  custom row of buttons that disappears on inner pages.
- Navigation bars use `u-navbar` or the native bar, with a back control on pushed pages.
- Sheets and confirms use `u-popup`, `u-action-sheet`, or `u-modal`. Put overlay components at
  the end of the page template.
- Keep tap targets at least 44 pt. Pad for the status bar and home indicator with the uView
  safe-area props.
- Prefer one icon set (`u-icon`) and system fonts. Do not invent a second visual language for
  the same action.

Desktop (Vue 3, Element Plus admin):

- Primary navigation is a sidebar (`el-menu`) plus a content pane. Lists use `el-table` with
  search, empty, and loading states.
- Temporary tasks use `el-dialog` or `el-drawer`. Destructive actions ask for confirmation.
- Every icon-only control has a label or tooltip. Keyboard focus stays visible.
- Hover may reveal extra actions, and the same action stays reachable without hover.

Desktop (Tauri, Electron):

- A native menu bar with every command, standard shortcuts, standard window controls, resizable
  and multi-window layouts, right-click context menus, hover and pointer feedback, and settings
  under the app menu.
- Nothing essential behind hover alone. Touch has no hover, so on a Mac also reveal the control on a
  tap and offer it in a context menu (`pointing-devices.md › Touch support for hidden controls`).
- Prefer the platform's real materials and window controls over a web imitation.

## Tokens per framework

The values in `tokens.md` are the same on every platform. What changes is where they live. Use the names below as a starting point, and check each one against the framework version you use, because they change over time.

| Color | Flutter, in `CupertinoColors` | React Native on iOS, with `PlatformColor` | Tauri or Electron |
| --- | --- | --- | --- |
| System blue | `systemBlue` | `systemBlue` | `--accent` |
| Primary label | `label` | `label` | `--label` |
| Grouped background | `systemGroupedBackground` | `systemGroupedBackground` | `--bg-grouped` |

| Setting to follow | Flutter | React Native | Tauri or Electron |
| --- | --- | --- | --- |
| Light and dark | `platformBrightnessOf` on `MediaQuery`. Leave `brightness` in `CupertinoThemeData` unset, because a set value overrides the system | `useColorScheme` | `prefers-color-scheme` in CSS. In Electron, also `shouldUseDarkColors` on `nativeTheme` |
| Text size | `textScalerOf` on `MediaQuery` | `allowFontScaling`, which is on by default. Leave it on | `rem` units in CSS |

Notes:

- **Flutter with Material.** Map the same roles to `ColorScheme` and `TextTheme`, and keep the point sizes from `tokens.md`.
- **React Native.** The names above are iOS semantic colors, which the system resolves for light and dark mode. Android uses different names, so give Android its own palette.
- **Tauri.** How the window reports its theme depends on the Tauri version. Check the current window API before you rely on it. `prefers-color-scheme` works in every version.
- **Electron.** `nativeTheme` sends an `updated` event when the appearance changes. Repaint then if the app draws its own background.
- **uni-app with uView Next.** Map tab bars to `tabBar` or `u-tabbar`, navigation bars to `u-navbar`, and sheets to `u-popup`. Keep the point sizes from `tokens.md`, converted to `rpx` only for layout scale, not as a reason to shrink tap targets.
- **Vue 3 with Element Plus.** Map sidebars to `el-menu`, tables to `el-table`, and dialogs to `el-dialog`. Follow desktop pointer, keyboard, and density conventions.
