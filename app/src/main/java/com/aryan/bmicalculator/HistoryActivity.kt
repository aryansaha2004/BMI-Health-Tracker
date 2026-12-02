package com.aryan.bmicalculator

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.util.Locale

class HistoryActivity : AppCompatActivity() {

    private lateinit var btnHome: Button
    private lateinit var btnHistory: Button
    private lateinit var btnProfile: Button
    private lateinit var btnClearAll: Button

    private lateinit var historyContainer: LinearLayout
    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_history)

        btnHome = findViewById(R.id.btnHome)
        btnHistory = findViewById(R.id.btnHistory)
        btnProfile = findViewById(R.id.btnProfile)
        btnClearAll = findViewById(R.id.btnClearAll)

        historyContainer = findViewById(R.id.historyContainer)

        database = AppDatabase.getDatabase(this)

        btnHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        btnHistory.setOnClickListener {
            // Already on History screen
        }

        btnProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
            finish()
        }

        btnClearAll.setOnClickListener {
            showClearAllDialog()
        }

        loadHistory()
    }

    override fun onResume() {
        super.onResume()
        loadHistory()
    }

    private fun loadHistory() {

        lifecycleScope.launch {

            // Temporary: get latest user profile
            val profile =
                database.userProfileDao().getLatestProfile()

            if (profile == null) {

                runOnUiThread {
                    historyContainer.removeAllViews()
                    btnClearAll.isEnabled = false

                    val emptyText =
                        TextView(this@HistoryActivity)

                    emptyText.text =
                        "No BMI History Yet\n\nCreate your profile and calculate BMI first."

                    emptyText.textSize = 16f
                    emptyText.setTextColor(Color.DKGRAY)
                    emptyText.gravity = Gravity.CENTER

                    emptyText.setPadding(
                        20,
                        50,
                        20,
                        50
                    )

                    historyContainer.addView(emptyText)
                }

                return@launch
            }

            val records =
                database.bmiRecordDao()
                    .getRecordsByUser(profile.id)

            runOnUiThread {

                historyContainer.removeAllViews()

                if (records.isEmpty()) {

                    btnClearAll.isEnabled = false

                    val emptyText =
                        TextView(this@HistoryActivity)

                    emptyText.text =
                        "No BMI History Yet\n\nYour BMI calculation history will appear here."

                    emptyText.textSize = 16f
                    emptyText.setTextColor(Color.DKGRAY)
                    emptyText.gravity = Gravity.CENTER

                    emptyText.setPadding(
                        20,
                        50,
                        20,
                        50
                    )

                    historyContainer.addView(emptyText)

                } else {

                    btnClearAll.isEnabled = true

                    for (record in records) {
                        createHistoryCard(record)
                    }
                }
            }
        }
    }

    private fun createHistoryCard(record: BMIRecord) {

        val card = LinearLayout(this)

        card.orientation = LinearLayout.VERTICAL

        card.setPadding(
            20,
            20,
            20,
            20
        )

        card.setBackgroundResource(
            R.drawable.result_card_background
        )

        val layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        layoutParams.setMargins(
            0,
            0,
            0,
            16
        )

        card.layoutParams = layoutParams

        val nameText = TextView(this)

        nameText.text = record.name
        nameText.textSize = 19f
        nameText.setTextColor(
            Color.rgb(23, 43, 77)
        )

        nameText.setTypeface(
            null,
            Typeface.BOLD
        )

        val bmiText = TextView(this)

        bmiText.text = String.format(
            Locale.US,
            "BMI: %.2f",
            record.bmi
        )

        bmiText.textSize = 17f
        bmiText.setTextColor(Color.DKGRAY)

        val categoryText = TextView(this)

        categoryText.text =
            "Category: ${record.category}"

        categoryText.textSize = 15f
        categoryText.setTextColor(Color.DKGRAY)

        val detailsText = TextView(this)

        detailsText.text =
            "Age: ${record.age}   |   Gender: ${record.gender}"

        detailsText.textSize = 14f
        detailsText.setTextColor(Color.GRAY)

        val bodyText = TextView(this)

        bodyText.text = String.format(
            Locale.US,
            "Height: %.1f cm   |   Weight: %.1f kg",
            record.height,
            record.weight
        )

        bodyText.textSize = 14f
        bodyText.setTextColor(Color.GRAY)

        val dateText = TextView(this)

        dateText.text =
            "Date: ${record.date}"

        dateText.textSize = 13f
        dateText.setTextColor(Color.GRAY)

        val deleteButton = Button(this)

        deleteButton.text = "DELETE"
        deleteButton.textSize = 12f
        deleteButton.setTextColor(Color.WHITE)

        deleteButton.backgroundTintList =
            android.content.res.ColorStateList.valueOf(
                Color.rgb(211, 47, 47)
            )

        val deleteParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            50
        )

        deleteParams.setMargins(
            0,
            12,
            0,
            0
        )

        deleteButton.layoutParams =
            deleteParams

        deleteButton.setOnClickListener {
            showDeleteDialog(record)
        }

        card.addView(nameText)
        card.addView(bmiText)
        card.addView(categoryText)
        card.addView(detailsText)
        card.addView(bodyText)
        card.addView(dateText)
        card.addView(deleteButton)

        historyContainer.addView(card)
    }

    private fun showDeleteDialog(record: BMIRecord) {

        AlertDialog.Builder(this)
            .setTitle("Delete BMI Record?")
            .setMessage(
                "Are you sure you want to delete the BMI record for ${record.name}?"
            )
            .setNegativeButton(
                "Cancel",
                null
            )
            .setPositiveButton(
                "Delete"
            ) { _, _ ->

                lifecycleScope.launch {

                    database.bmiRecordDao()
                        .delete(record)

                    runOnUiThread {
                        loadHistory()
                    }
                }
            }
            .show()
    }

    private fun showClearAllDialog() {

        AlertDialog.Builder(this)
            .setTitle("Clear All History?")
            .setMessage(
                "This will permanently delete all BMI history records for this profile."
            )
            .setNegativeButton(
                "Cancel",
                null
            )
            .setPositiveButton(
                "Clear All"
            ) { _, _ ->

                lifecycleScope.launch {

                    val profile =
                        database.userProfileDao()
                            .getLatestProfile()

                    if (profile != null) {

                        database.bmiRecordDao()
                            .deleteAllByUser(profile.id)
                    }

                    runOnUiThread {
                        loadHistory()
                    }
                }
            }
            .show()
    }
}