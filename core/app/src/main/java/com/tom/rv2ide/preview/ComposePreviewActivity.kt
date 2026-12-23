package com.tom.rv2ide.preview

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import dalvik.system.DexClassLoader
import java.io.File
import java.lang.reflect.Proxy

/**
 * Full-screen Jetpack Compose @Preview.
 *
 * The IDE itself does not bundle Compose. Instead this loads the project's
 * own compiled debug APK classes and renders the @Preview composable live
 * with the project's Compose runtime — real theme, real layout, on-device.
 * Build the project once (Run) so a debug APK exists, then preview.
 */
class ComposePreviewActivity : AppCompatActivity() {

  companion object {
    const val EXTRA_FILE = "extra_preview_file"
    const val EXTRA_PROJECT = "extra_preview_project"
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    val file = File(intent.getStringExtra(EXTRA_FILE) ?: "")
    val project = File(intent.getStringExtra(EXTRA_PROJECT) ?: "")
    val previews = ComposePreviewDetector.findPreviews(file)

    val root = LinearLayout(this).apply {
      orientation = LinearLayout.VERTICAL
      setBackgroundColor(Color.parseColor("#141A1E"))
    }
    root.addView(TextView(this).apply {
      text = "Compose Preview — ${file.name}"
      setTextColor(Color.WHITE)
      textSize = 15f
      setPadding(40, 32, 40, 8)
    })

    val apk = ComposePreviewDetector.findDebugApk(project)
    val scroll = ScrollView(this)
    val column = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    scroll.addView(column)
    root.addView(scroll)

    if (previews.isEmpty()) {
      column.addView(message("No @Preview functions found in this file."))
    } else if (apk == null) {
      column.addView(message(
          "Build the project once first (Run), so the preview can load " +
              "the compiled Compose classes. Found ${previews.size} preview(s): " +
              previews.joinToString { it.displayName }))
    } else {
      for (preview in previews) {
        column.addView(TextView(this).apply {
          text = preview.displayName
          setTextColor(Color.parseColor("#2DD4BF"))
          textSize = 13f
          setPadding(40, 24, 40, 8)
        })
        val container = FrameLayout(this).apply {
          setBackgroundColor(
              if (preview.showBackground) Color.WHITE else Color.parseColor("#1A2228"))
        }
        column.addView(container)
        runCatching { renderPreview(apk, preview, container) }
            .onFailure { error ->
              container.addView(message(
                  "Could not render ${preview.displayName}: ${error.message}\n" +
                      "Rebuild the project and try again."))
            }
      }
    }
    setContentView(root)
  }

  private fun message(text: String): TextView = TextView(this).apply {
    this.text = text
    setTextColor(Color.parseColor("#9AA8B0"))
    textSize = 13f
    setPadding(40, 24, 40, 24)
  }

  private fun renderPreview(apk: File, preview: ComposePreviewInfo, container: FrameLayout) {
    val optimizedDir = File(cacheDir, "compose-preview").apply { mkdirs() }
    val loader = DexClassLoader(apk.absolutePath, optimizedDir.absolutePath, null, classLoader)
    val facade = loader.loadClass(preview.facadeClassName)
    val method = facade.declaredMethods.firstOrNull {
      it.name == preview.functionName &&
          it.parameterTypes.any { type -> type.name == "androidx.compose.runtime.Composer" }
    } ?: throw IllegalStateException("Preview method not found in compiled APK")
    method.isAccessible = true

    // ComposeView from the project's own Compose runtime.
    val composeViewClass = loader.loadClass("androidx.compose.ui.platform.ComposeView")
    val composeView = composeViewClass
        .getConstructor(android.content.Context::class.java)
        .newInstance(this) as View

    // setContent(Function2<Composer, Integer, Unit>) via dynamic proxy.
    val function2 = loader.loadClass("kotlin.jvm.functions.Function2")
    val content = Proxy.newProxyInstance(loader, arrayOf(function2)) { _, invoked, args ->
      if (invoked.name == "invoke" && args != null && args.size == 2) {
        val params = method.parameterTypes.map { type ->
          when (type.name) {
            "androidx.compose.runtime.Composer" -> args[0]
            "int" -> args[1]
            else -> null
          }
        }.toTypedArray()
        method.invoke(null, *params)
      }
      loader.loadClass("kotlin.Unit").getField("INSTANCE").get(null)
    }
    composeViewClass.getMethod("setContent", function2).invoke(composeView, content)
    container.addView(composeView)
  }
}
