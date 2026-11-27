package org.route.service;


import org.route.model.Product;
import org.route.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final CategoryService categoryService;
    private final BrandService brandService;

    public ProductService(ProductRepository productRepository,
                          CategoryService categoryService,
                          BrandService brandService) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
        this.brandService = brandService;
    }

    public List<Product> getAvailableProducts() {
        List<Product> availableProducts = new ArrayList<>();
        for (Product p : productRepository.findAll()) {
            if (p.getInStock() > 0)
                availableProducts.add(p);
        }
        return availableProducts;
    }

    public void saveProduct(Product product) {
        productRepository.save(product);
    }

    public boolean isProductExist(String sku) {
        return productRepository.findBySku(sku) != null;
    }

    public boolean validate(Product product, BindingResult result) {
        if (product.getSku() != null && isProductExist(product.getSku())) {
            result.rejectValue("sku", "duplicate", "SKU already exists");
        }

        String category = product.getCategory();
        if (category != null && !category.isEmpty()
                && (categoryService.findBySlug(category) == null || categoryService.isTopLevel(category))) {
            result.rejectValue("category", "invalid", "Choose a sub-category");
        }

        String brandSlug = product.getBrandSlug();
        if (brandSlug != null && !brandSlug.isEmpty() && !brandService.isActiveBrand(brandSlug)) {
            result.rejectValue("brandSlug", "invalid", "Brand does not exist or is inactive");
        }

        return !result.hasErrors();
    }
}
