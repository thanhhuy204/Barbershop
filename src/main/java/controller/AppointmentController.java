package controller;

import entity.Appointment;
import entity.Employee;
import entity.Service;
import service.AppointmentService;



import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.servlet.http.HttpSession;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PersistenceContext
    private EntityManager em;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    /** Trang đặt lịch + hiển thị giờ đã đặt theo NGÀY (toàn shop) */
    @GetMapping("/new")
    public String form(@RequestParam(value = "date", required = false) String dateStr, Model model) {
        // 1) Load list cho form
        List<Service> services = em.createQuery("from Service", Service.class).getResultList();
        List<Employee> employees = em.createQuery("from Employee", Employee.class).getResultList();
        model.addAttribute("services", services);
        model.addAttribute("employees", employees);

        // 2) Xác định ngày cần xem giờ đã đặt
        LocalDate ld = (dateStr == null || dateStr.isBlank())
                ? LocalDate.now()
                : LocalDate.parse(dateStr);
        Date sqlDate = Date.valueOf(ld);
        model.addAttribute("selectedDate", ld.toString());

        // 3) Lấy các khoảng giờ đã đặt (BOOKED/COMPLETED) trong ngày (toàn shop)
        List<Appointment> booked = em.createQuery(
                "from Appointment a " +
                "where a.appointmentDate = :d " +
                "and a.status in (:b, :c) " +
                "order by a.startTime", Appointment.class)
            .setParameter("d", sqlDate)
            .setParameter("b", Appointment.AppointmentStatus.BOOKED)
            .setParameter("c", Appointment.AppointmentStatus.COMPLETED)
            .getResultList();

        model.addAttribute("booked", booked);
        return "bookAppointment";
    }

    @PostMapping
    public String create(@RequestParam("serviceIds") List<Long> serviceIds,  // nhận nhiều dịch vụ
                         @RequestParam("employeeId") Long employeeId,
                         @RequestParam("date") String dateStr,               // yyyy-MM-dd
                         @RequestParam("startTime") String timeStr,          // HH:mm hoặc HH:mm:ss
                         HttpSession session, RedirectAttributes ra, Model model) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                ra.addFlashAttribute("err", "Bạn cần đăng nhập");
                return "redirect:/login";
            }
            if (serviceIds == null || serviceIds.isEmpty()) {
                model.addAttribute("err", "Vui lòng chọn ít nhất 1 dịch vụ");
                model.addAttribute("services", em.createQuery("from Service", Service.class).getResultList());
                model.addAttribute("employees", em.createQuery("from Employee", Employee.class).getResultList());
                return "bookAppointment";
            }

            Date date = Date.valueOf(dateStr);
            Time currentStart = Time.valueOf(timeStr.length()==5 ? timeStr + ":00" : timeStr);

            // Đặt lần lượt: dịch vụ sau bắt đầu ngay khi dịch vụ trước kết thúc
            for (Long serviceId : serviceIds) {
                entity.Appointment a = appointmentService.book(userId, serviceId, employeeId, date, currentStart);
                currentStart = a.getEndTime(); // chuyển sang mốc giờ kế tiếp
            }

            ra.addFlashAttribute("msg", "Đặt lịch thành công " + serviceIds.size() + " dịch vụ liên tiếp!");
            return "redirect:/appointments/success";
        } catch (Exception ex) {
            model.addAttribute("err", ex.getMessage());
            model.addAttribute("services", em.createQuery("from Service", Service.class).getResultList());
            model.addAttribute("employees", em.createQuery("from Employee", Employee.class).getResultList());
            return "bookAppointment";
        }
    }



    @GetMapping("/success")
    public String success() { return "appointmentSuccess"; }
}
