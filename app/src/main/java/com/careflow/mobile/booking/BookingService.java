package com.careflow.mobile.booking;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Booking rules of CareFlow:
 * - a time slot can be booked only once per doctor (User Story 5)
 * - a patient can have only one appointment with the same doctor per day (User Story 5)
 * - cancelling frees the time slot for other patients (User Story 9)
 */
public class BookingService {

    private final List<Appointment> appointments = new ArrayList<>();
    private int nextId = 1;

    public Appointment book(String patient, String doctor, TimeSlot slot) {
        requireText(patient, "Patient name is required");
        requireText(doctor, "Doctor name is required");
        if (slot == null) {
            throw new IllegalArgumentException("Time slot is required");
        }
        if (!isAvailable(doctor, slot)) {
            throw new BookingException("This time was just taken, please choose another");
        }
        if (hasAppointmentOnDay(patient, doctor, slot.getDate())) {
            throw new BookingException("You already have an appointment with this doctor on this day");
        }
        Appointment appointment = new Appointment(nextId++, patient.trim(), doctor.trim(), slot);
        appointments.add(appointment);
        return appointment;
    }

    public void cancel(int appointmentId) {
        Appointment appointment = find(appointmentId);
        if (!appointment.isActive()) {
            throw new BookingException("This appointment is already cancelled");
        }
        appointment.cancel();
    }

    public boolean isAvailable(String doctor, TimeSlot slot) {
        for (Appointment appointment : appointments) {
            if (appointment.isActive()
                    && sameName(appointment.getDoctor(), doctor)
                    && appointment.getSlot().overlaps(slot)) {
                return false;
            }
        }
        return true;
    }

    /** Keeps only the slots that nobody has booked yet with this doctor. */
    public List<TimeSlot> freeSlots(String doctor, List<TimeSlot> slots) {
        List<TimeSlot> free = new ArrayList<>();
        for (TimeSlot slot : slots) {
            if (isAvailable(doctor, slot)) {
                free.add(slot);
            }
        }
        return free;
    }

    /** The patient's active appointments, earliest first (User Story 6). */
    public List<Appointment> appointmentsOf(String patient) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment appointment : appointments) {
            if (appointment.isActive() && sameName(appointment.getPatient(), patient)) {
                result.add(appointment);
            }
        }
        result.sort((a, b) -> a.getSlot().compareTo(b.getSlot()));
        return result;
    }

    private boolean hasAppointmentOnDay(String patient, String doctor, LocalDate day) {
        for (Appointment appointment : appointments) {
            if (appointment.isActive()
                    && sameName(appointment.getPatient(), patient)
                    && sameName(appointment.getDoctor(), doctor)
                    && appointment.getSlot().getDate().equals(day)) {
                return true;
            }
        }
        return false;
    }

    private Appointment find(int appointmentId) {
        for (Appointment appointment : appointments) {
            if (appointment.getId() == appointmentId) {
                return appointment;
            }
        }
        throw new BookingException("Appointment not found");
    }

    private static boolean sameName(String a, String b) {
        return a.trim().equalsIgnoreCase(b.trim());
    }

    private static void requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
    }
}
