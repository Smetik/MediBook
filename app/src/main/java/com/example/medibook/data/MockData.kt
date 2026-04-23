package com.example.medibook.data

import com.example.medibook.R

data class ServiceItem(
    val title: String,
    val filterKey: String,
    val iconRes: Int
)

data class Doctor(
    val id: String,
    val name: String,
    val title: String,
    val hospital: String,
    val rating: String,
    val reviews: String,
    val patients: String,
    val years: String,
    val about: String,
    val fee: String,
    val workTime: String,
    val category: String,
    val initials: String,
    val cardImageRes: Int,
    val profileImageRes: Int
)

data class DateSlot(
    val dayName: String,
    val dayNumber: String
)

object MockData {
    const val FilterAll = "All"
    const val FilterOdontology = "Odontology"
    const val FilterNeurology = "Neurology"
    const val FilterCardiology = "Cardiology"

    val filters = listOf(FilterAll, FilterOdontology, FilterNeurology, FilterCardiology)

    val services = listOf(
        ServiceItem("Odontology", FilterOdontology, R.drawable.tooth),
        ServiceItem("Neurology", FilterNeurology, R.drawable.brain),
        ServiceItem("Cardiology", FilterCardiology, R.drawable.heart)
    )

    val doctors = listOf(
        Doctor(
            id = "ali",
            name = "Dr. Ali Uzair",
            title = "Cardiologist and Surgeon",
            hospital = "Mirpur Medical College and Hospital",
            rating = "4.9",
            reviews = "96 reviews",
            patients = "116+",
            years = "3+",
            about = "Dr. Ali Uzair is a trusted cardiologist in London with strong experience in heart care, surgery support, and patient-focused treatment.",
            fee = "$12",
            workTime = "10:30 AM - 3:30",
            category = FilterCardiology,
            initials = "AU",
            cardImageRes = R.drawable.doctor_profile_photo,
            profileImageRes = R.drawable.doctor_profile_photo
        ),
        Doctor(
            id = "hamza",
            name = "Dr. Hamza Tariq",
            title = "Senior Surgeon",
            hospital = "City Medical Center",
            rating = "4.9",
            reviews = "84 reviews",
            patients = "110+",
            years = "4+",
            about = "Dr. Hamza Tariq is known for calm consultations, careful planning, and steady surgical support for daily patient needs.",
            fee = "$12",
            workTime = "10:30 AM - 3:30",
            category = FilterOdontology,
            initials = "HT",
            cardImageRes = R.drawable.hamza_tariq,
            profileImageRes = R.drawable.hamza_tariq
        ),
        Doctor(
            id = "alina",
            name = "Dr. Alina Fatima",
            title = "Senior Surgeon",
            hospital = "Health Plus Clinic",
            rating = "5.0",
            reviews = "102 reviews",
            patients = "124+",
            years = "5+",
            about = "Dr. Alina Fatima combines surgical experience with clear communication and attentive follow-up care for every patient.",
            fee = "$12",
            workTime = "10:30 AM - 3:30",
            category = FilterNeurology,
            initials = "AF",
            cardImageRes = R.drawable.alina_fatima,
            profileImageRes = R.drawable.alina_fatima
        )
    )

    val bookDates = listOf(
        DateSlot("Sun", "3"),
        DateSlot("Mon", "4"),
        DateSlot("Tue", "5"),
        DateSlot("Wed", "6"),
        DateSlot("Thu", "7")
    )

    val timeSlots = listOf("9:00 AM", "9:30 AM", "10:00 AM", "10:30 AM")
}
