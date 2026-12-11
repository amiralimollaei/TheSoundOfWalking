package io.github.amiralimollaei.mods.thesoundofwalking.sound;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Stream;

import io.github.amiralimollaei.mods.thesoundofwalking.sound.generator.StepSoundGenerator;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.pack.SoundPack;
import net.minecraft.client.sounds.SoundManager;
import org.jetbrains.annotations.Nullable;

import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Unit;

import io.github.amiralimollaei.mods.thesoundofwalking.WalkingConfig;
import io.github.amiralimollaei.mods.thesoundofwalking.TheSoundOfWalking;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.pack.LegacySoundPack;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.player.ImmediateSoundPlayer;
import io.github.amiralimollaei.mods.thesoundofwalking.util.Multiversion;
import io.github.amiralimollaei.mods.thesoundofwalking.util.PlayerUtil;
import io.github.amiralimollaei.mods.thesoundofwalking.world.BlockSounds;
import io.github.amiralimollaei.mods.thesoundofwalking.world.Solver;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
//? if >1.21.1 {
import net.minecraft.util.profiling.Profiler;
//?} else {
/*import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.Squid;
*///?}
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
//? if >1.21.1 {
import net.minecraft.world.entity.animal.AgeableWaterCreature;
//?}
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.player.Player;
import io.github.amiralimollaei.mods.thesoundofwalking.world.BlockSoundSolver;
import org.jspecify.annotations.NonNull;

//? if 1.21.1 && fabric {
/*public class SoundEngine implements net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener {
*///?} else {
public class SoundEngine implements PreparableReloadListener {
//?}
    public static final Identifier ID = TheSoundOfWalking.id("sounds");
    private static final Set<Identifier> BLOCKED_PLAYER_SOUNDS = Set.of(
            Multiversion.soundId(SoundEvents.PLAYER_SWIM),
            Multiversion.soundId(SoundEvents.PLAYER_SPLASH),
            Multiversion.soundId(SoundEvents.PLAYER_BIG_FALL),
            Multiversion.soundId(SoundEvents.PLAYER_SMALL_FALL)
    );

    private final Solver solver = new BlockSoundSolver(this);
    private final ImmediateSoundPlayer soundPlayer = new ImmediateSoundPlayer(this);
    private final Set<Entity> stepTargets = Collections.newSetFromMap(new IdentityHashMap<>());

    private final WalkingConfig config;

    private final SoundPackLoader packLoader;

    public SoundEngine(WalkingConfig config) {
        this.config = config;
        packLoader = new SoundPackLoader(config, soundPlayer);
    }

    public float getVolumeForSource(LivingEntity source) {
        float volume = config.getGlobalVolume();

        if (source instanceof Player) {
            if (PlayerUtil.isClientPlayer(source)) {
                volume *= config.getClientPlayerVolume();
            } else {
                volume *= config.getOtherPlayerVolume();
            }
        } else if (source instanceof Monster) {
            volume *= config.getHostileEntitiesVolume();
        } else {
            volume *= config.getPassiveEntitiesVolume();
        }

        float runningProgress = ((StepSoundSource) source).theSoundOfWalking$getStepGenerator(this)
                .map(generator -> generator.getMotionTracker().getSpeedScalingRatio(source))
                .orElse(0F);

        return volume * (1F + config.getRunningVolumeIncrease() * runningProgress);
    }

    public Isolator getIsolator() {
        return packLoader.active();
    }

    public JsonObject missingSoundReport() {
        return soundPlayer.missingSoundReport(getIsolator(), Minecraft.getInstance().getSoundManager());
    }

    public Solver getSolver() {
        return solver;
    }

    public WalkingConfig getConfig() {
        return config;
    }

    public void reload() {
        if (config.getEnabled()) {
            reloadEverything(Minecraft.getInstance().getResourceManager());
        } else {
            shutdown();
        }
    }

    public boolean isEnabledFor(Entity entity) {
        return hasData() && isRunning(Minecraft.getInstance()) && config.getEntitySelector().test(entity);
    }

    public boolean hasData() {
        return packLoader.hasData();
    }

    public boolean isRunning(Minecraft client) {
        return !client.isPaused() && isActive(client);
    }

    public boolean isActive(Minecraft client) {
        return hasData()
                && config.getEnabled()
                && (PlayerUtil.isUnpublishedSingleplayer(client) || config.getEnabledMP());
    }

    public boolean isWaterCreature(final Entity entity) {
        return
                //? if >1.21.1 {
                entity instanceof AgeableWaterCreature;
                //?} else {
                /*entity instanceof Dolphin || entity instanceof Squid;
                *///?}
    }

