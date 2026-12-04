# Changelog

## v2.0.0-beta.1 (Dec 04, 2026)

### Major Changes

- First beta of the v2 messenger. It no longer depends on `@sendbird/chat` and exposes the Delight AI agent SDK's own models.
- `nativeModules.mmkv` now takes a factory that creates an MMKV instance for a given ID (react-native-mmkv v4: `(id) => createMMKV({ id })`, v3: `(id) => new MMKV({ id })`).
- Install with `npm install @sendbird/ai-agent-messenger-react-native@beta`.
- For v1 releases, see `js/react-native/CHANGELOG.md` on the `main` branch.
