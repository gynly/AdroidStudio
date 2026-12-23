/*
 *  This file is part of AndroidIDE.
 *
 *  AndroidIDE is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  AndroidIDE is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *   along with AndroidIDE.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.tom.rv2ide.ui.themes

import androidx.annotation.StringRes
import androidx.annotation.StyleRes
import com.tom.rv2ide.resources.R

/**
 * Themes in AndroidIDE.
 *
 * @author Akash Yadav
 */
enum class IDETheme(
    @StyleRes val styleLight: Int,
    @StyleRes val styleDark: Int,
    @StringRes val title: Int,
) {

  /** Gray Glass Teal: the single AndroidStudio theme (gray / white / teal). */
  GRAY_GLASS_TEAL(
      R.style.Theme_AndroidIDE_GrayGlassTeal,
      R.style.Theme_AndroidIDE_GrayGlassTeal_Dark,
      R.string.theme_gray_glass_teal,
  );

  companion object {

    /** The default theme. */
    val DEFAULT = GRAY_GLASS_TEAL
  }
}
