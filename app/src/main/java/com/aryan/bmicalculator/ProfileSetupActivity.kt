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

class ProfileSetupActivity : AppCompatActivity() {

    private lateinit var etProfileName: EditText
    private lateinit var etProfileAge: EditText
    private lateinit var rgProfileGender: RadioGroup

    private lateinit var btnSaveProfile: Button
    private lateinit var btnBack: Button

    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_profile_setup)

        etProfileName =
            findViewById(R.id.etProfileName)

        etProfileAge =
            findViewById(R.id.etProfileAge)

        rgProfileGender =
            findViewById(R.id.rgProfileGender)

        btnSaveProfile =
            findViewById(R.id.btnSaveProfile)

        btnBack =
            findViewById(R.id.btnBack)

        database =
            AppDatabase.getDatabase(this)

        loadExistingProfile()

        btnSaveProfile.setOnClickListener {
            saveProfile()
        }

        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun loadExistingProfile() {

        lifecycleScope.launch {

            val existingProfile =
                database.userProfileDao()
                    .getLatestProfile()

            if (existingProfile != null) {

                runOnUiThread {

                    etProfileName.setText(
                        existingProfile.name
                    )

                    etProfileAge.setText(
                        existingProfile.age.toString()
                    )

                    when (existingProfile.gender) {

                        getString(R.string.male) -> {
                            rgProfileGender
                                .check(R.id.rbProfileMale)
                        }

                        getString(R.string.female) -> {
                            rgProfileGender
                                .check(R.id.rbProfileFemale)
                        }

                        else -> {
                            rgProfileGender.clearCheck()
                        }
                    }
                }
            }
        }
    }

    private fun saveProfile() {

        val name =
            etProfileName.text.toString().trim()

        val ageText =
            etProfileAge.text.toString().trim()

        if (name.isEmpty()) {

            etProfileName.error =
                getString(R.string.error_name)

            etProfileName.requestFocus()

            return
        }

        if (ageText.isEmpty()) {

            etProfileAge.error =
                getString(R.string.error_age)

            etProfileAge.requestFocus()

            return
        }

        val age =
            ageText.toIntOrNull()

        if (age == null || age <= 0) {

            etProfileAge.error =
                getString(R.string.error_age)

            etProfileAge.requestFocus()

            return
        }

        val selectedGenderId =
            rgProfileGender.checkedRadioButtonId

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

        lifecycleScope.launch {

            val existingProfile =
                database.userProfileDao()
                    .getLatestProfile()

            if (existingProfile == null) {

                database.userProfileDao()
                    .insert(
                        UserProfile(
                            name = name,
                            age = age,
                            gender = gender
                        )
                    )

            } else {

                database.userProfileDao()
                    .update(
                        existingProfile.copy(
                            name = name,
                            age = age,
                            gender = gender
                        )
                    )
            }

            runOnUiThread {

                Toast.makeText(
                    this@ProfileSetupActivity,
                    "Profile saved successfully",
                    Toast.LENGTH_SHORT
                ).show()

                val intent =
                    Intent(
                        this@ProfileSetupActivity,
                        MainActivity::class.java
                    )

                intent.flags =
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP

                startActivity(intent)

                finish()
            }
        }
    }
}