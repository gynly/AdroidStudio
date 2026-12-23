package com.tom.rv2ide.refactor

import java.io.File

/**
 * Package rename refactoring: renaming a project's package updates
 * EVERYTHING — folders, package declarations, imports/usages in file
 * contents, AndroidManifest, Gradle namespace/applicationId, XML layout
 * class names and ProGuard rules — with a preview before applying.
 */
object PackageRefactor {

  data class Plan(
      val oldPackage: String,
      val newPackage: String,
      val filesToEdit: List<File>,
      val dirsToMove: List<Pair<File, File>>,
  ) {
    val summary: String
      get() =
          "${filesToEdit.size} file(s) to update, ${dirsToMove.size} folder(s) to move\n" +
              filesToEdit.take(15).joinToString("\n") { "• " + it.name } +
              if (filesToEdit.size > 15) "\n• …and ${filesToEdit.size - 15} more" else ""
  }

  private val textExtensions =
      setOf("kt", "kts", "java", "xml", "gradle", "properties", "pro", "json", "md", "txt")
  private val skipDirs = setOf(".git", ".gradle", "build", ".idea", "node_modules", ".cxx")

  fun isValidPackage(name: String): Boolean =
      name.matches(Regex("[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)+"))

  /** Detect the current package from Gradle namespace/applicationId or manifest. */
  fun detectPackage(projectRoot: File): String? {
    val pattern = Regex("""(?:namespace|applicationId)\s*=?\s*["']([\w.]+)["']""")
    projectRoot
        .walkTopDown()
        .onEnter { it.name !in skipDirs }
        .filter { it.isFile && (it.name.startsWith("build.gradle")) }
        .forEach { file ->
          pattern.find(file.readText())?.let {
            return it.groupValues[1]
          }
        }
    return null
  }

  fun plan(projectRoot: File, oldPackage: String, newPackage: String): Plan {
    val oldPath = oldPackage.replace('.', '/')
    val newPath = newPackage.replace('.', '/')
    val files = mutableListOf<File>()
    val dirs = mutableListOf<Pair<File, File>>()

    projectRoot
        .walkTopDown()
        .onEnter { it.name !in skipDirs }
        .forEach { file ->
          if (file.isDirectory && file.path.replace('\\', '/').endsWith("/$oldPath")) {
            val target = File(file.path.dropLast(oldPath.length) + newPath)
            if (file != target) dirs.add(file to target)
          } else if (file.isFile &&
              (file.extension in textExtensions || file.name == "AndroidManifest.xml")) {
            val text = runCatching { file.readText() }.getOrNull() ?: return@forEach
            if (text.contains(oldPackage) || text.contains(oldPath)) files.add(file)
          }
        }
    return Plan(oldPackage, newPackage, files, dirs)
  }

  /** Apply a plan: edit contents first, then move folders. Returns files edited. */
  fun apply(plan: Plan): Int {
    var edited = 0
    for (file in plan.filesToEdit) {
      val original = file.readText()
      val updated =
          original
              .replace(plan.oldPackage, plan.newPackage)
              .replace(plan.oldPackage.replace('.', '/'), plan.newPackage.replace('.', '/'))
      if (updated != original) {
        file.writeText(updated)
        edited++
      }
    }
    // Deepest folders first so nested moves don't break parent paths.
    for ((from, to) in plan.dirsToMove.sortedByDescending { it.first.path.length }) {
      if (!from.exists()) continue
      to.parentFile?.mkdirs()
      if (to.exists()) {
        // Merge into existing folder, never overwrite.
        from.walkTopDown().forEach { child ->
          if (child.isFile) {
            val dest = File(to, child.relativeTo(from).path)
            dest.parentFile?.mkdirs()
            if (!dest.exists()) child.copyTo(dest)
          }
        }
        from.deleteRecursively()
      } else {
        from.renameTo(to)
      }
      // Clean up now-empty old parent folders.
      var parent = from.parentFile
      while (parent != null && parent.listFiles()?.isEmpty() == true) {
        val next = parent.parentFile
        parent.delete()
        parent = next
      }
    }
    return edited
  }
}
