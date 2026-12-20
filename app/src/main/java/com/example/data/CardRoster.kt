package com.example.data

import com.example.R
import com.example.model.CardCategory
import com.example.model.CardStats
import com.example.model.HorrorCard
import com.example.model.Rarity

/**
 * Authoritative catalog of 130 unique Horror Cards (#1-#130)
 * matching hexdeck_cards_1_130_corrected_upsert.sql / hexdeck_cards_1_130_upsert.sql.
 * Existing slugs (including "nosferatu" for #4) and bundled artwork drawables (#1-#10) are preserved.
 */
object CardRoster {
    const val EXPECTED_CARD_COUNT: Int = 130

    /**
     * Legacy duplicate IDs from the superseded pre-audit roster mapped to their canonical card ID.
     * Used strictly for read-only lookup compatibility and filtering stale remote catalog documents.
     */
    val legacyIdAliases: Map<String, String> = mapOf(
        "count-dracula-26" to "count-dracula",
        "cthulhu-27" to "cthulhu",
        "baba-yaga-28" to "baba-yaga",
        "the-camp-stalker-36" to "the-camp-stalker",
        "the-midnight-caller-37" to "the-midnight-caller",
        "the-banshee-38" to "the-banshee",
        "spring-heeled-jack-39" to "spring-heeled-jack",
        "the-pale-bride-40" to "the-pale-bride",
        "channel-zero-41" to "channel-zero",
        "krampus-77" to "krampus",
        "nosferatu-78" to "nosferatu",
        "golem-of-prague-79" to "golem-of-prague",
        "wendigo-of-the-pines-80" to "wendigo-of-the-pines",
        "the-static-girl-99" to "the-static-girl",
        "the-attic-toy-100" to "the-attic-toy",
        "bogeyman-of-the-marsh-101" to "bogeyman-of-the-marsh",
        "the-hollow-usher-102" to "the-hollow-usher"
    )

