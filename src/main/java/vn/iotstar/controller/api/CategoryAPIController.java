package vn.iotstar.controller.api;

import java.util.Optional;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.iotstar.entity.Category;
import vn.iotstar.model.Response;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IStorageService;

@RestController
@RequestMapping(path = "/api/category")
@CrossOrigin(origins = "*")
public class CategoryAPIController {
    private static final Logger log = LoggerFactory.getLogger(CategoryAPIController.class);

    @Autowired
    private ICategoryService categoryService;
    @Autowired
    IStorageService storageService;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Response> getAllCategory() {
        log.debug("GET /api/category");
        return ResponseEntity.ok(new Response(true, "Thành công", categoryService.findAll()));
    }

    @PostMapping(path = "/getCategory", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Response> getCategory(@Validated @RequestParam("id") Long id) {
        log.debug("POST /api/category/getCategory id={}", id);
        Optional<Category> category = categoryService.findById(id);
        return category.map(value -> ResponseEntity.ok(new Response(true, "Thành công", value)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new Response(false, "Thất bại", null)));
    }

    @PostMapping(path = "/addCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Response> addCategory(@Validated @RequestParam("categoryName") String categoryName,
            @RequestParam(value = "icon", required = false) MultipartFile icon) {
        try {
            log.info("ADD Category name={}", categoryName);
            Optional<Category> optCategory = categoryService.findByCategoryName(categoryName);
            if (optCategory.isPresent()) {
                log.warn("Category existed: {}", categoryName);
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new Response(false, "Category đã tồn tại trong hệ thống", optCategory.get()));
            }
            Category category = new Category();
            if (icon != null && !icon.isEmpty()) {
                String uuString = UUID.randomUUID().toString();
                category.setIcon(storageService.getSorageFilename(icon, uuString));
                storageService.store(icon, category.getIcon());
            }
            category.setCategoryName(categoryName);
            Category saved = categoryService.save(category);
            saved.setProducts(new java.util.HashSet<>()); // luôn có products là []
            log.info("Saved Category id={}", saved.getCategoryId());
            return ResponseEntity.status(HttpStatus.CREATED).body(new Response(true, "Thêm Thành công", saved));
        } catch (Exception e) {
            log.error("ADD Category error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new Response(false, "Lỗi hệ thống khi thêm Category", null));
        }
    }

    @PutMapping(path = "/updateCategory", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Response> updateCategory(@Validated @RequestParam("categoryId") Long categoryId,
            @Validated @RequestParam("categoryName") String categoryName,
            @RequestParam(value = "icon", required = false) MultipartFile icon) {
        try {
            log.info("UPDATE Category id={} name={}", categoryId, categoryName);
            Optional<Category> optCategory = categoryService.findById(categoryId);
            if (optCategory.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new Response(false, "Không tìm thấy Category", null));
            }
            Category existing = optCategory.get();
            if (icon != null && !icon.isEmpty()) {
                String uuString = UUID.randomUUID().toString();
                existing.setIcon(storageService.getSorageFilename(icon, uuString));
                storageService.store(icon, existing.getIcon());
            }
            existing.setCategoryName(categoryName);
            Category saved = categoryService.save(existing);
            return ResponseEntity.ok(new Response(true, "Cập nhật Thành công", saved));
        } catch (Exception e) {
            log.error("UPDATE Category error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new Response(false, "Lỗi hệ thống khi cập nhật Category", null));
        }
    }

    @DeleteMapping(path = "/deleteCategory", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Response> deleteCategory(@Validated @RequestParam("categoryId") Long categoryId) {
        try {
            log.info("DELETE Category id={}", categoryId);
            Optional<Category> optCategory = categoryService.findById(categoryId);
            if (optCategory.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new Response(false, "Không tìm thấy Category", null));
            }
            Category existing = optCategory.get();
            categoryService.delete(existing);
            return ResponseEntity.ok(new Response(true, "Xóa Thành công", existing));
        } catch (Exception e) {
            log.error("DELETE Category error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new Response(false, "Lỗi hệ thống khi xóa Category", null));
        }
    }
}