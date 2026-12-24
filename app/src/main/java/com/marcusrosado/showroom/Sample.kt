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
        Person("Emma", "555 0104"),
        Person("David", "555 0112"),
        Person("Clara", "555 0119"),
        Person("Sam", "555 0123"),
        Person("Hannah", "555 0136"),
        Person("Ben", "555 0141"),
        Person("Julia", "555 0148"),
        Person("Mark", "555 0152"),
        Person("Nina", "555 0159"),
        Person("Alex", "555 0164"),
        Person("Laura", "555 0171"),
        Person("Tom", "555 0178"),
        Person("Grace", "555 0183"),
        Person("Owen", "555 0189"),
        Person("Kate", "555 0192"),
        Person("Paul", "555 0197")
    )

    val chat: List<Chat> = listOf(
        Chat(false, "Are we still meeting at two?"),
        Chat(true, "Running ten minutes late."),
        Chat(false, "No problem. Same place?"),
        Chat(true, "Yes, near the main entrance."),
        Chat(false, "Can you send the address again?"),
        Chat(true, "Just sent it to your email."),
        Chat(false, "Got it, thanks. I will head over now."),
        Chat(true, "Sounds good. Let me know when you get there."),
        Chat(false, "Do you need me to print the notes?"),
        Chat(true, "No need, I have them on my laptop."),
        Chat(false, "Okay. Parking looks busy on this street."),
        Chat(true, "There is a garage one block north."),
        Chat(false, "Found a spot. Walking over now."),
        Chat(true, "See you in a few minutes.")
    )

    val replies: List<String> = listOf(
        "See you then.",
        "Let me know when you arrive.",
        "Sent the address.",
        "I will check and get back to you.",
        "Call you in ten minutes.",
        "No problem.",
        "Sounds good.",
        "Works for me."
    )

    val quickReplies: List<String> = listOf(
        "Works for me",
        "On my way",
        "Got it, thanks",
        "Will do",
        "Thanks"
    )

    val mails: List<Mail> = listOf(
        Mail(
            "Emma",
            "Meeting moved to 14:00",
            "We pushed the weekly call back by an hour today.",
            "16:40"
        ),
        Mail(
            "Payroll",
            "Statement for November",
            "Your monthly pay statement is ready to view in your account.",
            "14:15"
        ),
        Mail(
            "Clara",
            "Photos from Tuesday",
            "I added the pictures from the site visit to the shared folder.",
            "11:30"
        ),
        Mail(
            "IT",
            "Password changed",
            "Your account password was updated from a new browser.",
            "09:05"
        ),
        Mail(
            "Hannah",
            "Lunch tomorrow",
            "Let me know if noon works to grab lunch near the office.",
            "Yesterday"
        ),
        Mail(
            "Calendar",
            "Appointment reminder",
            "Your dentist appointment is scheduled for Thursday at 10:00.",
            "Yesterday"
        ),
        Mail(
            "Julia",
            "Office event photos",
            "Here are the photos from last week if you want to save them.",
            "Dec 21"
        ),
        Mail(
            "Billing",
            "Invoice for November",
            "Your November invoice is attached and due on the first of the month.",
            "Dec 20"
        ),
        Mail(
            "Nina",
            "Updated schedule",
            "I sent over the revised dates for next month.",
            "Dec 19"
        ),
        Mail(
            "Support",
            "Ticket closed",
            "Your request has been marked as resolved.",
            "Dec 17"
        )
    )

    val tracks: List<Track> = listOf(
        Track("Sunday", "Eric", "North", 214),
        Track("Drive", "Vera", "Transit", 186),
        Track("Home", "Nolan", "Rooms", 248),
        Track("October", "Tessa", "Months", 195),
        Track("Morning", "Jude", "Hours", 162),
        Track("Coast", "Joel", "Maps", 279),
        Track("Two days", "Adam", "Later", 231),
        Track("Station", "Maya", "Lines", 304)
    )

    val alarms: List<Alarm> = listOf(
        Alarm("06:30", "Gym", "Mon, Wed, Fri"),
        Alarm("07:15", "Work", "Weekdays"),
        Alarm("08:45", "Weekend", "Sat, Sun"),
        Alarm("13:00", "Lunch", "Every day"),
        Alarm("22:15", "Bedtime", "Sun to Thu")
    )

    val tasks: List<String> = listOf(
        "Buy groceries",
        "Pay rent",
        "Call the dentist",
        "Send invoice",
        "Pick up laundry",
        "Book flight",
        "Renew passport",
        "Pay electric bill",
        "Reply to email",
        "Schedule car service"
    )

    val asks: List<Ask> = listOf(
        Ask(
            "Delete message?",
            "This message will be permanently removed.",
            "Delete",
            "Cancel"
        ),
        Ask(
            "Sign out?",
            "You will need to sign in again to sync your account.",
            "Sign out",
            "Stay signed in"
        ),
        Ask(
            "Discard draft?",
            "Your unsent changes will be lost.",
            "Discard",
            "Keep editing"
        ),
        Ask(
            "Allow location access?",
            "Used to show local weather and nearby places.",
            "Allow",
            "Not now"
        ),
        Ask(
            "Reset settings?",
            "All settings will return to their default values.",
            "Reset",
            "Cancel"
        )
    )

    val notices: List<Notice> = listOf(
        Notice("Message archived", "Undo"),
        Notice("Moved to trash", "Undo"),
        Notice("Link copied", "Share"),
        Notice("No internet connection", "Retry"),
        Notice("Alarm set for 07:15", "Change"),
        Notice("Saved to downloads", "View")
    )

    val places: List<Place> = listOf(
        Place("Tokyo", "Japan"),
        Place("Lisbon", "Portugal"),
        Place("Lima", "Peru"),
        Place("Reykjavik", "Iceland"),
        Place("Amman", "Jordan"),
        Place("Oslo", "Norway"),
        Place("Casablanca", "Morocco"),
        Place("Athens", "Greece"),
        Place("Mexico City", "Mexico"),
        Place("Brussels", "Belgium")
    )

    val events: List<Event> = listOf(
        Event("Dentist", "Thu 10:00", "Dental clinic"),
        Event("Team meeting", "Fri 14:00", "Room 4B"),
        Event("Project review", "Mon 11:00", "Main office"),
        Event("Lunch with Hannah", "Tue 12:30", "City center"),
        Event("Gym", "Wed 18:00", "Fitness center"),
        Event("Flight to Oslo", "Sat 08:30", "Terminal 2")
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
        "Music",
        "Sports",
        "Travel",
        "News",
        "Food",
        "Science",
        "Film",
        "Books"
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
        "Weather tomorrow",
        "Flights to Oslo",
        "Train schedule",
        "Post office hours",
        "Currency converter",
        "Grocery store nearby",
        "Passport renewal",
        "Local news",
        "Parking near station",
        "Time in Tokyo"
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
        "Use at least 8 characters",
        "Enter a valid email address",
        "Enter numbers only",
        "Choose a future date"
    )

    val paragraph: String =
        "Typography shapes how clearly text reads at different sizes. " +
            "Consistent spacing, open counters, and balanced line height help the eye move across each line without strain. " +
            "Simple proportions keep headings, labels, and longer paragraphs legible on paper and on screens."

    val pangrams: List<String> = listOf(
        "Quick notes for today",
        "Early flight on Monday",
        "Open daily nine to five",
        "One hour by train",
        "Next bus at twelve"
    )
}