    val allCards: List<HorrorCard> = listOf(
        HorrorCard(
            id = "count-dracula",
            slug = "count-dracula",
            cardNumber = 1,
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
            cardNumber = 2,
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
            cardNumber = 3,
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
            cardNumber = 4,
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
            cardNumber = 5,
            name = "The Camp Stalker",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-camp-stalker.png",
            lore = "Silent sentinel of the misty lake, blade heavy with rust.",
            stats = CardStats(power = 89, health = 90, fear = 82, speed = 58, occult = 35),
            artResId = R.drawable.card_camp_stalker
        ),
        HorrorCard(
            id = "the-midnight-caller",
            slug = "the-midnight-caller",
            cardNumber = 6,
            name = "The Midnight Caller",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-midnight-caller.png",
            lore = "A voice on the line asking what your favorite nightmare is.",
            stats = CardStats(power = 68, health = 62, fear = 85, speed = 82, occult = 40),
            artResId = R.drawable.card_midnight_caller
        ),
        HorrorCard(
            id = "the-static-girl",
            slug = "the-static-girl",
            cardNumber = 7,
            name = "The Static Girl",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-static-girl.png",
            lore = "When the screen turns to snow, she steps into the room.",
            stats = CardStats(power = 55, health = 60, fear = 88, speed = 74, occult = 86),
            artResId = R.drawable.card_static_girl
        ),
        HorrorCard(
            id = "the-attic-toy",
            slug = "the-attic-toy",
            cardNumber = 8,
            name = "The Attic Toy",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-attic-toy.png",
            lore = "Stitched with human hair and left smiling behind the rafters.",
            stats = CardStats(power = 48, health = 45, fear = 78, speed = 88, occult = 65),
            artResId = R.drawable.card_attic_toy
        ),
        HorrorCard(
            id = "the-plague-doctor",
            slug = "the-plague-doctor",
            cardNumber = 9,
            name = "The Plague Doctor",
            rarity = Rarity.COMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/the-plague-doctor.png",
            lore = "Behind the leather beak, only dried herbs and silence remain.",
            stats = CardStats(power = 42, health = 55, fear = 64, speed = 48, occult = 52),
            artResId = R.drawable.card_plague_doctor
        ),
        HorrorCard(
            id = "the-bog-stalker",
            slug = "the-bog-stalker",
            cardNumber = 10,
            name = "The Bog Stalker",
            rarity = Rarity.COMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-bog-stalker.png",
            lore = "Something draped in moss rises whenever the lantern dims.",
            stats = CardStats(power = 58, health = 66, fear = 54, speed = 38, occult = 30),
            artResId = R.drawable.card_bog_stalker
        ),
        HorrorCard(
            id = "the-banshee",
            slug = "the-banshee",
            cardNumber = 11,
            name = "The Banshee",
            rarity = Rarity.RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/the-banshee.png",
            lore = "Her keening shatters glass before the lantern even flickers.",
            stats = CardStats(power = 58, health = 62, fear = 88, speed = 79, occult = 82)
        ),
        HorrorCard(
            id = "spring-heeled-jack",
            slug = "spring-heeled-jack",
            cardNumber = 12,
            name = "Spring-Heeled Jack",
            rarity = Rarity.RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/spring-heeled-jack.png",
            lore = "Leaps rooftops in blue flame and vanishes before the whistle blows.",
            stats = CardStats(power = 67, health = 60, fear = 74, speed = 94, occult = 45)
        ),
        HorrorCard(
            id = "the-pale-bride",
            slug = "the-pale-bride",
            cardNumber = 13,
            name = "The Pale Bride",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-pale-bride.png",
            lore = "Still wears veil lace soaked in cellar damp and old vows.",
            stats = CardStats(power = 52, health = 66, fear = 85, speed = 64, occult = 86)
        ),
        HorrorCard(
            id = "bogeyman-of-the-marsh",
            slug = "bogeyman-of-the-marsh",
            cardNumber = 14,
            name = "Bogeyman of the Marsh",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/bogeyman-of-the-marsh.png",
            lore = "Drags roots and river silt wherever boots stray off the boards.",
            stats = CardStats(power = 61, health = 71, fear = 68, speed = 54, occult = 52)
        ),
        HorrorCard(
            id = "channel-zero",
            slug = "channel-zero",
            cardNumber = 15,
            name = "Channel Zero",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/channel-zero.png",
            lore = "Broadcasts after midnight on sets that were never plugged in.",
            stats = CardStats(power = 48, health = 55, fear = 87, speed = 72, occult = 79)
        ),
        HorrorCard(
            id = "golem-of-prague",
            slug = "golem-of-prague",
            cardNumber = 16,
            name = "Golem of Prague",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/golem-of-prague.png",
            lore = "Clay bound by sacred script—slow to turn, impossible to dent.",
            stats = CardStats(power = 91, health = 96, fear = 72, speed = 28, occult = 78)
        ),
        HorrorCard(
            id = "the-hollow-usher",
            slug = "the-hollow-usher",
            cardNumber = 17,
            name = "The Hollow Usher",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-hollow-usher.png",
            lore = "Seats the dead in front rows and keeps the exits latched.",
            stats = CardStats(power = 49, health = 58, fear = 65, speed = 61, occult = 63)
        ),
        HorrorCard(
            id = "wendigo-of-the-pines",
            slug = "wendigo-of-the-pines",
            cardNumber = 18,
            name = "Wendigo of the Pines",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/wendigo-of-the-pines.png",
            lore = "Starving winter hunger given antlers, frost, and tireless stride.",
            stats = CardStats(power = 89, health = 81, fear = 92, speed = 86, occult = 68)
        ),
        HorrorCard(
            id = "nurse-mercy",
            slug = "nurse-mercy",
            cardNumber = 19,
            name = "Nurse Mercy",
            rarity = Rarity.COMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/nurse-mercy.png",
            lore = "Wheels an empty trolley down wards that closed decades ago.",
            stats = CardStats(power = 42, health = 52, fear = 57, speed = 50, occult = 44)
        ),
        HorrorCard(
            id = "baba-yaga",
            slug = "baba-yaga",
            cardNumber = 20,
            name = "Baba Yaga",
            rarity = Rarity.LEGENDARY,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/baba-yaga.png",
            lore = "Bargains in bone and iron from a house that walks on fowl legs.",
            stats = CardStats(power = 84, health = 85, fear = 93, speed = 69, occult = 99)
        ),
        HorrorCard(
            id = "the-dead-drop",
            slug = "the-dead-drop",
            cardNumber = 21,
            name = "The Dead Drop",
            rarity = Rarity.COMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-dead-drop.png",
            lore = "A haunting presence known as The Dead Drop, feared wherever its legend is told.",
            stats = CardStats(power = 38, health = 46, fear = 62, speed = 58, occult = 51)
        ),
        HorrorCard(
            id = "static-caller",
            slug = "static-caller",
            cardNumber = 22,
            name = "Static Caller",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/static-caller.png",
            lore = "Knows which room you are standing in before the tone drops.",
            stats = CardStats(power = 45, health = 52, fear = 76, speed = 74, occult = 66)
        ),
        HorrorCard(
            id = "vicar-of-ash",
            slug = "vicar-of-ash",
            cardNumber = 23,
            name = "Vicar of Ash",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/vicar-of-ash.png",
            lore = "Reads rites backward to keep the choir stalls breathing.",
            stats = CardStats(power = 56, health = 69, fear = 78, speed = 52, occult = 88)
        ),
        HorrorCard(
            id = "red-eye-hitcher",
            slug = "red-eye-hitcher",
            cardNumber = 24,
            name = "Red-Eye Hitcher",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/red-eye-hitcher.png",
            lore = "Flags down taillights on wet A-roads and never reaches the next junction.",
            stats = CardStats(power = 63, health = 60, fear = 72, speed = 77, occult = 44)
        ),
        HorrorCard(
            id = "the-bell-ringer",
            slug = "the-bell-ringer",
            cardNumber = 25,
            name = "The Bell-Ringer",
            rarity = Rarity.COMMON,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/the-bell-ringer.png",
            lore = "A haunting presence known as The Bell-Ringer, feared wherever its legend is told.",
            stats = CardStats(power = 44, health = 55, fear = 60, speed = 48, occult = 59)
        ),
        HorrorCard(
            id = "mirror-twin",
            slug = "mirror-twin",
            cardNumber = 26,
            name = "Mirror Twin",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/mirror-twin.png",
            lore = "Smiles half a second after you look away from the glass.",
            stats = CardStats(power = 54, health = 58, fear = 84, speed = 81, occult = 83)
        ),
        HorrorCard(
            id = "silt-revenant",
            slug = "silt-revenant",
            cardNumber = 27,
            name = "Silt Revenant",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/silt-revenant.png",
            lore = "Rises from peat cuts still clutching iron bog-hooks.",
            stats = CardStats(power = 66, health = 74, fear = 64, speed = 43, occult = 55)
        ),
        HorrorCard(
            id = "night-shift-archivist",
            slug = "night-shift-archivist",
            cardNumber = 28,
            name = "Night-Shift Archivist",
            rarity = Rarity.COMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/night-shift-archivist.png",
            lore = "A haunting presence known as Night-Shift Archivist, feared wherever its legend is told.",
            stats = CardStats(power = 36, health = 49, fear = 59, speed = 53, occult = 61)
        ),
        HorrorCard(
            id = "the-mothman-of-point",
            slug = "the-mothman-of-point",
            cardNumber = 29,
            name = "The Mothman of Point",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/the-mothman-of-point.png",
            lore = "Crimson eyes in the fog—an omen that outruns every siren.",
            stats = CardStats(power = 82, health = 78, fear = 90, speed = 95, occult = 85)
        ),
        HorrorCard(
            id = "lich-of-the-ossuary",
            slug = "lich-of-the-ossuary",
            cardNumber = 30,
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
            cardNumber = 31,
            name = "The Headless Horseman",
            rarity = Rarity.LEGENDARY,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/the-headless-horseman.png",
            lore = "Gallops along moonlit hollows bearing a smoking jack-lantern in place of a head.",
            stats = CardStats(power = 92, health = 86, fear = 91, speed = 88, occult = 76)
        ),
        HorrorCard(
            id = "carmilla-of-karnstein",
            slug = "carmilla-of-karnstein",
            cardNumber = 32,
            name = "Carmilla of Karnstein",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/carmilla-of-karnstein.png",
            lore = "A seductive night-dweller who haunts isolated estates with quiet malice.",
            stats = CardStats(power = 79, health = 82, fear = 86, speed = 84, occult = 89)
        ),
        HorrorCard(
            id = "the-wicker-sentinel",
            slug = "the-wicker-sentinel",
            cardNumber = 33,
            name = "The Wicker Sentinel",
            rarity = Rarity.RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/the-wicker-sentinel.png",
            lore = "An effigy of woven willow that hums with trapped harvest spirits.",
            stats = CardStats(power = 74, health = 84, fear = 71, speed = 36, occult = 80)
        ),
        HorrorCard(
            id = "black-shuck",
            slug = "black-shuck",
            cardNumber = 34,
            name = "Black Shuck",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/black-shuck.png",
            lore = "A massive coal-black hound whose passing foretells sudden death on the coast.",
            stats = CardStats(power = 87, health = 80, fear = 93, speed = 92, occult = 74)
        ),
        HorrorCard(
            id = "the-glassblower-s-apprentice",
            slug = "the-glassblower-s-apprentice",
            cardNumber = 35,
            name = "The Glassblower's Apprentice",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-glassblower-s-apprentice.png",
            lore = "Blows fragile mirrors that trap a sliver of the viewer's reflection.",
            stats = CardStats(power = 47, health = 53, fear = 61, speed = 55, occult = 64)
        ),
        HorrorCard(
            id = "the-mire-hag",
            slug = "the-mire-hag",
            cardNumber = 36,
            name = "The Mire Hag",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/the-mire-hag.png",
            lore = "Brews bog-rot remedies in a rusted cauldron beneath weeping willows.",
            stats = CardStats(power = 58, health = 69, fear = 73, speed = 44, occult = 77)
        ),
        HorrorCard(
            id = "signal-ghost-09",
            slug = "signal-ghost-09",
            cardNumber = 37,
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
            cardNumber = 38,
            name = "The Clockwork Undertaker",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-clockwork-undertaker.png",
            lore = "Measures graves with brass calipers and winds down after midnight.",
            stats = CardStats(power = 72, health = 76, fear = 68, speed = 52, occult = 65)
        ),
        HorrorCard(
            id = "lamia-of-the-ruins",
            slug = "lamia-of-the-ruins",
            cardNumber = 39,
            name = "Lamia of the Ruins",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/lamia-of-the-ruins.png",
            lore = "Coils through collapsed temples mimicking a traveler's lost kin.",
            stats = CardStats(power = 83, health = 79, fear = 88, speed = 81, occult = 87)
        ),
        HorrorCard(
            id = "the-salt-lick-wendigo",
            slug = "the-salt-lick-wendigo",
            cardNumber = 40,
            name = "The Salt-Lick Wendigo",
            rarity = Rarity.RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/the-salt-lick-wendigo.png",
            lore = "Follows snowshoe tracks for days waiting for a single misstep.",
            stats = CardStats(power = 80, health = 75, fear = 84, speed = 83, occult = 61)
        ),
        HorrorCard(
            id = "basement-tape-4",
            slug = "basement-tape-4",
            cardNumber = 41,
            name = "Basement Tape #4",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/basement-tape-4.png",
            lore = "Shows a hallway door opening on its own every time the battery hits twelve percent.",
            stats = CardStats(power = 43, health = 51, fear = 79, speed = 60, occult = 70)
        ),
        HorrorCard(
            id = "the-tin-type-phantom",
            slug = "the-tin-type-phantom",
            cardNumber = 42,
            name = "The Tin-Type Phantom",
            rarity = Rarity.COMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-tin-type-phantom.png",
            lore = "A haunting presence known as The Tin-Type Phantom, feared wherever its legend is told.",
            stats = CardStats(power = 35, health = 44, fear = 63, speed = 49, occult = 58)
        ),
        HorrorCard(
            id = "dullahan-s-squire",
            slug = "dullahan-s-squire",
            cardNumber = 43,
            name = "Dullahan's Squire",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/dullahan-s-squire.png",
            lore = "Carries a spare bridle and lantern behind the main procession.",
            stats = CardStats(power = 62, health = 67, fear = 70, speed = 73, occult = 56)
        ),
        HorrorCard(
            id = "the-moth-eaten-cantor",
            slug = "the-moth-eaten-cantor",
            cardNumber = 44,
            name = "The Moth-Eaten Cantor",
            rarity = Rarity.COMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-moth-eaten-cantor.png",
            lore = "A haunting presence known as The Moth-Eaten Cantor, feared wherever its legend is told.",
            stats = CardStats(power = 39, health = 48, fear = 58, speed = 42, occult = 67)
        ),
        HorrorCard(
            id = "kelpie-of-loch-dubh",
            slug = "kelpie-of-loch-dubh",
            cardNumber = 45,
            name = "Kelpie of Loch Dubh",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/kelpie-of-loch-dubh.png",
            lore = "Lures riders onto slick peat banks before dragging them beneath black water.",
            stats = CardStats(power = 86, health = 85, fear = 82, speed = 89, occult = 75)
        ),
        HorrorCard(
            id = "the-waxen-duchess",
            slug = "the-waxen-duchess",
            cardNumber = 46,
            name = "The Waxen Duchess",
            rarity = Rarity.RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/the-waxen-duchess.png",
            lore = "Preserves her court in candlelit galleries where nothing decays.",
            stats = CardStats(power = 55, health = 73, fear = 77, speed = 47, occult = 81)
        ),
        HorrorCard(
            id = "static-on-channel-3",
            slug = "static-on-channel-3",
            cardNumber = 47,
            name = "Static on Channel 3",
            rarity = Rarity.COMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/static-on-channel-3.png",
            lore = "A haunting presence known as Static on Channel 3, feared wherever its legend is told.",
            stats = CardStats(power = 34, health = 45, fear = 66, speed = 54, occult = 62)
        ),
        HorrorCard(
            id = "the-iron-maiden-s-bride",
            slug = "the-iron-maiden-s-bride",
            cardNumber = 48,
            name = "The Iron Maiden's Bride",
            rarity = Rarity.RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/the-iron-maiden-s-bride.png",
            lore = "A relic of spiked steel that closes on anyone who whispers a confession.",
            stats = CardStats(power = 76, health = 88, fear = 80, speed = 32, occult = 63)
        ),
        HorrorCard(
            id = "redcap-of-the-keep",
            slug = "redcap-of-the-keep",
            cardNumber = 49,
            name = "Redcap of the Keep",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/redcap-of-the-keep.png",
            lore = "Dyes its cap fresh crimson in the ruins of border towers.",
            stats = CardStats(power = 69, health = 64, fear = 75, speed = 66, occult = 59)
        ),
        HorrorCard(
            id = "the-night-train-conductor",
            slug = "the-night-train-conductor",
            cardNumber = 50,
            name = "The Night-Train Conductor",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-night-train-conductor.png",
            lore = "Punches tickets for passengers who never boarded at the station.",
            stats = CardStats(power = 70, health = 74, fear = 72, speed = 85, occult = 57)
        ),
        HorrorCard(
            id = "yurei-of-the-well",
            slug = "yurei-of-the-well",
            cardNumber = 51,
            name = "Yurei of the Well",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/yurei-of-the-well.png",
            lore = "Rises with dripping hair and a counting song that never reaches ten.",
            stats = CardStats(power = 64, health = 71, fear = 94, speed = 68, occult = 92)
        ),
        HorrorCard(
            id = "the-taxidermist-s-owl",
            slug = "the-taxidermist-s-owl",
            cardNumber = 52,
            name = "The Taxidermist's Owl",
            rarity = Rarity.COMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-taxidermist-s-owl.png",
            lore = "A haunting presence known as The Taxidermist's Owl, feared wherever its legend is told.",
            stats = CardStats(power = 37, health = 47, fear = 56, speed = 61, occult = 53)
        ),
        HorrorCard(
            id = "skinwalker-of-the-mesa",
            slug = "skinwalker-of-the-mesa",
            cardNumber = 53,
            name = "Skinwalker of the Mesa",
            rarity = Rarity.LEGENDARY,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/skinwalker-of-the-mesa.png",
            lore = "Mimics distant voices to draw lone wanderers off the ridge road.",
            stats = CardStats(power = 90, health = 84, fear = 95, speed = 91, occult = 88)
        ),
        HorrorCard(
            id = "the-choir-of-ash",
            slug = "the-choir-of-ash",
            cardNumber = 54,
            name = "The Choir of Ash",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-choir-of-ash.png",
            lore = "Harmonizes in dry whispers inside sealed furnace rooms.",
            stats = CardStats(power = 46, health = 56, fear = 74, speed = 50, occult = 78)
        ),
        HorrorCard(
            id = "boggart-of-the-pantry",
            slug = "boggart-of-the-pantry",
            cardNumber = 55,
            name = "Boggart of the Pantry",
            rarity = Rarity.COMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/boggart-of-the-pantry.png",
            lore = "A haunting presence known as Boggart of the Pantry, feared wherever its legend is told.",
            stats = CardStats(power = 33, health = 46, fear = 54, speed = 67, occult = 48)
        ),
        HorrorCard(
            id = "the-lantern-bearer-of-fen",
            slug = "the-lantern-bearer-of-fen",
            cardNumber = 56,
            name = "The Lantern-Bearer of Fen",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/the-lantern-bearer-of-fen.png",
            lore = "Swings a green rushlight to lure carts into sinking reedbeds.",
            stats = CardStats(power = 50, health = 59, fear = 69, speed = 62, occult = 72)
        ),
        HorrorCard(
            id = "vhs-wedding-ghost",
            slug = "vhs-wedding-ghost",
            cardNumber = 57,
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
            cardNumber = 58,
            name = "The Pale Surgeon",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-pale-surgeon.png",
            lore = "Sews porcelain joints onto patients who refuse to stay dead.",
            stats = CardStats(power = 61, health = 68, fear = 78, speed = 63, occult = 71)
        ),
        HorrorCard(
            id = "draugr-of-the-barrow",
            slug = "draugr-of-the-barrow",
            cardNumber = 59,
            name = "Draugr of the Barrow",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/draugr-of-the-barrow.png",
            lore = "Guards burial gold beneath frozen turf with unyielding strength.",
            stats = CardStats(power = 88, health = 92, fear = 79, speed = 45, occult = 73)
        ),
        HorrorCard(
            id = "the-bell-witch-s-echo",
            slug = "the-bell-witch-s-echo",
            cardNumber = 60,
            name = "The Bell-Witch's Echo",
            rarity = Rarity.RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/the-bell-witch-s-echo.png",
            lore = "Mocks preachers from inside plaster walls and knocks on bedposts.",
            stats = CardStats(power = 53, health = 61, fear = 86, speed = 65, occult = 87)
        ),
        HorrorCard(
            id = "dry-rot-revenant",
            slug = "dry-rot-revenant",
            cardNumber = 61,
            name = "Dry-Rot Revenant",
            rarity = Rarity.COMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/dry-rot-revenant.png",
            lore = "A haunting presence known as Dry-Rot Revenant, feared wherever its legend is told.",
            stats = CardStats(power = 45, health = 58, fear = 60, speed = 38, occult = 52)
        ),
        HorrorCard(
            id = "the-astral-ferryman",
            slug = "the-astral-ferryman",
            cardNumber = 62,
            name = "The Astral Ferryman",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/the-astral-ferryman.png",
            lore = "Demands a copper coin from the tongue before crossing the ash river.",
            stats = CardStats(power = 77, health = 81, fear = 84, speed = 72, occult = 94)
        ),
        HorrorCard(
            id = "pooka-of-the-orchard",
            slug = "pooka-of-the-orchard",
            cardNumber = 63,
            name = "Pooka of the Orchard",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/pooka-of-the-orchard.png",
            lore = "Shifts between ragged hare and crooked pony to spook harvest crews.",
            stats = CardStats(power = 57, health = 60, fear = 67, speed = 82, occult = 66)
        ),
        HorrorCard(
            id = "the-dead-pixel-stalker",
            slug = "the-dead-pixel-stalker",
            cardNumber = 64,
            name = "The Dead-Pixel Stalker",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-dead-pixel-stalker.png",
            lore = "Crawls across cracked phone screens whenever notifications chime.",
            stats = CardStats(power = 52, health = 50, fear = 82, speed = 88, occult = 74)
        ),
        HorrorCard(
            id = "grimalkin-of-the-crypt",
            slug = "grimalkin-of-the-crypt",
            cardNumber = 65,
            name = "Grimalkin of the Crypt",
            rarity = Rarity.COMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/grimalkin-of-the-crypt.png",
            lore = "A haunting presence known as Grimalkin of the Crypt, feared wherever its legend is told.",
            stats = CardStats(power = 40, health = 49, fear = 62, speed = 76, occult = 68)
        ),
        HorrorCard(
            id = "the-cinder-golem",
            slug = "the-cinder-golem",
            cardNumber = 66,
            name = "The Cinder Golem",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-cinder-golem.png",
            lore = "Forged from slag and embers in a foundry that burned for a week.",
            stats = CardStats(power = 84, health = 83, fear = 70, speed = 34, occult = 69)
        ),
        HorrorCard(
            id = "selkie-s-lament",
            slug = "selkie-s-lament",
            cardNumber = 67,
            name = "Selkie's Lament",
            rarity = Rarity.RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/selkie-s-lament.png",
            lore = "Hunts the shoreline for the sealskin coat that binds her to the tide.",
            stats = CardStats(power = 56, health = 65, fear = 79, speed = 74, occult = 80)
        ),
        HorrorCard(
            id = "the-tape-loop-apostle",
            slug = "the-tape-loop-apostle",
            cardNumber = 68,
            name = "The Tape-Loop Apostle",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-tape-loop-apostle.png",
            lore = "Repeats the same warning sermon until the magnetic ribbon snaps.",
            stats = CardStats(power = 42, health = 52, fear = 75, speed = 57, occult = 73)
        ),
        HorrorCard(
            id = "manticore-of-the-tapestry",
            slug = "manticore-of-the-tapestry",
            cardNumber = 69,
            name = "Manticore of the Tapestry",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/manticore-of-the-tapestry.png",
            lore = "Steps out of faded medieval weaving with barbs poised to strike.",
            stats = CardStats(power = 91, health = 83, fear = 85, speed = 80, occult = 67)
        ),
        HorrorCard(
            id = "the-chalk-circle-shade",
            slug = "the-chalk-circle-shade",
            cardNumber = 70,
            name = "The Chalk-Circle Shade",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-chalk-circle-shade.png",
            lore = "Lingers just outside warded thresholds waiting for a single mistake.",
            stats = CardStats(power = 44, health = 55, fear = 77, speed = 53, occult = 84)
        ),
        HorrorCard(
            id = "will-o-the-wisp-swarm",
            slug = "will-o-the-wisp-swarm",
            cardNumber = 71,
            name = "Will-o'-the-Wisp Swarm",
            rarity = Rarity.COMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/will-o-the-wisp-swarm.png",
            lore = "A haunting presence known as Will-o'-the-Wisp Swarm, feared wherever its legend is told.",
            stats = CardStats(power = 31, health = 42, fear = 68, speed = 90, occult = 71)
        ),
        HorrorCard(
            id = "the-bone-fiddler",
            slug = "the-bone-fiddler",
            cardNumber = 72,
            name = "The Bone-Fiddler",
            rarity = Rarity.RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/the-bone-fiddler.png",
            lore = "Plays reels that force corpses to dance until their joints snap.",
            stats = CardStats(power = 59, health = 62, fear = 81, speed = 70, occult = 83)
        ),
        HorrorCard(
            id = "subway-ghost-line-7",
            slug = "subway-ghost-line-7",
            cardNumber = 73,
            name = "Subway Ghost Line 7",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/subway-ghost-line-7.png",
            lore = "Stops at bricked-up platforms with fogged windows and no driver.",
            stats = CardStats(power = 48, health = 57, fear = 73, speed = 79, occult = 60)
        ),
        HorrorCard(
            id = "the-alchemist-s-homunculus",
            slug = "the-alchemist-s-homunculus",
            cardNumber = 74,
            name = "The Alchemist's Homunculus",
            rarity = Rarity.RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/the-alchemist-s-homunculus.png",
            lore = "A glass-bound vessel of mercury and spite born in a cellar kiln.",
            stats = CardStats(power = 65, health = 63, fear = 66, speed = 69, occult = 85)
        ),
        HorrorCard(
            id = "nuckelavee-s-shadow",
            slug = "nuckelavee-s-shadow",
            cardNumber = 75,
            name = "Nuckelavee's Shadow",
            rarity = Rarity.LEGENDARY,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/nuckelavee-s-shadow.png",
            lore = "A skinless sea-rider whose breath scorches crops and poisons wells.",
            stats = CardStats(power = 94, health = 88, fear = 92, speed = 87, occult = 79)
        ),
        HorrorCard(
            id = "the-polaroid-mimic",
            slug = "the-polaroid-mimic",
            cardNumber = 76,
            name = "The Polaroid Mimic",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-polaroid-mimic.png",
            lore = "Develops an extra figure standing behind you in every snapshot.",
            stats = CardStats(power = 41, health = 50, fear = 74, speed = 56, occult = 69)
        ),
        HorrorCard(
            id = "siren-of-the-lockgate",
            slug = "siren-of-the-lockgate",
            cardNumber = 77,
            name = "Siren of the Lockgate",
            rarity = Rarity.RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/siren-of-the-lockgate.png",
            lore = "Sings shipwrights into cold canal basins during autumn fog.",
            stats = CardStats(power = 55, health = 64, fear = 84, speed = 66, occult = 82)
        ),
        HorrorCard(
            id = "the-lead-lined-nun",
            slug = "the-lead-lined-nun",
            cardNumber = 78,
            name = "The Lead-Lined Nun",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-lead-lined-nun.png",
            lore = "Wears heavy sanctuary plates to keep something sealed inside.",
            stats = CardStats(power = 47, health = 66, fear = 67, speed = 46, occult = 76)
        ),
        HorrorCard(
            id = "kitsune-of-nine-coals",
            slug = "kitsune-of-nine-coals",
            cardNumber = 79,
            name = "Kitsune of Nine Coals",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/kitsune-of-nine-coals.png",
            lore = "Weaves foxfire illusions that turn safe roads into bottomless ravines.",
            stats = CardStats(power = 81, health = 76, fear = 87, speed = 93, occult = 93)
        ),
        HorrorCard(
            id = "the-mortuary-bellhop",
            slug = "the-mortuary-bellhop",
            cardNumber = 80,
            name = "The Mortuary Bellhop",
            rarity = Rarity.COMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-mortuary-bellhop.png",
            lore = "A haunting presence known as The Mortuary Bellhop, feared wherever its legend is told.",
            stats = CardStats(power = 38, health = 53, fear = 59, speed = 51, occult = 50)
        ),
        HorrorCard(
            id = "gorgon-s-heir",
            slug = "gorgon-s-heir",
            cardNumber = 81,
            name = "Gorgon's Heir",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/gorgon-s-heir.png",
            lore = "Turns reckless challengers to brittle stone with a single glance.",
            stats = CardStats(power = 85, health = 84, fear = 91, speed = 71, occult = 86)
        ),
        HorrorCard(
            id = "the-copper-wire-banshee",
            slug = "the-copper-wire-banshee",
            cardNumber = 82,
            name = "The Copper-Wire Banshee",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-copper-wire-banshee.png",
            lore = "Screams through overhead power lines before transformers blow.",
            stats = CardStats(power = 50, health = 56, fear = 86, speed = 83, occult = 77)
        ),
        HorrorCard(
            id = "bog-iron-stalker",
            slug = "bog-iron-stalker",
            cardNumber = 83,
            name = "Bog-Iron Stalker",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/bog-iron-stalker.png",
            lore = "Ambushes peat cutters with rusted scythes forged from swamp ore.",
            stats = CardStats(power = 67, health = 75, fear = 65, speed = 41, occult = 54)
        ),
        HorrorCard(
            id = "the-sleep-paralysis-hag",
            slug = "the-sleep-paralysis-hag",
            cardNumber = 84,
            name = "The Sleep-Paralysis Hag",
            rarity = Rarity.RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/the-sleep-paralysis-hag.png",
            lore = "Pins chests beneath heavy blankets while shadows gather in corners.",
            stats = CardStats(power = 46, health = 59, fear = 93, speed = 58, occult = 89)
        ),
        HorrorCard(
            id = "found-drive-404",
            slug = "found-drive-404",
            cardNumber = 85,
            name = "Found-Drive 404",
            rarity = Rarity.COMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/found-drive-404.png",
            lore = "A haunting presence known as Found-Drive 404, feared wherever its legend is told.",
            stats = CardStats(power = 36, health = 46, fear = 64, speed = 62, occult = 65)
        ),
        HorrorCard(
            id = "the-candle-snuffer",
            slug = "the-candle-snuffer",
            cardNumber = 86,
            name = "The Candle-Snuffer",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-candle-snuffer.png",
            lore = "Extinguishes every flame in a house before claiming the last breath.",
            stats = CardStats(power = 43, health = 54, fear = 71, speed = 55, occult = 72)
        ),
        HorrorCard(
            id = "leshy-of-the-timberline",
            slug = "leshy-of-the-timberline",
            cardNumber = 87,
            name = "Leshy of the Timberline",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/leshy-of-the-timberline.png",
            lore = "Warps forest trails and shifts its height to match the tallest pines.",
            stats = CardStats(power = 83, health = 87, fear = 80, speed = 75, occult = 88)
        ),
        HorrorCard(
            id = "the-porcelain-dollmaker",
            slug = "the-porcelain-dollmaker",
            cardNumber = 88,
            name = "The Porcelain Dollmaker",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-porcelain-dollmaker.png",
            lore = "Carves replacement faces from teeth and glaze for silent collectors.",
            stats = CardStats(power = 54, health = 62, fear = 78, speed = 52, occult = 82)
        ),
        HorrorCard(
            id = "rime-wraith-of-the-pass",
            slug = "rime-wraith-of-the-pass",
            cardNumber = 89,
            name = "Rime-Wraith of the Pass",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/rime-wraith-of-the-pass.png",
            lore = "Freezes breath on lantern glass before the blizzard even arrives.",
            stats = CardStats(power = 60, health = 65, fear = 76, speed = 68, occult = 64)
        ),
        HorrorCard(
            id = "the-blood-moon-executioner",
            slug = "the-blood-moon-executioner",
            cardNumber = 90,
            name = "The Blood-Moon Executioner",
            rarity = Rarity.LEGENDARY,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-blood-moon-executioner.png",
            lore = "Steps from eclipse shadow with a notched axe that never misses.",
            stats = CardStats(power = 95, health = 90, fear = 90, speed = 74, occult = 72)
        ),
        HorrorCard(
            id = "echoes-in-the-cistern",
            slug = "echoes-in-the-cistern",
            cardNumber = 91,
            name = "Echoes in the Cistern",
            rarity = Rarity.COMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/echoes-in-the-cistern.png",
            lore = "A haunting presence known as Echoes in the Cistern, feared wherever its legend is told.",
            stats = CardStats(power = 32, health = 48, fear = 61, speed = 44, occult = 63)
        ),
        HorrorCard(
            id = "the-velvet-hangman",
            slug = "the-velvet-hangman",
            cardNumber = 92,
            name = "The Velvet Hangman",
            rarity = Rarity.RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/the-velvet-hangman.png",
            lore = "Leaves silken nooses on rafters of houses built on gallows ground.",
            stats = CardStats(power = 71, health = 70, fear = 82, speed = 60, occult = 68)
        ),
        HorrorCard(
            id = "nixie-of-the-weir",
            slug = "nixie-of-the-weir",
            cardNumber = 93,
            name = "Nixie of the Weir",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/nixie-of-the-weir.png",
            lore = "Plays drowned flutes beside sluice gates to drag swimmers down.",
            stats = CardStats(power = 52, health = 61, fear = 72, speed = 73, occult = 70)
        ),
        HorrorCard(
            id = "the-static-projectionist",
            slug = "the-static-projectionist",
            cardNumber = 94,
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
            cardNumber = 95,
            name = "Ashen Harpy",
            rarity = Rarity.RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/ashen-harpy.png",
            lore = "Nests in belfries and dives with iron-tipped pinions.",
            stats = CardStats(power = 73, health = 67, fear = 77, speed = 86, occult = 62)
        ),
        HorrorCard(
            id = "the-grave-robber-s-debt",
            slug = "the-grave-robber-s-debt",
            cardNumber = 96,
            name = "The Grave-Robber's Debt",
            rarity = Rarity.COMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-grave-robber-s-debt.png",
            lore = "A haunting presence known as The Grave-Robber's Debt, feared wherever its legend is told.",
            stats = CardStats(power = 41, health = 51, fear = 57, speed = 54, occult = 49)
        ),
        HorrorCard(
            id = "tengu-of-the-cedar-ridge",
            slug = "tengu-of-the-cedar-ridge",
            cardNumber = 97,
            name = "Tengu of the Cedar Ridge",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/tengu-of-the-cedar-ridge.png",
            lore = "Commands mountain winds and tests duelists with merciless blades.",
            stats = CardStats(power = 86, health = 78, fear = 81, speed = 94, occult = 84)
        ),
        HorrorCard(
            id = "the-moth-lantern-cultist",
            slug = "the-moth-lantern-cultist",
            cardNumber = 98,
            name = "The Moth-Lantern Cultist",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-moth-lantern-cultist.png",
            lore = "Feeds rare moths on wax tapers to read futures in their wings.",
            stats = CardStats(power = 45, health = 54, fear = 70, speed = 56, occult = 79)
        ),
        HorrorCard(
            id = "abyssal-leviathan-spawn",
            slug = "abyssal-leviathan-spawn",
            cardNumber = 99,
            name = "Abyssal Leviathan Spawn",
            rarity = Rarity.LEGENDARY,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/abyssal-leviathan-spawn.png",
            lore = "A young trench titan whose wake fractures hulls miles away.",
            stats = CardStats(power = 96, health = 95, fear = 94, speed = 63, occult = 90)
        ),
        HorrorCard(
            id = "the-curtain-call-phantom",
            slug = "the-curtain-call-phantom",
            cardNumber = 100,
            name = "The Curtain-Call Phantom",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-curtain-call-phantom.png",
            lore = "Takes a final bow in dark theaters after the ushers lock up.",
            stats = CardStats(power = 57, health = 60, fear = 83, speed = 72, occult = 76)
        ),
        HorrorCard(
            id = "cairn-keeper-s-shade",
            slug = "cairn-keeper-s-shade",
            cardNumber = 101,
            name = "Cairn-Keeper's Shade",
            rarity = Rarity.COMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/cairn-keeper-s-shade.png",
            lore = "A haunting presence known as Cairn-Keeper's Shade, feared wherever its legend is told.",
            stats = CardStats(power = 39, health = 57, fear = 60, speed = 47, occult = 66)
        ),
        HorrorCard(
            id = "the-rust-lung-automaton",
            slug = "the-rust-lung-automaton",
            cardNumber = 102,
            name = "The Rust-Lung Automaton",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-rust-lung-automaton.png",
            lore = "Wheezes coal smoke through riveted ribs and never tires.",
            stats = CardStats(power = 64, health = 72, fear = 63, speed = 39, occult = 51)
        ),
        HorrorCard(
            id = "valkyrie-of-the-ashfield",
            slug = "valkyrie-of-the-ashfield",
            cardNumber = 103,
            name = "Valkyrie of the Ashfield",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/valkyrie-of-the-ashfield.png",
            lore = "Chooses the fallen on battle-scarred moors under blood-red clouds.",
            stats = CardStats(power = 90, health = 86, fear = 82, speed = 88, occult = 78)
        ),
        HorrorCard(
            id = "the-whispering-wardrobe",
            slug = "the-whispering-wardrobe",
            cardNumber = 104,
            name = "The Whispering Wardrobe",
            rarity = Rarity.COMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-whispering-wardrobe.png",
            lore = "A haunting presence known as The Whispering Wardrobe, feared wherever its legend is told.",
            stats = CardStats(power = 35, health = 50, fear = 65, speed = 45, occult = 67)
        ),
        HorrorCard(
            id = "banshee-of-the-sluice",
            slug = "banshee-of-the-sluice",
            cardNumber = 105,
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
            cardNumber = 106,
            name = "The Clock-Tower Ghoul",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-clock-tower-ghoul.png",
            lore = "Climbs scaffolding at 3 a.m. to count out thirteen chimes.",
            stats = CardStats(power = 75, health = 77, fear = 74, speed = 58, occult = 61)
        ),
        HorrorCard(
            id = "doppelganger-of-room-12",
            slug = "doppelganger-of-room-12",
            cardNumber = 107,
            name = "Doppelganger of Room 12",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/doppelganger-of-room-12.png",
            lore = "Opens the door wearing your exact coat and keys a minute early.",
            stats = CardStats(power = 78, health = 75, fear = 92, speed = 82, occult = 86)
        ),
        HorrorCard(
            id = "the-peat-bog-widow",
            slug = "the-peat-bog-widow",
            cardNumber = 108,
            name = "The Peat-Bog Widow",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/the-peat-bog-widow.png",
            lore = "Tends black heather where lanterns sink without a ripple.",
            stats = CardStats(power = 54, health = 68, fear = 75, speed = 48, occult = 74)
        ),
        HorrorCard(
            id = "night-camera-19",
            slug = "night-camera-19",
            cardNumber = 109,
            name = "Night-Camera #19",
            rarity = Rarity.COMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/night-camera-19.png",
            lore = "Captures pale hands pressing against outside glass in empty wards.",
            stats = CardStats(power = 37, health = 45, fear = 69, speed = 60, occult = 64)
        ),
        HorrorCard(
            id = "the-iron-jawed-hound",
            slug = "the-iron-jawed-hound",
            cardNumber = 110,
            name = "The Iron-Jawed Hound",
            rarity = Rarity.RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/the-iron-jawed-hound.png",
            lore = "Tracks scent across running water with jaws that never unclench.",
            stats = CardStats(power = 82, health = 76, fear = 78, speed = 80, occult = 55)
        ),
        HorrorCard(
            id = "baron-samedi-s-broker",
            slug = "baron-samedi-s-broker",
            cardNumber = 111,
            name = "Baron Samedi's Broker",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/baron-samedi-s-broker.png",
            lore = "Trades favors in top hats and grave-dust at crossroads shrines.",
            stats = CardStats(power = 80, health = 82, fear = 88, speed = 76, occult = 95)
        ),
        HorrorCard(
            id = "the-salt-crowned-banshee",
            slug = "the-salt-crowned-banshee",
            cardNumber = 112,
            name = "The Salt-Crowned Banshee",
            rarity = Rarity.RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/the-salt-crowned-banshee.png",
            lore = "Weeps brine across coastal cliffs before gale warnings sound.",
            stats = CardStats(power = 56, health = 63, fear = 87, speed = 74, occult = 83)
        ),
        HorrorCard(
            id = "chalk-dust-poltergeist",
            slug = "chalk-dust-poltergeist",
            cardNumber = 113,
            name = "Chalk-Dust Poltergeist",
            rarity = Rarity.COMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/chalk-dust-poltergeist.png",
            lore = "Spells names across school blackboards after the caretaker leaves.",
            stats = CardStats(power = 34, health = 47, fear = 62, speed = 64, occult = 60)
        ),
        HorrorCard(
            id = "the-briar-witch",
            slug = "the-briar-witch",
            cardNumber = 114,
            name = "The Briar Witch",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/the-briar-witch.png",
            lore = "Threads thorns through fences to snag trespassers at dusk.",
            stats = CardStats(power = 51, health = 62, fear = 73, speed = 55, occult = 81)
        ),
        HorrorCard(
            id = "obsidian-gargoyle",
            slug = "obsidian-gargoyle",
            cardNumber = 115,
            name = "Obsidian Gargoyle",
            rarity = Rarity.RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/obsidian-gargoyle.png",
            lore = "Perches over cathedral gutters waiting for lightning to wake it.",
            stats = CardStats(power = 78, health = 87, fear = 72, speed = 40, occult = 68)
        ),
        HorrorCard(
            id = "the-dead-signal-dj",
            slug = "the-dead-signal-dj",
            cardNumber = 116,
            name = "The Dead-Signal DJ",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-dead-signal-dj.png",
            lore = "Broadcasts numbers and breathing over pirate FM frequencies.",
            stats = CardStats(power = 46, health = 51, fear = 76, speed = 71, occult = 69)
        ),
        HorrorCard(
            id = "cinder-eyed-stag",
            slug = "cinder-eyed-stag",
            cardNumber = 117,
            name = "Cinder-Eyed Stag",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/cinder-eyed-stag.png",
            lore = "Charges through bracken with glowing antlers that leave scorched turf.",
            stats = CardStats(power = 87, health = 84, fear = 83, speed = 91, occult = 73)
        ),
        HorrorCard(
            id = "the-pale-notary",
            slug = "the-pale-notary",
            cardNumber = 118,
            name = "The Pale Notary",
            rarity = Rarity.COMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-pale-notary.png",
            lore = "Stamps deeds for houses that have stood empty for a century.",
            stats = CardStats(power = 38, health = 52, fear = 61, speed = 46, occult = 62)
        ),
        HorrorCard(
            id = "lament-of-the-catacombs",
            slug = "lament-of-the-catacombs",
            cardNumber = 119,
            name = "Lament of the Catacombs",
            rarity = Rarity.RARE,
            category = CardCategory.PUBLIC_DOMAIN,
            imageUrl = "/cards/lament-of-the-catacombs.png",
            lore = "Echoes in Latin whenever torches burn low beneath the nave.",
            stats = CardStats(power = 58, health = 66, fear = 85, speed = 61, occult = 88)
        ),
        HorrorCard(
            id = "the-hollow-scarecrow",
            slug = "the-hollow-scarecrow",
            cardNumber = 120,
            name = "The Hollow Scarecrow",
            rarity = Rarity.COMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/the-hollow-scarecrow.png",
            lore = "Turns its burlap head toward the farmhouse every time thunder rolls.",
            stats = CardStats(power = 42, health = 56, fear = 66, speed = 43, occult = 57)
        ),
        HorrorCard(
            id = "wraith-of-the-foundry",
            slug = "wraith-of-the-foundry",
            cardNumber = 121,
            name = "Wraith of the Foundry",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/wraith-of-the-foundry.png",
            lore = "Walks molten catwalks leaving bootprints of cooling slag.",
            stats = CardStats(power = 68, health = 71, fear = 80, speed = 66, occult = 67)
        ),
        HorrorCard(
            id = "the-silver-tongued-ghast",
            slug = "the-silver-tongued-ghast",
            cardNumber = 122,
            name = "The Silver-Tongued Ghast",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-silver-tongued-ghast.png",
            lore = "Mimics familiar voices through intercoms to unlock bolted doors.",
            stats = CardStats(power = 49, health = 55, fear = 77, speed = 70, occult = 75)
        ),
        HorrorCard(
            id = "marrow-king-of-the-crypt",
            slug = "marrow-king-of-the-crypt",
            cardNumber = 123,
            name = "Marrow-King of the Crypt",
            rarity = Rarity.LEGENDARY,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/marrow-king-of-the-crypt.png",
            lore = "Sits enthroned on stacked reliquaries commanding every lesser shade.",
            stats = CardStats(power = 93, health = 94, fear = 91, speed = 57, occult = 92)
        ),
        HorrorCard(
            id = "the-fog-horn-leviathan",
            slug = "the-fog-horn-leviathan",
            cardNumber = 124,
            name = "The Fog-Horn Leviathan",
            rarity = Rarity.ULTRA_RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-fog-horn-leviathan.png",
            lore = "Answers ships' horns from beneath harbor breakwaters.",
            stats = CardStats(power = 92, health = 93, fear = 89, speed = 52, occult = 81)
        ),
        HorrorCard(
            id = "glass-eyed-changeling",
            slug = "glass-eyed-changeling",
            cardNumber = 125,
            name = "Glass-Eyed Changeling",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/glass-eyed-changeling.png",
            lore = "Leaves a twig-and-clay double in the cradle before dawn.",
            stats = CardStats(power = 47, health = 53, fear = 72, speed = 68, occult = 71)
        ),
        HorrorCard(
            id = "the-midnight-bellhop-shade",
            slug = "the-midnight-bellhop-shade",
            cardNumber = 126,
            name = "The Midnight Bellhop Shade",
            rarity = Rarity.COMMON,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-midnight-bellhop-shade.png",
            lore = "Checks guests into corridor wings that don't appear on blueprints.",
            stats = CardStats(power = 36, health = 48, fear = 60, speed = 53, occult = 53)
        ),
        HorrorCard(
            id = "sunken-reliquary-warden",
            slug = "sunken-reliquary-warden",
            cardNumber = 127,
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
            cardNumber = 128,
            name = "The Static Choir",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-static-choir.png",
            lore = "Sings in overlapping radio frequencies that rattle fillings.",
            stats = CardStats(power = 52, health = 58, fear = 86, speed = 75, occult = 85)
        ),
        HorrorCard(
            id = "black-wool-shepherd",
            slug = "black-wool-shepherd",
            cardNumber = 129,
            name = "Black-Wool Shepherd",
            rarity = Rarity.UNCOMMON,
            category = CardCategory.FOLKLORE,
            imageUrl = "/cards/black-wool-shepherd.png",
            lore = "Herds stray spirits across moorland with a crook of yew.",
            stats = CardStats(power = 59, health = 67, fear = 69, speed = 59, occult = 63)
        ),
        HorrorCard(
            id = "the-cursed-cartographer",
            slug = "the-cursed-cartographer",
            cardNumber = 130,
            name = "The Cursed Cartographer",
            rarity = Rarity.RARE,
            category = CardCategory.ORIGINAL,
            imageUrl = "/cards/the-cursed-cartographer.png",
            lore = "Draws roads on vellum that appear on GPS the next morning.",
            stats = CardStats(power = 50, health = 59, fear = 79, speed = 63, occult = 84)
        )
    )

    fun resolveCanonicalId(id: String): String = legacyIdAliases[id] ?: id

    fun getById(id: String, catalog: List<HorrorCard> = allCards): HorrorCard? {
        catalog.firstOrNull { it.id == id || it.slug == id }?.let { return it }
        val canonical = legacyIdAliases[id] ?: return null
        return catalog.firstOrNull { it.id == canonical || it.slug == canonical }
    }

    fun getByNumber(cardNumber: Int, catalog: List<HorrorCard> = allCards): HorrorCard? =
        catalog.firstOrNull { it.cardNumber == cardNumber }

    fun getByRarity(rarity: Rarity, catalog: List<HorrorCard> = allCards): List<HorrorCard> =
        catalog.filter { it.rarity == rarity }
}
