# Let the user choose between two names

Morphe Patches 2.8.0 renamed Morphe's microG from `app.revanced.android.gms` to `app.morphe.android.gms`, and YouTube and
YouTube Music look for exactly that name. Apps patched before still look for the old one. The companion therefore has the
option **Package name** with two values, `app.morphe` (the default) and `app.revanced`. This replaces the fixed name of
[ADR 0003](0003-fixed-namespace.md); its single `Namespace` object stays, and now builds its maps from the chosen value.

The rest of every name follows from this first part, as in Morphe's own patch, so there is nothing else to choose.

## Considered Options

- Free text: rejected. The apps look for one of these two names, so any other value only makes a microG that nothing uses.
- Only the new name: rejected. Everyone would have to patch YouTube again before microG works.
- Both names in one app: impossible, because an app has one package name.

## Consequences

- The tables and inventories are written with `app.morphe`. The official app contains neither name, so the other output is
  the same list with the other name in it. `tools/check` patches and audits both.
- Changing the name makes another app: it is installed next to the old one and starts without accounts.
- Morphe's app warns once about a microG that isn't signed with Morphe's key. The user can ignore that.
