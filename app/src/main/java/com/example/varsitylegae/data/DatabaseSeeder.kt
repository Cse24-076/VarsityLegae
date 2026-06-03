package com.example.varsitylegae.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID

object DatabaseSeeder {
    private val categories = listOf(
        "Bachelor Pad" to (1600..2200),
        "Single Room" to (700..1200),
        "En-suite Room" to (1300..1800),
        "1 Bedroom Flat" to (2000..3000),
        "Cottage" to (1500..2500)
    )

    private val areas = listOf(
        "Village", "Phase 2", "Block 6", "Block 8", "Broadhurst",
        "Tlokweng", "Bontleng", "Gaborone North", "Mokolodi", "Gaborone West"
    )

    private val landmarks = mapOf(
        "Village" to listOf("Near UB North Gate", "Walking distance to National Stadium", "Close to Village Magistrate"),
        "Phase 2" to listOf("5 mins from CBD", "Near Western Bypass", "Close to Jack's Gym"),
        "Block 6" to listOf("Near Grand Palm Hotel", "Quick access to Molepolole Road", "Close to Block 6 Clinic"),
        "Block 8" to listOf("Near Airport Junction Mall", "Close to Sir Seretse Khama Airport", "Near Virgin Active"),
        "Broadhurst" to listOf("Near BBS Mall", "Close to Maru-a-Pula School", "Walking distance to Pick n Pay"),
        "Tlokweng" to listOf("Near Riverwalk Mall", "Close to Tlokweng Border Post", "Near Mowana Park"),
        "Bontleng" to listOf("Near Main Mall", "Close to Princess Marina Hospital", "Walking distance to Government Enclave"),
        "Gaborone North" to listOf("Near Phakalane Entrance", "Close to Acacia Mall", "Quiet residential area"),
        "Mokolodi" to listOf("Near Nature Reserve", "Scenic views", "15 mins drive to Game City"),
        "Gaborone West" to listOf("Near Game City Mall", "Close to Kgale Hill", "Near G-West Phase 1 Shoprite")
    )

    private val singleRoomImages = listOf(
        "https://images.unsplash.com/photo-1595526114035-0d45ed16cfbf?q=80&w=800", // Simple bed, basic walls
        "https://images.unsplash.com/photo-1631679706909-1844bbd07221?q=80&w=800", // Practical room layout
        "https://images.unsplash.com/photo-1621293954908-907159247fc8?q=80&w=800", // Empty room with basic tiles
        "https://images.unsplash.com/photo-1560185007-cde436f6a4d0?q=80&w=800"  // Standard bedroom
    )

    private val bachelorPadImages = listOf(
        "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?q=80&w=800", // Small, functional studio
        "https://images.unsplash.com/photo-1493809842364-78817add7ffb?q=80&w=800", // Realistic apartment interior
        "https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af?q=80&w=800"  // Basic living/sleeping space
    )

    private val flatAndCottageExteriors = listOf(
        "https://images.unsplash.com/photo-1591825729269-caeb344f6df2?q=80&w=800", // Simple bungalow
        "https://images.unsplash.com/photo-1605276374104-dee2a0ed3cd6?q=80&w=800", // Suburban house look
        "https://images.unsplash.com/photo-1582268611958-ebfd161ef9cf?q=80&w=800"  // Plain, functional exterior
    )

    private val generalExteriors = listOf(
        "https://images.unsplash.com/photo-1584738766473-61c0805129fb?q=80&w=800", // Gated yard
        "https://images.unsplash.com/photo-1541123437809-9fd12bdfea13?q=80&w=800", // Sunny, dry yard (very Botswana)
        "https://images.unsplash.com/photo-1598228723793-52759bba239c?q=80&w=800", // Basic house with fence
        "https://images.unsplash.com/photo-1523217582562-09d0def993a6?q=80&w=800"  // Screen wall and gate
    )

