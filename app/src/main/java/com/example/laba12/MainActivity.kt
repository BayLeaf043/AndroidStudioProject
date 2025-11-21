package com.example.laba12

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.laba12.databinding.ActivityMainBinding
import androidx.drawerlayout.widget.DrawerLayout
import androidx.appcompat.app.ActionBarDrawerToggle

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var drawerToggle: ActionBarDrawerToggle

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        drawerToggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            binding.toolbar,
            R.string.open_drawer,
            R.string.close_drawer
        )
        binding.drawerLayout.addDrawerListener(drawerToggle)
        drawerToggle.syncState()

        if (savedInstanceState == null) {
            openListFragment(TaskListFragment.FILTER_ALL)
        }

        val fabAdd = findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.fabAdd)
        fabAdd.setOnClickListener {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, AddTaskFragment())
                .addToBackStack(null)
                .commit()
        }

        binding.navView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {

                R.id.navAll -> {
                    openListFragment(TaskListFragment.FILTER_ALL)
                    true
                }

                R.id.navCompleted -> {
                    openListFragment(TaskListFragment.FILTER_COMPLETED)
                    true
                }

                R.id.navUncompleted -> {
                    openListFragment(TaskListFragment.FILTER_UNCOMPLETED)
                    true
                }

                R.id.navWork -> {
                    openListFragment(TaskListFragment.FILTER_WORK)
                    true
                }

                R.id.navStudy -> {
                    openListFragment(TaskListFragment.FILTER_STUDY)
                    true
                }

                R.id.navPersonal -> {
                    openListFragment(TaskListFragment.FILTER_PERSONAL)
                    true
                }

                else -> false
            }
        }

    }

    private fun openListFragment(filter: String) {
        val fragment = TaskListFragment.newInstance(filter)

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()

        binding.drawerLayout.closeDrawers()
    }
    fun setDrawerEnabled(enabled: Boolean) {
        val drawer = findViewById<DrawerLayout>(R.id.drawerLayout)
        drawer.setDrawerLockMode(
            if (enabled) DrawerLayout.LOCK_MODE_UNLOCKED
            else DrawerLayout.LOCK_MODE_LOCKED_CLOSED
        )
    }
}