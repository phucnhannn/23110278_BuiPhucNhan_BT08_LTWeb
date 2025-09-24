package vn.iotstar.service.Impl;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import vn.iotstar.entity.Product;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.service.IProductService;

@Service
@Transactional
public class ProductServiceImpl implements IProductService {

    @Autowired
    private ProductRepository productRepository;

    @Override
    public Product save(Product entity) {
        return productRepository.save(entity);
    }

    @Override
    public void delete(Product entity) {
        productRepository.delete(entity);
    }

    @Override
    public void deleteById(Long id) {
        productRepository.deleteById(id);
    }

    @Override
    public void deleteByIdAndFlush(Long id) {
        productRepository.deleteById(id);
        productRepository.flush();
    }

    @Override
    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    @Override
    public boolean existsById(Long id) {
        return productRepository.existsById(id);
    }

    @Override
    public long count() { return productRepository.count(); }

    @Override
    public List<Product> findAll() { return productRepository.findAll(); }

    @Override
    public List<Product> findAll(Sort sort) { return productRepository.findAll(sort); }

    @Override
    public Page<Product> findAll(Pageable pageable) { return productRepository.findAll(pageable); }

    @Override
    public List<Product> findAllById(Iterable<Long> ids) { return productRepository.findAllById(ids); }

    @Override
    public List<Product> findByProductNameContaining(String name) { return productRepository.findByProductNameContaining(name); }

    @Override
    public Page<Product> findByProductNameContaining(String name, Pageable pageable) { return productRepository.findByProductNameContaining(name, pageable); }

    @Override
    public Optional<Product> findByProductName(String name) { return productRepository.findByProductName(name); }

    @Override
    public Optional<Product> findByCreateDate(Date createAt) { return productRepository.findByCreateDate(createAt); }

    @Override
    public int hardDeleteById(Long id) {
        return productRepository.deleteByIdHard(id);
    }
}