package vn.iotstar.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    @GetMapping("/")
    public String home() {
        // Điều hướng thẳng vào trang AJAX hợp nhất
        return "redirect:/admin/ajax/all";
    }
}