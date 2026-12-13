package com.saksham.inclusive

object ChuvaduRepository {

    private const val AVATAR_BASE = "https://zxntflvkycbvnrmyoaqm.supabase.co/storage/v1/object/public/avatars"

    var creators: List<CreatorProfile> = listOf(
        CreatorProfile(
            id = "cr-1",
            name = "Meera Nair",
            handle = "@meera_math",
            role = "Math Teacher & Inclusive Educator",
            location = "Kochi, Kerala",
            bio = "M.Sc. Mathematics educator with low-vision assistive teaching expertise. " +
                "I teach CBSE/State Math using audio-first explanations and accessible notes.",
            skills = listOf("Mathematics", "Online Tuition", "Audio Notes"),
            accessibilityTags = listOf("Screen-Reader Friendly", "Voice-First Classes"),
            initials = "MN",
            avatarColorHex = 0xFF0EA5E9,
            avatarUrl = "$AVATAR_BASE/meera.jpg",
            offerings = listOf(
                Offering(
                    id = "off-1",
                    title = "1-on-1 Math Tuition (Class 6–12)",
                    type = "Service",
                    priceLabel = "₹300 / hr",
                    description = "Personalized online math coaching with step-by-step voice explanations and accessible PDFs."
                ),
                Offering(
                    id = "off-2",
                    title = "Audio + Large-Print Formula Pack",
                    type = "Product",
                    priceLabel = "₹150",
                    description = "Complete chapter-wise audio recordings and high-contrast formula sheets."
                )
            )
        ),
        CreatorProfile(
            id = "cr-2",
            name = "Ananya Krishnan",
            handle = "@ananya_crafts",
            role = "Handmade Craft & Terracotta Artist",
            location = "Thrissur, Kerala",
            bio = "Creating eco-friendly botanical decor, painted clay diyas, and custom gift " +
                "hampers from my home studio. Open for bulk & custom orders.",
            skills = listOf("Terracotta", "Botanical Crafts", "Custom Gifting"),
            accessibilityTags = listOf("Home Studio", "Custom Orders"),
            initials = "AK",
            avatarColorHex = 0xFF10B981,
            avatarUrl = "$AVATAR_BASE/ananya.jpg",
            offerings = listOf(
                Offering(
                    id = "off-3",
                    title = "Hand-Painted Clay Lamp Set (6 pcs)",
                    type = "Product",
                    priceLabel = "₹450",
                    description = "Eco-friendly terracotta lamps painted to order. Ships across India."
                ),
                Offering(
                    id = "off-4",
                    title = "Custom Event Gift Hampers",
                    type = "Product",
                    priceLabel = "₹800+",
                    description = "Personalized handmade craft hampers for weddings, colleges, and offices."
                )
            )
        ),
        CreatorProfile(
            id = "cr-3",
            name = "Rahul Menon",
            handle = "@rahul_woodcraft",
            role = "Bamboo & Woodcraft Maker",
            location = "Bengaluru, Karnataka",
            bio = "Wheelchair-accessible workshop crafting bamboo desk organizers, phone stands, and sustainable home accessories.",
            skills = listOf("Bamboo Craft", "Product Design", "Workshop Mentor"),
            accessibilityTags = listOf("Accessible Workshop", "Bulk Stock"),
            initials = "RM",
            avatarColorHex = 0xFFF59E0B,
            avatarUrl = "$AVATAR_BASE/rahul.jpg",
            offerings = listOf(
                Offering(
                    id = "off-5",
                    title = "Bamboo Desk & Phone Organizer",
                    type = "Product",
                    priceLabel = "₹550",
                    description = "Hand-finished natural bamboo stand for phones, pens, and chargers."
                )
            )
        ),
        CreatorProfile(
            id = "cr-4",
            name = "Arjun Varma",
            handle = "@arjun_vocal",
            role = "Vocalist & Digital Storyteller",
            location = "Thiruvananthapuram, Kerala",
            bio = "Classical & light-music performer and voiceover artist. Available for virtual concerts, jingles, and audio narration.",
            skills = listOf("Singing", "Voiceover", "Virtual Events"),
            accessibilityTags = listOf("Audio Narration", "Virtual Stage"),
            initials = "AV",
            avatarColorHex = 0xFF8B5CF6,
            avatarUrl = "$AVATAR_BASE/arjun.jpg",
            offerings = listOf(
                Offering(
                    id = "off-6",
                    title = "Virtual Concert / Event Performance",
                    type = "Service",
                    priceLabel = "₹1,500 / session",
                    description = "Live 45-minute online musical performance for college or community events."
                ),
                Offering(
                    id = "off-7",
                    title = "Malayalam / English Voiceover",
                    type = "Service",
                    priceLabel = "₹500 / script",
                    description = "Studio-quality narration for educational videos and reels."
                )
            )
        )
    )

