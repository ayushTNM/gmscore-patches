# Maintaining

## Setup

You need bash, Temurin JDK 21.0.13.1+2 and these pinned files:

| File | SHA-256 |
|---|---|
| [`com.google.android.gms-252432038.apk`](https://github.com/microg/GmsCore/releases/download/v0.3.19.252432/com.google.android.gms-252432038.apk) | `9538d04e2a9dec0d4bc6bf1fdc6f10fa1d538633b5c2bef828f4225ab3fe2390` |
| [`com.google.android.gms-252432036.apk`](https://github.com/microg/GmsCore/releases/download/v0.3.18.252432/com.google.android.gms-252432036.apk) | `1094fa60ace2367ac52bd08d1bd4f33fa8144ba930e355121b28234b8ebbf382` |
| [`morphe-desktop-2.7.0-all.jar`](https://github.com/MorpheApp/morphe-desktop/releases/download/v2.7.0/morphe-desktop-2.7.0-all.jar) | `7d6a28a58bd772f80646f6c4aa3bf5fae7836ded0702705750a5bd5d6144b583` |

```bash
export JAVA_HOME=/path/to/temurin-21 PATH="$JAVA_HOME/bin:$PATH"
export APK=/path/to/com.google.android.gms-252432038.apk   # or -252432036
export DESKTOP=/path/to/morphe-desktop-2.7.0-all.jar
```

No Android SDK is needed. The build stops when it finds a signing key (`MORPHE_SIGNING_KEY`, `morphe-signing.key` or
`morphe-signing.pub`), because releases aren't signed.

## Check a change

```bash
tools/check /new/directory quick   # while you work
tools/check /new/directory         # before a release
```

Run it once for each supported microG version, with `APK` set to that file. It works on the version it finds there.

Both build the bundle, patch the APK seven times through the real bundle loader and compare each result with the reviewed
changes. The full run adds the unit tests, the format check and the audit's self test. `GRADLE_ARGS` passes extra
arguments to Gradle, such as `--offline`. The bundle, the APKs and the logs end up in the directory.

| Selection | Patches |
|---|---|
| `base` | the companion and the sign-in theme |
| `full` | `base` and the accounts patch: what users get by default |
| `extras` | `full` and the patches that are off by default: Huawei sign-in and Hide icon from launcher |
| `login` | `full` with the option Ask Google for its dark page |
| `plain` | `full` without the sign-in theme |
| `revanced` | `full` with the package name `app.revanced`. Expects `changes.txt` with that name in it |
| `alone` | the sign-in theme and Huawei sign-in without the companion. The accounts patch is selected too, and has to skip itself |

What each part catches:

| Part | Catches |
|---|---|
| Unit tests | wrong logic; they run the patched methods in a small DEX interpreter |
| `tools/audit verify` | any difference from the official APK that isn't in the version's `changes.txt`; a broken ZIP, resource table or startup profile |
| `tools/audit types` | code that Android's verifier would reject when the app runs. The accepted lines in the version's `types.txt` all concern framework types, which the checker doesn't know |
| `tools/audit selftest` | an audit that lets damage through: it damages a good APK in many ways and expects each one to fail |

None of this proves that the app works on a phone. Test sign-in, playback and the Cloud Messaging list in both apps.

## When the output changes on purpose

```bash
tools/audit changes "$APK" out/full.apk > inventory/0.3.19/changes.txt   # the directory of the version in APK
git diff inventory
```

Read that diff line by line and commit it with the code. It is the review: `verify` only proves that the APK has the
changes in this file, not that they are right. The `base` expectation is derived from the same file, because the two
outputs differ in one method body (`AuthManager.accountClient`). `extras` is derived too: it adds two
manifest entries and removes one. Do the same with `tools/audit types` and
`types.txt`.

`login.diff` and `plain.diff` hold what those two selections change on top of `changes.txt`. Make them again whenever
`changes.txt` or the sign-in theme changes:

```bash
for s in login plain; do
  tools/audit changes "$APK" out/$s.apk | diff -u --label changes.txt --label $s.txt inventory/0.3.19/changes.txt - > inventory/0.3.19/$s.diff
done
```

`alone.txt` and `alone-types.txt` are complete lists: the output of `tools/audit changes` and `tools/audit types` for
`out/alone.apk`.

## Check an APK from Morphe Manager

```bash
tools/phase1 signed manager.apk    # prints the signer, refuses anything unusual in the signature
MANAGER_SIGNER_SHA256=<that signer> tools/audit verify "$APK" manager.apk inventory/0.3.19/changes.txt manager full
```

If Manager removed native libraries for other processors, use `manager:arm64-v8a` (or the ABI it kept) as the mode.

## Add a microG version

The patches refuse every version that isn't in `core/Version.kt`. The expected values are in `core/Release.kt` and
`dex/CodeSites.kt`, one table for all versions. Where 0.3.19 differs, the table says so with `since19(before, after)`,
`added19(...)` and `removed19(...)`. For a new version:

1. Add it to `core/Version.kt`, `entry/Entry.kt`, `patches/build.gradle.kts`, `tools/check` and the `Pins.java` files.
2. Compare it with the previous version: `tools/audit changes` also works on two official files.
3. List the uses of Google and microG names in both with `tools/sites scan` and decide about every new or moved one.
   [`inventory/routing.md`](../inventory/routing.md) has the reasoning so far. `sites.json` holds the result per version.
4. Review each edited method against the new code before you add its fingerprint. A fingerprint includes line numbers, so
   it can change while the code doesn't. Never loosen a match to get past an error.
5. Generate the version's `changes.txt` and `types.txt`, compare them with those of the previous version, run the full
   check for every version, and test on a phone.

`tools/sites check` and `selftest` still cover 0.3.18 only. For the other versions the unit test `CodeLedgerDexTest`
compares `sites.json` with the APK.

## Release

[CONTRIBUTING.md](../CONTRIBUTING.md) describes the branches and the titles of pull requests. Never set a version or edit
`CHANGELOG.md` or `patches-bundle.json` by hand: the Release workflow does that from the commit messages.

1. Merge the pull requests into `dev` with a squash. The Check workflow then runs `tools/check` for every microG version.
2. Start the Release workflow on `dev`: `gh workflow run release.yml --ref dev`. It publishes `v<version>-dev.<n>`, which
   Morphe Manager offers to sources with "Pre-release patches" on.
3. Test that pre-release on a phone.
4. Merge the open pull request from `dev` to `main` with a merge commit. The Release workflow publishes `v<version>` for
   everyone and merges `main` back into `dev`.

GitHub builds the released file again, so it isn't the same file as the one you tested. Only the version and the build
time in its manifest should differ.
