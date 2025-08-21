package service;

import dao.AppointmentDAO;
import entity.Appointment;
import entity.Employee;
import entity.Service;
import entity.User;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import java.sql.Date;
import java.sql.Time;
import java.time.LocalTime;

@org.springframework.stereotype.Service // dùng FQN để tránh trùng với entity.Service
public class AppointmentServiceImpl implements AppointmentService {

    private static final int DURATION_MIN = 30; // mọi dịch vụ 30 phút
    private static final LocalTime OPEN  = LocalTime.of(8, 0);
    private static final LocalTime CLOSE = LocalTime.of(21, 0);

    private final AppointmentDAO appointmentDAO;

    @PersistenceContext
    private EntityManager em;

    public AppointmentServiceImpl(AppointmentDAO appointmentDAO) {
        this.appointmentDAO = appointmentDAO;
    }

    @Override
    @Transactional
    public Appointment book(Long userId, Long serviceId, Long employeeId, Date date, Time startTime) {
        // 1) Load entity
        User user = em.find(User.class, userId);
        Employee emp = em.find(Employee.class, employeeId);
        Service svc  = em.find(Service.class, serviceId);
        if (user == null || emp == null || svc == null) {
            throw new IllegalArgumentException("User/Employee/Service không tồn tại");
        }

        // 2) Tính endTime: cố định 30 phút theo yêu cầu
        LocalTime startLt = startTime.toLocalTime();
        LocalTime endLt   = startLt.plusMinutes(DURATION_MIN);
        if (!startLt.isBefore(endLt)) {
            throw new IllegalArgumentException("Thời gian không hợp lệ");
        }

        // 3) Chỉ kiểm tra theo giờ mở cửa của shop (08:00–21:00)
        if (startLt.isBefore(OPEN) || endLt.isAfter(CLOSE)) {
            throw new IllegalArgumentException("Ngoài giờ mở cửa (08:00–21:00)");
        }

        Time endTime = Time.valueOf(endLt);

        // 4) Chống chồng lịch (BOOKED/COMPLETED)
        if (appointmentDAO.existsOverlap(emp.getEmployeeId(), date, startTime, endTime)) {
            throw new IllegalStateException("Khung giờ đã được đặt. Vui lòng chọn giờ khác");
        }

        // 5) Lưu
        Appointment a = new Appointment();
        a.setUser(user);
        a.setEmployee(emp);
        a.setService(svc);
        a.setAppointmentDate(date);
        a.setStartTime(startTime);
        a.setEndTime(endTime);
        a.setStatus(Appointment.AppointmentStatus.BOOKED);

        try {
            appointmentDAO.save(a);
        } catch (DataIntegrityViolationException e) {
            // phòng race-condition: unique index bắn khi vừa bị người khác đặt
            throw new IllegalStateException("Slot vừa hết. Vui lòng thử lại");
        }
        return a;
    }
}
