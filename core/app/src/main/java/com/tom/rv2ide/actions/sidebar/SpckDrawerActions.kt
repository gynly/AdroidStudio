package com.tom.rv2ide.actions.sidebar

import android.content.Context
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.tom.rv2ide.R
import com.tom.rv2ide.fragments.sidebar.AccountFragment
import com.tom.rv2ide.fragments.sidebar.NavigationFragment
import com.tom.rv2ide.fragments.sidebar.ProjectSearchFragment
import kotlin.reflect.KClass

/** Spck drawer: Navigation tab. */
class NavigationSidebarAction(context: Context, override val order: Int) :
    AbstractSidebarAction() {
  companion object { const val ID = "ide.editor.sidebar.navigation" }
  override val id: String = ID
  override val fragmentClass: KClass<out Fragment> = NavigationFragment::class
  init {
    label = "Navigation"
    icon = ContextCompat.getDrawable(context, R.drawable.ic_folder)
    iconRes = R.drawable.ic_folder
  }
}

/** Spck drawer: Search tab. */
class SearchSidebarAction(context: Context, override val order: Int) :
    AbstractSidebarAction() {
  companion object { const val ID = "ide.editor.sidebar.search" }
  override val id: String = ID
  override val fragmentClass: KClass<out Fragment> = ProjectSearchFragment::class
  init {
    label = "Search"
    icon = ContextCompat.getDrawable(context, R.drawable.ic_search)
    iconRes = R.drawable.ic_search
  }
}

/** Spck drawer: Account tab (our GitHub account). */
class AccountSidebarAction(context: Context, override val order: Int) :
    AbstractSidebarAction() {
  companion object { const val ID = "ide.editor.sidebar.account" }
  override val id: String = ID
  override val fragmentClass: KClass<out Fragment> = AccountFragment::class
  init {
    label = "Account"
    icon = ContextCompat.getDrawable(context, R.drawable.ic_account)
    iconRes = R.drawable.ic_account
  }
}
