package com.example.kalavidarabala

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class TroupeRepository {
    // Lazy initialization to avoid crash if Firebase is not configured
    private val firestore by lazy { 
        try { FirebaseFirestore.getInstance() } catch (e: Exception) { null } 
    }
    
    suspend fun getTroupes(district: String? = null, artType: String? = null): List<Troupe> {
        val db = firestore ?: return getMockTroupes().filter {
            (district == null || district == "All" || it.district == district) &&
            (artType == null || artType == "All" || it.artForm == artType)
        }
        
        val troupesCollection = db.collection("troupes")
        var query = troupesCollection.asQueryable()
        
        if (!district.isNullOrEmpty() && district != "All") {
            query = query.whereEqualTo("district", district)
        }
        
        if (!artType.isNullOrEmpty() && artType != "All") {
            query = query.whereEqualTo("artForm", artType)
        }

        return try {
            query.get().await().toObjects(Troupe::class.java)
        } catch (e: Exception) {
            getMockTroupes().filter {
                (district == null || district == "All" || it.district == district) &&
                (artType == null || artType == "All" || it.artForm == artType)
            }
        }
    }
    
    fun getMockTroupes(): List<Troupe> {
        return listOf(
            Troupe(
                id = "1",
                name = "Sri Rama Dollu Kunitha Balaga",
                artForm = "Dollu Kunitha",
                district = "Shimoga",
                leadContact = "9876543210",
                groupPhotoUrl = "https://karnatakatourism.org/wp-content/uploads/2020/06/Dollu-Kunitha.jpg",
                equipment = listOf("10 Large Drums", "Traditional Costumes", "Sound System"),
                serviceArea = "Karnataka",
                portfolioPhotos = listOf(
                    "https://upload.wikimedia.org/wikipedia/commons/thumb/6/6c/Dollu_Kunitha_performer.jpg/800px-Dollu_Kunitha_performer.jpg",
                    "https://karnatakatourism.org/wp-content/uploads/2020/06/Dollu-Kunitha.jpg"
                )
            ),
            Troupe(
                id = "2",
                name = "Kaveri Goravara Kunitha",
                artForm = "Goravara Kunitha",
                district = "Mysore",
                leadContact = "9123456789",
                groupPhotoUrl = "https://karnatakatourism.org/wp-content/uploads/2020/06/Goravara-Kunitha.jpg",
                equipment = listOf("Damaru", "Flute", "Woolen Rugs"),
                serviceArea = "South Karnataka",
                portfolioPhotos = listOf(
                    "https://upload.wikimedia.org/wikipedia/commons/3/30/Goravara_Kunitha.jpg",
                    "https://karnatakatourism.org/wp-content/uploads/2020/06/Goravara-Kunitha.jpg"
                )
            ),
            Troupe(
                id = "3",
                name = "Sahyadri Pooja Kunitha",
                artForm = "Pooja Kunitha",
                district = "Tumkur",
                leadContact = "9988776655",
                groupPhotoUrl = "https://karnatakatourism.org/wp-content/uploads/2020/06/Pooja-Kunitha.jpg",
                equipment = listOf("Pooja Frame", "Flowers", "Drums"),
                serviceArea = "Central Karnataka",
                portfolioPhotos = listOf(
                    "https://karnatakatourism.org/wp-content/uploads/2020/06/Pooja-Kunitha.jpg"
                )
            )
        )
    }
}

private fun com.google.firebase.firestore.CollectionReference.asQueryable() = this as com.google.firebase.firestore.Query
