package com.muthoka.chamaconnect.ui.theme.screens.createchama

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.muthoka.chamaconnect.navigation.ROUTE_CREATECHAMA

// Data class to hold member details temporarily
data class Member(val name: String, val phone: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateChamaScreen(navController: NavHostController) {
    val context = LocalContext.current
    var chamaName by remember { mutableStateOf("") }
    var memberNameInput by remember { mutableStateOf("") }
    var memberPhoneInput by remember { mutableStateOf("") }
    val memberList = remember { mutableStateListOf<Member>() }
    var isLoading by remember { mutableStateOf(false) }

    // Muted, faint gradient
    val gradient = Brush.verticalGradient(
        colors = listOf(Color(0xFFF8F4FF), Color(0xFFFFFFFF))
    )
    val mutedPurple = Color(0xFF9575CD)
    val deepMutedPurple = Color(0xFF5E35B1)

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Setup New Chama", fontWeight = FontWeight.Bold, color = deepMutedPurple) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        containerColor = Color.White
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().background(gradient).padding(padding)) {
            Column(modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)) {

                // Step 1: Chama Name
                Text("General Information", fontWeight = FontWeight.Medium, color = mutedPurple, fontSize = 16.sp)
                OutlinedTextField(
                    value = chamaName,
                    onValueChange = { chamaName = it },
                    label = { Text("Chama Name") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = mutedPurple,
                        focusedLabelColor = mutedPurple,
                        unfocusedBorderColor = mutedPurple.copy(alpha = 0.5f)
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Step 2: Add Members
                Text("Add Founding Members (Min 3)", fontWeight = FontWeight.Medium, color = mutedPurple, fontSize = 16.sp)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.8f)),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = memberNameInput,
                                onValueChange = { memberNameInput = it },
                                label = { Text("Name") },
                                modifier = Modifier.weight(1.1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = mutedPurple)
                            )
                            OutlinedTextField(
                                value = memberPhoneInput,
                                onValueChange = { memberPhoneInput = it },
                                label = { Text("Phone") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier.weight(0.9f),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = mutedPurple)
                            )
                        }
                        Button(
                            onClick = {
                                val trimmedName = memberNameInput.trim()
                                val trimmedPhone = memberPhoneInput.trim()
                                if (trimmedName.isNotBlank() && trimmedPhone.isNotBlank()) {
                                    memberList.add(Member(trimmedName, trimmedPhone))
                                    memberNameInput = ""; memberPhoneInput = ""
                                } else {
                                    Toast.makeText(context, "Enter both name and phone", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = mutedPurple)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Add Member", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                // Step 3: Member List
                Text("Current List (${memberList.size})", fontWeight = FontWeight.Normal, color = Color.Gray, fontSize = 13.sp)
                LazyColumn(modifier = Modifier.weight(1f).padding(vertical = 4.dp)) {
                    itemsIndexed(memberList) { index, member ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.6f))
                        ) {
                            ListItem(
                                headlineContent = { Text(member.name, fontWeight = FontWeight.SemiBold, color = deepMutedPurple) },
                                supportingContent = { Text(member.phone, color = Color.Gray, fontSize = 12.sp) },
                                trailingContent = {
                                    IconButton(onClick = { memberList.removeAt(index) }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Color(0xFFE57373), modifier = Modifier.size(20.dp))
                                    }
                                },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Final Action
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = !isLoading,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = deepMutedPurple),
                    onClick = {
                        if (chamaName.isBlank()) {
                            Toast.makeText(context, "Please enter a Chama name", Toast.LENGTH_SHORT).show()
                        } else if (memberList.size < 3) {
                            Toast.makeText(context, "Please add at least 3 members", Toast.LENGTH_SHORT).show()
                        } else {
                            isLoading = true
                            val db = FirebaseFirestore.getInstance()
                            saveChamaAndMembers(chamaName.trim(), memberList, db, navController, context) {
                                isLoading = false
                            }
                        }
                    }
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text("Create Group", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

fun saveChamaAndMembers(
    chamaName: String,
    members: List<Member>,
    db: FirebaseFirestore,
    navController: NavController,
    context: android.content.Context,
    onComplete: () -> Unit
) {
    val batch = db.batch()

    val chamaRef = db.collection("Chamas").document(chamaName)
    val chamaData = hashMapOf(
        "chamaName" to chamaName,
        "createdAt" to Timestamp.now(),
        "totalMoney" to 0.0,
        "rotationDuration" to "Monthly",
        "amountPerMember" to 0.0,
        "currentRotationIndex" to 0
    )
    batch.set(chamaRef, chamaData)

    members.forEach { member ->
        val tPhone = member.phone.trim()
        val tChama = chamaName.trim()
        val memberId = "${tPhone}_$tChama"
        val memberRef = db.collection("Members").document(memberId)

        val memberData = hashMapOf(
            "memberName" to member.name.trim(),
            "phoneNumber" to tPhone,
            "chamaName" to tChama,
            "paid" to false,
            "role" to "Member",
            "leaveRequested" to false
        )
        batch.set(memberRef, memberData)
    }

    batch.commit().addOnSuccessListener {
        onComplete()
        Toast.makeText(context, "Chama $chamaName Created!", Toast.LENGTH_LONG).show()
        val route = "dashboard/${Uri.encode(chamaName)}/guest"
        navController.navigate(route) {
            popUpTo(ROUTE_CREATECHAMA) { inclusive = true }
        }
    }.addOnFailureListener { e ->
        onComplete()
        Toast.makeText(context, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}

@Preview(showBackground = true)
@Composable
private fun CreateChamaScreenprev() {
    CreateChamaScreen(rememberNavController())
}
