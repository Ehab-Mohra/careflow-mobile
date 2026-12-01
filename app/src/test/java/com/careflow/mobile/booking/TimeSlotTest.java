package com.careflow.mobile.booking;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.Test;

public class TimeSlotTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 6);

    private static TimeSlot slot(String start, String end) {
        return new TimeSlot(DAY, LocalTime.parse(start), LocalTime.parse(end));
    }

    @Test
    public void createsValidSlot() {
        TimeSlot s = slot("09:00", "09:20");
        assertEquals(DAY, s.getDate());
        assertEquals(LocalTime.of(9, 0), s.getStart());
        assertEquals(LocalTime.of(9, 20), s.getEnd());
        assertEquals(20, s.lengthInMinutes());
        assertEquals("2026-12-06 09:00-09:20", s.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsMissingDate() {
        new TimeSlot(null, LocalTime.of(9, 0), LocalTime.of(9, 20));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsMissingStart() {
        new TimeSlot(DAY, null, LocalTime.of(9, 20));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsMissingEnd() {
        new TimeSlot(DAY, LocalTime.of(9, 0), null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsEndBeforeStart() {
        slot("10:00", "09:00");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsEqualStartAndEnd() {
        slot("10:00", "10:00");
    }

    @Test
    public void overlappingSlotsOnSameDayOverlap() {
        assertTrue(slot("09:00", "09:30").overlaps(slot("09:15", "09:45")));
        assertTrue(slot("09:15", "09:45").overlaps(slot("09:00", "09:30")));
    }

    @Test
    public void slotsNextToEachOtherDoNotOverlap() {
        assertFalse(slot("09:00", "09:20").overlaps(slot("09:20", "09:40")));
        assertFalse(slot("09:20", "09:40").overlaps(slot("09:00", "09:20")));
    }

    @Test
    public void sameTimeOnAnotherDayDoesNotOverlap() {
        TimeSlot tomorrow = new TimeSlot(DAY.plusDays(1), LocalTime.of(9, 0), LocalTime.of(9, 20));
        assertFalse(slot("09:00", "09:20").overlaps(tomorrow));
    }

    @Test
    public void comparesByDateThenStartTime() {
        TimeSlot early = slot("09:00", "09:20");
        TimeSlot late = slot("11:00", "11:20");
        TimeSlot nextDay = new TimeSlot(DAY.plusDays(1), LocalTime.of(8, 0), LocalTime.of(8, 20));
        assertTrue(early.compareTo(late) < 0);
        assertTrue(late.compareTo(early) > 0);
        assertTrue(late.compareTo(nextDay) < 0);
        assertEquals(0, early.compareTo(slot("09:00", "09:20")));
    }

    @Test
    public void equalsAndHashCode() {
        TimeSlot s = slot("09:00", "09:20");
        assertEquals(s, s);
        assertEquals(s, slot("09:00", "09:20"));
        assertEquals(s.hashCode(), slot("09:00", "09:20").hashCode());
        assertNotEquals(s, slot("09:20", "09:40"));
        assertNotEquals(s, slot("09:00", "09:30"));
        assertNotEquals(s, new TimeSlot(DAY.plusDays(1), LocalTime.of(9, 0), LocalTime.of(9, 20)));
        assertNotEquals(s, null);
        assertNotEquals(s, "09:00-09:20");
    }
}
