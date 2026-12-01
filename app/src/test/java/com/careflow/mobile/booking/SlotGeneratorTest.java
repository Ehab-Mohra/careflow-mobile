package com.careflow.mobile.booking;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.Test;

public class SlotGeneratorTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 6);

    @Test
    public void splitsWorkingHoursIntoSlots() {
        List<TimeSlot> slots = SlotGenerator.generate(DAY, LocalTime.of(9, 0), LocalTime.of(10, 0), 20);
        assertEquals(3, slots.size());
        assertEquals(new TimeSlot(DAY, LocalTime.of(9, 0), LocalTime.of(9, 20)), slots.get(0));
        assertEquals(new TimeSlot(DAY, LocalTime.of(9, 20), LocalTime.of(9, 40)), slots.get(1));
        assertEquals(new TimeSlot(DAY, LocalTime.of(9, 40), LocalTime.of(10, 0)), slots.get(2));
    }

    @Test
    public void dropsLastSlotThatDoesNotFit() {
        List<TimeSlot> slots = SlotGenerator.generate(DAY, LocalTime.of(9, 0), LocalTime.of(10, 10), 20);
        assertEquals(3, slots.size());
        assertEquals(LocalTime.of(10, 0), slots.get(2).getEnd());
    }

    @Test
    public void returnsNoSlotsWhenSlotIsLongerThanTheDay() {
        assertTrue(SlotGenerator.generate(DAY, LocalTime.of(9, 0), LocalTime.of(9, 10), 20).isEmpty());
    }

    @Test
    public void stopsAtMidnight() {
        List<TimeSlot> slots = SlotGenerator.generate(DAY, LocalTime.of(23, 0), LocalTime.of(23, 59), 30);
        assertEquals(1, slots.size());
        assertEquals(LocalTime.of(23, 30), slots.get(0).getEnd());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsZeroLength() {
        SlotGenerator.generate(DAY, LocalTime.of(9, 0), LocalTime.of(10, 0), 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsNegativeLength() {
        SlotGenerator.generate(DAY, LocalTime.of(9, 0), LocalTime.of(10, 0), -5);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsEndBeforeStart() {
        SlotGenerator.generate(DAY, LocalTime.of(13, 0), LocalTime.of(9, 0), 20);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsMissingStart() {
        SlotGenerator.generate(DAY, null, LocalTime.of(9, 0), 20);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsMissingEnd() {
        SlotGenerator.generate(DAY, LocalTime.of(9, 0), null, 20);
    }
}
