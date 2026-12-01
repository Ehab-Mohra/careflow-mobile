package com.careflow.mobile.booking;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

public class BookingServiceTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 6);

    private BookingService service;
    private List<TimeSlot> slots;

    @Before
    public void setUp() {
        service = new BookingService();
        slots = SlotGenerator.generate(DAY, LocalTime.of(9, 0), LocalTime.of(10, 0), 20);
    }

    @Test
    public void booksAFreeSlot() {
        Appointment a = service.book("  Ahmad  ", " Dr. Sara ", slots.get(0));
        assertEquals(1, a.getId());
        assertEquals("Ahmad", a.getPatient());
        assertEquals("Dr. Sara", a.getDoctor());
        assertSame(slots.get(0), a.getSlot());
        assertEquals(AppointmentStatus.BOOKED, a.getStatus());
        assertTrue(a.isActive());
        assertFalse(service.isAvailable("Dr. Sara", slots.get(0)));
    }

    @Test
    public void givesEachAppointmentANewId() {
        assertEquals(1, service.book("Ahmad", "Dr. Sara", slots.get(0)).getId());
        assertEquals(2, service.book("Mona", "Dr. Sara", slots.get(1)).getId());
    }

    @Test
    public void preventsDoubleBookingOfTheSameSlot() {
        service.book("Ahmad", "Dr. Sara", slots.get(0));
        BookingException e = assertThrows(BookingException.class,
                () -> service.book("Mona", "dr. sara", slots.get(0)));
        assertEquals("This time was just taken, please choose another", e.getMessage());
    }

    @Test
    public void preventsBookingAnOverlappingTime() {
        service.book("Ahmad", "Dr. Sara", slots.get(0));
        TimeSlot overlapping = new TimeSlot(DAY, LocalTime.of(9, 10), LocalTime.of(9, 30));
        assertThrows(BookingException.class, () -> service.book("Mona", "Dr. Sara", overlapping));
    }

    @Test
    public void sameSlotWithAnotherDoctorIsFine() {
        service.book("Ahmad", "Dr. Sara", slots.get(0));
        Appointment other = service.book("Mona", "Dr. Omar", slots.get(0));
        assertEquals("Dr. Omar", other.getDoctor());
    }

    @Test
    public void onePatientCannotBookTheSameDoctorTwiceInADay() {
        service.book("Ahmad", "Dr. Sara", slots.get(0));
        BookingException e = assertThrows(BookingException.class,
                () -> service.book("ahmad", "Dr. Sara", slots.get(2)));
        assertEquals("You already have an appointment with this doctor on this day", e.getMessage());
    }

    @Test
    public void samePatientCanSeeTheSameDoctorOnAnotherDay() {
        service.book("Ahmad", "Dr. Sara", slots.get(0));
        TimeSlot tomorrow = new TimeSlot(DAY.plusDays(1), LocalTime.of(9, 0), LocalTime.of(9, 20));
        assertEquals(2, service.book("Ahmad", "Dr. Sara", tomorrow).getId());
    }

    @Test
    public void samePatientCanSeeAnotherDoctorOnTheSameDay() {
        service.book("Ahmad", "Dr. Sara", slots.get(0));
        assertEquals(2, service.book("Ahmad", "Dr. Omar", slots.get(1)).getId());
    }

    @Test
    public void rejectsMissingDetails() {
        assertThrows(IllegalArgumentException.class, () -> service.book(null, "Dr. Sara", slots.get(0)));
        assertThrows(IllegalArgumentException.class, () -> service.book("   ", "Dr. Sara", slots.get(0)));
        assertThrows(IllegalArgumentException.class, () -> service.book("Ahmad", "", slots.get(0)));
        assertThrows(IllegalArgumentException.class, () -> service.book("Ahmad", "Dr. Sara", null));
    }

    @Test
    public void cancellingFreesTheSlotForOthers() {
        Appointment a = service.book("Ahmad", "Dr. Sara", slots.get(0));
        service.cancel(a.getId());
        assertEquals(AppointmentStatus.CANCELLED, a.getStatus());
        assertFalse(a.isActive());
        assertTrue(service.isAvailable("Dr. Sara", slots.get(0)));
        assertEquals("Mona", service.book("Mona", "Dr. Sara", slots.get(0)).getPatient());
    }

    @Test
    public void cannotCancelTwice() {
        Appointment a = service.book("Ahmad", "Dr. Sara", slots.get(0));
        service.cancel(a.getId());
        BookingException e = assertThrows(BookingException.class, () -> service.cancel(a.getId()));
        assertEquals("This appointment is already cancelled", e.getMessage());
    }

    @Test
    public void cannotCancelAnUnknownAppointment() {
        service.book("Ahmad", "Dr. Sara", slots.get(0));
        BookingException e = assertThrows(BookingException.class, () -> service.cancel(99));
        assertEquals("Appointment not found", e.getMessage());
    }

    @Test
    public void freeSlotsHidesBookedTimes() {
        service.book("Ahmad", "Dr. Sara", slots.get(1));
        List<TimeSlot> free = service.freeSlots("Dr. Sara", slots);
        assertEquals(2, free.size());
        assertFalse(free.contains(slots.get(1)));
        assertEquals(3, service.freeSlots("Dr. Omar", slots).size());
    }

    @Test
    public void listsAPatientsActiveAppointmentsEarliestFirst() {
        TimeSlot tomorrow = new TimeSlot(DAY.plusDays(1), LocalTime.of(8, 0), LocalTime.of(8, 20));
        service.book("Ahmad", "Dr. Sara", tomorrow);
        service.book("Ahmad", "Dr. Omar", slots.get(2));
        Appointment cancelled = service.book("Ahmad", "Dr. Lina", slots.get(0));
        service.book("Mona", "Dr. Sara", slots.get(0));
        service.cancel(cancelled.getId());

        List<Appointment> mine = service.appointmentsOf("ahmad");
        assertEquals(2, mine.size());
        assertEquals(slots.get(2), mine.get(0).getSlot());
        assertEquals(tomorrow, mine.get(1).getSlot());
    }

    @Test
    public void newPatientHasNoAppointments() {
        assertTrue(service.appointmentsOf("Nobody").isEmpty());
    }
}
