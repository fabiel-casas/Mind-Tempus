package virtus.synergy.repository

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import virtus.synergy.repository.data.ZonedDateTimeDeserializer
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime

class ZonedDateTimeDeserializerTest {

    @Test
    fun writeAndReadPreservesInstantAcrossTimeZones() {
        val targetZone = ZoneId.of("Europe/Amsterdam")
        val deserializer = ZonedDateTimeDeserializer(
            writeZoneOffset = ZoneOffset.UTC,
            readZoneOffset = targetZone,
        )
        val original = ZonedDateTime.of(2026, 7, 15, 14, 30, 0, 0, ZoneId.of("America/New_York"))

        val serialized = deserializer.write(original)
        val restored = deserializer.read(serialized)

        assertEquals(original.toInstant(), restored?.toInstant())
        assertEquals(targetZone, restored?.zone)
    }

    @Test
    fun nullInputReturnsNull() {
        val deserializer = ZonedDateTimeDeserializer()
        assertNull(deserializer.write(null))
        assertNull(deserializer.read(null))
    }
}
