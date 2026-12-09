package com.saksham.inclusive

object ResourceRepository {

    val allResources: List<ResourceItem> = listOf(
        ResourceItem(
            id = "emp-1",
            category = Category.EMPLOYMENT,
            title = "Remote Customer Support & Data Entry (PwD Friendly)",
            organisation = "Enable India & Partner Employers",
            summary = "Work-from-home customer support and digital operations roles with screen-reader compatible tools and flexible hours.",
            eligibility = "12th pass / Graduate, basic computer or smartphone skills",
            location = "Remote (All India)",
            needs = setOf(SupportNeed.VISUAL, SupportNeed.MOBILITY, SupportNeed.HEARING),
            url = "https://www.enableindia.org/"
        ),
        ResourceItem(
            id = "emp-2",
            category = Category.EMPLOYMENT,
            title = "Special Recruitment Drive — Government & PSU Clerical Posts",
            organisation = "Staff Selection Commission (SSC) / PwD Quota",
            summary = "4% horizontal reservation across central government clerical, assistant, and technical roles with scribe and extra-time accommodations.",
            eligibility = "Valid UDID / Disability Certificate (40%+)",
            location = "Pan India",
            needs = setOf(SupportNeed.VISUAL, SupportNeed.HEARING, SupportNeed.MOBILITY),
            url = "https://ssc.gov.in/"
        ),
        ResourceItem(
            id = "edu-1",
            category = Category.EDUCATION,
            title = "Post-Matric & Top-Class Scholarship for Students with Disabilities",
            organisation = "Department of Empowerment of Persons with Disabilities (DEPwD)",
            summary = "Financial assistance covering tuition fees, maintenance allowance, and assistive book/device grants for college and university students.",
            eligibility = "40%+ disability, family income within scheme limits",
            location = "National Scholarship Portal (Online)",
            needs = setOf(SupportNeed.VISUAL, SupportNeed.HEARING, SupportNeed.MOBILITY, SupportNeed.COGNITIVE),
            url = "https://scholarships.gov.in/"
        ),
        ResourceItem(
            id = "edu-2",
            category = Category.EDUCATION,
            title = "Accessible Digital Library & Audio Textbooks (Sugamya Pustakalaya)",
            organisation = "Daisy Forum of India & Govt. of India",
            summary = "Free online library offering thousands of accessible books in DAISY audio, Braille-ready, and large-print formats.",
            eligibility = "Persons with visual, print, or learning disabilities",
            location = "Online / Mobile App",
            needs = setOf(SupportNeed.VISUAL, SupportNeed.COGNITIVE),
            url = "https://library.daisyindia.org/"
        ),
        ResourceItem(
            id = "skill-1",
            category = Category.SKILLS,
            title = "Free Digital Literacy, Tally & Coding Bootcamps",
            organisation = "Sarthak Educational Trust",
            summary = "Free vocational and IT skill training with sign-language interpreters, screen-reader labs, and job placement support.",
            eligibility = "Youth with disabilities (18-35 years)",
            location = "Multiple Centres & Online",
            needs = setOf(SupportNeed.VISUAL, SupportNeed.HEARING, SupportNeed.MOBILITY),
            url = "https://sarthakindia.org/",
            phone = "+911142004200"
        ),
        ResourceItem(
            id = "skill-2",
            category = Category.SKILLS,
            title = "PM-DAKSH Skill Development Training for PwDs",
            organisation = "National Divyangjan Finance & Development Corporation (NDFDC)",
            summary = "Short-term certified vocational training in tailoring, mobile repair, retail, and office skills with training stipend.",
            eligibility = "Indian citizens with 40%+ disability (18-45 years)",
            location = "District Training Partners",
            needs = setOf(SupportNeed.MOBILITY, SupportNeed.HEARING, SupportNeed.COGNITIVE),
            url = "https://nhfdc.nic.in/"
        ),
        ResourceItem(
            id = "sch-1",
            category = Category.SCHEMES,
            title = "UDID Card (Unique Disability ID) Registration",
            organisation = "Ministry of Social Justice & Empowerment",
            summary = "Single national identity card for persons with disabilities to easily access government pensions, travel concessions, and welfare schemes.",
            eligibility = "Persons with any benchmark disability",
            location = "Swavlamban Portal / District Hospital",
            needs = setOf(SupportNeed.VISUAL, SupportNeed.HEARING, SupportNeed.MOBILITY, SupportNeed.COGNITIVE),
            url = "https://www.swavlambancard.gov.in/"
        ),
        ResourceItem(
            id = "sch-2",
            category = Category.SCHEMES,
            title = "ADIP Scheme — Free Assistive Aids & Appliances",
            organisation = "ALIMCO / DEPwD",
            summary = "Provides free or subsidized wheelchairs, tricycles, hearing aids, smart canes, and Braille kits through assessment camps.",
            eligibility = "40%+ disability certificate & income criteria",
            location = "District Camps & ALIMCO Centres",
            needs = setOf(SupportNeed.VISUAL, SupportNeed.HEARING, SupportNeed.MOBILITY),
            url = "https://www.alimco.in/"
        ),
        ResourceItem(
            id = "sch-3",
            category = Category.SCHEMES,
            title = "Niramaya Health Insurance Scheme",
            organisation = "The National Trust",
            summary = "Affordable health insurance cover up to ₹1 lakh for persons with Autism, Cerebral Palsy, Intellectual Disability, and Multiple Disabilities.",
            eligibility = "Persons covered under the National Trust Act",
            location = "Pan India (Online / Registered NGOs)",
            needs = setOf(SupportNeed.COGNITIVE, SupportNeed.MOBILITY),
            url = "https://thenationaltrust.gov.in/"
        ),
        ResourceItem(
            id = "sup-1",
            category = Category.SUPPORT,
            title = "National Helpline for Persons with Disabilities & Mental Health (Kiran)",
            organisation = "Ministry of Social Justice & Empowerment",
            summary = "24/7 toll-free multilingual helpline offering counselling, crisis support, and guidance on disability rights and services.",
            eligibility = "Open to all persons with disabilities and caregivers",
            location = "Toll-Free Phone Support",
            needs = setOf(SupportNeed.VISUAL, SupportNeed.HEARING, SupportNeed.MOBILITY, SupportNeed.COGNITIVE),
            phone = "18005990019"
        ),
        ResourceItem(
            id = "sup-2",
            category = Category.SUPPORT,
            title = "National Association for the Blind (NAB) Support & Rehab",
            organisation = "NAB India",
            summary = "Mobility training, Braille education, assistive technology guidance, and community rehabilitation services.",
            eligibility = "Persons with visual impairment",
            location = "Pan India State Branches",
            needs = setOf(SupportNeed.VISUAL),
            url = "https://www.nabindia.org/",
            phone = "+912224932820"
        ),
        ResourceItem(
            id = "sup-3",
            category = Category.SUPPORT,
            title = "Free Legal Aid for Disability Rights (RPwD Act 2016)",
            organisation = "National Legal Services Authority (NALSA)",
            summary = "Free legal representation and advice for workplace discrimination, accessibility rights, and pension/benefit disputes.",
            eligibility = "All persons with disabilities under NALSA Act",
            location = "District Legal Services Authorities",
            needs = setOf(SupportNeed.VISUAL, SupportNeed.HEARING, SupportNeed.MOBILITY, SupportNeed.COGNITIVE),
            url = "https://nalsa.gov.in/",
            phone = "15100"
        )
    )

    fun filter(
        resources: List<ResourceItem> = allResources,
        category: Category = Category.ALL,
        need: SupportNeed = SupportNeed.ALL,
        query: String = "",
        savedIds: Set<String> = emptySet()
    ): List<ResourceItem> {
        val q = query.trim().lowercase()
        return resources.filter { item ->
            val matchesCategory = when (category) {
                Category.ALL -> true
                Category.SAVED -> item.id in savedIds
                else -> item.category == category
            }
            val matchesNeed = (need == SupportNeed.ALL) || (need in item.needs)
            val matchesQuery = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.organisation.lowercase().contains(q) ||
                item.summary.lowercase().contains(q) ||
                item.eligibility.lowercase().contains(q) ||
                item.location.lowercase().contains(q)

            matchesCategory && matchesNeed && matchesQuery
        }
    }
}
