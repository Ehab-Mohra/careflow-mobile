package com.careflow.mobile.booking;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** Turns a doctor's working hours into bookable time slots (User Story 4). */
public final class SlotGenerator {

    private SlotGenerator() {
        // utility class
    }

    /**
     * Example: 09:00 to 10:00 with 20-minute slots gives 09:00-09:20, 09:20-09:40, 09:40-10:00.
     * A last slot that does not fit completely before the end time is not created.
     */
    public static List<TimeSlot> generate(LocalDate date, LocalTime dayStart, LocalTime dayEnd, int slotMinutes) {
        if (slotMinutes <= 0) {
            throw new IllegalArgumentException("Slot length must be more than 0 minutes");
        }
        if (dayStart == null || dayEnd == null || !dayEnd.isAfter(dayStart)) {
            throw new IllegalArgumentException("End time must be after start time");
        }
        List<TimeSlot> slots = new ArrayList<>();
        LocalTime current = dayStart;
        while (true) {
            LocalTime next = current.plusMinutes(slotMinutes);
            // stop when the slot passes the end time or goes past midnight
            if (!next.isAfter(current) || next.isAfter(dayEnd)) {
                break;
            }
            slots.add(new TimeSlot(date, current, next));
            current = next;
        }
        return slots;
    }
}