    var posts: List<ShowcasePost> = listOf(
        ShowcasePost(
            id = "post-1",
            creatorId = "cr-2",
            title = "Eco-Friendly Botanical Craft & Clay Studio",
            caption = "Preparing fresh floral & terracotta gift sets for weekend orders. " +
                "Tap my profile to order or discuss custom bulk deals!",
            categoryTag = "Crafts & Business",
            audioDescription = "Close-up video of colorful blooming flowers and natural craft inspiration in bright daylight.",
            videoUrl = "https://interactive-examples.mdn.mozilla.net/media/cc0-videos/flower.mp4",
            likesCount = 128,
            durationLabel = "0:05"
        ),
        ShowcasePost(
            id = "post-2",
            creatorId = "cr-3",
            title = "Inside My Accessible Bamboo Craft Desk",
            caption = "How I shape and finish bamboo organizers smoothly from a seated workstation. Custom batches open!",
            categoryTag = "Skill Showcase",
            audioDescription = "Short 5-second demonstration clip highlighting fine craft movement and detail.",
            videoUrl = "https://download.samplelib.com/mp4/sample-5s.mp4",
            likesCount = 94,
            durationLabel = "0:05"
        ),
        ShowcasePost(
            id = "post-3",
            creatorId = "cr-1",
            title = "Making Algebra Easy With Voice-First Teaching",
            caption = "A quick peek at how I explain quadratic equations step-by-step for visually impaired and sighted students alike.",
            categoryTag = "Teaching & Services",
            audioDescription = "10-second teaching reel showcasing clear pacing and structured explanation.",
            videoUrl = "https://download.samplelib.com/mp4/sample-10s.mp4",
            likesCount = 215,
            durationLabel = "0:10"
        ),
        ShowcasePost(
            id = "post-4",
            creatorId = "cr-4",
            title = "Virtual Stage & Storytelling Reel",
            caption = "Bringing together voice narration and digital animation for inclusive community events.",
            categoryTag = "Virtual Talent",
            audioDescription = "Animated short trailer showcasing character storytelling and visual direction.",
            videoUrl = "https://media.w3.org/2010/05/sintel/trailer.mp4",
            likesCount = 340,
            durationLabel = "0:52"
        )
    )

    var workshops: List<WorkshopItem> = listOf(
        WorkshopItem(
            id = "ws-1",
            title = "Selling Handmade Crafts Online & Pricing Your Work",
            hostName = "Ananya Krishnan",
            creatorId = "cr-2",
            dateLabel = "Sat, 14 Dec • 5:00 PM IST",
            format = "Live Online • Captions + Audio",
            summary = "Practical session for differently abled artisans on photographing crafts, taking custom orders, and managing stock.",
            isFree = true
        ),
        WorkshopItem(
            id = "ws-2",
            title = "Accessible Math & Science Teaching Methods",
            hostName = "Meera Nair",
            creatorId = "cr-1",
            dateLabel = "Sun, 15 Dec • 11:00 AM IST",
            format = "Live Online • Screen-Reader Friendly",
            summary = "Learn how educators can teach STEM subjects clearly using voice-first examples and accessible digital notes.",
            isFree = true
        ),
        WorkshopItem(
            id = "ws-3",
            title = "UDID Card, Govt. Schemes & Startup Grants Q&A",
            hostName = "Chuvadu Support Desk",
            creatorId = "cr-3",
            dateLabel = "Wed, 18 Dec • 4:00 PM IST",
            format = "Online + Sign Language Interpreter",
            summary = "Step-by-step walkthrough of UDID registration, NDFDC micro-business loans, and ADIP assistive device camps.",
            isFree = true
        )
    )

