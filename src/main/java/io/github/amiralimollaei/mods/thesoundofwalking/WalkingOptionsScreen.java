package io.github.amiralimollaei.mods.thesoundofwalking;

import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

//? if >1.21.1 {
import com.google.gson.FormattingStyle;
//?}
import com.google.gson.internal.Streams;
import com.google.gson.stream.JsonWriter;
import com.mojang.serialization.JsonOps;
import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;

import io.github.amiralimollaei.mods.thesoundofwalking.config.EntitySelector;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.acoustics.Acoustic;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.acoustics.AcousticsFile;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.generator.Locomotion;
import io.github.amiralimollaei.mods.thesoundofwalking.util.BlockReport;
import io.github.amiralimollaei.mods.thesoundofwalking.util.ResourceUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

class WalkingOptionsScreen {
    public static final Component TITLE = Component.translatable("menu.the_sound_of_walking.title");

    Screen build(Screen parentScreen) {
        WalkingConfig config = TheSoundOfWalking.getInstance().getConfig();

        return YetAnotherConfigLib.createBuilder()
                .title(Component.translatable("%s (%s)", TITLE, TheSoundOfWalking.getInstance().getOptionsKeyBinding().getTranslatedKeyMessage()))
                .category(ConfigCategory.createBuilder()
                        .name(TITLE)
                        .tooltip(Component.literal("Main options."))
                        .group(OptionGroup.createBuilder()
                                .name(Component.literal("General"))
                                .description(OptionDescription.of(Component.literal("General mod settings.")))
                                .option(Option.<Boolean>createBuilder()
                                        .name(Component.translatable("key.the_sound_of_walking.toggle"))
                                        .description(OptionDescription.of(Component.translatable("menu.the_sound_of_walking.disable_mod")))
                                        .binding(false, config::getDisabled, config::setDisabled)
                                        .controller(opt -> BooleanControllerBuilder.create(opt)
                                                .formatValue(state ->
                                                        Component.translatable(
                                                                "key.the_sound_of_walking.toggle." + (state ? "disabled": "enabled")
                                                        ).withStyle(state ? ChatFormatting.RED : ChatFormatting.GREEN))
                                                .coloured(false))
                                        .build())
                                .option(Option.<Boolean>createBuilder()
                                        .name(Component.translatable("menu.the_sound_of_walking.multiplayer"))
                                        .binding(true, config::getEnabledMP, config::setMultiplayer)
                                        .controller(TickBoxControllerBuilder::create)
                                        .controller(opt -> BooleanControllerBuilder.create(opt)
                                                .formatValue(state -> Component.translatable("menu.the_sound_of_walking.multiplayer." + state))
                                                .coloured(true))
                                        .build())
                                .build())
                        .group(OptionGroup.createBuilder()
                                .name(Component.translatable("menu.the_sound_of_walking.group.volume"))
                                .description(OptionDescription.of(Component.literal("Volume settings for footstep sounds.")))
                                .option(createVolumeOption("volume", 70, 0, 100, config::getGlobalVolume, config::setGlobalVolume))
                                .option(createVolumeOption("volume.player", 100, 0, 100, config::getClientPlayerVolume, config::setClientPlayerVolume))
                                .option(createVolumeOption("volume.other_players", 100, 0, 100, config::getOtherPlayerVolume, config::setOtherPlayerVolume))
                                .option(createVolumeOption("volume.hostile_entities", 100, 0, 100, config::getHostileEntitiesVolume, config::setHostileEntitiesVolume))
                                .option(createVolumeOption("volume.passive_entities", 100, 0, 100, config::getPassiveEntitiesVolume, config::setPassiveEntitiesVolume))
                                .option(createVolumeOption("volume.wet", 50, 0, 100, config::getWetSoundsVolume, config::setWetSoundsVolume))
                                .option(createVolumeOption("volume.foliage", 100, 0, 100, config::getFoliageSoundsVolume, config::setFoliageSoundsVolume))
                                .option(createVolumeOption("volume.running", 0, -100, 100, config::getRunningVolumeIncrease, config::setRunningVolumeIncrease))
                                .build())
                        .group(OptionGroup.createBuilder()
                                .name(Component.translatable("menu.the_sound_of_walking.group.footsteps"))
                                .description(OptionDescription.of(Component.literal("Volume settings for footstep sounds.")))
                                .option(Option.<Locomotion>createBuilder()
                                        .name(Component.translatable("menu.the_sound_of_walking.stance"))
                                        .description(v -> OptionDescription.of(v.getOptionTooltip()))
                                        .binding(new Binding<>() {
                                            @Override
                                            public void setValue(Locomotion value) {
                                                config.setLocomotion(value);
                                            }

                                            @Override
                                            public Locomotion getValue() {
                                                return config.getLocomotion();
                                            }

                                            @Override
                                            public Locomotion defaultValue() {
                                                return Locomotion.NONE;
                                            }
                                        })
                                        .controller(opt -> EnumControllerBuilder.create(opt)
                                                .enumClass(Locomotion.class)
                                                .formatValue(Locomotion::getOptionName)
                                        )
                                        .build())
                                .option(Option.<EntitySelector>createBuilder()
                                        .name(Component.translatable("menu.the_sound_of_walking.global"))
                                        .binding(new Binding<>() {
                                            @Override
                                            public void setValue(EntitySelector value) {
                                                config.setEntitySelector(value);
                                            }

                                            @Override
                                            public EntitySelector getValue() {
                                                return config.getEntitySelector();
                                            }

                                            @Override
                                            public EntitySelector defaultValue() {
                                                return EntitySelector.ALL;
                                            }
                                        })
                                        .controller(opt -> EnumControllerBuilder.create(opt).
                                                enumClass(EntitySelector.class)
                                                .formatValue(EntitySelector::getOptionName)
                                        )
                                        .build())
                                .option(createOnOffOption("footwear", true, config::getEnabledFootwear, config::setGlobal))
                                .option(createOnOffOption("exclusive_mode", false, config::isExclusiveMode, config::setExclusive))
                                .build())
                        .group(OptionGroup.createBuilder()
                                .name(Component.translatable("menu.the_sound_of_walking.group.debugging"))
                                .option(ButtonOption.createBuilder()
                                        .name(Component.translatable("menu.the_sound_of_walking.report.concise"))
                                        .description(OptionDescription.of(Component.translatable("menu.the_sound_of_walking.report.concise.tooltip")))
                                        .available(Minecraft.getInstance().level != null)
                                        .action((screen, opt) -> {
                                            opt.setAvailable(false);
                                            BlockReport.execute(TheSoundOfWalking.getInstance().getEngine().getIsolator(), "report_concise", false)
                                                    .thenRun(() -> opt.setAvailable(true));
                                        })
                                        .build())
                                .option(ButtonOption.createBuilder()
                                        .name(Component.translatable("menu.the_sound_of_walking.report.full"))
                                        .description(OptionDescription.of(Component.translatable("menu.the_sound_of_walking.report.full.tooltip")))
                                        .available(Minecraft.getInstance().level != null)
                                        .action((screen, opt) -> {
                                            opt.setAvailable(false);
                                            BlockReport.execute(TheSoundOfWalking.getInstance().getEngine().getIsolator(), "report_full", false)
                                                    .thenRun(() -> opt.setAvailable(true));
                                        })
                                        .build())
                                .option(ButtonOption.createBuilder()
                                        .name(Component.translatable("menu.the_sound_of_walking.report.missing_sounds"))
                                        .description(OptionDescription.of(Component.translatable("menu.the_sound_of_walking.report.missing_sounds.tooltip")))
                                        .available(Minecraft.getInstance().level != null)
                                        .action((screen, opt) -> {
                                            var report = TheSoundOfWalking.getInstance().getEngine().missingSoundReport();
                                            opt.setAvailable(false);
                                            BlockReport.execute(loc -> {
                                                try (var writer = new JsonWriter(Files.newBufferedWriter(loc))) {
                                                    writer.setIndent("    ");
                                                    Streams.write(report, writer);
                                                }
                                            }, "report_missing_sounds", ".json").thenRun(() -> opt.setAvailable(true));
                                        })
                                        .build())
                                .option(ButtonOption.createBuilder()
                                        .name(Component.translatable("menu.the_sound_of_walking.report.acoustics"))
                                        .description(OptionDescription.of(Component.translatable("menu.the_sound_of_walking.report.acoustics.tooltip")))
                                        .action((screen, opt) -> {
                                            opt.setAvailable(false);
                                            BlockReport.execute(loc -> {
                                                ResourceUtils.forEach(AcousticsFile.FILE_LOCATION, Minecraft.getInstance().getResourceManager(), reader -> {
                                                    Map<String, Acoustic> acoustics = new HashMap<>();
                                                    @SuppressWarnings("deprecation")
                                                    AcousticsFile file = AcousticsFile.read(reader, acoustics::put, true);
                                                    if (file != null) {
                                                        for (var acoustic : acoustics.entrySet()) {
                                                            Acoustic.CODEC.encodeStart(JsonOps.INSTANCE, acoustic.getValue()).resultOrPartial(error -> {
                                                                TheSoundOfWalking.logger.error("Error whilst exporting acoustic: {}", error);
                                                            }).ifPresent(json -> {
                                                                try (var writer = new JsonWriter(Files.newBufferedWriter(loc.resolve(acoustic.getKey().toLowerCase(Locale.ROOT) + ".json")))) {
                                                                    //? if >1.21.1 {
                                                                    writer.setFormattingStyle(FormattingStyle.PRETTY);
                                                                    //?} else {
                                                                    /*writer.setIndent("  ");*/
                                                                    //?}
                                                                    Streams.write(json, writer);
                                                                } catch (IOException e) {
                                                                    TheSoundOfWalking.logger.error("Error whilst exporting acoustics", e);
                                                                }
                                                            });
                                                        }
                                                    }
                                                });
                                            }, "acoustics", "").thenRun(() -> opt.setAvailable(true));
                                        })
                                        .build())
                                .build())
                        .build())
                .save(() -> {
                    TheSoundOfWalking.getInstance().saveAndReloadConfig();
                })
                .build()
                .generateScreen(parentScreen);
    }

    private Option<Integer> createVolumeOption(String key, Integer def, Integer min, Integer max, Supplier<Integer> getter, Consumer<Integer> setter) {
        return Option.<Integer>createBuilder()
                .name(Component.translatable("menu.the_sound_of_walking." + key))
                .description(OptionDescription.of(Component.translatable("menu.the_sound_of_walking." + key + ".tooltip")))
                .binding(def, getter, setter)
                .controller(opt -> IntegerSliderControllerBuilder.create(opt)
                        .range(min, max)
                        .step(5)
                )
                .build();
    }

    public Option<Boolean> createOnOffOption(String key, Boolean def, Supplier<Boolean> getter, Consumer<Boolean> setter) {
        return Option.<Boolean>createBuilder()
                .name(Component.translatable("menu.the_sound_of_walking." + key))
                .binding(def, getter, setter)
                .controller(opt -> BooleanControllerBuilder.create(opt)
                        .onOffFormatter()
                        .coloured(true))
                .build();
    }
}