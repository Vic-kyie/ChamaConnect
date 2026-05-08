package com.muthoka.chamaconnect.ui.theme.screens.dashboard

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObject

data class ChamaInfo(
    val chamaName: String = "",
    val totalMoney: Double = 0.0,
    val rotationDuration: String = "Monthly",
    val amountPerMember: Double = 0.0,
    val treasurerPhone: String = "",
    val chairpersonPhone: String = "",
    val currentRotationIndex: Int = 0
)

data class ChamaMember(
    val memberName: String = "",
    val phoneNumber: String = "",
    val chamaName: String = "",
    val paid: Boolean = false,
    val role: String = "Member",
    val leaveRequested: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController, chamaName: String, userPhone: String) {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    val cleanChamaName = chamaName.trim()

    var chamaInfo by remember { mutableStateOf(ChamaInfo()) }
    var members by remember { mutableStateOf<List<ChamaMember>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var activeUserPhone by remember { mutableStateOf(userPhone.trim()) }

    var showRoleDialog by remember { mutableStateOf(false) }
    var pendingRole by remember { mutableStateOf("") } 
    
    val currentUserRole = when (activeUserPhone) {
        chamaInfo.treasurerPhone.trim() -> "Treasurer"
        chamaInfo.chairpersonPhone.trim() -> "Chairperson"
        else -> "Member"
    }

    var showAddMemberDialog by remember { mutableStateOf(false) }
    var showDismantleConfirm by remember { mutableStateOf(false) }

    val bgGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFFFBF7FF), Color(0xFFF3E5F5))
    )

    LaunchedEffect(cleanChamaName) {
        if (cleanChamaName.isBlank()) {
            isLoading = false
            return@LaunchedEffect
        }
        db.collection("Chamas").document(cleanChamaName).addSnapshotListener { snapshot, error ->
            if (snapshot != null && snapshot.exists()) {
                chamaInfo = snapshot.toObject<ChamaInfo>() ?: ChamaInfo()
            }
        }
        db.collection("Members").whereEqualTo("chamaName", cleanChamaName)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    members = snapshot.documents.mapNotNull { it.toObject<ChamaMember>() }
                    isLoading = false
                }
            }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(cleanChamaName, fontWeight = FontWeight.ExtraBold, color = Color.White) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color(0xFFC8A3E0))
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = currentUserRole == "Treasurer",
                    onClick = { pendingRole = "Treasurer"; showRoleDialog = true },
                    icon = { Icon(Icons.Default.Star, contentDescription = null) },
                    label = { 
                        Text(if (chamaInfo.treasurerPhone == activeUserPhone && activeUserPhone.isNotEmpty()) "Treasurer (You)" else "Treasurer", fontSize = 10.sp) 
                    },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = Color(0xFF6A1B9A), selectedTextColor = Color(0xFF6A1B9A))
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { showAddMemberDialog = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    label = { Text("Invite", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = currentUserRole == "Chairperson",
                    onClick = { pendingRole = "Chairperson"; showRoleDialog = true },
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = { 
                        Text(if (chamaInfo.chairpersonPhone == activeUserPhone && activeUserPhone.isNotEmpty()) "Chair (You)" else "Chairperson", fontSize = 10.sp) 
                    },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = Color(0xFF6A1B9A), selectedTextColor = Color(0xFF6A1B9A))
                )
                if (currentUserRole == "Chairperson") {
                    NavigationBarItem(
                        selected = false,
                        onClick = { showDismantleConfirm = true },
                        icon = { Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFD32F2F)) },
                        label = { Text("Dismantle", fontSize = 10.sp, color = Color(0xFFD32F2F)) }
                    )
                }
                if (currentUserRole != "Chairperson") {
                    val isMyRequestPending = members.find { it.phoneNumber == activeUserPhone }?.leaveRequested == true
                    NavigationBarItem(
                        selected = false,
                        onClick = {
                            if (activeUserPhone.isEmpty() || activeUserPhone == "guest") {
                                Toast.makeText(context, "Identify yourself first", Toast.LENGTH_SHORT).show()
                                return@NavigationBarItem
                            }
                            if (!isMyRequestPending) {
                                db.collection("Members").document("${activeUserPhone}_$cleanChamaName").update("leaveRequested", true)
                            }
                        },
                        icon = { Icon(Icons.Default.ExitToApp, contentDescription = null, tint = if (isMyRequestPending) Color.Gray else Color(0xFF6A1B9A)) },
                        label = { Text(if (isMyRequestPending) "Pending" else "Leave", fontSize = 10.sp) }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().background(bgGradient).padding(padding)) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = Color(0xFF6A1B9A))
            } else {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    // Modern Summary Card with Gradient
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFC8A3E0)),
                        elevation = CardDefaults.cardElevation(6.dp)
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Text("Total Paid", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                            Text("Ksh ${chamaInfo.totalMoney}", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black)
                            Spacer(Modifier.height(16.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                SummarySmallItem("Per Person", "Ksh ${chamaInfo.amountPerMember}")
                                SummarySmallItem("Cycle", chamaInfo.rotationDuration)
                            }
                            Divider(Modifier.padding(vertical = 12.dp), color = Color.White.copy(alpha = 0.2f))
                            val recipient = members.getOrNull(chamaInfo.currentRotationIndex % members.size.coerceAtLeast(1))
                            Text("Next Recipient: ${recipient?.memberName ?: "TBD"}", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                    Text("Member Records", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF4A148C))
                    Spacer(Modifier.height(8.dp))

                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(members) { member ->
                            MemberItem(
                                member = member,
                                isTreasurer = currentUserRole == "Treasurer",
                                treasurerPhone = chamaInfo.treasurerPhone,
                                chairpersonPhone = chamaInfo.chairpersonPhone,
                                onTogglePaid = {
                                    val isNowPaid = !member.paid
                                    db.collection("Members").document("${member.phoneNumber}_$cleanChamaName").update("paid", isNowPaid)
                                    val adjustment = if (isNowPaid) chamaInfo.amountPerMember else -chamaInfo.amountPerMember
                                    db.collection("Chamas").document(cleanChamaName).update("totalMoney", chamaInfo.totalMoney + adjustment)
                                }
                            )
                        }
                    }

                    if (currentUserRole == "Treasurer") {
                        TreasurerControls(chamaInfo, onUpdate = { d, a ->
                            db.collection("Chamas").document(cleanChamaName).update("rotationDuration", d, "amountPerMember", a.toDouble())
                        }, onNextRotation = {
                            db.runTransaction { it.update(db.collection("Chamas").document(cleanChamaName), "currentRotationIndex", chamaInfo.currentRotationIndex + 1) }
                                .addOnSuccessListener {
                                    val batch = db.batch()
                                    members.forEach { batch.update(db.collection("Members").document("${it.phoneNumber}_$cleanChamaName"), "paid", false) }
                                    batch.commit()
                                }
                        })
                    }

                    if (currentUserRole == "Chairperson") {
                        val requests = members.filter { it.leaveRequested }
                        if (requests.isNotEmpty()) {
                            Spacer(Modifier.height(16.dp))
                            Text("Leave Requests", fontWeight = FontWeight.Bold, color = Color(
                                0xFF9C27B0
                            )
                            )
                            requests.forEach { req ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
                                ) {
                                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(req.memberName, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                                        TextButton(onClick = { db.collection("Members").document("${req.phoneNumber}_$cleanChamaName").delete() }) {
                                            Text("Approve", color = Color(0xFF9C27B0))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDismantleConfirm) {
        AlertDialog(
            onDismissRequest = { showDismantleConfirm = false },
            title = { Text("Dismantle Group?") },
            text = { Text("This will permanently delete all records. This action is irreversible.") },
            confirmButton = {
                Button(
                    onClick = {
                        db.collection("Chamas").document(cleanChamaName).delete()
                        val batch = db.batch()
                        members.forEach { batch.delete(db.collection("Members").document("${it.phoneNumber}_$cleanChamaName")) }
                        batch.commit().addOnSuccessListener { navController.popBackStack() }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                ) { Text("Dismantle") }
            },
            dismissButton = { TextButton(onClick = { showDismantleConfirm = false }) { Text("Cancel") } }
        )
    }

    if (showRoleDialog) {
        val existingPhone = if (pendingRole == "Treasurer") chamaInfo.treasurerPhone else chamaInfo.chairpersonPhone
        val otherRolePhone = if (pendingRole == "Treasurer") chamaInfo.chairpersonPhone else chamaInfo.treasurerPhone
        var inputName by remember { mutableStateOf("") }
        var inputPhone by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showRoleDialog = false },
            title = { Text("Register as $pendingRole") },
            text = {
                Column {
                    if (existingPhone.isEmpty()) {
                        Text("No one has taken this role. Enter your details to register.")
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(value = inputName, onValueChange = { inputName = it }, label = { Text("Name") }, shape = RoundedCornerShape(12.dp))
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = inputPhone, onValueChange = { inputPhone = it }, label = { Text("Phone Number") }, shape = RoundedCornerShape(12.dp))
                    } else if (existingPhone.trim() == activeUserPhone) {
                        Text("You are currently verified as the $pendingRole.")
                    } else {
                        Text("This role is already held by ${existingPhone}.")
                    }
                }
            },
            confirmButton = {
                if (existingPhone.isEmpty()) {
                    Button(onClick = {
                        val tp = inputPhone.trim(); val tn = inputName.trim()
                        if (tp.isEmpty() || tn.isEmpty()) return@Button
                        if (otherRolePhone.trim() == tp) {
                            Toast.makeText(context, "You already hold another leadership role", Toast.LENGTH_LONG).show()
                            return@Button
                        }
                        val field = if (pendingRole == "Treasurer") "treasurerPhone" else "chairpersonPhone"
                        db.collection("Chamas").document(cleanChamaName).update(field, tp)
                            .addOnSuccessListener { activeUserPhone = tp; showRoleDialog = false }
                    }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A1B9A))) { Text("Register") }
                } else {
                    Button(onClick = { showRoleDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A1B9A))) { Text("Close") }
                }
            }
        )
    }

    if (showAddMemberDialog) {
        AddMemberDialog(
            onConfirm = { n, p ->
                val tn = n.trim(); val tp = p.trim()
                if (tn.isNotBlank() && tp.isNotBlank()) {
                    db.collection("Members").document("${tp}_$cleanChamaName").set(ChamaMember(tn, tp, cleanChamaName))
                        .addOnSuccessListener { showAddMemberDialog = false }
                }
            },
            onDismiss = { showAddMemberDialog = false }
        )
    }
}

