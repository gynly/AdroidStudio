/*
 * This file is part of AndroidIDE.
 *
 * AndroidIDE is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * AndroidIDE is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with AndroidIDE.  If not, see <https://www.gnu.org/licenses/>.
 *
 */
package com.tom.rv2ide.utils

import com.tom.rv2ide.models.Symbol
import java.io.File

object Symbols {

  @JvmStatic
  fun forFile(file: File?): List<Symbol> {
    if (file == null || !file.isFile) {
      return emptyList()
    }

    return when (file.extension) {
      "java",
      "gradle",
      "kt",
      "kts" -> javaSymbols

      "xml" -> xmlSymbols
      else -> plainTextSymbols
    }
  }

  // Spck-style editor commands, shown first in the symbol row above the
  // keyboard. The commit text is a marker the adapter intercepts.
  val commandSymbols: List<Symbol> =
      listOf(
          CommandSymbol("↩", CMD_UNDO),
          CommandSymbol("↪", CMD_REDO),
          CommandSymbol("⧉", CMD_COPY),
          CommandSymbol("✂", CMD_CUT),
          CommandSymbol("⎘", CMD_PASTE),
      )

  const val CMD_UNDO = "\u0000undo"
  const val CMD_REDO = "\u0000redo"
  const val CMD_COPY = "\u0000copy"
  const val CMD_CUT = "\u0000cut"
  const val CMD_PASTE = "\u0000paste"

  private class CommandSymbol(label: String, private val command: String) : Symbol(label) {
    override val commit: String
      get() = command

    override val offset: Int
      get() = 0
  }

  private val javaSymbols by lazy {
    commandSymbols +
        listOf(
        TabSymbol(),
        Symbol("{", "{}"),
        Symbol("}"),
        Symbol("(", "()"),
        Symbol(")"),
        Symbol(";"),
        Symbol("="),
        Symbol("\"", "\"\""),
        Symbol("|"),
        Symbol("&"),
        Symbol("!"),
        Symbol("[", "[]"),
        Symbol("]"),
        Symbol("<", "<>"),
        Symbol(">"),
        Symbol("+"),
        Symbol("-"),
        Symbol("/"),
        Symbol("*"),
        Symbol("?"),
        Symbol(":"),
        Symbol("_"),
        )
  }

  private val xmlSymbols by lazy {
    commandSymbols +
        listOf(
        TabSymbol(),
        Symbol("<", "<>"),
        Symbol(">"),
        Symbol("/"),
        Symbol("="),
        Symbol("\"", "\"\""),
        Symbol(":"),
        Symbol("@"),
        Symbol("+"),
        Symbol("(", "()"),
        Symbol(")"),
        Symbol(";"),
        Symbol(","),
        Symbol("."),
        Symbol("?"),
        Symbol("|"),
        Symbol("\\"),
        Symbol("&"),
        Symbol("[", "[]"),
        Symbol("]"),
        Symbol("{", "{}"),
        Symbol("}"),
        Symbol("_"),
        Symbol("-"),
        )
  }

  val plainTextSymbols by lazy {
    commandSymbols +
        listOf(
        TabSymbol(),
        Symbol("{", "{}"),
        Symbol("}"),
        Symbol("(", "()"),
        Symbol(")"),
        Symbol("="),
        Symbol("\"", "\"\""),
        Symbol("'", "''"),
        Symbol("|"),
        Symbol("&"),
        Symbol("!"),
        Symbol("[", "[]"),
        Symbol("]"),
        Symbol("<", "<>"),
        Symbol(">"),
        Symbol("+"),
        Symbol("-"),
        Symbol("/"),
        Symbol("~"),
        Symbol("`"),
        Symbol(":"),
        Symbol("_"),
        )
  }

  private class TabSymbol : Symbol("↹") {

    override val commit: String
      get() = "\t"

    override val offset: Int
      get() = 1
  }
}
