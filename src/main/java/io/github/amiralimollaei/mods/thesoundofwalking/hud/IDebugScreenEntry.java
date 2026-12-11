package io.github.amiralimollaei.mods.thesoundofwalking.hud;

/// version independent debug screen entry contract
public interface IDebugScreenEntry {
    String getKey();
    void collect(IDebugFactCollector collector);
}
