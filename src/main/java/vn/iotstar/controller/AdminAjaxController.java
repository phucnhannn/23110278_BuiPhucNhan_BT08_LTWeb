package vn.iotstar.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/ajax")
public class AdminAjaxController {

    @GetMapping("/categories")
    public String categoriesAjax() {
        return "admin/categories/ajax";
    }

    @GetMapping("/products")
    public String productsAjax() {
        return "admin/product/ajax";
    }

    @GetMapping("/all")
    public String allAjax() {
        return "admin/ajax-all";
    }
}