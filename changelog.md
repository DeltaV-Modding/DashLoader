# Fixes

- Cache: closing the game while the cache is written no longer leaves a broken cache behind
- Cache: a loaded cache file is released right away, so Windows can delete or replace old caches
- Cache: native memory is freed after use instead of piling up until the next garbage collection
- Cache: fragments are written in parallel and split evenly
- Modded assets that cannot be cached are skipped with a warning instead of failing the whole save
- Resource packs: an updated pack gets a new cache even if its name stays the same
- Config: an empty or damaged config file no longer crashes the game
- Builds again without the maven servers that went offline
