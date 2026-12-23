# AndroidStudio signing key

The old `signing-key.jks` in this repo is not ours — do not use it for releases.

Create our own key once (keep the file and passwords private, back them up):

    keytool -genkeypair -v -keystore androidstudio.jks -alias androidstudio \
      -keyalg RSA -keysize 2048 -validity 10000

Place it at `signing/androidstudio.jks` locally (gitignored), or in CI add
GitHub Actions secrets: `KEYSTORE_BASE64` (base64 of the file),
`SIGNING_STORE_PASSWORD`, `SIGNING_KEY_PASSWORD`, `SIGNING_KEY_ALIAS=androidstudio`,
and decode it to `signing/androidstudio.jks` before assembling.

Without our key, builds use the debug key. Changing signature means the old
build must be uninstalled before installing ours.
