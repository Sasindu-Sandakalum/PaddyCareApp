package com.example.paddycareapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.imageview.ShapeableImageView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class MainActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance("https://finalpro-b5271-default-rtdb.firebaseio.com/")

        // 1. Verify Authentication
        if (auth.currentUser == null) {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        // 2. Setup UI
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        findViewById<ShapeableImageView>(R.id.ivProfile).setOnClickListener {
            startActivity(Intent(this, PersonalInfoActivity::class.java))
        }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)

        // 3. Load Initial Fragment (Home)
        if (savedInstanceState == null) {
            loadHomeFragment()
            bottomNav.selectedItemId = R.id.nav_home
        }

        // 4. Setup Bottom Navigation
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    loadHomeFragment()
                    true
                }
                R.id.nav_weather -> {
                    loadFragment(WeatherForecastFragment())
                    true
                }
                R.id.nav_scan -> {
                    loadFragment(ScanCropFragment())
                    true
                }
                R.id.nav_calculate -> {
                    startActivity(Intent(this, FertilizerCalculatorActivity::class.java))
                    false
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, PersonalInfoActivity::class.java))
                    false
                }
                else -> false
            }
        }

        // 5. Handle Header visibility on backstack changes
        supportFragmentManager.addOnBackStackChangedListener {
            val currentFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment)
            updateHeaderVisibility(currentFragment)
        }
    }

    private fun updateHeaderVisibility(fragment: Fragment?) {
        val headerLayout = findViewById<ConstraintLayout>(R.id.headerLayout)
        if (fragment is WeatherForecastFragment || fragment is ScanCropFragment) {
            headerLayout.visibility = View.GONE
        } else {
            headerLayout.visibility = View.VISIBLE
        }
    }

    private fun loadHomeFragment() {
        val currentUser = auth.currentUser
        val displayName = currentUser?.displayName ?: "User"
        
        // Initial load with display name from Auth
        loadFragment(HomeFragment.newInstance(displayName))
        
        // Asynchronous update from Database if available
        if (currentUser != null) {
            database.reference.child("users").child(currentUser.uid)
                .get().addOnSuccessListener { snapshot ->
                    if (snapshot.exists()) {
                        val name = snapshot.child("name").value as? String
                        if (name != null && name != displayName) {
                            // Update greeting with database name
                            loadFragment(HomeFragment.newInstance(name))
                        }
                    }
                }
        }
    }

    fun loadFragmentForScan() {
        loadFragment(ScanCropFragment())
        findViewById<BottomNavigationView>(R.id.bottomNavigation).selectedItemId = R.id.nav_scan
    }

    private fun loadFragment(fragment: Fragment) {
        updateHeaderVisibility(fragment)
        supportFragmentManager.beginTransaction()
            .replace(R.id.nav_host_fragment, fragment)
            .commit()
    }
}
