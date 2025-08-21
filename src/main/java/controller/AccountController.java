package controller;

import entity.User;
import service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;

@Controller
@RequestMapping("/account")
public class AccountController {

  private final UserService userService;
  public AccountController(UserService userService) { this.userService = userService; }

  // Trang quản lý tài khoản (hiển thị form cập nhật + form đổi mật khẩu)
  @GetMapping
  public String page(HttpSession session, Model model) {
    Long userId = (Long) session.getAttribute("userId");
    if (userId == null) return "redirect:/login";
    User u = userService.getById(userId);
    model.addAttribute("user", u);
    return "account";
  }

  // Cập nhật thông tin
  @PostMapping("/profile")
  public String updateProfile(@RequestParam String fullName,
                              @RequestParam String phone,
                              @RequestParam String email,
                              HttpSession session, RedirectAttributes ra) {
    Long userId = (Long) session.getAttribute("userId");
    if (userId == null) return "redirect:/login";
    try {
      userService.updateProfile(userId, fullName, phone, email);
      ra.addFlashAttribute("msg", "Cập nhật thông tin thành công");
    } catch (Exception e) {
      ra.addFlashAttribute("err", e.getMessage());
    }
    return "redirect:/account";
  }

  // Đổi mật khẩu
  @PostMapping("/password")
  public String changePassword(@RequestParam String currentPassword,
                               @RequestParam String newPassword,
                               @RequestParam String confirmPassword,
                               HttpSession session, RedirectAttributes ra) {
    Long userId = (Long) session.getAttribute("userId");
    if (userId == null) return "redirect:/login";

    if (!newPassword.equals(confirmPassword)) {
      ra.addFlashAttribute("err", "Xác nhận mật khẩu mới không khớp");
      return "redirect:/account";
    }
    try {
      userService.changePassword(userId, currentPassword, newPassword);
      ra.addFlashAttribute("msg", "Đổi mật khẩu thành công");
    } catch (Exception e) {
      ra.addFlashAttribute("err", e.getMessage());
    }
    return "redirect:/account";
  }
}
