package com.marcusrosado.showroom

data class Person(val name: String, val note: String)
data class Chat(val fromMe: Boolean, val text: String)
data class Mail(val from: String, val subject: String, val snippet: String, val time: String)
data class Track(val title: String, val artist: String, val album: String, val seconds: Int)
data class Alarm(val time: String, val label: String, val days: String)
data class Ask(val title: String, val text: String, val confirm: String, val dismiss: String)
data class Notice(val text: String, val action: String)
data class Place(val name: String, val area: String)
data class Event(val title: String, val time: String, val place: String)

object Sample {
    val people: List<Person> = listOf(
        Person("Noor Haddad", "Lives in Amman"),
        Person("Ren Morita", "Climbing gym"),
        Person("Kiran Mehta", "College roommate"),
        Person("Robin Lind", "Lives in Malmo"),
        Person("Deniz Kaya", "Running group"),
        Person("Sasha Novak", "Book club"),
        Person("Tobi Okafor", "Works in Lagos"),
        Person("Camille Girard", "Next door"),
        Person("Jiwon Seo", "Design studio"),
        Person("Dani Reyes", "From Valencia"),
        Person("Lin Zhou", "Cycling buddy"),
        Person("Anh Tran", "Pottery class"),
        Person("Amari Mensah", "Chess club"),
        Person("Kim Weber", "Lives in Basel"),
        Person("Rowan Walsh", "Old coworker"),
        Person("Ariel Paz", "Music lessons")
    )

    val chat: List<Chat> = listOf(
        Chat(false, "Are we still on for the coast this weekend?"),
        Chat(true, "Yes, I cleared Friday afternoon so we can beat traffic."),
        Chat(false, "Nice! What time should I be ready?"),
        Chat(true, "Around three if that works for you."),
        Chat(false, "Works for me. Should I pack food for Friday night or stop on the way?"),
        Chat(true, "Let's stop at that bakery before the bridge and grab bread and soup."),
        Chat(false, "Good call. I'll bring coffee beans and the small kettle."),
        Chat(true, "Thank you, the place only has instant."),
        Chat(false, "Did you check the weather for Saturday?"),
        Chat(true, "Clear in the morning, light rain after four."),
        Chat(false, "So we do the headland trail early and stay in for dinner."),
        Chat(true, "Exactly. Bring a warm jacket, it gets windy up there."),
        Chat(false, "Already by the door. Do we need cash for the ferry?"),
        Chat(true, "Card is fine now. See you Friday!")
    )

    val replies: List<String> = listOf(
        "Sounds good to me.",
        "Works on my end.",
        "I can bring that along.",
        "Let's check again on Friday morning.",
        "Good thinking, I almost forgot.",
        "Sure, take your time.",
        "Count me in.",
        "Just let me know when you leave."
    )

    val quickReplies: List<String> = listOf(
        "Sounds good",
        "On my way",
        "See you soon",
        "Works for me",
        "Thanks"
    )

    val mails: List<Mail> = listOf(
        Mail(
            "Noor Haddad",
            "Keys for Saturday",
            "I left the spare set with the downstairs neighbor in case you arrive early.",
            "16:40"
        ),
        Mail(
            "Harbor bakery",
            "Your sourdough order",
            "Your two country loaves will be ready for pickup after nine tomorrow.",
            "14:15"
        ),
        Mail(
            "Robin Lind",
            "Photos from the hike",
            "Uploaded the ridge shots to our shared folder, let me know which ones to print.",
            "11:30"
        ),
        Mail(
            "City library",
            "Two books due soon",
            "The paperback on woodworking and the atlas are due back this Thursday.",
            "09:05"
        ),
        Mail(
            "Kiran Mehta",
            "Dinner next week",
            "Are you free Tuesday evening to try the new dumpling spot by the canal?",
            "Yesterday"
        ),
        Mail(
            "North clinic",
            "Appointment reminder",
            "Your annual checkup is set for Thursday at ten in the morning.",
            "Yesterday"
        ),
        Mail(
            "Sasha Novak",
            "Book club pick",
            "We settled on the short story collection for January, about two hundred pages.",
            "Dec 21"
        ),
        Mail(
            "River bike shop",
            "Wheel true and brake pads",
            "Your commuter bike is tuned up and ready whenever you want to swing by.",
            "Dec 20"
        ),
        Mail(
            "Tobi Okafor",
            "Train tickets",
            "Booked the afternoon express so we have time for coffee near the station.",
            "Dec 19"
        ),
        Mail(
            "Loom pottery",
            "Winter kiln schedule",
            "Glaze firing starts Friday morning, please label your bowls on the bottom.",
            "Dec 17"
        )
    )

    val tracks: List<Track> = listOf(
        Track("Late ferry home", "Maren Sol", "Harbor glass", 214),
        Track("Paper lanterns", "Bram Vermeer", "Quiet street", 186),
        Track("Rain on tin", "Pebble yard", "North window", 248),
        Track("Cedar smoke", "Hana Osei", "Dry hills", 195),
        Track("Second cup", "Mina Kora", "Morning table", 162),
        Track("Blue gravel", "Dario Bellini", "Long drive", 279),
        Track("Glass hallway", "Idris Kane", "After six", 231),
        Track("Warm static", "Linden street", "Coastline notes", 304)
    )

