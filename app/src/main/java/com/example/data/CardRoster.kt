package com.example.data

import com.example.R
import com.example.model.CardCategory
import com.example.model.CardStats
import com.example.model.HorrorCard
import com.example.model.Rarity

/**
 * Full catalog of 20 Horror Cards with exact Top Trumps stats, rarity tiers, lore, and artwork paths.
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
        )
    )

    fun getById(id: String, catalog: List<HorrorCard> = allCards): HorrorCard? =
        catalog.firstOrNull { it.id == id || it.slug == id }

    fun getByRarity(rarity: Rarity, catalog: List<HorrorCard> = allCards): List<HorrorCard> =
        catalog.filter { it.rarity == rarity }
}
