package com.aryan.bmicalculator

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etAge: EditText
    private lateinit var rgGender: RadioGroup
    private lateinit var etHeight: EditText
    private lateinit var etWeight: EditText

    private lateinit var btnCalculate: Button
    private lateinit var btnReset: Button

    private lateinit var btnHome: Button
    private lateinit var btnHistory: Button
    private lateinit var btnProfile: Button

    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        // Input fields
        etName = findViewById(R.id.etName)
        etAge = findViewById(R.id.etAge)
        rgGender = findViewById(R.id.rgGender)
        etHeight = findViewById(R.id.etHeight)
        etWeight = findViewById(R.id.etWeight)

        // Buttons
        btnCalculate = findViewById(R.id.btnCalculate)
        btnReset = findViewById(R.id.btnReset)

        // Bottom navigation
        btnHome = findViewById(R.id.btnHome)
        btnHistory = findViewById(R.id.btnHistory)
        btnProfile = findViewById(R.id.btnProfile)

        // Database
        database = AppDatabase.getDatabase(this)

        // Calculate
        btnCalculate.setOnClickListener {
            calculateBMI()
        }

        // Reset
        btnReset.setOnClickListener {
            resetFields()
        }

        // Home
        btnHome.setOnClickListener {
            // Already on Home
        }

        // History
        btnHistory.setOnClickListener {
            val intent = Intent(
                this,
                HistoryActivity::class.java
            )
            startActivity(intent)
        }

        // Profile
        btnProfile.setOnClickListener {
            val intent = Intent(
                this,
                ProfileActivity::class.java
            )
            startActivity(intent)
        }

        // Reset fields if requested
        if (intent.getBooleanExtra(
                "RESET_FIELDS",
                false
            )
        ) {
            resetFields()
        }
    }

    private fun calculateBMI() {

        val name =
            etName.text.toString().trim()

        val ageText =
            etAge.text.toString().trim()

        val heightText =
            etHeight.text.toString().trim()

        val weightText =
            etWeight.text.toString().trim()

        // Name validation
        if (name.isEmpty()) {

            etName.error =
                getString(R.string.error_name)

            etName.requestFocus()

            return
        }

        // Age validation
        if (ageText.isEmpty()) {

            etAge.error =
                getString(R.string.error_age)

            etAge.requestFocus()

            return
        }

        val age =
            ageText.toIntOrNull()

        if (age == null || age <= 0) {

            etAge.error =
                getString(R.string.error_age)

            etAge.requestFocus()

            return
        }

        // Height validation
        if (heightText.isEmpty()) {

            etHeight.error =
                getString(R.string.error_height)

            etHeight.requestFocus()

            return
        }

        val heightCm =
            heightText.toDoubleOrNull()

        if (heightCm == null || heightCm <= 0) {

            etHeight.error =
                getString(R.string.error_height)

            etHeight.requestFocus()

            return
        }

        // Weight validation
        if (weightText.isEmpty()) {

            etWeight.error =
                getString(R.string.error_weight)

            etWeight.requestFocus()

            return
        }

        val weight =
            weightText.toDoubleOrNull()

        if (weight == null || weight <= 0) {

            etWeight.error =
                getString(R.string.error_weight)

            etWeight.requestFocus()

            return
        }

        // Gender
        val selectedGenderId =
            rgGender.checkedRadioButtonId

        val gender =
            if (selectedGenderId != -1) {

                val selectedRadioButton =
                    findViewById<RadioButton>(
                        selectedGenderId
                    )

                selectedRadioButton.text.toString()

            } else {

                getString(
                    R.string.not_specified
                )
            }

        // BMI calculation
        val heightMeter =
            heightCm / 100.0

        val bmi =
            weight /
                    (heightMeter * heightMeter)

        // Category
        val category: String
        val healthTip: String

        when {

            bmi < 18.5 -> {

                category =
                    getString(
                        R.string.underweight
                    )

                healthTip =
                    getString(
                        R.string.tip_underweight
                    )
            }

            bmi < 25.0 -> {

                category =
                    getString(
                        R.string.normal_weight
                    )

                healthTip =
                    getString(
                        R.string.tip_normal
                    )
            }

            bmi < 30.0 -> {

                category =
                    getString(
                        R.string.overweight
                    )

                healthTip =
                    getString(
                        R.string.tip_overweight
                    )
            }

            else -> {

                category =
                    getString(
                        R.string.obese
                    )

                healthTip =
                    getString(
                        R.string.tip_obese
                    )
            }
        }

        // Healthy weight range
        val minHealthyWeight =
            18.5 *
                    heightMeter *
                    heightMeter

        val maxHealthyWeight =
            24.9 *
                    heightMeter *
                    heightMeter

        // Current date
        val currentDate =
            SimpleDateFormat(
                "dd-MM-yyyy HH:mm",
                Locale.getDefault()
            ).format(Date())

        // Save profile and BMI record
        lifecycleScope.launch {

            // Check existing profile
            var profile =
                database.userProfileDao()
                    .getLatestProfile()

            // Create profile if it doesn't exist
            if (profile == null) {

                val profileId =
                    database.userProfileDao()
                        .insert(
                            UserProfile(
                                name = name,
                                age = age,
                                gender = gender
                            )
                        )

                profile =
                    database.userProfileDao()
                        .getProfileById(
                            profileId.toInt()
                        )
            }

            if (profile != null) {

                // Create BMI record
                val bmiRecord =
                    BMIRecord(
                        userId = profile.id,
                        name = name,
                        age = age,
                        gender = gender,
                        height = heightCm,
                        weight = weight,
                        bmi = bmi,
                        category = category,
                        date = currentDate
                    )

                // Save BMI record
                database.bmiRecordDao()
                    .insert(bmiRecord)

                runOnUiThread {

                    Toast.makeText(
                        this@MainActivity,
                        getString(
                            R.string.bmi_saved
                        ),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        // Open Result screen
        val resultIntent =
            Intent(
                this,
                ResultActivity::class.java
            )

        resultIntent.putExtra(
            "name",
            name
        )

        resultIntent.putExtra(
            "age",
            age
        )

        resultIntent.putExtra(
            "gender",
            gender
        )

        resultIntent.putExtra(
            "height",
            heightCm
        )

        resultIntent.putExtra(
            "weight",
            weight
        )

        resultIntent.putExtra(
            "bmi",
            bmi
        )

        resultIntent.putExtra(
            "category",
            category
        )

        resultIntent.putExtra(
            "healthTip",
            healthTip
        )

        resultIntent.putExtra(
            "minHealthyWeight",
            minHealthyWeight
        )

        resultIntent.putExtra(
            "maxHealthyWeight",
            maxHealthyWeight
        )

        startActivity(resultIntent)
    }

    private fun resetFields() {

        etName.text.clear()

        etAge.text.clear()

        etHeight.text.clear()

        etWeight.text.clear()

        rgGender.clearCheck()

        etName.requestFocus()
    }

    override fun onNewIntent(
        intent: Intent
    ) {
        super.onNewIntent(intent)

        if (
            intent.getBooleanExtra(
                "RESET_FIELDS",
                false
            )
        ) {
            resetFields()
        }
    }
}