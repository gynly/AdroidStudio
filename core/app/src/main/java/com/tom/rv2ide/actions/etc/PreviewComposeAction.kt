package com.tom.rv2ide.actions.etc

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.tom.rv2ide.actions.ActionData
import com.tom.rv2ide.actions.EditorRelatedAction
import com.tom.rv2ide.actions.markInvisible
import com.tom.rv2ide.configurations.GCProperties
import com.tom.rv2ide.preview.ComposePreviewActivity
import com.tom.rv2ide.preview.ComposePreviewDetector
import com.tom.rv2ide.resources.R

/** Toolbar action: full-screen Jetpack Compose @Preview for the open file. */
class PreviewComposeAction(context: Context, override val order: Int) : EditorRelatedAction() {

  override val id: String = "ide.editor.previewCompose"

  init {
    label = "Preview Compose"
    icon = ContextCompat.getDrawable(context, R.drawable.ic_preview_layout)
  }

  override fun prepare(data: ActionData) {
    super.prepare(data)
    val file = data.getEditor()?.file
    if (file == null || !ComposePreviewDetector.hasPreview(file)) {
      markInvisible()
      return
    }
    visible = true
    enabled = true
  }

  override suspend fun execAction(data: ActionData): Boolean {
    val activity = data.requireActivity()
    activity.saveAll()
    return true
  }

  override fun postExec(data: ActionData, result: Any) {
    val activity = data.requireActivity()
    val file = data.getEditor()?.file ?: return
    activity.startActivity(
        Intent(activity, ComposePreviewActivity::class.java)
            .putExtra(ComposePreviewActivity.EXTRA_FILE, file.absolutePath)
            .putExtra(ComposePreviewActivity.EXTRA_PROJECT, GCProperties.userProject))
  }
}
