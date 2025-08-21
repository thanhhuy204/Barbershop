package service;

import entity.Appointment;

import java.sql.Date;
import java.sql.Time;

public interface AppointmentService {
    Appointment book(Long userId, Long serviceId, Long employeeId, Date date, Time startTime);
}
