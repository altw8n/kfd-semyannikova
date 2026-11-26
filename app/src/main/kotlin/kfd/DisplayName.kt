package kfd

fun displayName(name: String?): String {
    val tName = name?.trim()
    return if (tName.isNullOrEmpty()) {
        "Гость"
    } else {
        tName
    }
}
