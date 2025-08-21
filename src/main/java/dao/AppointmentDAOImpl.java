package dao;

import entity.Appointment;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.Transactional;
import java.sql.Date;
import java.sql.Time;
import java.util.List;

import org.springframework.stereotype.Repository;

@Repository
public class AppointmentDAOImpl implements AppointmentDAO {

    @PersistenceContext
    private EntityManager em;

    @Override
    @Transactional
    public void save(Appointment appt) {
        em.persist(appt);
    }

    @Override
    public List<Appointment> findByEmployeeAndDate(Long employeeId, Date date) {
        String jpql =
            "select a from Appointment a " +
            "where a.employee.employeeId = :empId " +
            "and a.appointmentDate = :d " +
            "and a.status in (entity.Appointment$AppointmentStatus.BOOKED, entity.Appointment$AppointmentStatus.COMPLETED) " +
            "order by a.startTime";
        return em.createQuery(jpql, Appointment.class)
                 .setParameter("empId", employeeId)
                 .setParameter("d", date)
                 .getResultList();
    }

    @Override
    public boolean existsOverlap(Long employeeId, Date date, Time start, Time end) {
        String jpql =
            "select count(a) from Appointment a " +
            "where a.employee.employeeId = :empId " +
            "and a.appointmentDate = :d " +
            "and a.status in (entity.Appointment$AppointmentStatus.BOOKED, entity.Appointment$AppointmentStatus.COMPLETED) " +
            "and (:start < a.endTime and :end > a.startTime)";
        Long cnt = em.createQuery(jpql, Long.class)
                     .setParameter("empId", employeeId)
                     .setParameter("d", date)
                     .setParameter("start", start)
                     .setParameter("end", end)
                     .getSingleResult();
        return cnt != null && cnt > 0;
    }
}