    val initialThreads: List<ChatThread> = listOf(
        ChatThread(
            creatorId = "cr-1",
            messages = listOf(
                ChatMessage("m1", false, "Hi! Welcome to Chuvadu. Looking for Class 6–12 Math tuition or audio notes?", "10:15 AM"),
                ChatMessage("m2", true, "Yes, I wanted to ask about evening online tuition timings.", "10:17 AM"),
                ChatMessage("m3", false, "I have slots at 6 PM and 7 PM IST. Let me know which suits you!", "10:18 AM")
            )
        ),
        ChatThread(
            creatorId = "cr-2",
            messages = listOf(
                ChatMessage("m4", false, "Hello! Thank you for checking out my clay lamps. Need a custom color theme?", "Yesterday")
            )
        ),
        ChatThread(
            creatorId = "cr-4",
            messages = listOf(
                ChatMessage("m5", false, "Happy to perform or narrate for your upcoming event—send me the date!", "Tue")
            )
        )
    )

    val schemes: List<WelfareScheme> = listOf(
        WelfareScheme(
            id = "sch-1",
            title = "UDID Card (Unique Disability ID)",
            organisation = "Ministry of Social Justice & Empowerment",
            summary = "Single national identity card for persons with disabilities to access " +
                "pensions, travel concessions, and welfare schemes.",
            eligibility = "Persons with any benchmark disability",
            url = "https://www.swavlambancard.gov.in/"
        ),
        WelfareScheme(
            id = "sch-2",
            title = "ADIP Scheme — Free Assistive Aids",
            organisation = "ALIMCO / DEPwD",
            summary = "Free or subsidized wheelchairs, hearing aids, smart canes, and Braille kits through district camps.",
            eligibility = "40%+ disability certificate & income criteria",
            url = "https://www.alimco.in/"
        ),
        WelfareScheme(
            id = "sch-3",
            title = "Niramaya Health Insurance",
            organisation = "The National Trust",
            summary = "Affordable health insurance up to ₹1 lakh for Autism, Cerebral Palsy, Intellectual & Multiple Disabilities.",
            eligibility = "Persons covered under the National Trust Act",
            url = "https://thenationaltrust.gov.in/"
        ),
        WelfareScheme(
            id = "sup-1",
            title = "Kiran 24/7 Toll-Free Helpline",
            organisation = "Govt. of India Mental Health & PwD Support",
            summary = "24/7 multilingual helpline for counselling, crisis support, and guidance on disability rights.",
            eligibility = "Open to all PwDs and caregivers",
            phone = "18005990019"
        ),
        WelfareScheme(
            id = "sup-2",
            title = "Free Legal Aid (RPwD Act 2016)",
            organisation = "National Legal Services Authority (NALSA)",
            summary = "Free legal representation for workplace discrimination, accessibility rights, and benefit disputes.",
            eligibility = "All persons with disabilities",
            url = "https://nalsa.gov.in/",
            phone = "15100"
        )
    )

    fun updateFromRemote(data: PlatformData) {
        creators = data.creators
        if (data.posts.isNotEmpty()) posts = data.posts
        if (data.workshops.isNotEmpty()) workshops = data.workshops
    }

    fun creatorById(id: String): CreatorProfile? = creators.find { it.id == id }

    fun postsForCreator(creatorId: String): List<ShowcasePost> = posts.filter { it.creatorId == creatorId }

    fun searchCreators(query: String, filterTag: String = "All"): List<CreatorProfile> {
        val q = query.trim().lowercase()
        return creators.filter { creator ->
            val matchesFilter = when (filterTag) {
                "Services" -> creator.offerings.any { it.type == "Service" }
                "Products" -> creator.offerings.any { it.type == "Product" }
                else -> true
            }
            val matchesQuery = q.isEmpty() ||
                creator.name.lowercase().contains(q) ||
                creator.role.lowercase().contains(q) ||
                creator.location.lowercase().contains(q) ||
                creator.skills.any { it.lowercase().contains(q) } ||
                creator.offerings.any { it.title.lowercase().contains(q) || it.description.lowercase().contains(q) }
            matchesFilter && matchesQuery
        }
    }
}
