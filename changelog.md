# Fixes

- Fixed the startup crash "ModList.get() is null" while mods load
- Unifont glyphs are cached again, their accessors were never registered
- Translation cache: a language loading while the cache is written no longer makes the whole save fail
- Model cache: item frame and glow item frame models are cached instead of skipped, they rendered as missing after a cached load
- Model cache: if any model cannot be cached, vanilla loads all models instead of leaving those states with the missing model
- Config screen: languages without a translation for an entry fall back to English instead of showing the raw key
- Caching toast: background lines no longer vanish before they leave the toast
- Caching toast: no longer allocates two lists per frame

# Changes

- Model cache is no longer marked as work in progress and is enabled by default
