package com.example.kalavidarabala

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.kalavidarabala.ui.theme.KalavidaraBalagaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KalavidaraBalagaTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen(viewModel: TroupeViewModel = viewModel()) {
    var selectedTroupe by remember { mutableStateOf<Troupe?>(null) }
    
    if (selectedTroupe == null) {
        TroupeListScreen(viewModel) { selectedTroupe = it }
    } else {
        TroupeDetailScreen(selectedTroupe!!) { selectedTroupe = null }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TroupeListScreen(viewModel: TroupeViewModel, onTroupeClick: (Troupe) -> Unit) {
    val troupes by viewModel.troupes.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    
    var districtFilter by remember { mutableStateOf("All") }
    var artFilter by remember { mutableStateOf("All") }
    
    val districts = listOf("All", "Shimoga", "Mysore", "Bangalore", "Hassan", "Tumkur")
    val artForms = listOf("All", "Dollu Kunitha", "Goravara Kunitha", "Pooja Kunitha", "Yakshagana")

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "Kalavidara Balaga", 
                        fontWeight = FontWeight.Bold, 
                        color = Color(0xFF8B4513),
                        letterSpacing = 1.sp
                    ) 
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFFFFF8E1)
                )
            )
        },
        containerColor = Color(0xFFFFFDE7)
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            // Filters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterDropdown("District", districts, districtFilter, Modifier.weight(1f)) { 
                    districtFilter = it
                    viewModel.loadTroupes(it, artFilter)
                }
                FilterDropdown("Art Type", artForms, artFilter, Modifier.weight(1f)) { 
                    artFilter = it
                    viewModel.loadTroupes(districtFilter, it)
                }
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFFD84315))
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(troupes) { troupe ->
                        TroupeCard(troupe, onTroupeClick)
                    }
                }
            }
        }
    }
}

@Composable
fun FilterDropdown(label: String, options: List<String>, selected: String, modifier: Modifier = Modifier, onSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD84315))
        ) {
            Icon(Icons.Default.FilterList, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(if (selected == "All") label else selected, maxLines = 1, fontSize = 12.sp)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun TroupeCard(troupe: Troupe, onClick: (Troupe) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onClick(troupe) },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = troupe.groupPhotoUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFF5F5F5)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(troupe.name, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF3E2723))
                Text(troupe.artForm, color = Color(0xFFD84315), fontWeight = FontWeight.Medium)
                Text("📍 ${troupe.district}", fontSize = 14.sp, color = Color.Gray)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TroupeDetailScreen(troupe: Troupe, onBack: () -> Unit) {
    val context = LocalContext.current
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(troupe.name, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text("←", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFFFF8E1))
            )
        },
        bottomBar = {
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${troupe.leadContact}"))
                    context.startActivity(intent)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Call, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Book Now (Call Lead)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = Color(0xFFFFFDE7)
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize()) {
            item {
                AsyncImage(
                    model = troupe.groupPhotoUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(250.dp).background(Color.Gray),
                    contentScale = ContentScale.Crop
                )
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Troupe Profile", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color(0xFF3E2723))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Art Form: ${troupe.artForm}", color = Color(0xFFD84315), fontWeight = FontWeight.SemiBold)
                    Text("Service Area: ${troupe.serviceArea}", fontSize = 15.sp)
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Equipment Details", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    troupe.equipment.forEach {
                        Text("• $it", fontSize = 15.sp, modifier = Modifier.padding(vertical = 2.dp))
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Portfolio Gallery", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
            
            item {
                Box(modifier = Modifier.height(500.dp).padding(horizontal = 16.dp)) {
                    LazyVerticalStaggeredGrid(
                        columns = StaggeredGridCells.Fixed(2),
                        verticalItemSpacing = 8.dp,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(troupe.portfolioPhotos) { photoUrl ->
                            AsyncImage(
                                model = photoUrl,
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.LightGray),
                                contentScale = ContentScale.FillWidth
                            )
                        }
                    }
                }
            }
        }
    }
}
