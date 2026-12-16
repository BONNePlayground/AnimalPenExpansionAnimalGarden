# Animal Pen Expansion - Animal Garden

One expansion mod that adds the animals of the [Animal Garden collection](https://modrinth.com/collection/9zXawpqt)
to [Animal Pens](https://modrinth.com/mod/animal-pen) 2.6.0+.

All Animal Garden mods are optional. The mod references no Animal Garden class: entity tags use optional
entries and every interaction file lists its mod in `required_mods`, so only installed animals are added.

## Animals and containers

| Container | Animals |
|---|---|
| Pen | Bison, Bongo, Capybara, Common Raccoon, Culpeo Fox, Fennec Fox, Hippopotamus, Lion, Meerkat, Mouse, Olive Baboon, Pink Fairy Armadillo, Platypus, Porcupine, Prairie Dog, Red Panda (both kinds), Red River Hog, Snow Leopard, Spectacled Bear, Spotted Hyena, Springhare, Sugar Glider, Vicuna, Western Gorilla, White Rhinoceros, Yellow Mongoose |
| Pen and aquarium | Crocodile, Harp Seal, Sea Otter |
| Aquarium | Alligator Gar, Bull Shark, Manatee, Narwhal |
| Aviary | Butterfly, Common Raven, Northern Cardinal, Owl |

## Interactions

Every animal can be fed (to breed), attacked and plays its ambient sound. Extra products:

| Animal | Item | Result |
|---|---|---|
| Bison, Bongo | Bucket | Milk bucket |
| Vicuna | Shears | Brown wool, 50% each orange, yellow and white wool |
| Common Raccoon, Prairie Dog, Springhare, Yellow Mongoose | Bowl | One item of its `random_item` tag, the tag the mob digs items from |
| Red River Hog | Bowl | One item of its `digger` tag, the tag the mob drops from after eating |
| Red River Hog | None, drops by itself | 0 or 1 slime ball every 20 minutes (the mob sneezes one out every 10 to 20 minutes) |

Bowl drops read the item tags of the installed Animal Garden mod, so they give only items the mob
itself can drop.

Attacking drops what the mob's loot table drops. Only Alligator Gar and White Rhinoceros ship loot tables;
the others drop their items from code, so in a pen they give experience only.

## Development

- Gradle 9.4 runs on JDK 21 (Loom 1.17 is needed because the Animal Garden Fabric jars were built with it).
  The mod itself targets Java 17.
- Animal Pen jars are not published to a Maven: copy `animal_pen-fabric-1.20-2.6.0.jar` and
  `animal_pen-forge-1.20-2.6.0.jar` into `libs/`.
- Animal Garden mods are downloaded from the Modrinth Maven as runtime-only dependencies (`animal_garden.gradle`).
  Red Panda and Sea Otter have no Fabric 1.20.1 build, so they are only loaded in Forge runs.
- `./gradlew :fabric:runDatagen` regenerates `common/src/main/generated`. It fails if a loaded Animal Garden mod
  lacks an entity, sound or item the data refers to.
- `./gradlew build` builds both loaders and a datapack (`fabric/build/datapack`).

### Debug command

Dev runs (`runClient`, `runServer`) include the `debug` source set, which is never packaged. It adds:

- `/animalgarden_debug build` places every installed Animal Garden animal in each container it fits, one row per
  container kind, with a supply chest and a sign next to each.
- `/animalgarden_debug clear` removes what the last build placed.
