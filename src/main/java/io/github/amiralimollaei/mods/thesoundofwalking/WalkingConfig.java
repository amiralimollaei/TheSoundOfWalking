package io.github.amiralimollaei.mods.thesoundofwalking;

import java.io.Reader;
import java.nio.file.Path;
import java.util.Set;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

//? if 1.21.1 {
/*import io.github.amiralimollaei.mods.thesoundofwalking.config.DebugHudVisibility;
*///?}
import io.github.amiralimollaei.mods.thesoundofwalking.config.EntitySelector;
import io.github.amiralimollaei.mods.thesoundofwalking.config.JsonFile;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.generator.Locomotion;
import net.minecraft.CrashReportCategory;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Nullable;

public class WalkingConfig extends JsonFile {
    private static final int CURRENT_CONFIG_VERSION = 1;

    private int configVersion = CURRENT_CONFIG_VERSION;

    private boolean disabled = false;

    private float volume = 0.7F;
    private float runningVolumeIncrease = 0F;

    private float clientPlayerVolume = 1F;
    private float otherPlayerVolume = 1F;
    private float hostileEntitiesVolume = 1F;
    private float passiveEntitiesVolume = 1F;

    private float wetSoundsVolume = 0.5F;
    private float foliageSoundsVolume = 1F;

    private int maxSteppingEntities = 50;

    private boolean multiplayer = true;
    private boolean global = true;
    private boolean footwear = true;
    private boolean visualiser = false;
    private boolean exclusive = false;

    //? if 1.21.1 {
    /*private DebugHudVisibility debugHudVisibility = DebugHudVisibility.IN_OVERLAY;

    public DebugHudVisibility getDebugHudVisibility() {
        return debugHudVisibility;
    }

    public void setDebugHudVisibility(DebugHudVisibility visibility) {
        this.debugHudVisibility = visibility;
    }
    *///?}

    private Locomotion stance = Locomotion.NONE;

    private EntitySelector targetEntities = EntitySelector.ALL;

    private Set<Identifier> ignoredEntityTypes = Set.of(
            Identifier.withDefaultNamespace("ghast"),
            Identifier.withDefaultNamespace("happy_ghast"),
            Identifier.withDefaultNamespace("phantom")
    );

    public WalkingConfig(Path file) {
        super(file);
    }

    @Override
    @Nullable
    protected JsonFile readJson(Gson gson, Reader reader) {
        JsonObject json = gson.fromJson(reader, JsonObject.class);
        if (json == null) {
            return null;
        }

        JsonElement version = json.get("configVersion");
        int storedVersion = version == null || version.isJsonNull() ? 0 : version.getAsInt();
        float scale = storedVersion < 1 ? 100F : 1F;
        normalizeVolume(json, "volume", scale, 0F);
        normalizeVolume(json, "runningVolumeIncrease", scale, -1F);
        normalizeVolume(json, "clientPlayerVolume", scale, 0F);
        normalizeVolume(json, "otherPlayerVolume", scale, 0F);
        normalizeVolume(json, "hostileEntitiesVolume", scale, 0F);
        normalizeVolume(json, "passiveEntitiesVolume", scale, 0F);
        normalizeVolume(json, "wetSoundsVolume", scale, 0F);
        normalizeVolume(json, "foliageSoundsVolume", scale, 0F);
        json.addProperty("configVersion", Math.max(storedVersion, CURRENT_CONFIG_VERSION));
        return gson.fromJson(json, getClass());
    }

    private static void normalizeVolume(JsonObject json, String key, float scale, float min) {
        JsonElement value = json.get(key);
        if (value != null && !value.isJsonNull()) {
            json.addProperty(key, clampVolume(value.getAsFloat() / scale, min));
        }
    }

    private static float clampVolume(float value, float min) {
        return Float.isNaN(value) ? 0F : Math.clamp(value, min, 1F);
    }

    public boolean isDisabled() {
        return disabled || getGlobalVolume() < 0.01F;
    }

    public boolean getEnabled() {
        return !isDisabled();
    }

    public boolean getDisabled() {
        return disabled;
    }

    public void setDisabled(boolean value) {
        disabled = value;
    }

    public float getGlobalVolume() {
        return volume;
    }

    public void setGlobalVolume(float value) {
        volume = clampVolume(value, 0F);
    }

    public float getRunningVolumeIncrease() {
        return runningVolumeIncrease;
    }

    public void setRunningVolumeIncrease(float value) {
        runningVolumeIncrease = clampVolume(value, -1F);
    }

    public float getClientPlayerVolume() {
        return clientPlayerVolume;
    }

    public void setClientPlayerVolume(float value) {
        clientPlayerVolume = clampVolume(value, 0F);
    }

    public float getOtherPlayerVolume() {
        return otherPlayerVolume;
    }

    public void setOtherPlayerVolume(float value) {
        otherPlayerVolume = clampVolume(value, 0F);
    }

    public float getHostileEntitiesVolume() {
        return hostileEntitiesVolume;
    }

    public void setHostileEntitiesVolume(float value) {
        hostileEntitiesVolume = clampVolume(value, 0F);
    }

    public float getPassiveEntitiesVolume() {
        return passiveEntitiesVolume;
    }

    public void setPassiveEntitiesVolume(float value) {
        passiveEntitiesVolume = clampVolume(value, 0F);
    }

    public float getWetSoundsVolume() {
        return wetSoundsVolume;
    }

    public void setWetSoundsVolume(float value) {
        wetSoundsVolume = clampVolume(value, 0F);
    }

    public float getFoliageSoundsVolume() {
        return foliageSoundsVolume;
    }

    public void setFoliageSoundsVolume(float value) {
        foliageSoundsVolume = clampVolume(value, 0F);
    }

    public int getMaxSteppingEntities() {
        return maxSteppingEntities;
    }

    public void setMaxSteppingEntities(int value) {
        maxSteppingEntities = value;
    }

    public boolean getEnabledMP() {
        return multiplayer;
    }

    public void setMultiplayer(boolean value) {
        multiplayer = value;
    }

    public boolean getGlobal() {
        return global;
    }

    public void setGlobal(boolean value) {
        global = value;
    }

    public boolean getEnabledFootwear() {
        return footwear;
    }

    public void setFootwear(boolean value) {
        footwear = value;
    }

    public boolean isVisualiserRunning() {
        return visualiser;
    }

    public void setVisualiser(boolean value) {
        visualiser = value;
    }

    public boolean isExclusiveMode() {
        return exclusive;
    }

    public void setExclusive(boolean value) {
        exclusive = value;
    }

    public Locomotion getLocomotion() {
        return stance == null ? Locomotion.NONE : stance;
    }

    public void setLocomotion(Locomotion value) {
        stance = value == null ? Locomotion.NONE : value;
    }

    public EntitySelector getEntitySelector() {
        return targetEntities == null ? EntitySelector.ALL : targetEntities;
    }

    public void setEntitySelector(EntitySelector value) {
        targetEntities = value == null ? EntitySelector.ALL : value;
    }

    public boolean isIgnoredForFootsteps(EntityType<?> type) {
        return this.ignoredEntityTypes.contains(EntityType.getKey(type));
    }

    public void populateCrashReport(CrashReportCategory section) {
        section.setDetail("Disabled", getDisabled());
        section.setDetail("Global Volume", volume);
        section.setDetail("User's Selected Stance", getLocomotion());
        section.setDetail("Target Selector", getEntitySelector());
        section.setDetail("Enabled Global", global);
        section.setDetail("Enabled Multiplayer", multiplayer);
    }
}