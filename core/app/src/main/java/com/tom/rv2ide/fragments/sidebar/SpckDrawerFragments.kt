package com.tom.rv2ide.fragments.sidebar

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.tom.rv2ide.configurations.GCProperties
import com.tom.rv2ide.utils.PreferencesManager
import java.io.File
import kotlin.concurrent.thread

private fun Fragment.column(): LinearLayout = LinearLayout(requireContext()).apply {
  orientation = LinearLayout.VERTICAL
  setPadding(40, 24, 40, 24)
}

private fun Fragment.label(text: String, size: Float = 13f, color: String = "#F2F5F6"): TextView =
    TextView(requireContext()).apply {
      this.text = text
      textSize = size
      setTextColor(Color.parseColor(color))
      setPadding(0, 8, 0, 8)
    }

private fun Fragment.scroll(content: View): ScrollView = ScrollView(requireContext()).apply {
  addView(content)
}

/** Spck Navigation tab: current project + change project. */
class NavigationFragment : Fragment() {
  override fun onCreateView(
      inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
    val project = File(GCProperties.userProject)
    val root = column()
    root.addView(label("Navigation", 15f, "#2DD4BF"))
    root.addView(label(project.name.ifEmpty { "No project open" }, 13f))
    root.addView(label(project.absolutePath, 11f, "#9AA8B0"))
    root.addView(Button(requireContext()).apply {
      text = "Change Project"
      setOnClickListener { requireActivity().finish() }
    })
    root.addView(label(
        "Recent projects appear on the home screen after closing this project.",
        11f, "#6E7D86"))
    return scroll(root)
  }
}

/** Spck Search tab: find text across the project. */
class ProjectSearchFragment : Fragment() {
  override fun onCreateView(
      inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
    val root = column()
    root.addView(label("Search", 15f, "#2DD4BF"))
    val query = EditText(requireContext()).apply { hint = "Find in project" }
    val results = label("", 12f, "#9AA8B0")
    root.addView(query)
    root.addView(Button(requireContext()).apply {
      text = "Search"
      setOnClickListener {
        val term = query.text.toString().trim()
        if (term.isEmpty()) return@setOnClickListener
        results.text = "Searching…"
        thread {
          val project = File(GCProperties.userProject)
          val hits = mutableListOf<String>()
          project.walkTopDown()
              .onEnter { it.name !in setOf(".git", ".gradle", "build", ".idea", "node_modules") }
              .filter { it.isFile && it.length() < 1_000_000 }
              .forEach { file ->
                runCatching {
                  file.readLines().forEachIndexed { index, line ->
                    if (line.contains(term, ignoreCase = true) && hits.size < 100) {
                      hits.add("${file.relativeTo(project).path}:${index + 1}\n  ${line.trim().take(80)}")
                    }
                  }
                }
              }
          activity?.runOnUiThread {
            results.text = if (hits.isEmpty()) "No results for \"$term\""
                else hits.joinToString("\n\n")
          }
        }
      }
    })
    root.addView(results)
    return scroll(root)
  }
}

/** Spck Account tab — ours: the GitHub account used for Repository. */
class AccountFragment : Fragment() {
  override fun onCreateView(
      inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
    val prefs = PreferencesManager(requireContext())
    val root = column()
    root.addView(label("Account", 15f, "#2DD4BF"))
    val status = label("", 13f)
    fun refresh() {
      val username = prefs.getUsername()
      status.text = if (username.isNullOrEmpty()) "Not signed in to GitHub"
          else "Signed in as $username\n${prefs.getGitUserEmail()}"
    }
    refresh()
    root.addView(status)
    val usernameInput = EditText(requireContext()).apply { hint = "GitHub username" }
    val tokenInput = EditText(requireContext()).apply {
      hint = "Personal access token"
      inputType = android.text.InputType.TYPE_CLASS_TEXT or
          android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
    }
    root.addView(usernameInput)
    root.addView(tokenInput)
    root.addView(Button(requireContext()).apply {
      text = "Sign In"
      setOnClickListener {
        val username = usernameInput.text.toString().trim()
        val token = tokenInput.text.toString().trim()
        if (username.isEmpty() || token.isEmpty()) {
          Toast.makeText(requireContext(), "Enter username and token", Toast.LENGTH_SHORT).show()
          return@setOnClickListener
        }
        prefs.setRememberCredentials(true)
        prefs.saveCredentials(username, token)
        prefs.setGitUserName(username)
        tokenInput.text.clear()
        refresh()
        Toast.makeText(requireContext(), "Signed in as $username", Toast.LENGTH_SHORT).show()
      }
    })
    root.addView(Button(requireContext()).apply {
      text = "Sign Out"
      setOnClickListener {
        prefs.setRememberCredentials(false)
        refresh()
      }
    })
    root.addView(label(
        "Credentials are stored encrypted on this device and used by Repository push/pull.",
        11f, "#6E7D86"))
    return scroll(root)
  }
}
