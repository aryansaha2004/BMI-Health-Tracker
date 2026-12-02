package com.aryan.bmicalculator

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.util.Locale

class ProfileActivity : AppCompatActivity() {

    private lateinit var btnHome: Button
    private lateinit var btnHistory: Button
    private lateinit var btnProfile: Button
    private lateinit var btnEditProfile: Button

    private lateinit var tvProfileName: TextView
    private lateinit var tvProfileAge: TextView
    private lateinit var tvProfileGender: TextView
    private lateinit var tvLatestBMI: TextView
    private lateinit var tvProfileStatus: TextView

    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_profile)

        btnHome = findViewById(R.id.btnHome)
        btnHistory = findViewById(R.id.btnHistory)
        btnProfile = findViewById(R.id.btnProfile)
        btnEditProfile = findViewById(R.id.btnEditProfile)

        tvProfileName = findViewById(R.id.tvProfileName)
        tvProfileAge = findViewById(R.id.tvProfileAge)
        tvProfileGender = findViewById(R.id.tvProfileGender)
        tvLatestBMI = findViewById(R.id.tvLatestBMI)
        tvProfileStatus = findViewById(R.id.tvProfileStatus)

        database = AppDatabase.getDatabase(this)

        btnHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        btnHistory.setOnClickListener {
            val intent = Intent(this, HistoryActivity::class.java)
            startActivity(intent)
            finish()
        }

        btnProfile.setOnClickListener {
            // Already on Profile
        }

        btnEditProfile.setOnClickListener {
            val intent = Intent(
                this,
                ProfileSetupActivity::class.java
            )

            startActivity(intent)
        }

        loadProfile()
    }

    override fun onResume() {
        super.onResume()
        loadProfile()
    }

    private fun loadProfile() {

        lifecycleScope.launch {

            val profile =
                database.userProfileDao()
                    .getLatestProfile()

            if (profile == null) {

                runOnUiThread {

                    tvProfileName.text =
                        getString(
                            R.string.no_profile_information
                        )

                    tvProfileAge.text = "-"

                    tvProfileGender.text = "-"

                    tvLatestBMI.text = "-"

                    tvProfileStatus.text =
                        getString(
                            R.string.create_profile_first
                        )
                }

                return@launch
            }

            val records =
                database.bmiRecordDao()
                    .getRecordsByUser(profile.id)

            runOnUiThread {

                tvProfileName.text =
                    profile.name

                tvProfileAge.text =
                    profile.age.toString()

                tvProfileGender.text =
                    profile.gender

                if (records.isNotEmpty()) {

                    val latestRecord =
                        records[0]

                    tvLatestBMI.text =
                        String.format(
                            Locale.US,
                            "%.2f",
                            latestRecord.bmi
                        )

                    tvProfileStatus.text =
                        latestRecord.category

                } else {

                    tvLatestBMI.text = "-"

                    tvProfileStatus.text =
                        getString(
                            R.string.no_bmi_calculation_yet
                        )
                }
            }
        }
    }
}