    private Stream<? extends Entity> getTargets(final Entity localPlayer) {
        var golems = getIsolator().golems();
        final List<? extends Entity> entities = localPlayer.level().getEntities((Entity)null, localPlayer.getBoundingBox().inflate(16),
                e -> e instanceof LivingEntity
                && !config.isIgnoredForFootsteps(e.getType())
                && !isWaterCreature(e)
                && !(e instanceof Shulker || e instanceof ArmorStand) // these never produce walking sounds
                && !golems.contains(e.getType())
                && !e.isPassenger()
                && !((LivingEntity)e).isSleeping()
                && (!(e instanceof Player) || !e.isSpectator())
                && e.distanceToSqr(localPlayer) <= 256
                && config.getEntitySelector().test(e));

        if (entities.size() < config.getMaxSteppingEntities()) {
            return entities.stream();
        }

        final Comparator<Entity> nearest = Comparator.comparingDouble(e -> e.distanceToSqr(localPlayer));
        Set<Integer> alreadyVisited = new HashSet<>();
        return entities.stream()
            .sorted(nearest)
                    // Always play sounds for players and the entities closest to the local player
                        // If multiple entities share the same block, only play sounds for one of each distinct type
            .filter(e -> e == localPlayer || e instanceof Player || (alreadyVisited.size() < config.getMaxSteppingEntities() && alreadyVisited.add(Objects.hash(e.getType(), e.blockPosition()))));
    }

    public boolean isStepTarget(Entity entity) {
        return stepTargets.contains(entity);
    }

    public void onFrame(Minecraft client) {
        var isolator = getIsolator();
        var player = client.player;
        boolean running = player != null && !player.isRemoved() && isRunning(client);
        stepTargets.clear();
        if (running) {
            getTargets(player).forEach(e -> {
                stepTargets.add(e);
                try {
                    ((StepSoundSource) e).theSoundOfWalking$getStepGenerator(this).ifPresent(StepSoundGenerator::generateFootsteps);
                } catch (Throwable t) {
                    CrashReport report = CrashReport.forThrowable(t, "The Sound of Walking: generating entity footstep sounds");
                    CrashReportCategory section = report.addCategory("Entity being ticked");
                    if (e == null) {
                        section.setDetail("Entity Type", "null");
                    } else {
                        e.fillCrashReportCategory(section);
                        section.setDetail("Entity's Locomotion Type", isolator.locomotions().lookup(e));
                        section.setDetail("Entity is Golem", isolator.golems().contains(e.getType()));
                    }
                    config.populateCrashReport(report.addCategory("The Sound of Walking configuration"));
                    throw new ReportedException(report);
                }
            });
        }
        isolator.acoustics().think(client.level, running);
    }

    public boolean onSoundReceived(ClientboundSoundPacket packet) {
        @Nullable Holder<SoundEvent> event = packet.getSound();
        @Nullable ClientLevel world = Minecraft.getInstance().level;

        if (world == null || event == null || !isActive(Minecraft.getInstance())) {
            return false;
        }

        var sound = Either.unwrap(event.unwrap().mapBoth(Multiversion::keyId, Multiversion::soundId));

        if (BLOCKED_PLAYER_SOUNDS.contains(sound)) {
            return true;
        }
        if (packet.getSource() != SoundSource.PLAYERS) {
            return false;
        }
        var state = world.getBlockState(BlockPos.containing(packet.getX(), packet.getY() - 1, packet.getZ()));
        var stepAtPos = BlockSounds.stepSound(BlockSounds.get(state, world));
        return stepAtPos != null && sound.equals(Multiversion.soundId(stepAtPos));
    }

    //? if 1.21.1 && fabric {
    /*@Override
    public Identifier getFabricId() {
        return ID;
    }
    *///?}

    @Override
    //? if >1.21.1 {
    public @NonNull CompletableFuture<Void> reload(@NonNull SharedState store, @NonNull Executor prepareExecutor, PreparableReloadListener.PreparationBarrier fence, @NonNull Executor applyExecutor) {
        return fence.wait(Unit.INSTANCE).thenRunAsync(() -> reloadResources(store.resourceManager(), Profiler.get()), applyExecutor);
    }
    //?} else {
    /*public CompletableFuture<Void> reload(PreparationBarrier fence, ResourceManager manager, ProfilerFiller preparationProfiler,
            ProfilerFiller applyProfiler, Executor prepareExecutor, Executor applyExecutor) {
        return fence.wait(Unit.INSTANCE).thenRunAsync(() -> reloadResources(manager, applyProfiler), applyExecutor);
    }
    *///?}

    private void reloadResources(ResourceManager manager, ProfilerFiller profiler) {
        profiler.push("The Sound of Walking: reload sounds");
        try {
            reloadEverything(manager);
        } finally {
            profiler.pop();
        }
    }

    public void reloadEverything(ResourceManager resourceManager) {
        SoundManager soundManager = Minecraft.getInstance().getSoundManager();
        SoundPack pack = LegacySoundPack.adapt(resourceManager, soundManager);
        soundPlayer.loadFallbacks(pack);
        packLoader.reload(pack, name -> soundPlayer.canPlay(name, soundManager));
    }

    public void shutdown() {
        packLoader.clear();
    }
}