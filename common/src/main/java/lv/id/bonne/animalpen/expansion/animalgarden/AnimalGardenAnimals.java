//
// Created by BONNe
// Copyright - 2026
//


package lv.id.bonne.animalpen.expansion.animalgarden;


import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import net.minecraft.resources.ResourceLocation;


/**
 * Every animal of the Animal Garden collection (https://modrinth.com/collection/9zXawpqt) and the Animal Pen
 * containers it can be stored in.
 * <p>
 * Each Animal Garden animal is its own mod, so the expansion never references their classes. Animals are known
 * only by their entity id, and everything for an animal is active only while its mod is loaded.
 */
public final class AnimalGardenAnimals
{
    private AnimalGardenAnimals()
    {
    }


    /**
     * Animal Pen container that can store an animal.
     */
    public enum Container
    {
        /**
         * Animal pen, filled with an animal cage.
         */
        PEN,
        /**
         * Aquarium, filled with an animal container.
         */
        AQUARIUM,
        /**
         * Aviary, filled with a bird catcher.
         */
        AVIARY
    }


    /**
     * One Animal Garden animal.
     *
     * @param modId Mod that adds the animal. It is also the namespace of the entity id.
     * @param name Entity id path.
     * @param containers Animal Pen containers that can store the animal.
     */
    public record Animal(String modId, String name, Set<Container> containers)
    {
        public ResourceLocation id()
        {
            return ResourceLocation.fromNamespaceAndPath(this.modId, this.name);
        }


        /**
         * Id of a resource in the animal's mod namespace, f.e. a tag or a sound event.
         */
        public ResourceLocation resource(String path)
        {
            return ResourceLocation.fromNamespaceAndPath(this.modId, path);
        }


        public boolean fits(Container container)
        {
            return this.containers.contains(container);
        }
    }


    private static Animal pen(String mod, String name)
    {
        return new Animal(MOD_PREFIX + mod, name, EnumSet.of(Container.PEN));
    }


    private static Animal aquarium(String mod, String name)
    {
        return new Animal(MOD_PREFIX + mod, name, EnumSet.of(Container.AQUARIUM));
    }


    private static Animal aviary(String mod, String name)
    {
        return new Animal(MOD_PREFIX + mod, name, EnumSet.of(Container.AVIARY));
    }


    /**
     * Semi-aquatic animals: they fit into an animal pen and into an aquarium.
     */
    private static Animal amphibious(String mod, String name)
    {
        return new Animal(MOD_PREFIX + mod, name, EnumSet.of(Container.PEN, Container.AQUARIUM));
    }


    /**
     * Namespace prefix of every Animal Garden mod.
     */
    public static final String MOD_PREFIX = "animalgarden_";


    // Land animals: animal pen.

    public static final Animal BISON = pen("bison", "bison");

    public static final Animal BONGO = pen("bongo", "bongo");

    public static final Animal CAPYBARA = pen("capybara", "capybara");

    public static final Animal COMMON_RACCOON = pen("commonraccoon", "commonraccoon");

    public static final Animal CULPEO_FOX = pen("culpeofox", "culpeofox");

    public static final Animal FENNEC_FOX = pen("fennecfox", "fennecfox");

    public static final Animal HIPPOPOTAMUS = pen("hippopotamus", "hippopotamus");

    public static final Animal LION = pen("lion", "lion");

    public static final Animal MEERKAT = pen("meerkat", "meerkat");

    public static final Animal MOUSE = pen("mouse", "mouse");

    public static final Animal OLIVE_BABOON = pen("olivebaboon", "olivebaboon");

    public static final Animal PINK_FAIRY_ARMADILLO = pen("pinkfairyarmadillo", "pinkfairyarmadillo");

    public static final Animal PLATYPUS = pen("platypus", "platypus");

    public static final Animal PORCUPINE = pen("porcupine", "porcupine");

    public static final Animal PRAIRIE_DOG = pen("prairiedog", "prairiedog");

    public static final Animal RED_PANDA = pen("redpanda", "redpanda");

    public static final Animal HIMALAYAN_RED_PANDA = pen("redpanda", "himalayan_redpanda");

    public static final Animal RED_RIVER_HOG = pen("redriverhog", "redriverhog");

    public static final Animal SNOW_LEOPARD = pen("snowleopard", "snowleopard");

    public static final Animal SPECTACLED_BEAR = pen("spectacledbear", "spectacledbear");

    public static final Animal SPOTTED_HYENA = pen("spottedhyena", "spottedhyena");

    public static final Animal SPRINGHARE = pen("springhare", "springhare");

    public static final Animal SUGAR_GLIDER = pen("sugarglider", "sugarglider");

    public static final Animal VICUNA = pen("vicuna", "vicuna");

    public static final Animal WESTERN_GORILLA = pen("westerngorilla", "westerngorilla");

    public static final Animal WHITE_RHINOCEROS = pen("whiterhinoceros", "whiterhinoceros");

    public static final Animal YELLOW_MONGOOSE = pen("yellowmongoose", "yellowmongoose");

    // Semi-aquatic animals: animal pen and aquarium.

    public static final Animal CROCODILE = amphibious("crocodile", "crocodile");

    public static final Animal HARP_SEAL = amphibious("harpseal", "harpseal");

    public static final Animal SEA_OTTER = amphibious("seaotter", "seaotter");

    // Water animals: aquarium.

    public static final Animal ALLIGATOR_GAR = aquarium("alligatorgar", "alligatorgar");

    public static final Animal BULL_SHARK = aquarium("bullshark", "bullshark");

    public static final Animal MANATEE = aquarium("manatee", "manatee");

    public static final Animal NARWHAL = aquarium("narwhal", "narwhal");

    // Flying animals: aviary.

    public static final Animal BUTTERFLY = aviary("butterflies", "butterfly");

    public static final Animal COMMON_RAVEN = aviary("commonraven", "commonraven");

    public static final Animal NORTHERN_CARDINAL = aviary("northerncardinal", "northerncardinal");

    public static final Animal OWL = aviary("owl", "owl");


    /**
     * All Animal Garden animals.
     */
    public static final List<Animal> ALL = List.of(
        BISON, BONGO, CAPYBARA, COMMON_RACCOON, CULPEO_FOX, FENNEC_FOX, HIPPOPOTAMUS, LION, MEERKAT, MOUSE,
        OLIVE_BABOON, PINK_FAIRY_ARMADILLO, PLATYPUS, PORCUPINE, PRAIRIE_DOG, RED_PANDA, HIMALAYAN_RED_PANDA,
        RED_RIVER_HOG, SNOW_LEOPARD, SPECTACLED_BEAR, SPOTTED_HYENA, SPRINGHARE, SUGAR_GLIDER, VICUNA,
        WESTERN_GORILLA, WHITE_RHINOCEROS, YELLOW_MONGOOSE,
        CROCODILE, HARP_SEAL, SEA_OTTER,
        ALLIGATOR_GAR, BULL_SHARK, MANATEE, NARWHAL,
        BUTTERFLY, COMMON_RAVEN, NORTHERN_CARDINAL, OWL);
}
