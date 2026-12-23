package com.tom.rv2ide.preview

import java.io.File

/** One @Preview composable found in a Kotlin file. */
data class ComposePreviewInfo(
    val functionName: String,
    val displayName: String,
    val showBackground: Boolean,
    val packageName: String,
    val fileName: String,
) {
  /** Top-level functions compile into <FileName>Kt facade class. */
  val facadeClassName: String
    get() = (if (packageName.isEmpty()) "" else "$packageName.") +
        fileName.removeSuffix(".kt").replaceFirstChar { it.uppercase() } + "Kt"
}

object ComposePreviewDetector {

  private val previewRegex =
      Regex("""@Preview\s*(\(([^)]*)\))?\s*(?:@\w+(?:\([^)]*\))?\s*)*fun\s+(\w+)\s*\(""")
  private val packageRegex = Regex("""(?m)^\s*package\s+([\w.]+)""")
  private val nameRegex = Regex("""name\s*=\s*"([^"]+)"""")

  fun hasPreview(file: File): Boolean =
      file.name.endsWith(".kt") &&
          runCatching { file.readText().contains("@Preview") }.getOrDefault(false)

  fun findPreviews(file: File): List<ComposePreviewInfo> {
    val text = runCatching { file.readText() }.getOrNull() ?: return emptyList()
    val pkg = packageRegex.find(text)?.groupValues?.get(1) ?: ""
    return previewRegex.findAll(text).map { match ->
      val args = match.groupValues[2]
      val function = match.groupValues[3]
      ComposePreviewInfo(
          functionName = function,
          displayName = nameRegex.find(args)?.groupValues?.get(1) ?: function,
          showBackground = args.contains("showBackground = true") ||
              args.contains("showBackground=true"),
          packageName = pkg,
          fileName = file.name,
      )
    }.toList()
  }

  /** Newest debug APK built from this project, if any. */
  fun findDebugApk(projectRoot: File): File? =
      projectRoot
          .walkTopDown()
          .onEnter { it.name !in setOf(".git", ".gradle", "node_modules") }
          .filter {
            it.isFile && it.extension == "apk" &&
                it.path.replace('\\', '/').contains("/outputs/apk/")
          }
          .maxByOrNull { it.lastModified() }
}
