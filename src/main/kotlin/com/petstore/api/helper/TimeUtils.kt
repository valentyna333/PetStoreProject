/**
 * Utility object for handling and formatting timestamps in UTC and offset formats.
 */
package com.petstore.api.helper

import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

object TimeUtils {

    /**
     * Returns the current timestamp in UTC formatted as ISO 8601 with milliseconds and 'Z' suffix.
     *
     * Example output: `2025-08-29T06:06:12.123Z`
     *
     * @return Current UTC timestamp as a formatted string.
     */
    fun getCurrentTimestamp(): String {
        val formatter = DateTimeFormatter
            .ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
            .withZone(ZoneOffset.UTC)

        return formatter.format(java.time.Instant.now())
    }

    /**
     * Returns a timestamp in UTC representing a date in the past, offset by the given number of years.
     *
     * Example: If `yearsAgo = 2`, returns the UTC timestamp from two years ago.
     *
     * @param yearsAgo Number of years to subtract from the current date.
     * @return Past UTC timestamp as a formatted string.
     */
    fun getPastTimestamp(yearsAgo: Long = 1): String {
        val formatter = DateTimeFormatter
            .ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
            .withZone(ZoneOffset.UTC)

        val pastDateTime = ZonedDateTime.now(ZoneOffset.UTC).minusYears(yearsAgo)
        return formatter.format(pastDateTime)
    }

    /**
     * Converts a UTC timestamp string (ISO 8601 format) to an offset-based timestamp string.
     *
     * Example input: `2025-08-29T06:06:12.123Z`
     * Example output: `2025-08-29T06:06:12.123+0000`
     *
     * @param input UTC timestamp string to convert.
     * @return Offset-based timestamp string.
     */
    fun formatUtcToOffset(input: String): String {
        val parsedDate = OffsetDateTime.parse(input)
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSZ")
        return parsedDate.format(formatter)
    }
}
