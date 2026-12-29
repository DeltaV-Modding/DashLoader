# Fixes

- Cache: closing the game while the cache is written no longer leaves a broken cache behind
- Cache: a loaded cache file is released right away, so Windows can delete or replace old caches
- Cache: fragments are split evenly
- Builds again without the maven servers that went offline
- The first start without a cache no longer crashes