@Composable
fun SummarySmallItem(label: String, value: String) {
    Column {
        Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
fun MemberItem(member: ChamaMember, isTreasurer: Boolean, treasurerPhone: String, chairpersonPhone: String, onTogglePaid: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(member.memberName, fontWeight = FontWeight.Bold, color = Color(0xFF4A148C))
                    if (member.phoneNumber.trim() == treasurerPhone.trim() && treasurerPhone.isNotEmpty()) Text(" (T)", color = Color(0xFF8E24AA), fontWeight = FontWeight.Bold)
                    if (member.phoneNumber.trim() == chairpersonPhone.trim() && chairpersonPhone.isNotEmpty()) Text(" (C)", color = Color(0xFF8E24AA), fontWeight = FontWeight.Bold)
                }
                Text(member.phoneNumber, fontSize = 12.sp, color = Color.Gray)
            }
            Text(if (member.paid) "PAID" else "UNPAID", color = if (member.paid) Color(0xFF7B1FA2) else Color(0xFFD32F2F), fontWeight = FontWeight.Black, fontSize = 13.sp)
            if (isTreasurer) {
                Checkbox(checked = member.paid, onCheckedChange = { onTogglePaid() }, colors = CheckboxDefaults.colors(checkedColor = Color(0xFF7B1FA2)))
            }
        }
    }
}

