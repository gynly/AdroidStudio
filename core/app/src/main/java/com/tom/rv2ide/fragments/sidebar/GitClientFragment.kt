package com.tom.rv2ide.fragments.sidebar

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.tom.rv2ide.R
import com.tom.rv2ide.configurations.GCProperties
import com.tom.rv2ide.databinding.FragmentGitClientBinding
import com.tom.rv2ide.viewmodel.GitViewModel
import com.tom.rv2ide.viewmodel.RepositoryStatus
import com.tom.rv2ide.fragments.*
import com.tom.rv2ide.utils.EditorSidebarActions
import android.content.Intent
import android.net.Uri
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.tom.rv2ide.utils.PreferencesManager

class GitClientFragment : Fragment() {
    
    private var _binding: FragmentGitClientBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: GitViewModel by activityViewModels()
    
    private var hasInitialized = false
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGitClientBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        if (!hasInitialized) {
            viewModel.checkRepositoryStatus(GCProperties.userProject)
            setupObservers()
        } else {
            val currentStatus = viewModel.repositoryStatus.value
            when (currentStatus) {
                RepositoryStatus.INITIALIZED, RepositoryStatus.OPENED -> {
                    showMainContent()
                }
                else -> {
                    showInitScreen()
                }
            }
        }
    }
    
    private fun setupObservers() {
        viewModel.isRepositoryInitialized.observe(viewLifecycleOwner) { initialized ->
            if (initialized && !hasInitialized) {
                viewModel.openExistingRepository(GCProperties.userProject)
            } else if (!initialized && !hasInitialized) {
                showInitScreen()
            }
        }
        
        viewModel.repositoryStatus.observe(viewLifecycleOwner) { status ->
            when (status) {
                RepositoryStatus.INITIALIZED, RepositoryStatus.OPENED -> {
                    if (!hasInitialized) {
                        hasInitialized = true
                        showMainContent()
                        viewModel.refreshAll()
                    }
                }
                RepositoryStatus.ERROR -> {
                    hasInitialized = false
                    showInitScreen()
                }
                else -> {}
            }
        }
    }
    
    private fun showInitScreen() {
        binding.navigationRail.visibility = View.GONE
        binding.viewPager.visibility = View.GONE
        binding.repositoryHeader.visibility = View.GONE
        binding.commitPushBar.visibility = View.GONE
        
        childFragmentManager.beginTransaction()
            .replace(R.id.containerInit, InitFragment())
            .commit()
        
        binding.containerInit.visibility = View.VISIBLE
    }
    
    private fun showMainContent() {
        binding.containerInit.visibility = View.GONE
        binding.navigationRail.visibility = View.VISIBLE
        binding.viewPager.visibility = View.VISIBLE
        binding.repositoryHeader.visibility = View.VISIBLE
        binding.commitPushBar.visibility = View.VISIBLE

        setupViewPager()
        setupNavigationRail()
        setupSpckRepositoryBar()
    }

    // Spck-style Repository: branch header + Commit/Push bar + branch sheet.
    private fun setupSpckRepositoryBar() {
        viewModel.currentBranch.observe(viewLifecycleOwner) { branch ->
            binding.branchName.text = "⎇ " + (branch ?: "branch")
        }
        binding.commitButton.setOnClickListener { showCommitAllDialog() }
        binding.pushButton.setOnClickListener { pushWithCredentials() }
        binding.branchSheetButton.setOnClickListener { showBranchSheet() }
        binding.branchName.setOnClickListener { showBranchSheet() }
    }

    private fun credentials(): Pair<String?, String?> {
        val prefs = PreferencesManager(requireContext())
        return prefs.getUsername() to prefs.getPassword()
    }

    private fun pushWithCredentials() {
        val (username, token) = credentials()
        if (username.isNullOrBlank() || token.isNullOrBlank()) {
            showCredentialsDialog { pushWithCredentials() }
            return
        }
        viewModel.push(username = username, password = token)
        toast("Pushing…")
    }

    private fun showCommitAllDialog() {
        val input = EditText(requireContext()).apply { hint = "Commit message" }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Commit All")
            .setView(input)
            .setPositiveButton("Commit") { _, _ ->
                val message = input.text.toString().trim()
                if (message.isEmpty()) {
                    toast("Commit message cannot be empty")
                } else {
                    val prefs = PreferencesManager(requireContext())
                    viewModel.stageAllFiles()
                    viewModel.commit(message, prefs.getGitUserName(), prefs.getGitUserEmail())
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showCredentialsDialog(onSaved: (() -> Unit)? = null) {
        val prefs = PreferencesManager(requireContext())
        val usernameInput = EditText(requireContext()).apply {
            hint = "GitHub username"
            setText(prefs.getUsername() ?: "")
        }
        val tokenInput = EditText(requireContext()).apply {
            hint = "GitHub token (personal access token)"
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 16, 48, 0)
            addView(usernameInput)
            addView(tokenInput)
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Git Credentials")
            .setMessage("Stored encrypted on this device only.")
            .setView(container)
            .setPositiveButton("Save") { _, _ ->
                prefs.setRememberCredentials(true)
                prefs.saveCredentials(
                    usernameInput.text.toString().trim(),
                    tokenInput.text.toString().trim()
                )
                toast("Credentials saved")
                onSaved?.invoke()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showBranchSheet() {
        val branch = viewModel.currentBranch.value ?: "branch"
        val actions = arrayOf(
            "Commit All", "Fetch", "Pull", "Push", "Checkout Commit",
            "Create Pull Request", "Git Credentials", "Revert All"
        )
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("⎇ $branch")
            .setItems(actions) { _, which ->
                when (actions[which]) {
                    "Commit All" -> showCommitAllDialog()
                    "Fetch" -> {
                        val (u, t) = credentials()
                        viewModel.fetch(username = u, password = t); toast("Fetching…")
                    }
                    "Pull" -> {
                        val (u, t) = credentials()
                        viewModel.pull(username = u, password = t); toast("Pulling…")
                    }
                    "Push" -> pushWithCredentials()
                    "Checkout Commit" -> showCheckoutDialog()
                    "Create Pull Request" -> openPullRequestPage(branch)
                    "Git Credentials" -> showCredentialsDialog()
                    "Revert All" -> confirmRevertAll()
                }
            }
            .show()
    }

    private fun showCheckoutDialog() {
        val branches = viewModel.branches.value ?: emptyList()
        if (branches.isEmpty()) {
            toast("No branches found")
            return
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Checkout")
            .setItems(branches.toTypedArray()) { _, which ->
                viewModel.checkoutBranch(branches[which])
                toast("Checked out " + branches[which])
            }
            .show()
    }

    private fun openPullRequestPage(branch: String) {
        val remote = viewModel.remotes.value?.firstOrNull()?.fetchUrl
        val repoPath = remote
            ?.removeSuffix(".git")
            ?.substringAfter("github.com/", "")
            ?.substringAfter("github.com:", "")
        if (repoPath.isNullOrBlank() || !repoPath.contains("/")) {
            toast("No GitHub remote found")
            return
        }
        val url = "https://github.com/$repoPath/compare/$branch?expand=1"
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    private fun confirmRevertAll() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Revert All")
            .setMessage("Discard all uncommitted changes? This cannot be undone.")
            .setPositiveButton("Revert All") { _, _ ->
                viewModel.changedFiles.value?.forEach { viewModel.discardChanges(it.path) }
                toast("All changes reverted")
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun toast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }
    
    private fun setupViewPager() {
        if (binding.viewPager.adapter == null) {
            val adapter = ViewPagerAdapter(this)
            binding.viewPager.adapter = adapter
        }
    }
    
    private fun setupNavigationRail() {
        binding.navigationRail.menu.clear()
        binding.navigationRail.inflateMenu(R.menu.navigation_rail_menu)
        
        binding.navigationRail.selectedItemId = R.id.nav_changes
        
        binding.navigationRail.setOnItemSelectedListener { item ->
            val position = when (item.itemId) {
                R.id.nav_changes -> 0
                R.id.nav_history -> 1
                R.id.nav_branches -> 2
                R.id.nav_remotes -> 3
                R.id.nav_settings -> 4
                else -> 0
            }
            binding.viewPager.currentItem = position
            true
        }
        
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                val itemId = when (position) {
                    0 -> R.id.nav_changes
                    1 -> R.id.nav_history
                    2 -> R.id.nav_branches
                    3 -> R.id.nav_remotes
                    4 -> R.id.nav_settings
                    else -> R.id.nav_changes
                }
                binding.navigationRail.selectedItemId = itemId
            }
        })
    }
    
    private inner class ViewPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
        override fun getItemCount(): Int = 5
        
        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> ChangesFragment()
                1 -> HistoryFragment()
                2 -> BranchesFragment()
                3 -> RemotesFragment()
                4 -> SettingsFragment()
                else -> ChangesFragment()
            }
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
    
    override fun onDestroy() {
        super.onDestroy()
        EditorSidebarActions.removeFragmentFromCache("ide.editor.sidebar.gitclient")
    }
}