    fun seedData(db: AppDatabase) {
        val propertyDao = db.propertyDao()
        val userDao = db.userDao()
        val reviewDao = db.reviewDao()
        val bankCardDao = db.bankCardDao()

        CoroutineScope(Dispatchers.IO).launch {
            if (propertyDao.getCount() > 0) return@launch

            // Seed 50 Students for requirements
            val botswanaNames = listOf(
                "Kabelo", "Thabo", "Mpho", "Neo", "Lekgotla", "Tebogo", "Lesedi", "Katlego", "Dumani", "Sarah",
                "Onneile", "Boitumelo", "Gofaone", "Itumeleng", "Kagiso", "Kealeboga", "Keitumetse", "Keneilwe", "Koketso", "Lebogang",
                "Lone", "Lorato", "Maatla", "Malebogo", "Modiri", "Mogomotsi", "Mohau", "Molefi", "Morena", "Mothusi",
                "Naledi", "Nametsegang", "Ofentse", "Olebile", "Omphile", "Oteng", "Otsile", "Palesa", "Phenyo", "Refilwe",
                "Segametsi", "Sethunya", "Tapologo", "Tau", "Tebelelo", "Thabiso", "Thandi", "Tshepo", "Tumelo", "Unami"
            )
            val botswanaSurnames = listOf(
                "Mokgware", "Molefe", "Molosiwa", "Seboni", "Kebotlhale", "Kgosidintsi", "Masisi", "Mogae", "Khama", "Merafhe",
                "Kedikilwe", "Kwelagobe", "Balopi", "Temane", "Magang", "Nasha", "Phumaphi", "Moatlhodi", "Saleshando", "Boko",
                "Butale", "Makgophe", "Phetogo", "Sebego", "Letsholathebe", "Morwaeng", "Seretse", "Ntuane", "Mmolotsi", "Guma",
                "Dow", "Tshireletso", "Molale", "Tsogwane", "Mmusi", "Rakgare", "Segokgo", "Matsheka", "Kereng", "Butale",
                "Morake", "Disele", "Makwinja", "Shamukuni", "Mabuse", "Maroba", "Segobaetso", "Mothibi", "Gabotlale", "Keitshokile"
            )
            val schoolList = listOf("University of Botswana", "Botho University", "Botswana Accountancy College (BAC)", "BUAN", "GIPS")

            val studentProfiles = listOf(
                "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?q=80&w=200",
                "https://images.unsplash.com/photo-1501196354995-cbb51c65aaea?q=80&w=200",
                "https://images.unsplash.com/photo-1494790108377-be9c29b29330?q=80&w=200",
                "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?q=80&w=200",
                "https://images.unsplash.com/photo-1534528741775-53994a69daeb?q=80&w=200"
            )

            val testUserId = "test-user-123" // The primary test student
            
            (0 until 50).forEach { i ->
                val name = botswanaNames[i]
                val surname = botswanaSurnames[i]
                val email = if (i == 0) "student@ub.ac.bw" else "student$i@varsitylegae.bw"
                val userId = if (i == 0) testUserId else "student-id-$i"
                
                userDao.insert(
                    User(
                        email = email,
                        name = name,
                        surname = surname,
                        school = schoolList.random(),
                        password = "password123",
                        role = "Student",
                        userId = userId,
                        profilePictureUrl = studentProfiles.random()
                    )
                )
            }

            // Seed a default landlord for testing
            val landlordId = "landlord-123"
            userDao.insert(
                User(
                    email = "landlord@varsitylegae.bw",
                    name = "Thabo",
                    surname = "Molefe",
                    school = "",
                    password = "password123",
                    role = "Landlord",
                    userId = landlordId,
                    profilePictureUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?q=80&w=200"
                )
            )

            // Seed Bank Card for the test user
            bankCardDao.insertCard(
                BankCard(
                    userId = testUserId,
                    cardNumber = "**** **** **** 4582",
                    cardHolderName = "Kabelo Mokgware",
                    expiryDate = "12/26",
                    cardType = "Visa"
                )
            )

            // Seed 50 Properties
            val properties = (1..50).map { i ->
                val category = categories.random()
                val type = category.first
                val price = category.second.random().toDouble()
                val area = areas.random()
                val isShared = price > 1500 && !type.contains("Bachelor")
                val displayName = if (isShared) "$type (Shared)" else type
                val landmark = landmarks[area]?.random() ?: "Central Gaborone"
                
                val lat = -24.6617 + (Math.random() - 0.5) * 0.04
                val lng = 25.9220 + (Math.random() - 0.5) * 0.04

                val mainImg = when (type) {
                    "Single Room", "En-suite Room" -> singleRoomImages.random()
                    "Bachelor Pad" -> bachelorPadImages.random()
                    "1 Bedroom Flat", "Cottage" -> flatAndCottageExteriors.random()
                    else -> generalExteriors.random()
                }
                
                val extraImgs = when (type) {
                    "Single Room", "En-suite Room" -> {
                        (singleRoomImages + generalExteriors).filter { it != mainImg }.shuffled().take(2)
                    }
                    "Bachelor Pad" -> {
                        (bachelorPadImages + generalExteriors).filter { it != mainImg }.shuffled().take(2)
                    }
                    else -> {
                        (flatAndCottageExteriors + singleRoomImages + generalExteriors).filter { it != mainImg }.shuffled().take(3)
                    }
                }

                // Assign some properties to our test landlord
                val ownerId = if (i <= 5) landlordId else "owner-$i"

                Property(
                    name = "$displayName in $area",
                    address = "Plot ${3000 + i}, $area, Gaborone",
                    price = price,
                    description = "Comfortable $type in $area. $landmark. Ideal for students on a BWP budget. ${if (isShared) "Note: This is a SHARED accommodation." else "This is a PRIVATE unit."} Secure property with wall fence and gate.",
                    propertyType = type,
                    latitude = lat,
                    longitude = lng,
                    availableDate = System.currentTimeMillis() + (0..10).random() * 86400000L,
                    depositAmount = if (price > 1800) 1000.0 else price * 0.5,
                    status = if (Math.random() > 0.95) "Reserved" else "Available",
                    hasWifi = Math.random() > 0.4,
                    hasBed = Math.random() > 0.5,
                    hasBath = true,
                    hasParking = Math.random() > 0.6,
                    imageUrl = mainImg,
                    imageUrls = listOf(mainImg) + extraImgs,
                    ownerId = ownerId,
                    ownerPhone = if (i <= 5) "71234567" else "7${(1..7).random()}${(100000..999999).random()}",
                    ownerEmail = if (i <= 5) "landlord@varsitylegae.bw" else "landlord$i@varsitylegae.bw"
                )
            }
            properties.forEach { propertyDao.insertProperty(it) }

            // Seed some reviews for the test student user
            val reviewers = listOf("Thabo", "Mpho", "Neo", "Lekgotla")
            var totalRating = 0f
            reviewers.forEach { name ->
                val rating = (4..5).random()
                totalRating += rating
                reviewDao.insertReview(
                    Review(
                        reviewerId = "reviewer-${UUID.randomUUID()}",
                        revieweeId = testUserId,
                        rating = rating,
                        comment = "Excellent tenant, very respectful of the property rules.",
                        timestamp = System.currentTimeMillis() - (1..30).random() * 86400000L
                    )
                )
            }
            // Update student rating
            userDao.updateUserRating(testUserId, totalRating / reviewers.size, reviewers.size)

            // Seed some reviews for the test landlord
            val tenantReviewers = listOf("Kabelo", "Sarah", "Dumani")
            var landlordTotalRating = 0f
            tenantReviewers.forEach { name ->
                val rating = (4..5).random()
                landlordTotalRating += rating
                reviewDao.insertReview(
                    Review(
                        reviewerId = "tenant-${UUID.randomUUID()}",
                        revieweeId = landlordId,
                        rating = rating,
                        comment = "Great landlord, very responsive to maintenance requests.",
                        timestamp = System.currentTimeMillis() - (1..30).random() * 86400000L
                    )
                )
            }
            // Update landlord rating
            userDao.updateUserRating(landlordId, landlordTotalRating / tenantReviewers.size, tenantReviewers.size)
        }
    }
}
