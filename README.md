this is all AI slop so far - will eventually clean up

# Shortcut Sheet

Close the last editor tab in PyCharm to see shortcuts grouped into six sections. The sheet fits one to three columns into the available width. It shows the first keyboard binding for each action in your active keymap and skips unassigned actions.

## Build on macOS

Run the block below from the repository root in Terminal. It uses the Java compiler and libraries bundled with PyCharm, plus the macOS `zip` utility. Change `ide` if your app is installed elsewhere.

Verified with PyCharm 2026.3.1 (build `263.8311.194`). The plugin uses an internal JetBrains API, so [plugin.xml](META-INF/plugin.xml) limits installation to builds from `263.8311` through `263.*`.

```sh
(
  set -e
  ide="/Applications/PyCharm.app/Contents"
  build=$(mktemp -d)
  mkdir -p "$build/classes/META-INF" "$build/ShortcutSheet/lib"

  "$ide/jbr/Contents/Home/bin/javac" -proc:none -cp "$ide/lib/*" \
    -d "$build/classes" ShortcutSheet.java
  cp META-INF/plugin.xml "$build/classes/META-INF/"

  (cd "$build/classes" && zip -q "$build/ShortcutSheet/lib/ShortcutSheet.jar" \
    META-INF/plugin.xml shortcuts/ShortcutSheet.class)
  (cd "$build" && zip -q ShortcutSheet.zip ShortcutSheet/lib/ShortcutSheet.jar)
  mv "$build/ShortcutSheet.zip" ./ShortcutSheet.zip
  unzip -t ShortcutSheet.zip
)
```

The result is **ShortcutSheet.zip** in the repository root. Each build replaces the previous ZIP. The inner JAR contains the compiled Java class and the plugin descriptor. The outer ZIP gives PyCharm the plugin directory structure it expects.

## Install or update

1. In PyCharm, open **Settings → AI → Air → Chat** and clear **Show Air prompt on empty screen** if enabled.
2. Open **Settings → Plugins**, click the gear icon and choose **Install Plugin from Disk**.
3. Select **ShortcutSheet.zip** without extracting it. Restart PyCharm if prompted.
4. Open a project and close all editor tabs. Resize the editor to see the sections reflow.

## Change the shortcuts

In [ShortcutSheet.java](ShortcutSheet.java), each `section(...)` call takes a heading followed by pairs of display labels and PyCharm action IDs. For example, `"Go to file", "GotoFile"` displays the current binding for `GotoFile`. Keep each label with its ID. Rebuild and reinstall after editing the source.

To change a key combination, use **Settings → Keymap** in PyCharm. The plugin reads bindings when the sheet is created, so reopen and close a file to refresh it.
