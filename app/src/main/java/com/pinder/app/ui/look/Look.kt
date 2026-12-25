package com.pinder.app.ui.look

import androidx.annotation.StringRes
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pinder.app.R

/** How the tabs at the bottom look. */
enum class Navigation { BAR, PLAIN, STATIONS, PILL, WORDS, FOLDERS, HANGING, MENU, PANEL, STICKERS }

/** How conversations are arranged. */
enum class MatchList { ROWS, STATIONS, PANELS, SPEECH, TILES }

/** What is around the titles of screens. PLAIN ones have the main colour, and INK the colour of texts. */
enum class Heading { PLAIN, INK, SIGN, UNDERLINE, MARKER, BRACKETS, RIBBON, SHADOW }

/** How the two answers are arranged: next to each other, as halves of one button, or as a list of sentences. */
enum class Answers { APART, HALVES, SENTENCES }

/**
 * Everything that makes one look of the app different from another, apart from the drawings: the card of a person
 * is in `cards/CardLooks.kt`, and the background in [drawBackdrop]. The names are saved on the phone, so they cannot be changed.
 *
 * @param frame the thickness of lines around things, or zero
 * @param no the text of the left answer, shown only when [answers] have texts
 * @param yesShape the drawing on the button for liking
 */
enum class Look(
        @param:StringRes val title: Int,
        val isAnime: Boolean,
        internal val palettes: Pair<Palette, Palette>,
        internal val fonts: Fonts,
        val button: Shape,
        val panel: Shape,
        val avatar: Shape,
        val navigation: Navigation,
        val list: MatchList,
        val heading: Heading,
        val answers: Answers,
        val yesShape: Shape,
        @param:StringRes val no: Int,
        @param:StringRes val yes: Int,
        val frame: Dp = 0.dp) {
    // ---------- Everyday
    CLOSER(R.string.look_closer, false, Palettes.CLOSER, Fonts.BLACK, CircleShape, RoundedCornerShape(28.dp), CircleShape,
            Navigation.PLAIN, MatchList.PANELS, Heading.INK, Answers.APART, LookShapes.Heart, R.string.look_closer_no, R.string.look_closer_yes),
    LINE(R.string.look_line, false, Palettes.LINE, Fonts.SANS, RoundedCornerShape(12.dp), RoundedCornerShape(16.dp), CircleShape,
            Navigation.STATIONS, MatchList.STATIONS, Heading.SIGN, Answers.HALVES, LookShapes.Heart, R.string.look_line_no, R.string.look_line_yes),
    BOOTH(R.string.look_booth, false, Palettes.BOOTH, Fonts.CONDENSED, RoundedCornerShape(6.dp), RoundedCornerShape(4.dp), RoundedCornerShape(6.dp),
            Navigation.BAR, MatchList.TILES, Heading.MARKER, Answers.APART, LookShapes.Star, R.string.look_booth_no, R.string.look_booth_yes, 2.dp),
    LETTERS(R.string.look_letters, false, Palettes.LETTERS, Fonts.HANDWRITING, RoundedCornerShape(3.dp), RoundedCornerShape(3.dp), LookShapes.stamp(4.dp),
            Navigation.FOLDERS, MatchList.PANELS, Heading.UNDERLINE, Answers.HALVES, LookShapes.Heart, R.string.look_letters_no, R.string.look_letters_yes, 1.dp),
    BOUQUET(R.string.look_bouquet, false, Palettes.BOUQUET, Fonts.SERIF, CircleShape, RoundedCornerShape(24.dp), LookShapes.Arch,
            Navigation.PILL, MatchList.PANELS, Heading.PLAIN, Answers.APART, LookShapes.Flower, R.string.look_bouquet_no, R.string.look_bouquet_yes),
    CINEMA(R.string.look_cinema, false, Palettes.CINEMA, Fonts.CONDENSED_CAPITALS, LookShapes.ticket(7.dp, 0.5f), LookShapes.ticket(8.dp, 0.5f), CircleShape,
            Navigation.WORDS, MatchList.PANELS, Heading.BRACKETS, Answers.HALVES, LookShapes.Star, R.string.look_cinema_no, R.string.look_cinema_yes),
    TABLE(R.string.look_table, false, Palettes.TABLE, Fonts.SMALL_CAPITALS, RoundedCornerShape(50), RoundedCornerShape(12.dp), CircleShape,
            Navigation.BAR, MatchList.ROWS, Heading.UNDERLINE, Answers.SENTENCES, LookShapes.Heart, R.string.look_table_no, R.string.look_table_yes, 1.dp),
    STARS(R.string.look_stars, false, Palettes.STARS, Fonts.LIGHT, CircleShape, RoundedCornerShape(28.dp), CircleShape,
            Navigation.PILL, MatchList.STATIONS, Heading.PLAIN, Answers.APART, LookShapes.Sparkle, R.string.look_stars_no, R.string.look_stars_yes, 1.dp),
    POSTER(R.string.look_poster, false, Palettes.POSTER, Fonts.BLACK_CAPITALS, RectangleShape, RectangleShape, RectangleShape,
            Navigation.WORDS, MatchList.ROWS, Heading.PLAIN, Answers.HALVES, LookShapes.Heart, R.string.look_poster_no, R.string.look_poster_yes),
    WINDOWS(R.string.look_windows, false, Palettes.WINDOWS, Fonts.SERIF, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 4.dp, bottomStart = 4.dp),
            RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 4.dp, bottomStart = 4.dp), LookShapes.Arch,
            Navigation.FOLDERS, MatchList.TILES, Heading.PLAIN, Answers.HALVES, LookShapes.Heart, R.string.look_windows_no, R.string.look_windows_yes, 2.dp),
    SNAPSHOTS(R.string.look_snapshots, false, Palettes.SNAPSHOTS, Fonts.CASUAL, RoundedCornerShape(14.dp), RoundedCornerShape(2.dp), RoundedCornerShape(2.dp),
            Navigation.STICKERS, MatchList.TILES, Heading.MARKER, Answers.APART, LookShapes.Heart, R.string.look_snapshots_no, R.string.look_snapshots_yes),

    // ---------- Anime
    PETALS(R.string.look_petals, true, Palettes.PETALS, Fonts.HANDWRITING, CircleShape, RoundedCornerShape(26.dp), LookShapes.Scallop,
            Navigation.PILL, MatchList.PANELS, Heading.RIBBON, Answers.APART, LookShapes.Flower, R.string.look_petals_no, R.string.look_petals_yes, 1.dp),
    MANGA(R.string.look_manga, true, Palettes.MANGA, Fonts.BLACK_CAPITALS, RectangleShape, RectangleShape, RectangleShape,
            Navigation.PANEL, MatchList.SPEECH, Heading.SHADOW, Answers.HALVES, LookShapes.Heart, R.string.look_manga_no, R.string.look_manga_yes, 3.dp),
    NOVEL(R.string.look_novel, true, Palettes.NOVEL, Fonts.SANS, RoundedCornerShape(8.dp), RoundedCornerShape(12.dp), RoundedCornerShape(12.dp),
            Navigation.BAR, MatchList.SPEECH, Heading.RIBBON, Answers.SENTENCES, LookShapes.Heart, R.string.look_novel_no, R.string.look_novel_yes, 2.dp),
    MAGIC(R.string.look_magic, true, Palettes.MAGIC, Fonts.SERIF, CircleShape, RoundedCornerShape(30.dp), LookShapes.Heart,
            Navigation.HANGING, MatchList.PANELS, Heading.PLAIN, Answers.APART, LookShapes.Star, R.string.look_magic_no, R.string.look_magic_yes, 2.dp),
    PILOT(R.string.look_pilot, true, Palettes.PILOT, Fonts.MONOSPACE_CAPITALS, CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp), CutCornerShape(topStart = 16.dp, bottomEnd = 16.dp),
            CutCornerShape(30), Navigation.PANEL, MatchList.PANELS, Heading.BRACKETS, Answers.HALVES, LookShapes.Heart, R.string.look_pilot_no, R.string.look_pilot_yes, 1.dp),
    DECK(R.string.look_deck, true, Palettes.DECK, Fonts.BLACK, RoundedCornerShape(10.dp), RoundedCornerShape(12.dp), RoundedCornerShape(10.dp),
            Navigation.FOLDERS, MatchList.TILES, Heading.SHADOW, Answers.APART, LookShapes.Star, R.string.look_deck_no, R.string.look_deck_yes, 3.dp),
    STICKERS(R.string.look_stickers, true, Palettes.STICKERS, Fonts.CASUAL, RoundedCornerShape(22.dp), RoundedCornerShape(24.dp), LookShapes.Scallop,
            Navigation.STICKERS, MatchList.SPEECH, Heading.MARKER, Answers.APART, LookShapes.Heart, R.string.look_stickers_no, R.string.look_stickers_yes, 3.dp),
    CITY(R.string.look_city, true, Palettes.CITY, Fonts.ITALIC, LookShapes.slanted(12.dp), RoundedCornerShape(8.dp), CircleShape,
            Navigation.WORDS, MatchList.ROWS, Heading.SHADOW, Answers.HALVES, LookShapes.Heart, R.string.look_city_no, R.string.look_city_yes),
    FESTIVAL(R.string.look_festival, true, Palettes.FESTIVAL, Fonts.SERIF_BLACK, RoundedCornerShape(10.dp), RoundedCornerShape(10.dp), LookShapes.Lantern,
            Navigation.HANGING, MatchList.STATIONS, Heading.SIGN, Answers.APART, LookShapes.Heart, R.string.look_festival_no, R.string.look_festival_yes),
    QUEST(R.string.look_quest, true, Palettes.QUEST, Fonts.MONOSPACE_CAPITALS, LookShapes.pixel(3.dp), LookShapes.pixel(4.dp), LookShapes.pixel(4.dp),
            Navigation.MENU, MatchList.ROWS, Heading.PLAIN, Answers.SENTENCES, LookShapes.Heart, R.string.look_quest_no, R.string.look_quest_yes, 3.dp);

    internal fun colors(isDark: Boolean) = (if (isDark) palettes.second else palettes.first).toScheme(isDark)

    /** Text fields, chips and windows, which Material draws. Their shapes have to have corners. */
    internal val shapes: Shapes
        get() = when (this) {
            POSTER, MANGA, QUEST -> shapes(0, 0, 0)
            LETTERS, BOOTH, SNAPSHOTS -> shapes(3, 4, 6)
            PILOT -> Shapes(CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp), CutCornerShape(6.dp), CutCornerShape(8.dp), CutCornerShape(12.dp), CutCornerShape(topStart = 20.dp, bottomEnd = 20.dp))
            CITY, NOVEL, DECK, FESTIVAL, CINEMA -> shapes(8, 8, 12)
            else -> shapes(16, 20, 28)
        }

    companion object {
        val DEFAULT = CLOSER

        /** @param name what was saved on the phone, or null */
        fun named(name: String?) = entries.find { it.name == name } ?: DEFAULT

        private fun shapes(small: Int, medium: Int, large: Int) =
                Shapes(RoundedCornerShape(small.dp), RoundedCornerShape(small.dp), RoundedCornerShape(medium.dp), RoundedCornerShape(large.dp), RoundedCornerShape(large.dp))
    }
}

/** The look of everything inside [com.pinder.app.ui.PinderTheme]. */
val LocalLook = staticCompositionLocalOf { Look.DEFAULT }
