package com.occupationform.test.utils

object OccupationValidator {

    fun validateCompanyName(name: String): String? {
        return if (name.trim().isEmpty()) {
            "Company name is required"
        } else {
            null
        }
    }

    fun validateAddress(address: String): String? {
        return if (address.trim().length < 10) {
            "Address must be at least 10 characters"
        } else {
            null
        }
    }

    fun validateCity(city: String): String? {
        return if (city.trim().length < 3) {
            "City name must be at least 3 characters"
        } else {
            null
        }
    }

    fun validatePhone(phone: String): String? {
        if (phone.isBlank()) {
            return "Phone number is required"
        }

        if (!phone.all { it.isDigit() }) {
            return "Phone number must be numeric"
        }

        if (phone.length < 8) {
            return "Phone number must be at least 8 digits"
        }

        return null
    }

    fun validateNpwp(npwp: String): String? {

        if (npwp.isBlank()) return null // optional

        if (!npwp.all { it.isDigit() }) {
            return "NPWP must be numeric"
        }

        if (npwp.length < 15) {
            return "NPWP must be at least 15 digits"
        }

        return null
    }
}
