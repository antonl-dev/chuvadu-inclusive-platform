package com.saksham.inclusive

data class ShowcaseVideo(
    val id: String,
    val title: String,
    val creator: String,
    val tag: String,
    val description: String,
    val audioDescription: String,
    val videoUrl: String
)

object ShowcaseRepository {
    val videos: List<ShowcaseVideo> = listOf(
        ShowcaseVideo(
            id = "vid-1",
            title = "Handmade Botanical & Craft Showcase",
            creator = "Ananya K. • Kochi",
            tag = "Crafts & Business",
            description = "Showcasing eco-friendly handmade floral decor and small-batch craft gifts available for custom orders.",
            audioDescription = "Close-up video of colorful blooming flowers and natural craft inspiration in bright daylight.",
            videoUrl = "https://interactive-examples.mdn.mozilla.net/media/cc0-videos/flower.mp4"
        ),
        ShowcaseVideo(
            id = "vid-2",
            title = "Artisanal Craft & Workshop Preview",
            creator = "Rahul M. • Bengaluru",
            tag = "Skill Showcase",
            description = "Quick look at handmade workshop creations and accessible workstation setup for independent creators.",
            audioDescription = "Short 5-second demonstration clip highlighting fine craft movement and detail.",
            videoUrl = "https://download.samplelib.com/mp4/sample-5s.mp4"
        ),
        ShowcaseVideo(
            id = "vid-3",
            title = "Virtual Stage & Rhythm Performance",
            creator = "Meera S. • Chennai",
            tag = "Virtual Talent",
            description = "Online talent showcase demonstrating rhythm, timing, and virtual performance for community events.",
            audioDescription = "10-second virtual performance reel showcasing movement and pacing.",
            videoUrl = "https://download.samplelib.com/mp4/sample-10s.mp4"
        ),
        ShowcaseVideo(
            id = "vid-4",
            title = "Digital Storytelling & Animation Reel",
            creator = "Arjun V. • Thiruvananthapuram",
            tag = "Digital Art",
            description = "3D animation and digital storytelling portfolio created using accessible assistive tools.",
            audioDescription = "Animated short trailer showcasing character storytelling and visual direction.",
            videoUrl = "https://media.w3.org/2010/05/sintel/trailer.mp4"
        )
    )
}
