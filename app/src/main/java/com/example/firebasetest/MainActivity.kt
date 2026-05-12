package com.example.firebasetest

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.TopAppBar
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firebasetest.ui.theme.FirebaseTestTheme
import com.example.firebasetest.ui.theme.greenColor
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.jvm.java

class MainActivity : ComponentActivity() {

    @SuppressLint("UnrememberedMutableState")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FirebaseTestTheme(){
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Scaffold(
                        topBar = {
                            TopAppBar(
                                backgroundColor = greenColor,
                                title = {
                                    Text(
                                        text = "Quản lý khóa học",
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center,
                                        color = Color.White
                                    )
                                }
                            )
                        }
                    ) { innerPadding ->
                        Box(modifier = Modifier.padding(innerPadding)) {
                            FirebaseUI(LocalContext.current)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FirebaseUI(context: Context) {

    // Các state cho từng trường nhập liệu
    val courseID = remember{ mutableStateOf("")}
    val courseName = remember { mutableStateOf("") }
    val courseDuration = remember { mutableStateOf("") }
    val courseDescription = remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth()
            .background(Color.White),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Thêm khóa học mới",
            style = MaterialTheme.typography.titleLarge,
            color = greenColor,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Trường nhập tên khóa học
        TextField(
            value = courseName.value,
            onValueChange = { courseName.value = it },
            placeholder = { Text(text = "Nhập tên khóa học") },
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            textStyle = TextStyle(color = Color.Black, fontSize = 15.sp),
            singleLine = true,
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Trường nhập thời lượng
        TextField(
            value = courseDuration.value,
            onValueChange = { courseDuration.value = it },
            placeholder = { Text(text = "Nhập thời lượng khóa học") },
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            textStyle = TextStyle(color = Color.Black, fontSize = 15.sp),
            singleLine = true,
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Trường nhập mô tả
        TextField(
            value = courseDescription.value,
            onValueChange = { courseDescription.value = it },
            placeholder = { Text(text = "Nhập mô tả khóa học") },
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            textStyle = TextStyle(color = Color.Black, fontSize = 15.sp),
            singleLine = true,
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Nút thêm dữ liệu
        Button(
            onClick = {
                when {
                    TextUtils.isEmpty(courseName.value) ->
                        Toast.makeText(context, "Vui lòng nhập tên khóa học", Toast.LENGTH_SHORT).show()
                    TextUtils.isEmpty(courseDuration.value) ->
                        Toast.makeText(context, "Vui lòng nhập thời lượng", Toast.LENGTH_SHORT).show()
                    TextUtils.isEmpty(courseDescription.value) ->
                        Toast.makeText(context, "Vui lòng nhập mô tả", Toast.LENGTH_SHORT).show()
                    else -> {
                        addDataToFirebase(
                            courseID.value,
                            courseName.value,
                            courseDuration.value,
                            courseDescription.value,
                            context
                        )
                        // Xóa trường nhập sau khi thêm thành công
                        courseName.value = ""
                        courseDuration.value = ""
                        courseDescription.value = ""
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = greenColor)
        ) {
            Text(text = "Thêm dữ liệu", modifier = Modifier.padding(8.dp))
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Nút xem danh sách
        Button(
            onClick = {
                context.startActivity(Intent(context, CourseDetailsActivity::class.java))
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(text = "Xem danh sách", modifier = Modifier.padding(8.dp))
        }
    }
}

// Hàm thêm dữ liệu lên Firebase Firestore
fun addDataToFirebase(
    courseID: String,
    courseName: String,
    courseDuration: String,
    courseDescription: String,
    context: Context
) {
    val db: FirebaseFirestore = FirebaseFirestore.getInstance()
    val dbCourses: CollectionReference = db.collection("Courses")

    // Tạo đối tượng Course (courseID để trống, Firestore sẽ tự tạo ID)
    val course = Course(
        courseName, courseDuration, courseDescription, courseID
    )

    // Thêm document vào Firestore
    dbCourses.add(course)
        .addOnSuccessListener {
            Toast.makeText(
                context, "Your Course has bên added to Firebase Firestore",Toast.LENGTH_SHORT
            ).show()

        }
        .addOnFailureListener { e ->
            Toast.makeText(
                context,
                "Thêm thất bại: $e",
                Toast.LENGTH_SHORT
            ).show()
        }
}