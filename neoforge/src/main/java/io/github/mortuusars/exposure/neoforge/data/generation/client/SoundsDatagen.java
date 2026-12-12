package io.github.mortuusars.exposure.neoforge.data.generation.client;

import io.github.mortuusars.exposure.Exposure;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.SoundDefinition;
import net.neoforged.neoforge.common.data.SoundDefinitionsProvider;

public class SoundsDatagen extends SoundDefinitionsProvider {

    public SoundsDatagen(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Exposure.ID, existingFileHelper);
    }

    @Override
    public void registerSounds() {
        // -- Block

        add(Exposure.SoundEvents.LIGHTROOM_PRINT, SoundDefinition.definition()
              .with(sound(Exposure.resource("block/lightroom/print1")))
              .with(sound(Exposure.resource("block/lightroom/print2")))
              .with(sound(Exposure.resource("block/lightroom/print3")))
              .with(sound(Exposure.resource("block/lightroom/print4")))
              .with(sound(Exposure.resource("block/lightroom/print5")))
              .subtitle("subtitles.exposure.lightroom.print"));

        // -- Item

        int muffledAttenuationDistance = 8;

        add(Exposure.SoundEvents.CAMERA_VIEWFINDER_OPEN, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/viewfinder_open")))
              .subtitle("subtitles.exposure.camera.viewfinder_open"));
        add(Exposure.SoundEvents.CAMERA_VIEWFINDER_OPEN_MUFFLED, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/viewfinder_open_muffled")).attenuationDistance(muffledAttenuationDistance))
              .subtitle(null));
        add(Exposure.SoundEvents.CAMERA_VIEWFINDER_CLOSE, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/viewfinder_close")))
              .subtitle("subtitles.exposure.camera.viewfinder_close"));
        add(Exposure.SoundEvents.CAMERA_VIEWFINDER_CLOSE_MUFFLED, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/viewfinder_close_muffled")).attenuationDistance(muffledAttenuationDistance))
              .subtitle(null));

        add(Exposure.SoundEvents.CAMERA_SHUTTER_OPEN, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/shutter_open1")))
              .with(sound(Exposure.resource("item/camera/shutter_open2")))
              .subtitle("subtitles.exposure.camera.shutter"));
        add(Exposure.SoundEvents.CAMERA_SHUTTER_OPEN_MUFFLED, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/shutter_open1_muffled")).attenuationDistance(muffledAttenuationDistance))
              .with(sound(Exposure.resource("item/camera/shutter_open2_muffled")).attenuationDistance(muffledAttenuationDistance))
              .subtitle(null));
        add(Exposure.SoundEvents.CAMERA_SHUTTER_CLOSE, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/shutter_close1")))
              .with(sound(Exposure.resource("item/camera/shutter_close2")))
              .subtitle("subtitles.exposure.camera.shutter"));
        add(Exposure.SoundEvents.CAMERA_SHUTTER_CLOSE_MUFFLED, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/shutter_close1_muffled")).attenuationDistance(muffledAttenuationDistance))
              .with(sound(Exposure.resource("item/camera/shutter_close2_muffled")).attenuationDistance(muffledAttenuationDistance))
              .subtitle(null));
        add(Exposure.SoundEvents.CAMERA_SHUTTER_TICKING, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/shutter_ticking"))));
        add(Exposure.SoundEvents.CAMERA_SHUTTER_TICKING_MUFFLED, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/shutter_ticking_muffled")).attenuationDistance(muffledAttenuationDistance))
              .subtitle(null));

        add(Exposure.SoundEvents.CAMERA_RELEASE_BUTTON_CLICK, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/release_button_click")))
              .subtitle("subtitles.exposure.camera.release_button_click"));
        add(Exposure.SoundEvents.CAMERA_RELEASE_BUTTON_CLICK_MUFFLED, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/release_button_click_muffled")).attenuationDistance(muffledAttenuationDistance))
              .subtitle(null));

        add(Exposure.SoundEvents.CAMERA_TIMER_TICK, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/timer_tick1")))
              .with(sound(Exposure.resource("item/camera/timer_tick2")))
              .with(sound(Exposure.resource("item/camera/timer_tick3")))
              .with(sound(Exposure.resource("item/camera/timer_tick4")))
              .subtitle("subtitles.exposure.camera.timer_tick"));
        add(Exposure.SoundEvents.CAMERA_TIMER_TICK_MUFFLED, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/timer_tick1_muffled")).attenuationDistance(muffledAttenuationDistance))
              .with(sound(Exposure.resource("item/camera/timer_tick2_muffled")).attenuationDistance(muffledAttenuationDistance))
              .with(sound(Exposure.resource("item/camera/timer_tick3_muffled")).attenuationDistance(muffledAttenuationDistance))
              .with(sound(Exposure.resource("item/camera/timer_tick4_muffled")).attenuationDistance(muffledAttenuationDistance))
              .subtitle(null));

        add(Exposure.SoundEvents.CAMERA_BUTTON_CLICK, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/button_click")))
              .subtitle("subtitles.exposure.camera.button_click"));
        add(Exposure.SoundEvents.CAMERA_BUTTON_CLICK_MUFFLED, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/button_click_muffled")).attenuationDistance(muffledAttenuationDistance)));
        add(Exposure.SoundEvents.CAMERA_DIAL_CLICK, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/dial_click")))
              .subtitle("subtitles.exposure.camera.dial_click"));
        add(Exposure.SoundEvents.CAMERA_DIAL_CLICK_MUFFLED, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/dial_click_muffled")).attenuationDistance(muffledAttenuationDistance)));
        add(Exposure.SoundEvents.CAMERA_LENS_CLICK, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/lens_click1")))
              .with(sound(Exposure.resource("item/camera/lens_click2")))
              .with(sound(Exposure.resource("item/camera/lens_click3"))));
        add(Exposure.SoundEvents.CAMERA_LENS_CLICK_MUFFLED, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/lens_click1_muffled")).attenuationDistance(muffledAttenuationDistance))
              .with(sound(Exposure.resource("item/camera/lens_click2_muffled")).attenuationDistance(muffledAttenuationDistance))
              .with(sound(Exposure.resource("item/camera/lens_click3_muffled")).attenuationDistance(muffledAttenuationDistance)));

        add(Exposure.SoundEvents.CAMERA_FILM_ADVANCE, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/film_advance1")))
              .with(sound(Exposure.resource("item/camera/film_advance2")))
              .subtitle("subtitles.exposure.camera.film_advance"));
        add(Exposure.SoundEvents.CAMERA_FILM_ADVANCE_MUFFLED, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/film_advance1_muffled")).attenuationDistance(muffledAttenuationDistance))
              .with(sound(Exposure.resource("item/camera/film_advance2_muffled")).attenuationDistance(muffledAttenuationDistance))
              .subtitle(null));
        add(Exposure.SoundEvents.CAMERA_FILM_ADVANCE_LAST, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/film_advance_last")))
              .subtitle("subtitles.exposure.camera.film_advance_last"));
        add(Exposure.SoundEvents.CAMERA_FILM_ADVANCE_LAST_MUFFLED, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/film_advance_last_muffled")).attenuationDistance(muffledAttenuationDistance))
              .subtitle(null));

        add(Exposure.SoundEvents.CAMERA_FILM_INSERT, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/film_insert")).pitch(1.1))
              .subtitle("subtitles.exposure.camera.film_insert"));
        add(Exposure.SoundEvents.CAMERA_FILM_REMOVE, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/film_remove")).volume(0.75f).pitch(0.8f))
              .subtitle("subtitles.exposure.camera.film_remove"));
        add(Exposure.SoundEvents.CAMERA_FLASH_INSERT, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/button_click")).volume(0.7).pitch(0.9))
              .subtitle("subtitles.exposure.camera.flash_insert"));
        add(Exposure.SoundEvents.CAMERA_FLASH_REMOVE, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/button_click")).volume(0.3).pitch(0.6f))
              .subtitle("subtitles.exposure.camera.flash_remove"));
        add(Exposure.SoundEvents.CAMERA_LENS_INSERT, SoundDefinition.definition()
              .with(sound(ResourceLocation.withDefaultNamespace("item/spyglass/use")).pitch(1.15))
              .with(sound(ResourceLocation.withDefaultNamespace("item/spyglass/use")).pitch(1.33))
              .with(sound(ResourceLocation.withDefaultNamespace("item/spyglass/use")).pitch(1.4))
              .with(sound(ResourceLocation.withDefaultNamespace("item/spyglass/use")).pitch(1.55).volume(0.85))
              .subtitle("subtitles.exposure.camera.lens_insert"));
        add(Exposure.SoundEvents.CAMERA_LENS_REMOVE, SoundDefinition.definition()
              .with(sound(ResourceLocation.withDefaultNamespace("item/spyglass/stop")).volume(0.5).pitch(0.9))
              .with(sound(ResourceLocation.withDefaultNamespace("item/spyglass/stop")).volume(0.5).pitch(1))
              .with(sound(ResourceLocation.withDefaultNamespace("item/spyglass/stop")).volume(0.5).pitch(1.1))
              .subtitle("subtitles.exposure.camera.lens_remove"));
        add(Exposure.SoundEvents.CAMERA_FILTER_INSERT, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/filter_insert")).volume(0.8).pitch(1))
              .with(sound(Exposure.resource("item/camera/filter_insert")).volume(0.8).pitch(1.05))
              .with(sound(Exposure.resource("item/camera/filter_insert")).volume(0.8).pitch(1.15))
              .subtitle("subtitles.exposure.camera.filter_insert"));
        add(Exposure.SoundEvents.CAMERA_FILTER_REMOVE, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/filter_insert")).volume(0.4).pitch(0.75))
              .with(sound(Exposure.resource("item/camera/filter_insert")).volume(0.4).pitch(0.8))
              .subtitle("subtitles.exposure.camera.filter_remove"));

        add(Exposure.SoundEvents.CAMERA_DISASSEMBLED, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/camera/button_click")))
              .subtitle("subtitles.exposure.camera.disassembled"));

        // --

        add(Exposure.SoundEvents.INTERPLANAR_PROJECTOR_PROJECT, SoundDefinition.definition()
              .with(sound(ResourceLocation.withDefaultNamespace("block/end_portal/endportal")).volume(0.5f).pitch(1.3))
              .subtitle("subtitles.exposure.interplanar_projector.project"));
        add(Exposure.SoundEvents.INTERPLANAR_PROJECTOR_BSOD, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/bsod")))
              .subtitle("subtitles.exposure.interplanar_projector.bsod"));

        // --

        add(Exposure.SoundEvents.FLASH_USE, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/flash")))
              .subtitle("subtitles.exposure.flash.use"));

        // --

        add(Exposure.SoundEvents.PHOTOGRAPH_PLACE, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/photograph/place1")).pitch(1.2))
              .with(sound(Exposure.resource("item/photograph/place2")).pitch(1.2))
              .subtitle("subtitles.exposure.photograph.place"));
        add(Exposure.SoundEvents.PHOTOGRAPH_BREAK, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/photograph/place1")).pitch(0.8))
              .with(sound(Exposure.resource("item/photograph/place2")).pitch(0.8))
              .subtitle("subtitles.exposure.photograph.break"));
        add(Exposure.SoundEvents.PHOTOGRAPH_RUSTLE, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/photograph/rustle")))
              .subtitle("subtitles.exposure.photograph.rustle"));

        // -- Entity

        add(Exposure.SoundEvents.PHOTOGRAPH_FRAME_PLACE, SoundDefinition.definition()
              .with(sound(ResourceLocation.withDefaultNamespace("entity/painting/place1")))
              .with(sound(ResourceLocation.withDefaultNamespace("entity/painting/place2")))
              .with(sound(ResourceLocation.withDefaultNamespace("entity/painting/place3")))
              .with(sound(ResourceLocation.withDefaultNamespace("entity/painting/place4")))
              .subtitle("subtitles.exposure.photograph_frame.place"));
        add(Exposure.SoundEvents.PHOTOGRAPH_FRAME_BREAK, SoundDefinition.definition()
              .with(sound(ResourceLocation.withDefaultNamespace("entity/painting/break1")))
              .with(sound(ResourceLocation.withDefaultNamespace("entity/painting/break2")))
              .with(sound(ResourceLocation.withDefaultNamespace("entity/painting/break3")))
              .subtitle("subtitles.exposure.photograph_frame.break"));
        add(Exposure.SoundEvents.PHOTOGRAPH_FRAME_ADD_ITEM, SoundDefinition.definition()
              .with(sound(ResourceLocation.withDefaultNamespace("entity/itemframe/add_item1")))
              .with(sound(ResourceLocation.withDefaultNamespace("entity/itemframe/add_item2")))
              .with(sound(ResourceLocation.withDefaultNamespace("entity/itemframe/add_item3")))
              .with(sound(ResourceLocation.withDefaultNamespace("entity/itemframe/add_item4")))
              .subtitle("subtitles.exposure.photograph_frame.add_item"));
        add(Exposure.SoundEvents.PHOTOGRAPH_FRAME_REMOVE_ITEM, SoundDefinition.definition()
              .with(sound(ResourceLocation.withDefaultNamespace("entity/itemframe/remove_item1")))
              .with(sound(ResourceLocation.withDefaultNamespace("entity/itemframe/remove_item2")))
              .with(sound(ResourceLocation.withDefaultNamespace("entity/itemframe/remove_item3")))
              .with(sound(ResourceLocation.withDefaultNamespace("entity/itemframe/remove_item4")))
              .subtitle("subtitles.exposure.photograph_frame.remove_item"));
        add(Exposure.SoundEvents.PHOTOGRAPH_FRAME_ROTATE_ITEM, SoundDefinition.definition()
              .with(sound(Exposure.resource("item/photograph/rustle")))
              .subtitle("subtitles.exposure.photograph_frame.rotate_item"));

        add(Exposure.SoundEvents.EQUIPMENT_STAND_PLACE, SoundDefinition.definition()
              .with(sound(ResourceLocation.withDefaultNamespace("dig/stone1")))
              .with(sound(ResourceLocation.withDefaultNamespace("dig/stone2")))
              .with(sound(ResourceLocation.withDefaultNamespace("dig/stone3")))
              .with(sound(ResourceLocation.withDefaultNamespace("dig/stone4")))
              .subtitle("subtitles.exposure.equipment_stand.place"));
        add(Exposure.SoundEvents.EQUIPMENT_STAND_HIT, SoundDefinition.definition()
              .with(sound(ResourceLocation.withDefaultNamespace("entity/armorstand/hit1")))
              .with(sound(ResourceLocation.withDefaultNamespace("entity/armorstand/hit2")))
              .with(sound(ResourceLocation.withDefaultNamespace("entity/armorstand/hit3")))
              .with(sound(ResourceLocation.withDefaultNamespace("entity/armorstand/hit4")))
              .subtitle("subtitles.exposure.equipment_stand.hit"));
        add(Exposure.SoundEvents.EQUIPMENT_STAND_BREAK, SoundDefinition.definition()
              .with(sound(ResourceLocation.withDefaultNamespace("entity/armorstand/break1")))
              .with(sound(ResourceLocation.withDefaultNamespace("entity/armorstand/break2")))
              .with(sound(ResourceLocation.withDefaultNamespace("entity/armorstand/break3")))
              .with(sound(ResourceLocation.withDefaultNamespace("entity/armorstand/break4")))
              .subtitle("subtitles.exposure.equipment_stand.break"));
        add(Exposure.SoundEvents.EQUIPMENT_STAND_ADD_ITEM, SoundDefinition.definition()
              .with(sound(ResourceLocation.withDefaultNamespace("entity/itemframe/add_item1")))
              .with(sound(ResourceLocation.withDefaultNamespace("entity/itemframe/add_item2")))
              .with(sound(ResourceLocation.withDefaultNamespace("entity/itemframe/add_item3")))
              .with(sound(ResourceLocation.withDefaultNamespace("entity/itemframe/add_item4")))
              .subtitle("subtitles.exposure.equipment_stand.add_item"));
        add(Exposure.SoundEvents.EQUIPMENT_STAND_REMOVE_ITEM, SoundDefinition.definition()
              .with(sound(ResourceLocation.withDefaultNamespace("entity/itemframe/remove_item1")))
              .with(sound(ResourceLocation.withDefaultNamespace("entity/itemframe/remove_item2")))
              .with(sound(ResourceLocation.withDefaultNamespace("entity/itemframe/remove_item3")))
              .with(sound(ResourceLocation.withDefaultNamespace("entity/itemframe/remove_item4")))
              .subtitle("subtitles.exposure.equipment_stand.remove_item"));

        add(Exposure.SoundEvents.CAMERA_STAND_MALFUNCTION, SoundDefinition.definition()
              .with(sound(ResourceLocation.withDefaultNamespace("random/break")))
              .subtitle("subtitles.exposure.camera_stand.malfunction"));
        add(Exposure.SoundEvents.CAMERA_STAND_REPAIR, SoundDefinition.definition()
              .with(sound(ResourceLocation.withDefaultNamespace("block/smithing_table/smithing_table1")))
              .with(sound(ResourceLocation.withDefaultNamespace("block/smithing_table/smithing_table2")))
              .with(sound(ResourceLocation.withDefaultNamespace("block/smithing_table/smithing_table3")))
              .subtitle("subtitles.exposure.camera_stand.repair"));

        // -- Misc

        add(Exposure.SoundEvents.GENERIC_CLICK, SoundDefinition.definition()
              .with(sound(Exposure.resource("misc/click")))
              .subtitle("subtitles.exposure.misc.click"));
        add(Exposure.SoundEvents.WRITE, SoundDefinition.definition()
              .with(sound(ResourceLocation.parse("ui/cartography_table/drawmap1")))
              .with(sound(ResourceLocation.parse("ui/cartography_table/drawmap2")))
              .with(sound(ResourceLocation.parse("ui/cartography_table/drawmap3")))
              .subtitle("subtitles.exposure.misc.write"));
    }
}
