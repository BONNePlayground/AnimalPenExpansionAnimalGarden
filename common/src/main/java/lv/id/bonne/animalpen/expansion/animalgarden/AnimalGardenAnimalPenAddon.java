//
// Created by BONNe
// Copyright - 2026
//


package lv.id.bonne.animalpen.expansion.animalgarden;


import lv.id.bonne.animalpen.api.AnimalPenAddon;
import lv.id.bonne.animalpen.api.AnimalPenClientRegistrar;
import lv.id.bonne.animalpen.api.AnimalPenPlugin;
import lv.id.bonne.animalpen.api.MobDisplayAnimator;
import lv.id.bonne.animalpen.expansion.animalgarden.AnimalGardenAnimals.Animal;
import lv.id.bonne.animalpen.expansion.animalgarden.AnimalGardenAnimals.Container;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Parrot;


/**
 * Animal Pen addon entry point. Animal Pen finds it by the {@link AnimalPenPlugin} annotation on Forge
 * and by the {@code animal_pen} entrypoint on Fabric.
 * <p>
 * Animations use only vanilla mob state, so no Animal Garden class is loaded. Animals whose mod is not
 * installed are skipped.
 */
@AnimalPenPlugin
public class AnimalGardenAnimalPenAddon implements AnimalPenAddon
{
    @Override
    public void registerClient(AnimalPenClientRegistrar registrar)
    {
        for (Animal animal : AnimalGardenAnimals.ALL)
        {
            BuiltInRegistries.ENTITY_TYPE.getOptional(animal.id()).ifPresent(type ->
            {
                // Aquarium already marks the mob as swimming in water. Animal Garden models animate
                // swimming from the limb movement, so keep the limbs moving.
                if (animal.fits(Container.AQUARIUM))
                {
                    registrar.registerAquariumAnimation(type, MOVE_LIMBS);
                }

                // Aviary already puts the mob in the air. Owls are parrots and flap like them.
                if (animal.fits(Container.AVIARY))
                {
                    registrar.registerAviaryAnimation(type, FLY);
                }
            });
        }
    }


    /**
     * Moves the mob's limbs, like Animal Pen does for frogs and turtles.
     */
    private static final MobDisplayAnimator MOVE_LIMBS = mob -> mob.walkAnimation.update(0.6f, 0.4f);


    /**
     * Flaps parrot-based wings, like Animal Pen does for parrots. Other flyers move their limbs.
     */
    private static final MobDisplayAnimator FLY = mob ->
    {
        if (mob instanceof Parrot parrot)
        {
            parrot.oFlap = parrot.flap;
            parrot.oFlapSpeed = parrot.flapSpeed;
            parrot.flapSpeed = Mth.clamp(parrot.flapSpeed + 4 * 0.3F, 0.0F, 1.0F);
            parrot.flap += 1.8f;
        }
        else
        {
            mob.walkAnimation.update(0.6f, 0.4f);
        }
    };
}
