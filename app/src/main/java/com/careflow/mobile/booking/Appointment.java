package com.careflow.mobile.booking;

/** One patient booked with one doctor in one time slot. */
public final class Appointment {

    private final int id;
    private final String patient;
    private final String doctor;
    private final TimeSlot slot;
    private AppointmentStatus status = AppointmentStatus.BOOKED;

    Appointment(int id, String patient, String doctor, TimeSlot slot) {
        this.id = id;
        this.patient = patient;
        this.doctor = doctor;
        this.slot = slot;
    }

    public int getId() {
        return id;
    }

    public String getPatient() {
        return patient;
    }

    public String getDoctor() {
        return doctor;
    }

    public TimeSlot getSlot() {
        return slot;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public boolean isActive() {
        return status == AppointmentStatus.BOOKED;
    }

    void cancel() {
        status = AppointmentStatus.CANCELLED;
    }
}