    val alarms: List<Alarm> = listOf(
        Alarm("06:30", "Morning run", "Mon, Wed, Fri"),
        Alarm("07:15", "Wake up", "Weekdays"),
        Alarm("08:45", "Weekend coffee", "Sat, Sun"),
        Alarm("13:00", "Take vitamins", "Every day"),
        Alarm("22:15", "Read before sleep", "Sun to Thu")
    )

    val tasks: List<String> = listOf(
        "Buy coffee beans",
        "Water the balcony plants",
        "Return library books",
        "Pick up dry cleaning",
        "Call the dentist",
        "Replace kitchen light bulb",
        "Pack rain jacket",
        "Pay electricity bill",
        "Sharpen chef knife",
        "Clean bike chain"
    )

    val asks: List<Ask> = listOf(
        Ask(
            "Delete message?",
            "This removes the thread from your inbox and cannot be undone.",
            "Delete",
            "Cancel"
        ),
        Ask(
            "Sign out?",
            "Your saved drafts stay on this device until you sign back in.",
            "Sign out",
            "Stay signed in"
        ),
        Ask(
            "Discard draft?",
            "Your unsent reply will be lost if you leave now.",
            "Discard",
            "Keep editing"
        ),
        Ask(
            "Allow location access?",
            "Used to show nearby transit stops and local weather forecasts.",
            "Allow",
            "Not now"
        ),
        Ask(
            "Reset preferences?",
            "All custom colors, alarms, and sorting options return to default.",
            "Reset",
            "Cancel"
        )
    )

    val notices: List<Notice> = listOf(
        Notice("Conversation archived", "Undo"),
        Notice("Moved to trash", "Undo"),
        Notice("Link copied", "Share"),
        Notice("No internet connection", "Retry"),
        Notice("Alarm set for 07:15", "Change"),
        Notice("Photo saved to downloads", "View")
    )

    val places: List<Place> = listOf(
        Place("Kyoto", "Japan"),
        Place("Lisbon", "Portugal"),
        Place("Machu Picchu", "Peru"),
        Place("Reykjavik", "Iceland"),
        Place("Petra", "Jordan"),
        Place("Bergen", "Norway"),
        Place("Marrakesh", "Morocco"),
        Place("Acropolis", "Greece"),
        Place("Oaxaca", "Mexico"),
        Place("Ghent", "Belgium")
    )

    val events: List<Event> = listOf(
        Event("Dentist checkup", "Thu 10:00", "North clinic"),
        Event("Pottery workshop", "Fri 18:30", "Loom studio"),
        Event("Saturday market", "Sat 09:00", "Harbor square"),
        Event("Dinner with Kiran", "Tue 19:30", "Canal noodle house"),
        Event("Book club", "Wed 19:00", "Maple corner cafe"),
        Event("Morning run", "Sun 08:00", "Riverfront path")
    )

    val actions: List<String> = listOf(
        "Save",
        "Share",
        "Send",
        "Reply",
        "Archive",
        "Download",
        "Edit",
        "Copy",
        "Print",
        "Schedule",
        "Pin",
        "Add note"
    )

    val filters: List<String> = listOf(
        "Unread",
        "Starred",
        "Today",
        "This week",
        "With photos",
        "Nearby",
        "Open now",
        "Free"
    )

    val interests: List<String> = listOf(
        "Hiking",
        "Cooking",
        "Film photography",
        "Cycling",
        "Ceramics",
        "Jazz",
        "Gardening",
        "Woodworking"
    )

    val tabs: List<String> = listOf(
        "Home",
        "Inbox",
        "Calendar",
        "Music",
        "Saved",
        "Notes"
    )

    val menu: List<String> = listOf(
        "Mark unread",
        "Mute",
        "Move to",
        "Rename",
        "Duplicate",
        "Export",
        "Sort by",
        "Select all",
        "Settings",
        "Report"
    )

    val searches: List<String> = listOf(
        "Sourdough bread recipe",
        "Weekend ferry schedule",
        "Waterproof rain jacket",
        "Indoor plants low light",
        "Local farmers market",
        "Easy weeknight soup",
        "Bike tire pressure",
        "Ceramic coffee mug",
        "Quiet coastal towns",
        "Cast iron care"
    )

    val fields: List<String> = listOf(
        "Name",
        "Email",
        "Phone",
        "City",
        "Title",
        "Notes",
        "Password",
        "Website"
    )

    val fieldErrors: List<String> = listOf(
        "Too short, use eight characters",
        "Invalid email, include an @ sign",
        "Letters not allowed, enter digits only",
        "Date passed, pick a future day"
    )

    val paragraph: String =
        "Rain tapped on the kitchen skylight while the kettle began to hum. " +
            "Mira set two mugs beside the breadboard and opened the back door a crack. " +
            "Cool air drifted in from the garden, smelling of wet cedar and rosemary. " +
            "Across the narrow lane, a single porch lamp stayed lit against the pale gray morning sky."

    val pangrams: List<String> = listOf(
        "Warm light over quiet water",
        "Fresh figs and warm bread",
        "Quiet streets before dawn",
        "Salt air by the harbor",
        "Cold rain on glass"
    )
}
