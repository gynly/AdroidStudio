import java.util.Base64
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

@file:Suppress("UnstableApiUsage")

import com.tom.rv2ide.build.config.BuildConfig
import com.tom.rv2ide.desugaring.utils.JavaIOReplacements.applyJavaIOReplacements
import com.tom.rv2ide.plugins.AndroidIDEAssetsPlugin
import java.util.Properties

plugins {
  id("com.tom.rv2ide.core-app")
  id("com.android.application")
  alias(libs.plugins.ksp)
  // id("kotlin-android")
  // id("kotlin-kapt")
  id("kotlinx-serialization")
  id("kotlin-parcelize")
  id("androidx.navigation.safeargs.kotlin")
  id("com.tom.rv2ide.desugaring")
}

apply { plugin(AndroidIDEAssetsPlugin::class.java) }

buildscript {
  dependencies {
    classpath(libs.logging.logback.core)
    classpath(libs.composite.desugaringCore)
  }
}

tasks.configureEach {
    if (name.contains("desugar", ignoreCase = true)) {
        enabled = false
    }
}

configurations.all {
  resolutionStrategy {
    force("com.google.guava:guava:32.1.3-android")
    eachDependency {
      if (requested.group == "com.google.guava" && requested.name == "guava") {
        if (requested.version?.contains("jre") == true) {
          useVersion("32.1.3-android")
          because("Force Android version to avoid synthetic lambda conflicts")
        }
      }
    }
  }
}

android {
  namespace = BuildConfig.packageName

  defaultConfig {
    // AndroidStudio identity: installs side-by-side with the original app.
    // Internal namespace/package stays com.tom.rv2ide for now.
    applicationId = "com.tom.rv2ide"
    vectorDrawables.useSupportLibrary = true
  }
  
  experimentalProperties["android.experimental.enableGlobalSynthetics"] = true
  

  // Our own signing key (never committed): place signing/androidstudio.jks
  // locally or decode it from the KEYSTORE_BASE64 secret in CI. Without it,
  // builds fall back to the debug key so CI still produces an installable APK.
  val ownKeyStore = file("${rootProject.projectDir}/signing/androidstudio.jks")
  // Stable debug signing so updates install over previous builds (same signature every CI run)
  val stableDebugStore = file("${rootProject.projectDir}/signing/stable-debug.p12")
  if (!ownKeyStore.exists() && !stableDebugStore.exists()) {
      stableDebugStore.parentFile.mkdirs()
      stableDebugStore.writeBytes(Base64.getDecoder().decode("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"))
  }
  val hasOwnKey = true
  signingConfigs {
      create("custom") {
          if (hasOwnKey) {
              storeFile = if (ownKeyStore.exists()) ownKeyStore else stableDebugStore
              storePassword = System.getenv("SIGNING_STORE_PASSWORD")
                  ?: System.getProperty("SIGNING_STORE_PASSWORD") ?: "androidstudio"
              keyAlias = System.getenv("SIGNING_KEY_ALIAS") ?: "androidstudio"
              keyPassword = System.getenv("SIGNING_KEY_PASSWORD")
                  ?: System.getProperty("SIGNING_KEY_PASSWORD") ?: "androidstudio"
          }
      }
  }

  androidResources { generateLocaleConfig = true }

  buildFeatures {
    aidl = true
    dataBinding = true
  }

  buildTypes {
    debug {
      if (hasOwnKey) signingConfig = signingConfigs.getByName("custom")
    }

    release {
      isShrinkResources = false
      if (hasOwnKey) signingConfig = signingConfigs.getByName("custom")
    }
  }
  
  lint {
    abortOnError = false
    disable.addAll(arrayOf("VectorPath", "NestedWeights", "ContentDescription", "SmallSp"))
  }

  packaging {
    resources {
      pickFirsts += "kotlin/**.kotlin_builtins"
      pickFirsts += "THIRD-PARTY"
      pickFirsts += "LICENSE"
    }
  }

  applicationVariants.all {
    val variant = this
    variant.outputs.all {
      val output = this as com.android.build.gradle.internal.api.BaseVariantOutputImpl

      val versionName = variant.versionName ?: "unknown"
      val versionCode = variant.versionCode
      val buildType = variant.buildType.name
      val filters = output.filters
      val abiFilter = filters.find { it.filterType == "ABI" }
      val archSuffix =
          abiFilter?.identifier
              ?: run {
                val variantName = variant.name.lowercase()
                when {
                  variantName.contains("arm64") -> "arm64-v8a"
                  variantName.contains("armeabi") || variantName.contains("arm7") -> "armeabi-v7a"
                  else -> {
                    // This should not happen with our configuration
                    throw IllegalStateException(
                        "Could not determine ABI for variant: $variantName. Expected arm64-v8a or armeabi-v7a."
                    )
                  }
                }
              }

      if (archSuffix !in listOf("arm64-v8a", "armeabi-v7a")) {
        throw IllegalStateException(
            "Unsupported architecture: $archSuffix. Only arm64-v8a and armeabi-v7a are supported."
        )
      }

      val appName = "android-code-studio"
      val fileName =
          if (buildType == "release") {
            "${appName}-${archSuffix}-${versionName}.apk"
          } else {
            "${appName}-${archSuffix}-${buildType}-${versionName}.apk"
          }

      output.outputFileName = fileName

      println(
          "Generated APK: $fileName for variant: ${variant.name}, arch: $archSuffix, versionCode: $versionCode"
      )
    }
  }
}

// kapt { arguments { arg("eventBusIndex", "${BuildConfig.packageName}.events.AppEventsIndex") } }

