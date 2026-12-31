package az.pekstudios.peksubs.core.model

/** Something that is paid again and again, or a bill that comes once. */
data class Payment(
    /** [NEW] until the payment is saved. */
    val id: Long,
    val name: String,
    val price: Money,
    val schedule: Schedule,
) {
    companion object {
        const val NEW = 0L
    }
}