@Composable
fun TreasurerControls(chamaInfo: ChamaInfo, onUpdate: (String, String) -> Unit, onNextRotation: () -> Unit) {
    var d by remember { mutableStateOf(chamaInfo.rotationDuration) }
    var a by remember { mutableStateOf(chamaInfo.amountPerMember.toString()) }
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEDE7F6))
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Treasurer Management", fontWeight = FontWeight.Bold, color = Color(0xFF4A148C))
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = d == "Weekly", onClick = { d = "Weekly" }, colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF6A1B9A)))
                Text("Weekly")
                RadioButton(selected = d == "Monthly", onClick = { d = "Monthly" }, colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF6A1B9A)))
                Text("Monthly")
            }
            OutlinedTextField(value = a, onValueChange = { a = it }, label = { Text("Amount") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onNextRotation) { Text("Finish Cycle", color = Color(0xFF7B1FA2)) }
                Button(onClick = { onUpdate(d, a) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A1B9A))) { Text("Save") }
            }
        }
    }
}

@Composable
fun AddMemberDialog(onConfirm: (String, String) -> Unit, onDismiss: () -> Unit) {
    var n by remember { mutableStateOf("") }; var p by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Invite Member") },
        text = {
            Column {
                OutlinedTextField(value = n, onValueChange = { n = it }, label = { Text("Name") }, shape = RoundedCornerShape(12.dp))
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = p, onValueChange = { p = it }, label = { Text("Phone") }, shape = RoundedCornerShape(12.dp))
            }
        },
        confirmButton = { Button(onClick = { onConfirm(n, p) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6A1B9A))) { Text("Add") } }
    )
}

@Preview(showBackground = true)
@Composable
private fun DashboardScreenprev() {
    DashboardScreen(rememberNavController(), "Sample Chama", "123456")
}
