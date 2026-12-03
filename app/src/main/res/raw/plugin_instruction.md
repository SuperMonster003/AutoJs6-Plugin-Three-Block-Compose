3-Block Compose lets AutoJs6 scripts use Jetpack Compose and Material 3 interfaces: a script declares the interface through `compose`, and the plugin renders it as a UI mode page, a floating window or a dialog. The plugin also includes a visual designer and a component gallery, opened from its launcher icon.

### Getting started

1. Make sure this plugin is enabled in the AutoJs6 Plugin Center.
2. Open 3-Block Compose from its launcher icon and tap the + button "New project", or choose "Import script or zip" from the menu.
3. Select a node on the canvas or in "Outline", change it on the "Properties" page, and tap "Save" when done.
4. In the menu of the edit page, choose "Run in AutoJs6" to run the script, or "Open in AutoJs6 editor" to keep writing it.

### Main features

- **Material 3 components**: text, buttons, input fields, lists, navigation, menus, date pickers and more, with state, events and modifier chains.
- **Several hosts**: `compose.mount` shows a UI mode page, `compose.floaty` creates a floating window, `compose.dialog` shows a dialog, and `compose.attach` embeds into an XML layout.
- **Visual designer**: edits JavaScript, TSX and "UI (XML)" projects, with a canvas and the "Outline", "Properties", "State" and "Console" pages, and shows "Validation" results as you edit.
- **Interactive preview**: with "Interact" on, a JavaScript project runs in a restricted sandbox inside the plugin; a "UI (XML)" project is really run by AutoJs6 after a confirmation the first time.
- **Component gallery**: "Component gallery" shows the preview and script of components by category, with "Copy script" and "Run in AutoJs6".
- **Editor integration**: "Open in 3-Block Compose designer" in the AutoJs6 editor menu edits the current script directly, and the editor loads the changes when you return after saving.
- **Projects**: import scripts, zip files and folders, use "Export to file", or hand a project to AutoJs6 with "Import into AutoJs6 scripts".

### Using it in scripts

A UI mode script keeps state with `compose.state` and passes a render function to `compose.mount`; the interface updates when the state changes:

```js
'ui';

let count = compose.state(0);
compose.mount(function () {
    return compose.Column({padding: 16},
        compose.Text({key: 'count', text: 'Count: ' + count.value}),
        compose.Button({key: 'increment', onClick: function () {
            count.value++;
        }}, 'Increment'));
});
```

- A non-UI script can create a floating window with `compose.floaty` after AutoJs6 has been granted the floating window permission; without it, the call reports `PERMISSION_REQUIRED` and does not open the permission page.
- `.tsx` files can describe the interface with TSX tags, which requires the TypeScript Engine plugin; plain `.js` scripts do not need it.
- In Bun, use `host.compose` after turning on `ui.compose` in the settings page of the Bun Runtime plugin.

### Requirements

- Android 7.0 or later, AutoJs6 6.8.0 or later.
- TSX projects in the designer require TypeScript Engine 0.7.0 or later; without it they open as read-only source.
- Running a JavaScript project in the interactive preview requires Android 8.0 or later; the interactive preview of a "UI (XML)" project requires Android 13 or later, and input fields on the canvas receive keyboard input only from Android 15.
- The designer can edit projects without AutoJs6; running, opening in the AutoJs6 editor and the layout preview require AutoJs6 to be installed.

### FAQ

**Why calls to `compose` report an error**

`compose` is provided by AutoJs6 and rendered by this plugin. Calls fail when this plugin is not installed, is turned off or is not compatible with AutoJs6; enable or update this plugin in the Plugin Center and run the script again, or check first with `compose.isAvailable()`.

**What to do when mounting asks for UI mode**

`compose.mount` works only in UI mode scripts; add `'ui';` at the start of the script. A non-UI script can use `compose.floaty` or `compose.dialog` instead.

**When the designer runs scripts**

While editing, the designer only parses the script and previews it with the plugin's own renderer; event handlers do not run. With "Interact" on, a JavaScript project runs in a sandbox that offers only compose, console, toast and timers, and a run longer than about 3 seconds is stopped; a "UI (XML)" project is fully run by AutoJs6, so side effects such as file and network access really happen.

**Why the designer refuses to open some scripts**

The designer recognizes only top-level `compose.state` declarations and a single `compose.mount`, `compose.floaty` or `compose.dialog` call, and keeps other statements as they are. Structures that cannot map to the canvas, such as several mounts or a root that is not a compose component, are refused with the line and column.

**Using this plugin in packaged apps**

A packaged app also needs a compatible 3-Block Compose installed and enabled on the device at run time, and its enabled state is recorded separately for that app.

See [AutoJs6 documentation > 3-Block Compose](https://supermonster003.github.io/AutoJs6-Documentation/#/compose) for the full API, [AutoJs6 documentation > 3-Block Compose designer](https://supermonster003.github.io/AutoJs6-Documentation/#/composeDesigner) for the designer, and the [project homepage](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Block-Compose) for other information.
