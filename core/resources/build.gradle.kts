import java.net.URI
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


import com.tom.rv2ide.build.config.BuildConfig

plugins {
  id("com.android.library")
}



android {
  namespace = "${BuildConfig.packageName}.resources"
}

dependencies {
  implementation(libs.androidx.appcompat)
  implementation(libs.androidx.preference)
  implementation(libs.androidx.splashscreen)
  implementation(libs.google.material)
}
// gaynly fonts (Orbitron headings, Rajdhani body) are fetched at build time
// so the font binaries never need to be committed.
val downloadGaynlyFonts by tasks.registering {
  val fontDir = layout.projectDirectory.dir("src/main/res/font").asFile
  val fonts = mapOf(
      "orbitron.ttf" to "https://github.com/google/fonts/raw/main/ofl/orbitron/Orbitron%5Bwght%5D.ttf",
      "rajdhani_regular.ttf" to "https://github.com/google/fonts/raw/main/ofl/rajdhani/Rajdhani-Regular.ttf",
      "rajdhani_medium.ttf" to "https://github.com/google/fonts/raw/main/ofl/rajdhani/Rajdhani-Medium.ttf",
      "rajdhani_semibold.ttf" to "https://github.com/google/fonts/raw/main/ofl/rajdhani/Rajdhani-SemiBold.ttf",
  )
  outputs.files(fonts.keys.map { File(fontDir, it) })
  doLast {
    fontDir.mkdirs()
    fonts.forEach { (name, url) ->
      val target = File(fontDir, name)
      if (!target.exists() || target.length() == 0L) {
        URI(url).toURL().openStream().use { input ->
          target.outputStream().use { input.copyTo(it) }
        }
      }
    }
  }
}
tasks.named("preBuild") { dependsOn(downloadGaynlyFonts) }
