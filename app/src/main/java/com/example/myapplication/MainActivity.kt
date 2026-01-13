package com.example.myapplication

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import kotlinx.coroutines.*

/**
 * Main activity of the application that handles student data entry.
 * It provides a user interface to input student details and save them to the database.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var db: StudentDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = StudentDatabase.getDatabase(this)

        val etName = findViewById<EditText>(R.id.etName)
        val etRoll = findViewById<EditText>(R.id.etRoll)
        val etClass = findViewById<EditText>(R.id.etClass)
        val btnAdd = findViewById<Button>(R.id.btnAdd)
        val btnView = findViewById<Button>(R.id.btnView)
        val btnUpdate = findViewById<Button>(R.id.btnUpdate)
        val btnDelete = findViewById<Button>(R.id.btnDelete)

        btnAdd.setOnClickListener {
            val student = Student(
                name = etName.text.toString(),
                roll = etRoll.text.toString(),
                studentClass = etClass.text.toString()
            )

            CoroutineScope(Dispatchers.IO).launch {
                db.studentDao().insert(student)
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "Student Added", Toast.LENGTH_SHORT).show()
                    clearFields(etName, etRoll, etClass)
                }
            }
        }

        btnView.setOnClickListener {
            val roll = etRoll.text.toString()
            if (roll.isNotEmpty()) {
                CoroutineScope(Dispatchers.IO).launch {
                    val student = db.studentDao().getStudentByRoll(roll=roll)
                    withContext(Dispatchers.Main) {
                        if (student != null) {
                            etName.setText(student.name)
                            etClass.setText(student.studentClass)
                        } else {
                            Toast.makeText(this@MainActivity, "Student not found", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } else {
                Toast.makeText(this, "Please enter Roll Number", Toast.LENGTH_SHORT).show()
            }
        }

        btnUpdate.setOnClickListener {
            val roll = etRoll.text.toString()
            if (roll.isNotEmpty()) {
                CoroutineScope(Dispatchers.IO).launch {
                    val existingStudent = db.studentDao().getStudentByRoll(roll= roll)
                    if (existingStudent != null) {
                        val updatedStudent = existingStudent.copy(
                            name = etName.text.toString(),
                            studentClass = etClass.text.toString()
                        )
                        db.studentDao().update(updatedStudent)
                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@MainActivity, "Student Updated", Toast.LENGTH_SHORT).show()
                            clearFields(etName, etRoll, etClass)
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@MainActivity, "Student not found to update", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } else {
                Toast.makeText(this, "Please enter Roll Number", Toast.LENGTH_SHORT).show()
            }
        }

        btnDelete.setOnClickListener {
            val roll = etRoll.text.toString()
            if (roll.isNotEmpty()) {
                CoroutineScope(Dispatchers.IO).launch {
                    val student = db.studentDao().getStudentByRoll(roll = roll)
                    if (student != null) {
                        db.studentDao().delete(student)
                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@MainActivity, "Student Deleted", Toast.LENGTH_SHORT).show()
                            clearFields(etName, etRoll, etClass)
                        }
                    } else {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@MainActivity, "Student not found to delete", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } else {
                Toast.makeText(this, "Please enter Roll Number", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun clearFields(vararg editTexts: EditText) {
        editTexts.forEach { it.text.clear() }
    }
}
