# 1.7 X5894 ids without a same-named port id

`vanilla`: 1.20 ships it, the port folds the 1.7 id onto the vanilla one. `flattened`: port has `<id>_*`. `named`: same display name under another id. `source`: the id string occurs in the port source. `unexplained`: no trace, open by hand.

| kind | 1.7 id | how | port counterpart | 1.7 name |
| --- | --- | --- | --- | --- |
| block | `block_cap` | flattened | block_cap_fritz, block_cap_korl, block_cap_nuka, block_cap_quantum, block_cap_rad, block_cap_sparkle |  |
| block | `block_coke` | flattened | block_coke_coal, block_coke_lignite, block_coke_petroleum |  |
| block | `block_copper` | vanilla | minecraft:copper_block | block of copper |
| block | `book_guide` | flattened | book_guide_block |  |
| block | `brick_double_slab` | source | com\hbm\world\gen\nbt\LegacyStructurePalette.java |  |
| block | `brick_jungle_glyph` | flattened | brick_jungle_glyph_0, brick_jungle_glyph_1, brick_jungle_glyph_10, brick_jungle_glyph_11, brick_jungle_glyph_12, brick_jungle_glyph_13 |  |
| block | `brick_jungle_trap` | flattened | brick_jungle_trap_arrow, brick_jungle_trap_falling_rocks, brick_jungle_trap_fire, brick_jungle_trap_flaming_arrow, brick_jungle_trap_magic_converstion, brick_jungle_trap_mine |  |
| block | `brick_slab` | source | com\hbm\world\gen\component\LegacyBlocks.java |  |
| block | `capacitor_copper` | named | machine_capacitor_copper | old capacitor |
| block | `capacitor_gold` | named | machine_capacitor_gold | golden capacitor (legacy) |
| block | `capacitor_niobium` | named | machine_capacitor_niobium | niobium capacitor (legacy) |
| block | `cm_block` | flattened | cm_block_alloy, cm_block_desh, cm_block_steel, cm_block_tcalloy |  |
| block | `cm_circuit` | flattened | cm_circuit_aluminium, cm_circuit_copper, cm_circuit_gold, cm_circuit_red_copper, cm_circuit_schrabidium |  |
| block | `cm_engine` | flattened | cm_engine_bismuth, cm_engine_desh, cm_engine_standard |  |
| block | `cm_port` | flattened | cm_port_alloy, cm_port_desh, cm_port_steel, cm_port_tcalloy |  |
| block | `cm_sheet` | flattened | cm_sheet_alloy, cm_sheet_desh, cm_sheet_steel, cm_sheet_tcalloy |  |
| block | `cm_tank` | flattened | cm_tank_alloy, cm_tank_desh, cm_tank_steel, cm_tank_tcalloy |  |
| block | `concrete_brick_double_slab` | source | com\hbm\world\gen\nbt\LegacyStructurePalette.java |  |
| block | `concrete_brick_slab` | source | com\hbm\world\gen\component\LegacyBlocks.java |  |
| block | `concrete_double_slab` | source | com\hbm\world\gen\nbt\LegacyStructurePalette.java |  |
| block | `concrete_liquid` | unexplained |  |  |
| block | `crashed_bomb` | flattened | crashed_bomb_balefire, crashed_bomb_conventional, crashed_bomb_nuke, crashed_bomb_salted |  |
| block | `deco_computer` | flattened | deco_computer_ibm_300pl |  |
| block | `deco_crt` | flattened | deco_crt_blinking, deco_crt_broken, deco_crt_bsod, deco_crt_clean |  |
| block | `deco_toaster` | flattened | deco_toaster_iron, deco_toaster_steel, deco_toaster_wood |  |
| block | `dirt` | flattened | dirt_dead, dirt_oily, dirt_swamp |  |
| block | `dummy_plate_compact_launcher` | source | com\hbm\handler\jei\HbmRecipeViewer.java |  |
| block | `dummy_plate_launch_table` | source | com\hbm\handler\jei\HbmRecipeViewer.java |  |
| block | `dummy_port_compact_launcher` | source | com\hbm\handler\jei\HbmRecipeViewer.java |  |
| block | `dummy_port_launch_table` | source | com\hbm\handler\jei\HbmRecipeViewer.java |  |
| block | `event_tester` | unexplained |  |  |
| block | `fluid_duct_box` | flattened | fluid_duct_box_copper_0, fluid_duct_box_copper_1, fluid_duct_box_copper_2, fluid_duct_box_copper_3, fluid_duct_box_copper_4, fluid_duct_box_silver_0 |  |
| block | `fluid_duct_exhaust` | flattened | fluid_duct_exhaust_0, fluid_duct_exhaust_1, fluid_duct_exhaust_2, fluid_duct_exhaust_3, fluid_duct_exhaust_4 |  |
| block | `furnace_combination` | source | com\hbm\qmaw\QMAWLoader.java | combination oven |
| block | `icf_laser_component` | flattened | icf_laser_component_capacitor, icf_laser_component_casing, icf_laser_component_cell, icf_laser_component_emitter, icf_laser_component_port, icf_laser_component_turbo |  |
| block | `machine_boiler` | flattened | machine_boiler_off |  |
| block | `machine_converter_he_rf` | unexplained |  | he to rf converter |
| block | `machine_converter_rf_he` | unexplained |  | rf to he converter |
| block | `machine_difurnace_extension` | named | machine_difurnace_ext | blast furnace extension (legacy) |
| block | `machine_difurnace_on` | named | machine_difurnace_off | blast furnace (legacy) |
| block | `machine_difurnace_rtg_on` | named | machine_difurnace_rtg_off | nuclear blast furnace (legacy) |
| block | `machine_electric_furnace_on` | named | machine_electric_furnace_off | electric furnace |
| block | `machine_furnace_brick_on` | named~ | machine_furnace_brick_off | bricked furnace |
| block | `machine_rtg_furnace_on` | named | machine_rtg_furnace_off | rtg furnace |
| block | `machine_turbinegas` | unexplained |  | combined cycle gas turbine |
| block | `obj_tester` | unexplained |  |  |
| block | `oc_cable_paintable` | unexplained |  | paintable network cable |
| block | `ore_basalt` | flattened | ore_basalt_asbestos, ore_basalt_fluorite, ore_basalt_gem, ore_basalt_molysite, ore_basalt_sulfur |  |
| block | `ore_bedrock` | flattened | ore_bedrock_block, ore_bedrock_oil |  |
| block | `ore_cinnebar` | named | ore_cinnabar | cinnabar ore |
| block | `ore_copper` | vanilla | minecraft:copper_ore | copper ore |
| block | `ore_depth_cinnebar` | named | ore_depth_cinnabar | depth cinnabar ore |
| block | `ore_meteor` | flattened | ore_meteor_aluminium, ore_meteor_cobalt, ore_meteor_copper, ore_meteor_iron, ore_meteor_rareearth |  |
| block | `pink_double_slab` | source | com\hbm\handler\jei\HbmRecipeViewer.java |  |
| block | `plant_dead` | flattened | plant_dead_bigflower, plant_dead_fern, plant_dead_flower, plant_dead_generic, plant_dead_grass |  |
| block | `plant_flower` | flattened | plant_flower_cd0, plant_flower_cd1, plant_flower_foxglove, plant_flower_nightshade, plant_flower_tobacco, plant_flower_weed |  |
| block | `plant_tall` | flattened | plant_tall_cd2, plant_tall_cd3, plant_tall_cd4, plant_tall_weed |  |
| block | `platemetal` | flattened | platemetal_base, platemetal_black, platemetal_blue, platemetal_cyan, platemetal_green, platemetal_light_blue |  |
| block | `pribris` | named | rbmk_debris | rbmk debris |
| block | `pribris_burning` | named | rbmk_debris_burning | flaming rbmk debris |
| block | `pribris_digamma` | unexplained |  | blackened rbmk debris |
| block | `pribris_radiating` | named | rbmk_debris_radiating | smoldering rbmk debris |
| block | `pump_electric` | named | machine_pump_electric | electric groundwater pump |
| block | `pump_steam` | named | machine_pump_steam | steam-powered groundwater pump |
| block | `rbmk_rod` | named | rbmk_fuel_rod | rbmk fuel channel |
| block | `rbmk_rod_mod` | named | rbmk_fuel_rod_moderated | rbmk moderated fuel channel |
| block | `rbmk_rod_reasim` | named | rbmk_fuel_rod_reasim | rbmk fuel channel (reasim) |
| block | `rbmk_rod_reasim_mod` | named | rbmk_fuel_rod_reasim_moderated | rbmk moderated fuel channel (reasim) |
| block | `red_cable_box` | flattened | red_cable_box_0, red_cable_box_1, red_cable_box_2, red_cable_box_3, red_cable_box_4 |  |
| block | `sand_mix` | unexplained |  |  |
| block | `sellafield` | flattened | sellafield_0, sellafield_1, sellafield_2, sellafield_3, sellafield_4, sellafield_5 |  |
| block | `stalactite` | flattened | stalactite_asbestos, stalactite_glyphid1, stalactite_glyphid2, stalactite_glyphid3, stalactite_ice, stalactite_snow |  |
| block | `stalagmite` | flattened | stalagmite_asbestos, stalagmite_glyphid1, stalagmite_glyphid2, stalagmite_glyphid3, stalagmite_ice, stalagmite_snow |  |
| block | `stone_biome` | flattened | stone_biome_desert, stone_biome_woodland |  |
| block | `stone_resource` | flattened | stone_resource_asbestos, stone_resource_bauxite, stone_resource_hematite, stone_resource_limestone, stone_resource_malachite, stone_resource_sulfur |  |
| block | `stones_double_slab` | unexplained |  |  |
| block | `stones_slab` | unexplained |  |  |
| block | `vinyl_tile` | flattened | vinyl_tile_large, vinyl_tile_small |  |
| block | `watz_end` | unexplained |  | watz reactor stability element |
| block | `wood_structure` | flattened | wood_structure_ceiling, wood_structure_roof, wood_structure_scaffold |  |
| item | `achievement_icon` | flattened | achievement_icon_acid, achievement_icon_balls, achievement_icon_digammafeel, achievement_icon_digammaforourright, achievement_icon_digammakauaimoho, achievement_icon_digammaknow |  |
| item | `ammo_himars` | flattened | ammo_himars_single, ammo_himars_single_tb, ammo_himars_standard, ammo_himars_standard_he, ammo_himars_standard_lava, ammo_himars_standard_mini_nuke |  |
| item | `ammo_secret` | flattened | ammo_secret_bmg50_black, ammo_secret_bmg50_equestrian, ammo_secret_folly_nuke, ammo_secret_folly_sm, ammo_secret_g12_equestrian, ammo_secret_m44_equestrian |  |
| item | `ammo_standard` | flattened | ammo_standard_b75, ammo_standard_b75_exp, ammo_standard_b75_inc, ammo_standard_bmg50_ap, ammo_standard_bmg50_du, ammo_standard_bmg50_fmj |  |
| item | `bacteria` | flattened | bacteria_agar, bacteria_anthrax_dead, bacteria_anthrax_inert, bacteria_anthrax_mutated |  |
| item | `battery_pack` | source | com\hbm\items\LegacyMetaIds.java |  |
| item | `battery_sc` | flattened | battery_sc_am241, battery_sc_americium, battery_sc_au198, battery_sc_co60, battery_sc_empty, battery_sc_gold |  |
| item | `bedrock_ore` | flattened | bedrock_ore_base, bedrock_ore_base_actinide, bedrock_ore_base_crystal, bedrock_ore_base_heavy, bedrock_ore_base_light, bedrock_ore_base_nonmetal |  |
| item | `bedrock_ore_fragment` | flattened | bedrock_ore_fragment_aluminium, bedrock_ore_fragment_asbestos, bedrock_ore_fragment_bauxite, bedrock_ore_fragment_beryllium, bedrock_ore_fragment_bismuth, bedrock_ore_fragment_borax |  |
| item | `bomb_caller` | flattened | bomb_caller_abomb, bomb_caller_boxcar, bomb_caller_carpet, bomb_caller_chlorine, bomb_caller_napalm, bomb_caller_orange |  |
| item | `book_guide` | flattened | book_guide_block, book_guide_hadron, book_guide_rbmk, book_guide_starter, book_guide_test |  |
| item | `briquette` | flattened | briquette_coal, briquette_lignite, briquette_peat, briquette_wood |  |
| item | `cart` | flattened | cart_crate, cart_destroyer, cart_empty, cart_powder, cart_semtex |  |
| item | `casing` | flattened | casing_357, casing_44, casing_50, casing_9, casing_bag, casing_buckshot |  |
| item | `cell_anti_schrabidium` | named | cell_anti_schrabidium | antischrabidium cell |
| item | `cell_antimatter` | named | cell_antimatter | antimatter cell |
| item | `cell_deuterium` | named | cell_deuterium | deuterium cell |
| item | `cell_empty` | named | cell_empty | empty cell |
| item | `cell_puf6` | named | cell_puf6 | plutonium hexafluoride cell |
| item | `cell_sas3` | named | cell_sas3 | schrabidium trisulfide cell |
| item | `cell_tritium` | named | cell_tritium | tritium cell |
| item | `cell_uf6` | named | cell_uf6 | uranium hexafluoride cell |
| item | `chemical_dye` | flattened | chemical_dye_black, chemical_dye_blue, chemical_dye_brown, chemical_dye_cyan, chemical_dye_gray, chemical_dye_green |  |
| item | `chlorine1` | unexplained |  |  |
| item | `chlorine2` | unexplained |  |  |
| item | `chlorine3` | unexplained |  |  |
| item | `chlorine4` | unexplained |  |  |
| item | `chlorine5` | unexplained |  |  |
| item | `chlorine6` | unexplained |  |  |
| item | `chlorine7` | unexplained |  |  |
| item | `chlorine8` | unexplained |  |  |
| item | `chunk_ore` | flattened | chunk_ore_cryolite, chunk_ore_ilmenite, chunk_ore_malachite, chunk_ore_moonstone, chunk_ore_rare |  |
| item | `cinnebar` | named | cinnabar | cinnabar |
| item | `circuit` | flattened | circuit_advanced, circuit_analog, circuit_atomic_clock, circuit_basic, circuit_bismoid, circuit_capacitor |  |
| item | `cloud1` | unexplained |  |  |
| item | `cloud2` | unexplained |  |  |
| item | `cloud3` | unexplained |  |  |
| item | `cloud4` | unexplained |  |  |
| item | `cloud5` | unexplained |  |  |
| item | `cloud6` | unexplained |  |  |
| item | `cloud7` | unexplained |  |  |
| item | `cloud8` | unexplained |  |  |
| item | `coke` | flattened | coke_coal, coke_lignite, coke_petroleum |  |
| item | `conveyor_wand` | flattened | conveyor_wand_double, conveyor_wand_express, conveyor_wand_regular, conveyor_wand_triple |  |
| item | `crayon` | flattened | crayon_black, crayon_blue, crayon_brown, crayon_cyan, crayon_gray, crayon_green |  |
| item | `crystal_cinnebar` | named | crystal_cinnabar | cinnabar crystals |
| item | `drillbit` | flattened | drillbit_desh, drillbit_desh_diamond, drillbit_ferro, drillbit_ferro_diamond, drillbit_hss, drillbit_hss_diamond |  |
| item | `drive` | flattened | drive_disk_broken, drive_disk_empty, drive_disk_flightdata, drive_disk_flightdata_processed, drive_disk_orbitdata, drive_disk_orbitdata_processed |  |
| item | `drone` | flattened | drone_crate, drone_crate_provider, drone_crate_requester, drone_dock, drone_linker, drone_patrol |  |
| item | `early_explosive_lenses` | unexplained |  | array of first-generation high-explosive lenses |
| item | `explosive_lenses` | unexplained |  | array of high-explosive lenses |
| item | `flask_infusion` | flattened | flask_infusion_shield |  |
| item | `fluid_barrel_empty` | source | com\hbm\items\LegacyMetaIds.java | empty fluid barrel |
| item | `fluid_barrel_full` | named~ | fluid_barrel | fluid barrel: %s |
| item | `fluid_tank_empty` | named~ | fluid_tank | empty universal fluid tank |
| item | `fluid_tank_full` | named~ | fluid_tank | universal fluid tank: %s |
| item | `fuel_additive` | flattened | fuel_additive_antiknock, fuel_additive_deicer |  |
| item | `fusion_shield_chlorophyte` | unexplained |  | chlorophyte-metallized fusion reactor blanket |
| item | `fusion_shield_desh` | unexplained |  | desh fusion reactor blanket |
| item | `fusion_shield_tungsten` | unexplained |  | tungsten fusion reactor blanket |
| item | `fusion_shield_vaporwave` | unexplained |  | vaporwave fusion reactor blanket |
| item | `grenade_extra` | flattened | grenade_extra_frag_sleeve, grenade_extra_glue, grenade_extra_proxy_fuze, grenade_extra_triplex |  |
| item | `grenade_filling` | flattened | grenade_filling_cluster, grenade_filling_cluster_heavy, grenade_filling_demo, grenade_filling_emp, grenade_filling_he, grenade_filling_inc |  |
| item | `grenade_fuze` | flattened | grenade_fuze_airburst, grenade_fuze_impact, grenade_fuze_s15, grenade_fuze_s3, grenade_fuze_s7 |  |
| item | `grenade_shell` | flattened | grenade_shell_frag, grenade_shell_nuke, grenade_shell_stick, grenade_shell_tech |  |
| item | `holotape_image` | flattened | holotape_image_holo_challenge, holotape_image_holo_digamma, holotape_image_holo_f3_iv, holotape_image_holo_f3_rc, holotape_image_holo_f3_wm, holotape_image_holo_fe_corridor |  |
| item | `ingot_copper` | vanilla | minecraft:copper_ingot | industrial grade copper ingot |
| item | `ingot_metal` | flattened | ingot_metal_bar, ingot_metal_beacon, ingot_metal_casing, ingot_metal_clockwork, ingot_metal_counter, ingot_metal_detector |  |
| item | `ingot_raw` | flattened | ingot_raw_borax, ingot_raw_neodymium, ingot_raw_redstone, ingot_raw_slag, ingot_raw_sodium, ingot_raw_strontium |  |
| item | `item_expensive` | flattened | item_expensive_bronze_tubes, item_expensive_circuit, item_expensive_cmb_tubes, item_expensive_computer, item_expensive_degenerate_matter, item_expensive_ferro_plating |  |
| item | `item_secret` | flattened | item_secret_aberrator, item_secret_canister, item_secret_controller, item_secret_folly, item_secret_glob, item_secret_selenium_steel |  |
| item | `jetpack_part` | flattened | jetpack_part_extension_tanks, jetpack_part_stabilizer, jetpack_part_tank_coalgas, jetpack_part_tank_jetfuel, jetpack_part_tank_kerosene, jetpack_part_thruster_large |  |
| item | `missile_soyuz` | flattened | missile_soyuz_0, missile_soyuz_1, missile_soyuz_2, missile_soyuz_lander |  |
| item | `mold` | flattened | mold_barrel_heavy, mold_barrel_light, mold_base, mold_billet, mold_blade, mold_blades |  |
| item | `nuclear_waste_long` | flattened | nuclear_waste_long_depleted_neptunium, nuclear_waste_long_depleted_schrabidium, nuclear_waste_long_depleted_thorium, nuclear_waste_long_depleted_tiny_neptunium, nuclear_waste_long_depleted_tiny_schrabidium, nuclear_waste_long_depleted_tiny_thorium |  |
| item | `nuclear_waste_long_depleted` | flattened | nuclear_waste_long_depleted_neptunium, nuclear_waste_long_depleted_schrabidium, nuclear_waste_long_depleted_thorium, nuclear_waste_long_depleted_tiny_neptunium, nuclear_waste_long_depleted_tiny_schrabidium, nuclear_waste_long_depleted_tiny_thorium |  |
| item | `nuclear_waste_long_depleted_tiny` | flattened | nuclear_waste_long_depleted_tiny_neptunium, nuclear_waste_long_depleted_tiny_schrabidium, nuclear_waste_long_depleted_tiny_thorium, nuclear_waste_long_depleted_tiny_uranium233, nuclear_waste_long_depleted_tiny_uranium235 |  |
| item | `nuclear_waste_long_tiny` | flattened | nuclear_waste_long_tiny_neptunium, nuclear_waste_long_tiny_schrabidium, nuclear_waste_long_tiny_thorium, nuclear_waste_long_tiny_uranium233, nuclear_waste_long_tiny_uranium235 |  |
| item | `nuclear_waste_short` | flattened | nuclear_waste_short_americium242, nuclear_waste_short_depleted_americium242, nuclear_waste_short_depleted_neptunium, nuclear_waste_short_depleted_plutonium239, nuclear_waste_short_depleted_plutonium240, nuclear_waste_short_depleted_plutonium241 |  |
| item | `nuclear_waste_short_depleted` | flattened | nuclear_waste_short_depleted_americium242, nuclear_waste_short_depleted_neptunium, nuclear_waste_short_depleted_plutonium239, nuclear_waste_short_depleted_plutonium240, nuclear_waste_short_depleted_plutonium241, nuclear_waste_short_depleted_schrabidium |  |
| item | `nuclear_waste_short_depleted_tiny` | flattened | nuclear_waste_short_depleted_tiny_americium242, nuclear_waste_short_depleted_tiny_neptunium, nuclear_waste_short_depleted_tiny_plutonium239, nuclear_waste_short_depleted_tiny_plutonium240, nuclear_waste_short_depleted_tiny_plutonium241, nuclear_waste_short_depleted_tiny_schrabidium |  |
| item | `nuclear_waste_short_tiny` | flattened | nuclear_waste_short_tiny_americium242, nuclear_waste_short_tiny_neptunium, nuclear_waste_short_tiny_plutonium239, nuclear_waste_short_tiny_plutonium240, nuclear_waste_short_tiny_plutonium241, nuclear_waste_short_tiny_schrabidium |  |
| item | `nugget_raw` | flattened | nugget_raw_aluminium, nugget_raw_boron, nugget_raw_copper, nugget_raw_lithium, nugget_raw_sodium, nugget_raw_strontium |  |
| item | `oil_tar` | flattened | oil_tar_coal, oil_tar_crack, oil_tar_crude, oil_tar_paraffin, oil_tar_wax, oil_tar_wood |  |
| item | `orange1` | unexplained |  |  |
| item | `orange2` | unexplained |  |  |
| item | `orange3` | unexplained |  |  |
| item | `orange4` | unexplained |  |  |
| item | `orange5` | unexplained |  |  |
| item | `orange6` | unexplained |  |  |
| item | `orange7` | unexplained |  |  |
| item | `orange8` | unexplained |  |  |
| item | `orbital_assembly` | flattened | orbital_assembly_crystal_circuit, orbital_assembly_singularity |  |
| item | `pa_coil` | flattened | pa_coil_bscco, pa_coil_chlorophyte, pa_coil_gold, pa_coil_niobium |  |
| item | `page_of_` | unexplained |  |  |
| item | `part_generic` | flattened | part_generic_alclad, part_generic_glass_polarized, part_generic_hde, part_generic_lde, part_generic_piston_electric, part_generic_piston_hydraulic |  |
| item | `parts_legendary` | flattened | parts_legendary_tier1, parts_legendary_tier2, parts_legendary_tier3 |  |
| item | `pc1` | unexplained |  |  |
| item | `pc2` | unexplained |  |  |
| item | `pc3` | unexplained |  |  |
| item | `pc4` | unexplained |  |  |
| item | `pc5` | unexplained |  |  |
| item | `pc6` | unexplained |  |  |
| item | `pc7` | unexplained |  |  |
| item | `pc8` | unexplained |  |  |
| item | `pellet_rtg_depleted` | flattened | pellet_rtg_depleted_bismuth, pellet_rtg_depleted_lead, pellet_rtg_depleted_mercury, pellet_rtg_depleted_neptunium, pellet_rtg_depleted_nickel, pellet_rtg_depleted_zirconium |  |
| item | `pile_rod` | flattened | pile_rod_boron, pile_rod_detector, pile_rod_lithium, pile_rod_mk2_nu, pile_rod_mk2_po210be, pile_rod_mk2_pu239 |  |
| item | `piston_set` | flattened | piston_set_desh, piston_set_dura, piston_set_starmetal, piston_set_steel |  |
| item | `plant_item` | flattened | plant_item_mustardwillow, plant_item_rope, plant_item_tobacco |  |
| item | `powder_ash` | flattened | powder_ash_coal, powder_ash_fly, powder_ash_fullerene, powder_ash_misc, powder_ash_soot, powder_ash_wood |  |
| item | `pwr_fuel_depleted` | flattened | pwr_fuel_depleted_bfb_am_mix, pwr_fuel_depleted_bfb_pu241, pwr_fuel_depleted_hea242, pwr_fuel_depleted_hen237, pwr_fuel_depleted_hep239, pwr_fuel_depleted_hep241 |  |
| item | `pwr_fuel_hot` | flattened | pwr_fuel_hot_bfb_am_mix, pwr_fuel_hot_bfb_pu241, pwr_fuel_hot_hea242, pwr_fuel_hot_hen237, pwr_fuel_hot_hep239, pwr_fuel_hot_hep241 |  |
| item | `rod_zirnox_les_fuel_depleted` | named | rod_zirnox_depleted_les_fuel | depleted zirnox les fuel rod |
| item | `rod_zirnox_mox_fuel_depleted` | named | rod_zirnox_depleted_mox_fuel | depleted zirnox mox fuel rod |
| item | `rod_zirnox_natural_uranium_fuel_depleted` | named | rod_zirnox_depleted_natural_uranium_fuel | depleted zirnox natural uranium fuel rod |
| item | `rod_zirnox_plutonium_fuel_depleted` | named | rod_zirnox_depleted_plutonium_fuel | depleted zirnox plutonium fuel rod |
| item | `rod_zirnox_thorium_fuel_depleted` | named | rod_zirnox_depleted_thorium_fuel | depleted zirnox thorium fuel rod |
| item | `rod_zirnox_u233_fuel_depleted` | named | rod_zirnox_depleted_u233_fuel | depleted zirnox uranium-233 fuel rod |
| item | `rod_zirnox_u235_fuel_depleted` | named | rod_zirnox_depleted_u235_fuel | depleted zirnox uranium-235 fuel rod |
| item | `rod_zirnox_uranium_fuel_depleted` | named | rod_zirnox_depleted_uranium_fuel | depleted zirnox uranium fuel rod |
| item | `rod_zirnox_zfb_mox_depleted` | named | rod_zirnox_depleted_zfb_mox_fuel | depleted zirnox zfb mox fuel rod |
| item | `rtty_card` | unexplained |  | rtty card (tier 2) |
| item | `satellite` | flattened | satellite_asat, satellite_asat_ammo, satellite_death_ray, satellite_detector, satellite_miner_astro, satellite_miner_lunar |  |
| item | `scrap_plastic` | flattened | scrap_plastic_board_blank, scrap_plastic_board_converter, scrap_plastic_board_transistor, scrap_plastic_bridge_bios, scrap_plastic_bridge_bus, scrap_plastic_bridge_chipset |  |
| item | `singularity` | flattened | singularity_bhole, singularity_proto, singularity_spark, singularity_standard |  |
| item | `siren_track` | flattened | siren_track_air_raid, siren_track_ams_siren, siren_track_apc_loop, siren_track_apc_pass, siren_track_atuopilot, siren_track_bank_alarm |  |
| item | `stamp_book` | flattened | stamp_book_printing1, stamp_book_printing2, stamp_book_printing3, stamp_book_printing4, stamp_book_printing5, stamp_book_printing6 |  |
| item | `structure_pattern` | unexplained |  |  |
| item | `structure_randomized` | unexplained |  |  |
| item | `structure_randomly` | unexplained |  |  |
| item | `structure_single` | unexplained |  |  |
| item | `structure_solid` | unexplained |  |  |
| item | `train` | flattened | train_cargo_tram, train_cargo_tram_trailer |  |
| item | `upgrade_ejector` | flattened | upgrade_ejector_1, upgrade_ejector_2, upgrade_ejector_3 |  |
| item | `upgrade_stack` | flattened | upgrade_stack_1, upgrade_stack_2, upgrade_stack_3 |  |
| item | `watz_pellet` | flattened | watz_pellet_boron, watz_pellet_depleted_boron, watz_pellet_depleted_du, watz_pellet_depleted_hen, watz_pellet_depleted_hes, watz_pellet_depleted_lead |  |
| item | `watz_pellet_depleted` | flattened | watz_pellet_depleted_boron, watz_pellet_depleted_du, watz_pellet_depleted_hen, watz_pellet_depleted_hes, watz_pellet_depleted_lead, watz_pellet_depleted_les |  |
| item | `weapon_mod_caliber` | flattened | weapon_mod_caliber_bmg50, weapon_mod_caliber_m357, weapon_mod_caliber_m44, weapon_mod_caliber_p22, weapon_mod_caliber_p45, weapon_mod_caliber_p9 |  |
| item | `weapon_mod_generic` | flattened | weapon_mod_generic_bigmt_damage, weapon_mod_generic_bigmt_dura, weapon_mod_generic_bronze_damage, weapon_mod_generic_bronze_dura, weapon_mod_generic_desh_damage, weapon_mod_generic_desh_dura |  |
| item | `weapon_mod_special` | flattened | weapon_mod_special_bayonet, weapon_mod_special_canisters, weapon_mod_special_choke, weapon_mod_special_doubloons, weapon_mod_special_drill_hss, weapon_mod_special_drill_saturnite |  |
| item | `weapon_mod_test` | flattened | weapon_mod_test_damage, weapon_mod_test_firerate, weapon_mod_test_multi, weapon_mod_test_override_10, weapon_mod_test_override_12_5, weapon_mod_test_override_15 |  |
