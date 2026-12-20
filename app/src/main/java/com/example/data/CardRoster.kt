package com.example.data

import com.example.R
import com.example.model.CardCategory
import com.example.model.CardStats
import com.example.model.HorrorCard
import com.example.model.Rarity

/**
 * Full catalog of 113 unique Horror Cards with exact Top Trumps stats, rarity tiers, lore, and artwork paths.
 * Cards #1-#20 include custom drawable artwork; cards #21-#113 use fallback placeholder artwork until custom images are supplied.
 */
object CardRoster {
    val allCards: List<HorrorCard> = listOf(
        HorrorCard(
            id = "count-dracula",
            slug = "count-dracula",
            name = "Count Dracula",
            rarity = Rarity.LEGENDARY,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/count-dracula.png",
            lore = "Lord of Castle Dracula who commands the wolves and the night.",
            stats = CardStats(power = 88, health = 92, fear = 95, speed = 84, occult = 96),
            artResId = R.drawable.card_count_dracula
        ),
        HorrorCard(
            id = "cthulhu",
            slug = "cthulhu",
            name = "Cthulhu",
            rarity = Rarity.LEGENDARY,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/cthulhu.png",
            lore = "In his house at R'lyeh, dead Cthulhu waits dreaming.",
            stats = CardStats(power = 99, health = 100, fear = 100, speed = 45, occult = 98),
            artResId = R.drawable.card_cthulhu
        ),
        HorrorCard(
            id = "krampus",
            slug = "krampus",
            name = "Krampus",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/krampus.png",
            lore = "Horned winter punisher draped in rusted chains and birch rods.",
            stats = CardStats(power = 91, health = 86, fear = 90, speed = 72, occult = 78),
            artResId = R.drawable.card_krampus
        ),
        HorrorCard(
            id = "nosferatu",
            slug = "nosferatu",
            name = "Nosferatu (Count Orlok)",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/nosferatu.png",
            lore = "A shadow climbing the stairs, bringing plague and silence.",
            stats = CardStats(power = 76, health = 80, fear = 94, speed = 81, occult = 89),
            artResId = R.drawable.card_nosferatu
        ),
        HorrorCard(
            id = "the-camp-stalker",
            slug = "the-camp-stalker",
            name = "The Camp Stalker",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/camp-stalker.png",
            lore = "Silent sentinel of the misty lake, blade heavy with rust.",
            stats = CardStats(power = 89, health = 90, fear = 82, speed = 58, occult = 35),
            artResId = R.drawable.card_camp_stalker
        ),
        HorrorCard(
            id = "the-midnight-caller",
            slug = "the-midnight-caller",
            name = "The Midnight Caller",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/midnight-caller.png",
            lore = "A voice on the line asking what your favorite nightmare is.",
            stats = CardStats(power = 68, health = 62, fear = 85, speed = 82, occult = 40),
            artResId = R.drawable.card_midnight_caller
        ),
        HorrorCard(
            id = "the-static-girl",
            slug = "the-static-girl",
            name = "The Static Girl",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/static-girl.png",
            lore = "When the screen turns to snow, she steps into the room.",
            stats = CardStats(power = 55, health = 60, fear = 88, speed = 74, occult = 86),
            artResId = R.drawable.card_static_girl
        ),
        HorrorCard(
            id = "the-attic-toy",
            slug = "the-attic-toy",
            name = "The Attic Toy",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/attic-toy.png",
            lore = "Stitched with human hair and left smiling behind the rafters.",
            stats = CardStats(power = 48, health = 45, fear = 78, speed = 88, occult = 65),
            artResId = R.drawable.card_attic_toy
        ),
        HorrorCard(
            id = "the-plague-doctor",
            slug = "the-plague-doctor",
            name = "The Plague Doctor",
            rarity = Rarity.COMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/plague-doctor.png",
            lore = "Behind the leather beak, only dried herbs and silence remain.",
            stats = CardStats(power = 42, health = 55, fear = 64, speed = 48, occult = 52),
            artResId = R.drawable.card_plague_doctor
        ),
        HorrorCard(
            id = "the-bog-stalker",
            slug = "the-bog-stalker",
            name = "The Bog Stalker",
            rarity = Rarity.COMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/bog-stalker.png",
            lore = "Something draped in moss rises whenever the lantern dims.",
            stats = CardStats(power = 58, health = 66, fear = 54, speed = 38, occult = 30),
            artResId = R.drawable.card_bog_stalker
        ),
        HorrorCard(
            id = "the-banshee",
            slug = "the-banshee",
            name = "The Banshee",
            rarity = Rarity.RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/the-banshee.png",
            lore = "Her keening shatters glass before the lantern even flickers.",
            stats = CardStats(power = 58, health = 62, fear = 88, speed = 79, occult = 82),
            artResId = R.drawable.card_banshee
        ),
        HorrorCard(
            id = "spring-heeled-jack",
            slug = "spring-heeled-jack",
            name = "Spring-Heeled Jack",
            rarity = Rarity.RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/spring-heeled-jack.png",
            lore = "Leaps rooftops in blue flame and vanishes before the whistle blows.",
            stats = CardStats(power = 67, health = 60, fear = 74, speed = 94, occult = 45),
            artResId = R.drawable.card_spring_heeled_jack
        ),
        HorrorCard(
            id = "the-pale-bride",
            slug = "the-pale-bride",
            name = "The Pale Bride",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-pale-bride.png",
            lore = "Still wears veil lace soaked in cellar damp and old vows.",
            stats = CardStats(power = 52, health = 66, fear = 85, speed = 64, occult = 86),
            artResId = R.drawable.card_pale_bride
        ),
        HorrorCard(
            id = "bogeyman-of-the-marsh",
            slug = "bogeyman-of-the-marsh",
            name = "Bogeyman of the Marsh",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/bogeyman-of-the-marsh.png",
            lore = "Drags roots and river silt wherever boots stray off the boards.",
            stats = CardStats(power = 61, health = 71, fear = 68, speed = 54, occult = 52),
            artResId = R.drawable.card_bogeyman_of_the_marsh
        ),
        HorrorCard(
            id = "channel-zero",
            slug = "channel-zero",
            name = "Channel Zero",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/channel-zero.png",
            lore = "Broadcasts after midnight on sets that were never plugged in.",
            stats = CardStats(power = 48, health = 55, fear = 87, speed = 72, occult = 79),
            artResId = R.drawable.card_channel_zero
        ),
        HorrorCard(
            id = "golem-of-prague",
            slug = "golem-of-prague",
            name = "Golem of Prague",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/golem-of-prague.png",
            lore = "Clay bound by sacred script\u2014slow to turn, impossible to dent.",
            stats = CardStats(power = 91, health = 96, fear = 72, speed = 28, occult = 78),
            artResId = R.drawable.card_golem_of_prague
        ),
        HorrorCard(
            id = "the-hollow-usher",
            slug = "the-hollow-usher",
            name = "The Hollow Usher",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-hollow-usher.png",
            lore = "Seats the dead in front rows and keeps the exits latched.",
            stats = CardStats(power = 49, health = 58, fear = 65, speed = 61, occult = 63),
            artResId = R.drawable.card_hollow_usher
        ),
        HorrorCard(
            id = "wendigo-of-the-pines",
            slug = "wendigo-of-the-pines",
            name = "Wendigo of the Pines",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/wendigo-of-the-pines.png",
            lore = "Starving winter hunger given antlers, frost, and tireless stride.",
            stats = CardStats(power = 89, health = 81, fear = 92, speed = 86, occult = 68),
            artResId = R.drawable.card_wendigo_of_the_pines
        ),
        HorrorCard(
            id = "nurse-mercy",
            slug = "nurse-mercy",
            name = "Nurse Mercy",
            rarity = Rarity.COMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/nurse-mercy.png",
            lore = "Wheels an empty trolley down wards that closed decades ago.",
            stats = CardStats(power = 42, health = 52, fear = 57, speed = 50, occult = 44),
            artResId = R.drawable.card_nurse_mercy
        ),
        HorrorCard(
            id = "baba-yaga",
            slug = "baba-yaga",
            name = "Baba Yaga",
            rarity = Rarity.LEGENDARY,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/baba-yaga.png",
            lore = "Bargains in bone and iron from a house that walks on fowl legs.",
            stats = CardStats(power = 84, health = 85, fear = 93, speed = 69, occult = 99),
            artResId = R.drawable.card_baba_yaga
        ),
        HorrorCard(
            id = "night-camera-19",
            slug = "night-camera-19",
            name = "Night-Camera #19",
            rarity = Rarity.COMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/night-camera-19.png",
            lore = "Captures pale hands pressing against outside glass in empty wards.",
            stats = CardStats(power = 37, health = 45, fear = 69, speed = 60, occult = 64)
        ),
        HorrorCard(
            id = "chalk-dust-poltergeist",
            slug = "chalk-dust-poltergeist",
            name = "Chalk-Dust Poltergeist",
            rarity = Rarity.COMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/chalk-dust-poltergeist.png",
            lore = "Spells names across school blackboards after the caretaker leaves.",
            stats = CardStats(power = 34, health = 47, fear = 62, speed = 64, occult = 60)
        ),
        HorrorCard(
            id = "the-pale-notary",
            slug = "the-pale-notary",
            name = "The Pale Notary",
            rarity = Rarity.COMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-pale-notary.png",
            lore = "Stamps deeds for houses that have stood empty for a century.",
            stats = CardStats(power = 38, health = 52, fear = 61, speed = 46, occult = 62)
        ),
        HorrorCard(
            id = "the-hollow-scarecrow",
            slug = "the-hollow-scarecrow",
            name = "The Hollow Scarecrow",
            rarity = Rarity.COMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/the-hollow-scarecrow.png",
            lore = "Turns its burlap head toward the farmhouse every time thunder rolls.",
            stats = CardStats(power = 42, health = 56, fear = 66, speed = 43, occult = 57)
        ),
        HorrorCard(
            id = "the-midnight-bellhop-shade",
            slug = "the-midnight-bellhop-shade",
            name = "The Midnight Bellhop Shade",
            rarity = Rarity.COMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-midnight-bellhop-shade.png",
            lore = "Checks guests into corridor wings that don't appear on blueprints.",
            stats = CardStats(power = 36, health = 48, fear = 60, speed = 53, occult = 53)
        ),
        HorrorCard(
            id = "lich-of-the-ossuary",
            slug = "lich-of-the-ossuary",
            name = "Lich of the Ossuary",
            rarity = Rarity.LEGENDARY,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/lich-of-the-ossuary.png",
            lore = "Crown of finger-bones ruling a catacomb that never empties.",
            stats = CardStats(power = 88, health = 89, fear = 91, speed = 51, occult = 97)
        ),
        HorrorCard(
            id = "the-headless-horseman",
            slug = "the-headless-horseman",
            name = "The Headless Horseman",
            rarity = Rarity.LEGENDARY,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/the-headless-horseman.png",
            lore = "Gallops along moonlit hollows bearing a smoking jack-lantern in place of a head.",
            stats = CardStats(power = 92, health = 86, fear = 91, speed = 88, occult = 76)
        ),
        HorrorCard(
            id = "skinwalker-of-the-mesa",
            slug = "skinwalker-of-the-mesa",
            name = "Skinwalker of the Mesa",
            rarity = Rarity.LEGENDARY,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/skinwalker-of-the-mesa.png",
            lore = "Mimics distant voices to draw lone wanderers off the ridge road.",
            stats = CardStats(power = 90, health = 84, fear = 95, speed = 91, occult = 88)
        ),
        HorrorCard(
            id = "nuckelavees-shadow",
            slug = "nuckelavees-shadow",
            name = "Nuckelavee's Shadow",
            rarity = Rarity.LEGENDARY,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/nuckelavees-shadow.png",
            lore = "A skinless sea-rider whose breath scorches crops and poisons wells.",
            stats = CardStats(power = 94, health = 88, fear = 92, speed = 87, occult = 79)
        ),
        HorrorCard(
            id = "the-blood-moon-executioner",
            slug = "the-blood-moon-executioner",
            name = "The Blood-Moon Executioner",
            rarity = Rarity.LEGENDARY,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-blood-moon-executioner.png",
            lore = "Steps from eclipse shadow with a notched axe that never misses.",
            stats = CardStats(power = 95, health = 90, fear = 90, speed = 74, occult = 72)
        ),
        HorrorCard(
            id = "abyssal-leviathan-spawn",
            slug = "abyssal-leviathan-spawn",
            name = "Abyssal Leviathan Spawn",
            rarity = Rarity.LEGENDARY,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/abyssal-leviathan-spawn.png",
            lore = "A young trench titan whose wake fractures hulls miles away.",
            stats = CardStats(power = 96, health = 95, fear = 94, speed = 63, occult = 90)
        ),
        HorrorCard(
            id = "marrow-king-of-the-crypt",
            slug = "marrow-king-of-the-crypt",
            name = "Marrow-King of the Crypt",
            rarity = Rarity.LEGENDARY,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/marrow-king-of-the-crypt.png",
            lore = "Sits enthroned on stacked reliquaries commanding every lesser shade.",
            stats = CardStats(power = 93, health = 94, fear = 91, speed = 57, occult = 92)
        ),
        HorrorCard(
            id = "vicar-of-ash",
            slug = "vicar-of-ash",
            name = "Vicar of Ash",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/vicar-of-ash.png",
            lore = "Reads rites backward to keep the choir stalls breathing.",
            stats = CardStats(power = 56, health = 69, fear = 78, speed = 52, occult = 88)
        ),
        HorrorCard(
            id = "mirror-twin",
            slug = "mirror-twin",
            name = "Mirror Twin",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/mirror-twin.png",
            lore = "Smiles half a second after you look away from the glass.",
            stats = CardStats(power = 54, health = 58, fear = 84, speed = 81, occult = 83)
        ),
        HorrorCard(
            id = "the-wicker-sentinel",
            slug = "the-wicker-sentinel",
            name = "The Wicker Sentinel",
            rarity = Rarity.RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/the-wicker-sentinel.png",
            lore = "An effigy of woven willow that hums with trapped harvest spirits.",
            stats = CardStats(power = 74, health = 84, fear = 71, speed = 36, occult = 80)
        ),
        HorrorCard(
            id = "signal-ghost-09",
            slug = "signal-ghost-09",
            name = "Signal Ghost 09",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/signal-ghost-09.png",
            lore = "Loops a single distorted voicemail across dead hotel switchboards.",
            stats = CardStats(power = 51, health = 57, fear = 85, speed = 78, occult = 82)
        ),
        HorrorCard(
            id = "the-clockwork-undertaker",
            slug = "the-clockwork-undertaker",
            name = "The Clockwork Undertaker",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-clockwork-undertaker.png",
            lore = "Measures graves with brass calipers and winds down after midnight.",
            stats = CardStats(power = 72, health = 76, fear = 68, speed = 52, occult = 65)
        ),
        HorrorCard(
            id = "the-salt-lick-wendigo",
            slug = "the-salt-lick-wendigo",
            name = "The Salt-Lick Wendigo",
            rarity = Rarity.RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/the-salt-lick-wendigo.png",
            lore = "Follows snowshoe tracks for days waiting for a single misstep.",
            stats = CardStats(power = 80, health = 75, fear = 84, speed = 83, occult = 61)
        ),
        HorrorCard(
            id = "the-waxen-duchess",
            slug = "the-waxen-duchess",
            name = "The Waxen Duchess",
            rarity = Rarity.RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/the-waxen-duchess.png",
            lore = "Preserves her court in candlelit galleries where nothing decays.",
            stats = CardStats(power = 55, health = 73, fear = 77, speed = 47, occult = 81)
        ),
        HorrorCard(
            id = "the-iron-maidens-bride",
            slug = "the-iron-maidens-bride",
            name = "The Iron Maiden's Bride",
            rarity = Rarity.RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/the-iron-maidens-bride.png",
            lore = "A relic of spiked steel that closes on anyone who whispers a confession.",
            stats = CardStats(power = 76, health = 88, fear = 80, speed = 32, occult = 63)
        ),
        HorrorCard(
            id = "the-night-train-conductor",
            slug = "the-night-train-conductor",
            name = "The Night-Train Conductor",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-night-train-conductor.png",
            lore = "Punches tickets for passengers who never boarded at the station.",
            stats = CardStats(power = 70, health = 74, fear = 72, speed = 85, occult = 57)
        ),
        HorrorCard(
            id = "vhs-wedding-ghost",
            slug = "vhs-wedding-ghost",
            name = "VHS Wedding Ghost",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/vhs-wedding-ghost.png",
            lore = "Appears standing at the altar in every copy of a forgotten home video.",
            stats = CardStats(power = 49, health = 54, fear = 83, speed = 59, occult = 75)
        ),
        HorrorCard(
            id = "the-pale-surgeon",
            slug = "the-pale-surgeon",
            name = "The Pale Surgeon",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-pale-surgeon.png",
            lore = "Sews porcelain joints onto patients who refuse to stay dead.",
            stats = CardStats(power = 61, health = 68, fear = 78, speed = 63, occult = 71)
        ),
        HorrorCard(
            id = "the-bell-witchs-echo",
            slug = "the-bell-witchs-echo",
            name = "The Bell-Witch's Echo",
            rarity = Rarity.RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/the-bell-witchs-echo.png",
            lore = "Mocks preachers from inside plaster walls and knocks on bedposts.",
            stats = CardStats(power = 53, health = 61, fear = 86, speed = 65, occult = 87)
        ),
        HorrorCard(
            id = "the-dead-pixel-stalker",
            slug = "the-dead-pixel-stalker",
            name = "The Dead-Pixel Stalker",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-dead-pixel-stalker.png",
            lore = "Crawls across cracked phone screens whenever notifications chime.",
            stats = CardStats(power = 52, health = 50, fear = 82, speed = 88, occult = 74)
        ),
        HorrorCard(
            id = "the-cinder-golem",
            slug = "the-cinder-golem",
            name = "The Cinder Golem",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-cinder-golem.png",
            lore = "Forged from slag and embers in a foundry that burned for a week.",
            stats = CardStats(power = 84, health = 83, fear = 70, speed = 34, occult = 69)
        ),
        HorrorCard(
            id = "selkies-lament",
            slug = "selkies-lament",
            name = "Selkie's Lament",
            rarity = Rarity.RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/selkies-lament.png",
            lore = "Hunts the shoreline for the sealskin coat that binds her to the tide.",
            stats = CardStats(power = 56, health = 65, fear = 79, speed = 74, occult = 80)
        ),
        HorrorCard(
            id = "the-bone-fiddler",
            slug = "the-bone-fiddler",
            name = "The Bone-Fiddler",
            rarity = Rarity.RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/the-bone-fiddler.png",
            lore = "Plays reels that force corpses to dance until their joints snap.",
            stats = CardStats(power = 59, health = 62, fear = 81, speed = 70, occult = 83)
        ),
        HorrorCard(
            id = "the-alchemists-homunculus",
            slug = "the-alchemists-homunculus",
            name = "The Alchemist's Homunculus",
            rarity = Rarity.RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/the-alchemists-homunculus.png",
            lore = "A glass-bound vessel of mercury and spite born in a cellar kiln.",
            stats = CardStats(power = 65, health = 63, fear = 66, speed = 69, occult = 85)
        ),
        HorrorCard(
            id = "siren-of-the-lockgate",
            slug = "siren-of-the-lockgate",
            name = "Siren of the Lockgate",
            rarity = Rarity.RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/siren-of-the-lockgate.png",
            lore = "Sings shipwrights into cold canal basins during autumn fog.",
            stats = CardStats(power = 55, health = 64, fear = 84, speed = 66, occult = 82)
        ),
        HorrorCard(
            id = "the-copper-wire-banshee",
            slug = "the-copper-wire-banshee",
            name = "The Copper-Wire Banshee",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-copper-wire-banshee.png",
            lore = "Screams through overhead power lines before transformers blow.",
            stats = CardStats(power = 50, health = 56, fear = 86, speed = 83, occult = 77)
        ),
        HorrorCard(
            id = "the-sleep-paralysis-hag",
            slug = "the-sleep-paralysis-hag",
            name = "The Sleep-Paralysis Hag",
            rarity = Rarity.RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/the-sleep-paralysis-hag.png",
            lore = "Pins chests beneath heavy blankets while shadows gather in corners.",
            stats = CardStats(power = 46, health = 59, fear = 93, speed = 58, occult = 89)
        ),
        HorrorCard(
            id = "the-porcelain-dollmaker",
            slug = "the-porcelain-dollmaker",
            name = "The Porcelain Dollmaker",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-porcelain-dollmaker.png",
            lore = "Carves replacement faces from teeth and glaze for silent collectors.",
            stats = CardStats(power = 54, health = 62, fear = 78, speed = 52, occult = 82)
        ),
        HorrorCard(
            id = "the-velvet-hangman",
            slug = "the-velvet-hangman",
            name = "The Velvet Hangman",
            rarity = Rarity.RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/the-velvet-hangman.png",
            lore = "Leaves silken nooses on rafters of houses built on gallows ground.",
            stats = CardStats(power = 71, health = 70, fear = 82, speed = 60, occult = 68)
        ),
        HorrorCard(
            id = "the-static-projectionist",
            slug = "the-static-projectionist",
            name = "The Static Projectionist",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-static-projectionist.png",
            lore = "Projects towering silhouettes across empty cinema walls at midnight.",
            stats = CardStats(power = 48, health = 53, fear = 85, speed = 67, occult = 80)
        ),
        HorrorCard(
            id = "ashen-harpy",
            slug = "ashen-harpy",
            name = "Ashen Harpy",
            rarity = Rarity.RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/ashen-harpy.png",
            lore = "Nests in belfries and dives with iron-tipped pinions.",
            stats = CardStats(power = 73, health = 67, fear = 77, speed = 86, occult = 62)
        ),
        HorrorCard(
            id = "the-curtain-call-phantom",
            slug = "the-curtain-call-phantom",
            name = "The Curtain-Call Phantom",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-curtain-call-phantom.png",
            lore = "Takes a final bow in dark theaters after the ushers lock up.",
            stats = CardStats(power = 57, health = 60, fear = 83, speed = 72, occult = 76)
        ),
        HorrorCard(
            id = "banshee-of-the-sluice",
            slug = "banshee-of-the-sluice",
            name = "Banshee of the Sluice",
            rarity = Rarity.RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/banshee-of-the-sluice.png",
            lore = "Wails whenever floodgates groan under winter meltwater.",
            stats = CardStats(power = 53, health = 60, fear = 89, speed = 77, occult = 84)
        ),
        HorrorCard(
            id = "the-clock-tower-ghoul",
            slug = "the-clock-tower-ghoul",
            name = "The Clock-Tower Ghoul",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-clock-tower-ghoul.png",
            lore = "Climbs scaffolding at 3 a.m. to count out thirteen chimes.",
            stats = CardStats(power = 75, health = 77, fear = 74, speed = 58, occult = 61)
        ),
        HorrorCard(
            id = "the-iron-jawed-hound",
            slug = "the-iron-jawed-hound",
            name = "The Iron-Jawed Hound",
            rarity = Rarity.RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/the-iron-jawed-hound.png",
            lore = "Tracks scent across running water with jaws that never unclench.",
            stats = CardStats(power = 82, health = 76, fear = 78, speed = 80, occult = 55)
        ),
        HorrorCard(
            id = "the-salt-crowned-banshee",
            slug = "the-salt-crowned-banshee",
            name = "The Salt-Crowned Banshee",
            rarity = Rarity.RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/the-salt-crowned-banshee.png",
            lore = "Weeps brine across coastal cliffs before gale warnings sound.",
            stats = CardStats(power = 56, health = 63, fear = 87, speed = 74, occult = 83)
        ),
        HorrorCard(
            id = "obsidian-gargoyle",
            slug = "obsidian-gargoyle",
            name = "Obsidian Gargoyle",
            rarity = Rarity.RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/obsidian-gargoyle.png",
            lore = "Perches over cathedral gutters waiting for lightning to wake it.",
            stats = CardStats(power = 78, health = 87, fear = 72, speed = 40, occult = 68)
        ),
        HorrorCard(
            id = "lament-of-the-catacombs",
            slug = "lament-of-the-catacombs",
            name = "Lament of the Catacombs",
            rarity = Rarity.RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/lament-of-the-catacombs.png",
            lore = "Echoes in Latin whenever torches burn low beneath the nave.",
            stats = CardStats(power = 58, health = 66, fear = 85, speed = 61, occult = 88)
        ),
        HorrorCard(
            id = "wraith-of-the-foundry",
            slug = "wraith-of-the-foundry",
            name = "Wraith of the Foundry",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/wraith-of-the-foundry.png",
            lore = "Walks molten catwalks leaving bootprints of cooling slag.",
            stats = CardStats(power = 68, health = 71, fear = 80, speed = 66, occult = 67)
        ),
        HorrorCard(
            id = "sunken-reliquary-warden",
            slug = "sunken-reliquary-warden",
            name = "Sunken Reliquary Warden",
            rarity = Rarity.RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/sunken-reliquary-warden.png",
            lore = "Protects gilded chalices inside flooded crypt vaults.",
            stats = CardStats(power = 74, health = 85, fear = 75, speed = 44, occult = 82)
        ),
        HorrorCard(
            id = "the-static-choir",
            slug = "the-static-choir",
            name = "The Static Choir",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-static-choir.png",
            lore = "Sings in overlapping radio frequencies that rattle fillings.",
            stats = CardStats(power = 52, health = 58, fear = 86, speed = 75, occult = 85)
        ),
        HorrorCard(
            id = "the-cursed-cartographer",
            slug = "the-cursed-cartographer",
            name = "The Cursed Cartographer",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-cursed-cartographer.png",
            lore = "Draws roads on vellum that appear on GPS the next morning.",
            stats = CardStats(power = 50, health = 59, fear = 79, speed = 63, occult = 84)
        ),
        HorrorCard(
            id = "the-mothman-of-point",
            slug = "the-mothman-of-point",
            name = "The Mothman of Point",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/the-mothman-of-point.png",
            lore = "Crimson eyes in the fog—an omen that outruns every siren.",
            stats = CardStats(power = 82, health = 78, fear = 90, speed = 95, occult = 85)
        ),
        HorrorCard(
            id = "carmilla-of-karnstein",
            slug = "carmilla-of-karnstein",
            name = "Carmilla of Karnstein",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/carmilla-of-karnstein.png",
            lore = "A seductive night-dweller who haunts isolated estates with quiet malice.",
            stats = CardStats(power = 79, health = 82, fear = 86, speed = 84, occult = 89)
        ),
        HorrorCard(
            id = "black-shuck",
            slug = "black-shuck",
            name = "Black Shuck",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/black-shuck.png",
            lore = "A massive coal-black hound whose passing foretells sudden death on the coast.",
            stats = CardStats(power = 87, health = 80, fear = 93, speed = 92, occult = 74)
        ),
        HorrorCard(
            id = "lamia-of-the-ruins",
            slug = "lamia-of-the-ruins",
            name = "Lamia of the Ruins",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/lamia-of-the-ruins.png",
            lore = "Coils through collapsed temples mimicking a traveler's lost kin.",
            stats = CardStats(power = 83, health = 79, fear = 88, speed = 81, occult = 87)
        ),
        HorrorCard(
            id = "kelpie-of-loch-dubh",
            slug = "kelpie-of-loch-dubh",
            name = "Kelpie of Loch Dubh",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/kelpie-of-loch-dubh.png",
            lore = "Lures riders onto slick peat banks before dragging them beneath black water.",
            stats = CardStats(power = 86, health = 85, fear = 82, speed = 89, occult = 75)
        ),
        HorrorCard(
            id = "yurei-of-the-well",
            slug = "yurei-of-the-well",
            name = "Yurei of the Well",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/yurei-of-the-well.png",
            lore = "Rises with dripping hair and a counting song that never reaches ten.",
            stats = CardStats(power = 64, health = 71, fear = 94, speed = 68, occult = 92)
        ),
        HorrorCard(
            id = "draugr-of-the-barrow",
            slug = "draugr-of-the-barrow",
            name = "Draugr of the Barrow",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/draugr-of-the-barrow.png",
            lore = "Guards burial gold beneath frozen turf with unyielding strength.",
            stats = CardStats(power = 88, health = 92, fear = 79, speed = 45, occult = 73)
        ),
        HorrorCard(
            id = "the-astral-ferryman",
            slug = "the-astral-ferryman",
            name = "The Astral Ferryman",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/the-astral-ferryman.png",
            lore = "Demands a copper coin from the tongue before crossing the ash river.",
            stats = CardStats(power = 77, health = 81, fear = 84, speed = 72, occult = 94)
        ),
        HorrorCard(
            id = "manticore-of-the-tapestry",
            slug = "manticore-of-the-tapestry",
            name = "Manticore of the Tapestry",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/manticore-of-the-tapestry.png",
            lore = "Steps out of faded medieval weaving with barbs poised to strike.",
            stats = CardStats(power = 91, health = 83, fear = 85, speed = 80, occult = 67)
        ),
        HorrorCard(
            id = "kitsune-of-nine-coals",
            slug = "kitsune-of-nine-coals",
            name = "Kitsune of Nine Coals",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/kitsune-of-nine-coals.png",
            lore = "Weaves foxfire illusions that turn safe roads into bottomless ravines.",
            stats = CardStats(power = 81, health = 76, fear = 87, speed = 93, occult = 93)
        ),
        HorrorCard(
            id = "gorgons-heir",
            slug = "gorgons-heir",
            name = "Gorgon's Heir",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/gorgons-heir.png",
            lore = "Turns reckless challengers to brittle stone with a single glance.",
            stats = CardStats(power = 85, health = 84, fear = 91, speed = 71, occult = 86)
        ),
        HorrorCard(
            id = "leshy-of-the-timberline",
            slug = "leshy-of-the-timberline",
            name = "Leshy of the Timberline",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/leshy-of-the-timberline.png",
            lore = "Warps forest trails and shifts its height to match the tallest pines.",
            stats = CardStats(power = 83, health = 87, fear = 80, speed = 75, occult = 88)
        ),
        HorrorCard(
            id = "tengu-of-the-cedar-ridge",
            slug = "tengu-of-the-cedar-ridge",
            name = "Tengu of the Cedar Ridge",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/tengu-of-the-cedar-ridge.png",
            lore = "Commands mountain winds and tests duelists with merciless blades.",
            stats = CardStats(power = 86, health = 78, fear = 81, speed = 94, occult = 84)
        ),
        HorrorCard(
            id = "valkyrie-of-the-ashfield",
            slug = "valkyrie-of-the-ashfield",
            name = "Valkyrie of the Ashfield",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/valkyrie-of-the-ashfield.png",
            lore = "Chooses the fallen on battle-scarred moors under blood-red clouds.",
            stats = CardStats(power = 90, health = 86, fear = 82, speed = 88, occult = 78)
        ),
        HorrorCard(
            id = "doppelganger-of-room-12",
            slug = "doppelganger-of-room-12",
            name = "Doppelganger of Room 12",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/doppelganger-of-room-12.png",
            lore = "Opens the door wearing your exact coat and keys a minute early.",
            stats = CardStats(power = 78, health = 75, fear = 92, speed = 82, occult = 86)
        ),
        HorrorCard(
            id = "baron-samedis-broker",
            slug = "baron-samedis-broker",
            name = "Baron Samedi's Broker",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/baron-samedis-broker.png",
            lore = "Trades favors in top hats and grave-dust at crossroads shrines.",
            stats = CardStats(power = 80, health = 82, fear = 88, speed = 76, occult = 95)
        ),
        HorrorCard(
            id = "cinder-eyed-stag",
            slug = "cinder-eyed-stag",
            name = "Cinder-Eyed Stag",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/cinder-eyed-stag.png",
            lore = "Charges through bracken with glowing antlers that leave scorched turf.",
            stats = CardStats(power = 87, health = 84, fear = 83, speed = 91, occult = 73)
        ),
        HorrorCard(
            id = "the-fog-horn-leviathan",
            slug = "the-fog-horn-leviathan",
            name = "The Fog-Horn Leviathan",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-fog-horn-leviathan.png",
            lore = "Answers ships' horns from beneath harbor breakwaters.",
            stats = CardStats(power = 92, health = 93, fear = 89, speed = 52, occult = 81)
        ),
        HorrorCard(
            id = "static-caller",
            slug = "static-caller",
            name = "Static Caller",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/static-caller.png",
            lore = "Knows which room you are standing in before the tone drops.",
            stats = CardStats(power = 45, health = 52, fear = 76, speed = 74, occult = 66)
        ),
        HorrorCard(
            id = "red-eye-hitcher",
            slug = "red-eye-hitcher",
            name = "Red-Eye Hitcher",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/red-eye-hitcher.png",
            lore = "Flags down taillights on wet A-roads and never reaches the next junction.",
            stats = CardStats(power = 63, health = 60, fear = 72, speed = 77, occult = 44)
        ),
        HorrorCard(
            id = "silt-revenant",
            slug = "silt-revenant",
            name = "Silt Revenant",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/silt-revenant.png",
            lore = "Rises from peat cuts still clutching iron bog-hooks.",
            stats = CardStats(power = 66, health = 74, fear = 64, speed = 43, occult = 55)
        ),
        HorrorCard(
            id = "the-glassblowers-apprentice",
            slug = "the-glassblowers-apprentice",
            name = "The Glassblower's Apprentice",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-glassblowers-apprentice.png",
            lore = "Blows fragile mirrors that trap a sliver of the viewer's reflection.",
            stats = CardStats(power = 47, health = 53, fear = 61, speed = 55, occult = 64)
        ),
        HorrorCard(
            id = "the-mire-hag",
            slug = "the-mire-hag",
            name = "The Mire Hag",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/the-mire-hag.png",
            lore = "Brews bog-rot remedies in a rusted cauldron beneath weeping willows.",
            stats = CardStats(power = 58, health = 69, fear = 73, speed = 44, occult = 77)
        ),
        HorrorCard(
            id = "basement-tape-4",
            slug = "basement-tape-4",
            name = "Basement Tape #4",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/basement-tape-4.png",
            lore = "Shows a hallway door opening on its own every time the battery hits twelve percent.",
            stats = CardStats(power = 43, health = 51, fear = 79, speed = 60, occult = 70)
        ),
        HorrorCard(
            id = "dullahans-squire",
            slug = "dullahans-squire",
            name = "Dullahan's Squire",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/dullahans-squire.png",
            lore = "Carries a spare bridle and lantern behind the main procession.",
            stats = CardStats(power = 62, health = 67, fear = 70, speed = 73, occult = 56)
        ),
        HorrorCard(
            id = "redcap-of-the-keep",
            slug = "redcap-of-the-keep",
            name = "Redcap of the Keep",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/redcap-of-the-keep.png",
            lore = "Dyes its cap fresh crimson in the ruins of border towers.",
            stats = CardStats(power = 69, health = 64, fear = 75, speed = 66, occult = 59)
        ),
        HorrorCard(
            id = "the-choir-of-ash",
            slug = "the-choir-of-ash",
            name = "The Choir of Ash",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-choir-of-ash.png",
            lore = "Harmonizes in dry whispers inside sealed furnace rooms.",
            stats = CardStats(power = 46, health = 56, fear = 74, speed = 50, occult = 78)
        ),
        HorrorCard(
            id = "the-lantern-bearer-of-fen",
            slug = "the-lantern-bearer-of-fen",
            name = "The Lantern-Bearer of Fen",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/the-lantern-bearer-of-fen.png",
            lore = "Swings a green rushlight to lure carts into sinking reedbeds.",
            stats = CardStats(power = 50, health = 59, fear = 69, speed = 62, occult = 72)
        ),
        HorrorCard(
            id = "pooka-of-the-orchard",
            slug = "pooka-of-the-orchard",
            name = "Pooka of the Orchard",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/pooka-of-the-orchard.png",
            lore = "Shifts between ragged hare and crooked pony to spook harvest crews.",
            stats = CardStats(power = 57, health = 60, fear = 67, speed = 82, occult = 66)
        ),
        HorrorCard(
            id = "the-tape-loop-apostle",
            slug = "the-tape-loop-apostle",
            name = "The Tape-Loop Apostle",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-tape-loop-apostle.png",
            lore = "Repeats the same warning sermon until the magnetic ribbon snaps.",
            stats = CardStats(power = 42, health = 52, fear = 75, speed = 57, occult = 73)
        ),
        HorrorCard(
            id = "the-chalk-circle-shade",
            slug = "the-chalk-circle-shade",
            name = "The Chalk-Circle Shade",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-chalk-circle-shade.png",
            lore = "Lingers just outside warded thresholds waiting for a single mistake.",
            stats = CardStats(power = 44, health = 55, fear = 77, speed = 53, occult = 84)
        ),
        HorrorCard(
            id = "subway-ghost-line-7",
            slug = "subway-ghost-line-7",
            name = "Subway Ghost Line 7",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/subway-ghost-line-7.png",
            lore = "Stops at bricked-up platforms with fogged windows and no driver.",
            stats = CardStats(power = 48, health = 57, fear = 73, speed = 79, occult = 60)
        ),
        HorrorCard(
            id = "the-polaroid-mimic",
            slug = "the-polaroid-mimic",
            name = "The Polaroid Mimic",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-polaroid-mimic.png",
            lore = "Develops an extra figure standing behind you in every snapshot.",
            stats = CardStats(power = 41, health = 50, fear = 74, speed = 56, occult = 69)
        ),
        HorrorCard(
            id = "the-lead-lined-nun",
            slug = "the-lead-lined-nun",
            name = "The Lead-Lined Nun",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-lead-lined-nun.png",
            lore = "Wears heavy sanctuary plates to keep something sealed inside.",
            stats = CardStats(power = 47, health = 66, fear = 67, speed = 46, occult = 76)
        ),
        HorrorCard(
            id = "bog-iron-stalker",
            slug = "bog-iron-stalker",
            name = "Bog-Iron Stalker",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/bog-iron-stalker.png",
            lore = "Ambushes peat cutters with rusted scythes forged from swamp ore.",
            stats = CardStats(power = 67, health = 75, fear = 65, speed = 41, occult = 54)
        ),
        HorrorCard(
            id = "the-candle-snuffer",
            slug = "the-candle-snuffer",
            name = "The Candle-Snuffer",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-candle-snuffer.png",
            lore = "Extinguishes every flame in a house before claiming the last breath.",
            stats = CardStats(power = 43, health = 54, fear = 71, speed = 55, occult = 72)
        ),
        HorrorCard(
            id = "rime-wraith-of-the-pass",
            slug = "rime-wraith-of-the-pass",
            name = "Rime-Wraith of the Pass",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/rime-wraith-of-the-pass.png",
            lore = "Freezes breath on lantern glass before the blizzard even arrives.",
            stats = CardStats(power = 60, health = 65, fear = 76, speed = 68, occult = 64)
        ),
        HorrorCard(
            id = "nixie-of-the-weir",
            slug = "nixie-of-the-weir",
            name = "Nixie of the Weir",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/nixie-of-the-weir.png",
            lore = "Plays drowned flutes beside sluice gates to drag swimmers down.",
            stats = CardStats(power = 52, health = 61, fear = 72, speed = 73, occult = 70)
        ),
        HorrorCard(
            id = "the-moth-lantern-cultist",
            slug = "the-moth-lantern-cultist",
            name = "The Moth-Lantern Cultist",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-moth-lantern-cultist.png",
            lore = "Feeds rare moths on wax tapers to read futures in their wings.",
            stats = CardStats(power = 45, health = 54, fear = 70, speed = 56, occult = 79)
        ),
        HorrorCard(
            id = "the-rust-lung-automaton",
            slug = "the-rust-lung-automaton",
            name = "The Rust-Lung Automaton",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-rust-lung-automaton.png",
            lore = "Wheezes coal smoke through riveted ribs and never tires.",
            stats = CardStats(power = 64, health = 72, fear = 63, speed = 39, occult = 51)
        ),
        HorrorCard(
            id = "the-peat-bog-widow",
            slug = "the-peat-bog-widow",
            name = "The Peat-Bog Widow",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/the-peat-bog-widow.png",
            lore = "Tends black heather where lanterns sink without a ripple.",
            stats = CardStats(power = 54, health = 68, fear = 75, speed = 48, occult = 74)
        ),
        HorrorCard(
            id = "the-briar-witch",
            slug = "the-briar-witch",
            name = "The Briar Witch",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/the-briar-witch.png",
            lore = "Threads thorns through fences to snag trespassers at dusk.",
            stats = CardStats(power = 51, health = 62, fear = 73, speed = 55, occult = 81)
        ),
        HorrorCard(
            id = "the-dead-signal-dj",
            slug = "the-dead-signal-dj",
            name = "The Dead-Signal DJ",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-dead-signal-dj.png",
            lore = "Broadcasts numbers and breathing over pirate FM frequencies.",
            stats = CardStats(power = 46, health = 51, fear = 76, speed = 71, occult = 69)
        ),
        HorrorCard(
            id = "the-silver-tongued-ghast",
            slug = "the-silver-tongued-ghast",
            name = "The Silver-Tongued Ghast",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-silver-tongued-ghast.png",
            lore = "Mimics familiar voices through intercoms to unlock bolted doors.",
            stats = CardStats(power = 49, health = 55, fear = 77, speed = 70, occult = 75)
        ),
        HorrorCard(
            id = "glass-eyed-changeling",
            slug = "glass-eyed-changeling",
            name = "Glass-Eyed Changeling",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/glass-eyed-changeling.png",
            lore = "Leaves a twig-and-clay double in the cradle before dawn.",
            stats = CardStats(power = 47, health = 53, fear = 72, speed = 68, occult = 71)
        ),
        HorrorCard(
            id = "black-wool-shepherd",
            slug = "black-wool-shepherd",
            name = "Black-Wool Shepherd",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/black-wool-shepherd.png",
            lore = "Herds stray spirits across moorland with a crook of yew.",
            stats = CardStats(power = 59, health = 67, fear = 69, speed = 59, occult = 63)
        )
    )

    fun getById(id: String, catalog: List<HorrorCard> = allCards): HorrorCard? =
        catalog.firstOrNull { it.id == id || it.slug == id }

    fun getByRarity(rarity: Rarity, catalog: List<HorrorCard> = allCards): List<HorrorCard> =
        catalog.filter { it.rarity == rarity }
}
