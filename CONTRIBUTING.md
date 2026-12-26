# Contributing

Branches, pull requests and releases work the way they do in
[Morphe Patches](https://github.com/MorpheApp/morphe-patches).

## Branches

- `dev` holds the next release. Start your branch there and open the pull request against it.
- `main` holds the last stable release. Only `dev` is merged into it.
- Name your branch after the kind of change: `feat/…`, `fix/…`, `chore/…` or `docs/…`.
- `legacy/main` and `legacy/dev` keep the project that was here before. Nothing is merged from or into them.

## Pull requests

A pull request to `dev` is squashed into one commit, and its title becomes that commit's message. Releases and
`CHANGELOG.md` are made from those messages, so write the title for users:

```
fix(Sign-in page theme): Buttons are cut off on wide screens
feat(microG companion): Add an option for the package name
```

- Put the patch name between the brackets, or leave the brackets out if the change isn't about one patch.
- For a fix, describe what went wrong. For a feature, describe what was added.

| Type | Section in the changelog | Next version |
|---|---|---|
| `feat` | ✨ New Features | minor |
| `perf` | 🔧 Improvements | patch |
| `fix` | 🐛 Bug Fixes | patch |
| `bump` | 🚀 Updated App Support | patch |
| `chore`, `docs`, `test`, `refactor` | not listed | none |

A `!` after the type, such as `feat!:`, marks a change that breaks existing installs and raises the major version.

[docs/maintaining.md](docs/maintaining.md) explains how to build and check a change.