desugaring {
  replacements {
    includePackage(
        "org.eclipse.jgit",
        "openjdk.tools.javac",
    )

    applyJavaIOReplacements()
  }
}

dependencies {
  // debugImplementation(libs.common.leakcanary)
  implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")
  implementation("org.tukaani:xz:1.9")
  implementation("org.apache.commons:commons-compress:1.21")

  // external deps here
  implementation("com.github.Dimezis:BlurView:version-3.2.0")
  implementation("androidx.security:security-crypto:1.1.0-alpha06")
  implementation(projects.external.acsprovider)
  implementation(projects.external.atc) 
  implementation(libs.external.customizable.cardview)
  implementation(projects.external.logwire)
	implementation(libs.external.seasonal.effects)
  
  // Annotation processors
  // kapt(libs.common.glide.ap)
  // kapt(libs.google.auto.service)
  implementation(libs.google.auto.service.annotations)
  ksp("dev.zacsweers.autoservice:auto-service-ksp:1.2.0")
  // kapt(projects.annotation.processors)

  implementation(libs.common.editor)
  implementation(libs.common.utilcode)
  implementation(libs.common.glide)
  implementation(libs.common.jsoup)
  implementation(libs.common.kotlin.coroutines.android)
  implementation(libs.common.retrofit)
  implementation(libs.common.retrofit.gson)
  implementation(libs.common.charts)
  implementation(libs.common.hiddenApiBypass)
  implementation(libs.aapt2.common)

  implementation(libs.google.gson)
  implementation(libs.google.guava)

  implementation("com.google.ai.client.generativeai:generativeai:0.9.0") {
    exclude(group = "org.slf4j", module = "slf4j-api")
    exclude(group = "org.slf4j", module = "slf4j-simple")
    exclude(group = "org.slf4j", module = "slf4j-nop")
  }
  
  // TODO: remove this
  implementation("com.github.MiyazKaori:SilentInstaller:1.0.0-alpha")

  // Git
  implementation(libs.git.jgit)

  // AndroidX
  implementation(libs.androidx.splashscreen)
  implementation(libs.androidx.annotation)
  implementation(libs.androidx.appcompat)
  implementation(libs.androidx.cardview)
  implementation(libs.androidx.constraintlayout)
  implementation(libs.androidx.coordinatorlayout)
  implementation(libs.androidx.drawer)
  implementation(libs.androidx.grid)
  implementation(libs.androidx.nav.fragment)
  implementation(libs.androidx.nav.ui)
  implementation(libs.androidx.preference)
  implementation(libs.androidx.recyclerview)
  implementation(libs.androidx.transition)
  implementation(libs.androidx.vectors)
  implementation(libs.androidx.animated.vectors)
  implementation(libs.androidx.work)
  implementation(libs.androidx.work.ktx)
  implementation(libs.google.material)
  implementation(libs.google.flexbox)

  // Kotlin
  implementation(libs.androidx.core.ktx)
  implementation(libs.common.kotlin)

  // Dependencies in composite build
  implementation(libs.composite.appintro)
  implementation(libs.composite.desugaringCore)
  implementation(libs.composite.javapoet)

  // Local projects here
  implementation(projects.core.projectdata)
  implementation(projects.ideconfigurations)
  implementation(projects.core.actions)
  implementation(projects.core.common)
  implementation(projects.core.indexingApi)
  implementation(projects.core.indexingCore)
  implementation(projects.core.lspApi)
  implementation(projects.core.projects)
  implementation(projects.core.resources)
  implementation(projects.editor.impl)
  implementation(projects.editor.lexers)
  implementation(projects.event.eventbus)
  implementation(projects.event.eventbusAndroid)
  implementation(projects.event.eventbusEvents)
  implementation(projects.java.javacServices)
  implementation(projects.java.lspSetup)
  implementation(projects.java.lsp)
  implementation(projects.logging.idestats)
  implementation(projects.logging.logsender)
  implementation(projects.termux.application)
  implementation(projects.termux.view)
  implementation(projects.termux.emulator)
  implementation(projects.termux.shared)
  implementation(projects.tooling.api)
  implementation(projects.tooling.pluginConfig)
  implementation(projects.utilities.buildInfo)
  implementation(projects.utilities.lookup)
  implementation(projects.utilities.preferences)
  implementation(projects.utilities.templatesApi)
  implementation(projects.utilities.templatesImpl)
  implementation(projects.utilities.treeview)
  implementation(projects.utilities.uidesigner)
  implementation(projects.utilities.xmlInflater)
  implementation(projects.xml.aaptcompiler)
  implementation(projects.xml.lsp)
  implementation(projects.xml.utils)

  // This is to build the tooling-api-impl project before the app is built
  // So we always copy the latest JAR file to assets
  compileOnly(projects.tooling.impl)
  
}

// CI fix: mergeExtDex* expects these intermediate dirs to exist, but the
// workflow created them at a hardcoded old repo path. Create them here so
// the build works in any checkout location.
listOf(
    "build/intermediates/external_file_lib_dex_archives/debug/desugarDebugFileDependencies",
    "build/intermediates/external_file_lib_dex_archives/release/desugarReleaseFileDependencies",
    "build/intermediates/l8_art_profile/release/l8DexDesugarLibRelease",
).forEach { layout.projectDirectory.dir(it).asFile.mkdirs() }
layout.projectDirectory
    .file("build/intermediates/l8_art_profile/release/l8DexDesugarLibRelease/baseline-prof.txt")
    .asFile
    .apply { if (!exists()) createNewFile() }
