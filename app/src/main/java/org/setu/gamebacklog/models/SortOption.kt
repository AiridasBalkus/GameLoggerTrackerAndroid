package org.setu.gamebacklog.models

import androidx.annotation.StringRes
import org.setu.gamebacklog.R

enum class SortOption(
    @StringRes val labelRes: Int,
    val comparator: Comparator<GameModel>
) {
    TITLE(
        R.string.sort_title,
        compareBy<GameModel, String>(String.CASE_INSENSITIVE_ORDER) { it.title }
    ),
    RATING(
        R.string.sort_rating,
        compareByDescending<GameModel> { it.rating }
            .thenBy(String.CASE_INSENSITIVE_ORDER) { it.title }
    ),
    PLAYTIME(
        R.string.sort_playtime,
        compareByDescending<GameModel> { it.playtimeHours }
            .thenBy(String.CASE_INSENSITIVE_ORDER) { it.title }
    ),
    RECENT(
        R.string.sort_recent,
        compareByDescending<GameModel> { it.id }
    )
}