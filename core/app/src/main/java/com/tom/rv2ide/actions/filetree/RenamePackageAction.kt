package com.tom.rv2ide.actions.filetree

import android.content.Context
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.tom.rv2ide.R
import com.tom.rv2ide.actions.ActionData
import com.tom.rv2ide.configurations.GCProperties
import com.tom.rv2ide.refactor.PackageRefactor
import com.tom.rv2ide.tasks.launchAsyncWithProgress
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Refactor > Rename Package: changes the project package everywhere,
 * including file contents, with a preview before applying.
 */
class RenamePackageAction(context: Context, override val order: Int) :
    BaseFileTreeAction(
        context,
        labelRes = null,
        iconRes = R.drawable.ic_file_rename,
    ) {

  override val id: String = "ide.editor.fileTree.renamePackage"

  init {
    label = "Rename Package (Refactor)"
  }

  override suspend fun execAction(data: ActionData) {
    val context = data.requireActivity()
    val root = File(GCProperties.userProject)
    val detected = PackageRefactor.detectPackage(root) ?: ""

    val oldInput = EditText(context).apply {
      hint = "Current package (e.g. com.example.app)"
      setText(detected)
    }
    val newInput = EditText(context).apply { hint = "New package (e.g. com.gynly.app)" }
    val container = LinearLayout(context).apply {
      orientation = LinearLayout.VERTICAL
      setPadding(48, 16, 48, 0)
      addView(oldInput)
      addView(newInput)
    }

    MaterialAlertDialogBuilder(context)
        .setTitle("Rename Package")
        .setMessage("Updates folders, package declarations, imports, manifest, Gradle namespace/applicationId and all file contents.")
        .setView(container)
        .setPositiveButton("Preview") { _, _ ->
          val oldPkg = oldInput.text.toString().trim()
          val newPkg = newInput.text.toString().trim()
          if (!PackageRefactor.isValidPackage(oldPkg) ||
              !PackageRefactor.isValidPackage(newPkg) || oldPkg == newPkg) {
            Toast.makeText(context, "Enter two different valid package names", Toast.LENGTH_LONG)
                .show()
            return@setPositiveButton
          }
          actionScope.launchAsyncWithProgress(
              configureFlashbar = { builder, _ -> builder.message("Scanning project…") },
              action = { _, _ ->
                val plan = PackageRefactor.plan(root, oldPkg, newPkg)
                withContext(Dispatchers.Main) {
                  MaterialAlertDialogBuilder(context)
                      .setTitle("$oldPkg → $newPkg")
                      .setMessage(plan.summary)
                      .setPositiveButton("Apply") { _, _ ->
                        actionScope.launchAsyncWithProgress(
                            configureFlashbar = { builder, _ ->
                              builder.message("Renaming package…")
                            },
                            action = { _, _ ->
                              val edited = PackageRefactor.apply(plan)
                              withContext(Dispatchers.Main) {
                                Toast.makeText(
                                        context,
                                        "Package renamed: $edited file(s) updated. Sync the project.",
                                        Toast.LENGTH_LONG)
                                    .show()
                                requestFileListing()
                              }
                            })
                      }
                      .setNegativeButton("Cancel", null)
                      .show()
                }
              })
        }
        .setNegativeButton("Cancel", null)
        .show()
  }
}
