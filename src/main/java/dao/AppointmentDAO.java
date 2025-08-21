package dao;

import entity.Appointment;

import java.sql.Date;
import java.sql.Time;
import java.util.List;

public interface AppointmentDAO {
    void save(Appointment appt);
    List<Appointment> findByEmployeeAndDate(Long employeeId, Date date);
    boolean existsOverlap(Long employeeId, Date date, Time start, Time end);
}
