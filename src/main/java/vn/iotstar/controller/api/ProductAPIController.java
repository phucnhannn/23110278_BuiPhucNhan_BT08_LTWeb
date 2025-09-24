package vn.iotstar.controller.api;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.model.Response;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IProductService;
import vn.iotstar.service.IStorageService;

@RestController
@RequestMapping(path = "/api/products")
@CrossOrigin(origins = "*")
public class ProductAPIController {

    private static final Logger log = LoggerFactory.getLogger(ProductAPIController.class);

    @Autowired
    private IProductService productService;
    @Autowired
    private ICategoryService categoryService;
    @Autowired
    private IStorageService storageService;

    // List + optional search by name + pagination
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Response> list(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "page", required = false, defaultValue = "0") int page,
            @RequestParam(name = "size", required = false, defaultValue = "10") int size,
            @RequestParam(name = "sort", required = false, defaultValue = "productId,desc") String sort) {
        String[] sortParts = sort.split(",");
        Sort sortObj = Sort.by(sortParts[0]);
        if (sortParts.length > 1 && sortParts[1].equalsIgnoreCase("asc")) {
            sortObj = sortObj.ascending();
        } else {
            sortObj = sortObj.descending();
        }
        Pageable pageable = PageRequest.of(page, size, sortObj);
        Page<Product> resultPage;
        if (name != null && !name.isBlank()) {
            resultPage = productService.findByProductNameContaining(name, pageable);
        } else {
            resultPage = productService.findAll(pageable);
        }
        Map<String, Object> payload = new HashMap<>();
        payload.put("content", resultPage.getContent());
        payload.put("page", resultPage.getNumber());
        payload.put("size", resultPage.getSize());
        payload.put("totalElements", resultPage.getTotalElements());
        payload.put("totalPages", resultPage.getTotalPages());
        payload.put("sort", sort);
        return ResponseEntity.ok(new Response(true, "Thành công", payload));
    }

    // Get detail
    @GetMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Response> detail(@PathVariable("id") Long id) {
        Optional<Product> opt = productService.findById(id);
        return opt.map(p -> ResponseEntity.ok(new Response(true, "Thành công", p)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new Response(false, "Không tìm thấy sản phẩm", null)));
    }

    // Create product (multipart for optional image)
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Response> create(
            @Validated @RequestParam("productName") String productName,
            @Validated @RequestParam("quantity") Integer quantity,
            @Validated @RequestParam("unitPrice") Double unitPrice,
            @Validated @RequestParam("description") String description,
            @Validated @RequestParam("discount") Double discount,
            @Validated @RequestParam("status") Short status,
            @Validated @RequestParam("categoryId") Long categoryId,
            @RequestParam(value = "image", required = false) MultipartFile image) {

        Optional<Category> catOpt = categoryService.findById(categoryId);
        if (catOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new Response(false, "Category không tồn tại", null));
        }

        Product p = new Product();
        p.setProductName(productName);
        p.setQuantity(quantity);
        p.setUnitPrice(unitPrice);
        p.setDescription(description);
        p.setDiscount(discount);
        p.setStatus(status);
        p.setCreateDate(new Date());
        p.setCategory(catOpt.get());

        if (image != null && !image.isEmpty()) {
            String uuid = UUID.randomUUID().toString();
            String stored = storageService.getSorageFilename(image, uuid);
            storageService.store(image, stored);
            p.setImages(stored);
        }

        productService.save(p);
        return ResponseEntity.ok(new Response(true, "Thêm sản phẩm thành công", p));
    }

    // Update product (RESTful) /api/products/{id}
    @PutMapping(path = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Response> update(
            @PathVariable("id") Long productId,
            @Validated @RequestParam("productName") String productName,
            @Validated @RequestParam("quantity") Integer quantity,
            @Validated @RequestParam("unitPrice") Double unitPrice,
            @Validated @RequestParam("description") String description,
            @Validated @RequestParam("discount") Double discount,
            @Validated @RequestParam("status") Short status,
            @Validated @RequestParam("categoryId") Long categoryId,
            @RequestParam(value = "image", required = false) MultipartFile image) {

        Optional<Product> opt = productService.findById(productId);
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new Response(false, "Không tìm thấy sản phẩm", null));
        }
        Optional<Category> catOpt = categoryService.findById(categoryId);
        if (catOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new Response(false, "Category không tồn tại", null));
        }

        Product p = opt.get();
        p.setProductName(productName);
        p.setQuantity(quantity);
        p.setUnitPrice(unitPrice);
        p.setDescription(description);
        p.setDiscount(discount);
        p.setStatus(status);
        p.setCategory(catOpt.get());

        if (image != null && !image.isEmpty()) {
            String uuid = UUID.randomUUID().toString();
            String stored = storageService.getSorageFilename(image, uuid);
            storageService.store(image, stored);
            p.setImages(stored);
        }
        productService.save(p);
        return ResponseEntity.ok(new Response(true, "Cập nhật sản phẩm thành công", p));
    }

    // Delete product
    @DeleteMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Response> delete(@PathVariable("id") Long id) {
        try {
            log.info("DELETE Product id={}", id);
            int affected = productService.hardDeleteById(id);
            if (affected <= 0) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(new Response(false, "Không tìm thấy sản phẩm hoặc không xoá được", null));
            }
            return ResponseEntity.ok(new Response(true, "Xóa sản phẩm thành công", id));
        } catch (EmptyResultDataAccessException enfe) {
            log.warn("DELETE Product not found id={}", id);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new Response(false, "Không tìm thấy sản phẩm", null));
        } catch (DataIntegrityViolationException dive) {
            log.warn("Cannot delete product id={} due to constraint violation", id, dive);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new Response(false, "Không thể xóa do ràng buộc dữ liệu (đang được tham chiếu)", null));
        } catch (Exception e) {
            log.error("DELETE Product error id={} ", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new Response(false, "Lỗi hệ thống khi xóa sản phẩm", null));
        }
    }
}