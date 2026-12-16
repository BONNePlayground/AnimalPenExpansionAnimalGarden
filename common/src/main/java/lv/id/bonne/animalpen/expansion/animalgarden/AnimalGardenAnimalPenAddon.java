//
// Created by BONNe
// Copyright - 2026
//


package lv.id.bonne.animalpen.expansion.animalgarden;


import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import lv.id.bonne.animalpen.api.AnimalPenAddon;
import lv.id.bonne.animalpen.api.AnimalPenClientRegistrar;
import lv.id.bonne.animalpen.api.AnimalPenPlugin;
import lv.id.bonne.animalpen.api.MobDisplayAnimator;
import lv.id.bonne.animalpen.expansion.animalgarden.AnimalGardenAnimals.Animal;
import lv.id.bonne.animalpen.expansion.animalgarden.AnimalGardenAnimals.Container;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;


/**
 * Animal Pen addon entry point. Animal Pen finds it by the {@link AnimalPenPlugin} annotation on Forge
 * and by the {@code animal_pen} entrypoint on Fabric.
 * <p>
 * Animal Pen never ticks the mobs it displays, and Animal Garden mobs start their keyframe animations from
 * their own tick. The animators here start them instead. No Animal Garden class is referenced: their public
 * animation fields are read by name, and a missing field only stops that animation. Animals whose mod is not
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
                if (animal.fits(Container.AQUARIUM))
                {
                    registerAquarium(registrar, animal, type);
                }

                if (animal.fits(Container.AVIARY))
                {
                    registerAviary(registrar, animal, type);
                }
            });
        }
    }


    private static void registerAquarium(AnimalPenClientRegistrar registrar, Animal animal, EntityType<?> type)
    {
        if (animal == AnimalGardenAnimals.CROCODILE)
        {
            // The crocodile swims only by its swimmingLoop keyframe animation.
            registrar.registerAquariumAnimation(type, mob -> startAnimation(mob, "swimmingLoop"));
        }
        else
        {
            // Other aquarium animals animate swimming from the limb movement.
            registrar.registerAquariumAnimation(type, MOVE_LIMBS);
        }
    }


    private static void registerAviary(AnimalPenClientRegistrar registrar, Animal animal, EntityType<?> type)
    {
        if (animal == AnimalGardenAnimals.BUTTERFLY)
        {
            // Wings follow its own flying move state, not the vanilla walk animation.
            registrar.registerAviaryAnimation(type, mob -> updateMoveState(mob, "flyingState", 0.6f));
        }
        else if (animal == AnimalGardenAnimals.NORTHERN_CARDINAL)
        {
            // Same as the butterfly, with the speed the cardinal uses in the air.
            registrar.registerAviaryAnimation(type, mob -> updateMoveState(mob, "flyAnimationState", 0.4f));
        }
        else if (animal == AnimalGardenAnimals.COMMON_RAVEN)
        {
            // The raven plays its walk animation unless flyingAnimation is set (newer ravens fly whenever they
            // are not on the ground, which the aviary already sets). The flying animation is driven by the
            // vanilla walk animation.
            registrar.registerAviaryAnimation(type, mob ->
            {
                setBoolean(mob, "flyingAnimation", true);
                MOVE_LIMBS.animate(mob);
            });
        }
        else if (animal == AnimalGardenAnimals.OWL)
        {
            // The owl stands still on the aviary floor (4/16), below where flying mobs are shown (8/16).
            registrar.registerAviaryAnimation(type, null, OWL_AVIARY_OFFSET);
        }
        else
        {
            registrar.registerAviaryAnimation(type, MOVE_LIMBS);
        }
    }


// ---------------------------------------------------------------------
// Section: Animation helpers
// ---------------------------------------------------------------------


    /**
     * Starts a looping keyframe animation state, kept by the mob in a public field.
     */
    private static void startAnimation(Mob mob, String fieldName)
    {
        if (getField(mob, fieldName) instanceof AnimationState state)
        {
            state.startIfStopped(mob.tickCount);
        }
    }


    /**
     * Advances a move state (Animal Garden flying state) towards the given speed, as the mob does every tick
     * while it flies, and sets the animation position and speed the model reads from it. Renderers that set
     * them while rendering (extractRenderState) overwrite them with the same values, smoothed by the partial tick;
     * renderers that set them only in getRenderOffset (not called by Animal Pen) need them set here. The fields
     * are animationPos and animationSpeed, or flyingAnimationPos and flyingAnimationSpeed in newer cardinals.
     */
    private static void updateMoveState(Mob mob, String fieldName, float targetSpeed)
    {
        Object state = getField(mob, fieldName);

        if (state == null)
        {
            return;
        }

        Optional<Method> update = UPDATE_METHODS.computeIfAbsent(state.getClass(), type ->
        {
            try
            {
                return Optional.of(type.getMethod("update", float.class, float.class, float.class));
            }
            catch (ReflectiveOperationException exception)
            {
                LOGGER.warn("No update method in {}, its animation is disabled.", type.getName());
                return Optional.empty();
            }
        });

        update.ifPresent(method ->
        {
            try
            {
                method.invoke(state, targetSpeed, 0.4f, mob.isBaby() ? 3.0f : 1.0f);

                Class<?> type = state.getClass();
                float speed = Math.min(getFloat(type, state, "speed"), 1.0f);
                float position = getFloat(type, state, "position") * getFloat(type, state, "positionScale");

                setFloat(type, state, speed, "animationSpeed", "flyingAnimationSpeed");
                setFloat(type, state, position, "animationPos", "flyingAnimationPos");
            }
            catch (ReflectiveOperationException exception)
            {
                LOGGER.warn("Could not update {} of {}.", fieldName, mob.getType(), exception);
            }
        });
    }


    private static float getFloat(Class<?> type, Object object, String fieldName)
    {
        return findField(type, fieldName).map(field ->
        {
            try
            {
                return field.getFloat(object);
            }
            catch (ReflectiveOperationException | IllegalArgumentException exception)
            {
                return 0.0f;
            }
        }).orElse(0.0f);
    }


    /**
     * Sets the first of the given fields that exists. Missing fields are not reported.
     */
    private static void setFloat(Class<?> type, Object object, float value, String... fieldNames)
    {
        Arrays.stream(fieldNames).
            map(fieldName -> findField(type, fieldName, false)).
            flatMap(Optional::stream).
            findFirst().
            ifPresent(field ->
        {
            try
            {
                field.setFloat(object, value);
            }
            catch (ReflectiveOperationException | IllegalArgumentException exception)
            {
                LOGGER.warn("Could not set {} of {}.", field.getName(), type.getName(), exception);
            }
        });
    }


    /**
     * Sets the field if the mob has it. A missing field is not reported.
     */
    private static void setBoolean(Mob mob, String fieldName, boolean value)
    {
        findField(mob.getClass(), fieldName, false).ifPresent(field ->
        {
            try
            {
                field.setBoolean(mob, value);
            }
            catch (ReflectiveOperationException | IllegalArgumentException exception)
            {
                LOGGER.warn("Could not set {} of {}.", fieldName, mob.getType(), exception);
            }
        });
    }


    private static Object getField(Mob mob, String fieldName)
    {
        return findField(mob.getClass(), fieldName).map(field ->
        {
            try
            {
                return field.get(mob);
            }
            catch (ReflectiveOperationException exception)
            {
                LOGGER.warn("Could not read {} of {}.", fieldName, mob.getType(), exception);
                return null;
            }
        }).orElse(null);
    }


    /**
     * Public field of the class, looked up once. A missing field is logged.
     */
    private static Optional<Field> findField(Class<?> type, String fieldName)
    {
        return findField(type, fieldName, true);
    }


    /**
     * Public field of the class, looked up once.
     */
    private static Optional<Field> findField(Class<?> type, String fieldName, boolean required)
    {
        return FIELDS.computeIfAbsent(type.getName() + "#" + fieldName, key ->
        {
            try
            {
                return Optional.of(type.getField(fieldName));
            }
            catch (NoSuchFieldException exception)
            {
                if (required)
                {
                    LOGGER.warn("No field {} in {}, its animation is disabled.", fieldName, type.getName());
                }

                return Optional.empty();
            }
        });
    }


// ---------------------------------------------------------------------
// Section: Variables
// ---------------------------------------------------------------------


    /**
     * Moves the mob's limbs, like Animal Pen does for frogs and turtles.
     */
    private static final MobDisplayAnimator MOVE_LIMBS = mob -> mob.walkAnimation.update(0.6f, 0.4f, 1.0f);

    /**
     * Lowers the owl from the aviary display height (8/16) to the aviary floor (4/16).
     */
    private static final float OWL_AVIARY_OFFSET = -4f / 16f;

    private static final Map<String, Optional<Field>> FIELDS = new ConcurrentHashMap<>();

    private static final Map<Class<?>, Optional<Method>> UPDATE_METHODS = new ConcurrentHashMap<>();

    private static final Logger LOGGER = LoggerFactory.getLogger(AnimalGardenAnimalPenAddon.class);
}
