package vn.iotstar.service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import vn.iotstar.entity.Product;

public interface IProductService {
    Product save(Product entity);
    void delete(Product entity);
    void deleteById(Long id);
    void deleteByIdAndFlush(Long id);
    Optional<Product> findById(Long id);
    boolean existsById(Long id);
    int hardDeleteById(Long id);
    long count();
    List<Product> findAll();
    List<Product> findAll(Sort sort);
    Page<Product> findAll(Pageable pageable);
    List<Product> findAllById(Iterable<Long> ids);
    List<Product> findByProductNameContaining(String name);
    Page<Product> findByProductNameContaining(String name, Pageable pageable);
    Optional<Product> findByProductName(String name);
    Optional<Product> findByCreateDate(Date createAt);
}