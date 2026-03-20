package me.nathanfallet.ndsmusicplayer.domain.model

data class ConvertedTrack(
    val midiBytes: ByteArray,
    val sf2Bytes: ByteArray,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ConvertedTrack) return false
        return midiBytes.contentEquals(other.midiBytes) && sf2Bytes.contentEquals(other.sf2Bytes)
    }
    override fun hashCode(): Int = 31 * midiBytes.contentHashCode() + sf2Bytes.contentHashCode()
}
