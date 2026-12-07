package com.pgconnect.app.resident.ui.myroom

/**
 * Small, deterministic PG/room assistant. It runs entirely on-device so the card always answers
 * instantly and can never hang on a slow network. It covers the questions residents actually ask
 * about their room and PG facilities.
 */
object RoomAssistant {
    data class Answer(val title: String, val detail: String)

    private val topics = listOf(
        Topic(
            keywords = listOf("wifi", "wi-fi", "internet", "net", "speed"),
            title = "Wi-Fi",
            detail = "High-speed Wi-Fi is included. The network name and password are on the card in your room; if it keeps dropping, raise a complaint so the caretaker can reset the router.",
        ),
        Topic(
            keywords = listOf("water", "ro", "drinking", "filter"),
            title = "Drinking water",
            detail = "RO drinking water is available at the common dispenser. The filter is serviced weekly — report a changed taste or low flow through Complaints.",
        ),
        Topic(
            keywords = listOf("power", "backup", "electricity", "light", "fan", "ups"),
            title = "Power backup",
            detail = "Power backup covers lights, fans and the Wi-Fi router during outages. Heavy appliances such as irons and heaters must not be run on backup sockets.",
        ),
        Topic(
            keywords = listOf("clean", "cleaning", "housekeeping", "dust", "broom"),
            title = "Housekeeping",
            detail = "Rooms are cleaned daily and bathrooms sanitised daily. If a slot is missed, raise a complaint and mention the room number. The full checklist lives under Services.",
        ),
        Topic(
            keywords = listOf("laundry", "wash", "clothes", "washing"),
            title = "Laundry",
            detail = "The laundry area is open from 7 AM to 10 PM. Wash your own clothes and clear the machine when done; report a leaking or noisy machine through Complaints.",
        ),
        Topic(
            keywords = listOf("cctv", "security", "camera", "safe", "gate"),
            title = "Security",
            detail = "CCTV covers the entrance, corridors and common areas. The main gate is locked after 11 PM — carry your resident ID if you return late.",
        ),
        Topic(
            keywords = listOf("geyser", "hot water", "shower", "bath"),
            title = "Hot water",
            detail = "Geysers run 6–9 AM and 7–10 PM. If the geyser is not heating, raise a complaint with your room number and the caretaker will check the connection.",
        ),
        Topic(
            keywords = listOf("desk", "study", "chair", "table"),
            title = "Study desk",
            detail = "Every bed has a study desk and chair. Request a replacement through Complaints if something is broken; do not move furniture between rooms without approval.",
        ),
        Topic(
            keywords = listOf("rent", "payment", "pay", "bill", "due"),
            title = "Rent & bills",
            detail = "Your current bill and history are under Payments. Rent is due by the 5th; pay through UPI / Google Pay from the Payments screen, then keep the receipt.",
        ),
        Topic(
            keywords = listOf("complaint", "issue", "broken", "repair", "fix"),
            title = "Reporting an issue",
            detail = "Open Complaints, describe the problem and submit. Your caretaker assigns the priority and updates the status; solved items move to Notices under resolved history.",
        ),
        Topic(
            keywords = listOf("visitor", "guest", "friend", "come over"),
            title = "Visitors",
            detail = "Guests are welcome in common areas until 9 PM. Overnight guests need caretaker approval. House rules in More has the full policy.",
        ),
        Topic(
            keywords = listOf("food", "mess", "meal", "breakfast", "dinner"),
            title = "Food & mess",
            detail = "Meal timings are posted in the dining area. Share menu feedback through the More screen so the PG team can act on it.",
        ),
    )

    private data class Topic(val keywords: List<String>, val title: String, val detail: String)

    private val suggestions = listOf("Wi-Fi", "Drinking water", "Housekeeping", "Power backup", "Rent")

    fun suggestions(): List<String> = suggestions

    fun answer(question: String): Answer {
        val normalized = question.lowercase()
        val match = topics.firstOrNull { topic -> topic.keywords.any { normalized.contains(it) } }
        return if (match != null) {
            Answer(match.title, match.detail)
        } else {
            Answer(
                "Ask about your PG",
                "I can help with Wi-Fi, drinking water, power backup, housekeeping, laundry, security, hot water, study desk, rent and complaints. Try one of the quick topics below.",
            )
        }
    }
}
