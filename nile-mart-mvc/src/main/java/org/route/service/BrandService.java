package org.route.service;

import org.route.model.Brand;
import org.route.repository.BrandRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BrandService {
    private final BrandRepository brandRepository;

    @Autowired
    public BrandService( BrandRepository brandRepository){
        this.brandRepository = brandRepository;
    }

    public List<Brand> getAllBrands(){
        return brandRepository.findAll();
    }

    public List<Brand> getActiveBrands(){
        return brandRepository.findAll().stream().filter(Brand::isActive).toList();
    }

    public Map<String, String> getBrandNames(){
        Map<String, String> names = new HashMap<>();
        for (Brand brand : brandRepository.findAll()) {
            names.put(brand.getSlug(), brand.getName());
        }
        return names;
    }

    public boolean isActiveBrand(String slug){
        Brand brand = brandRepository.findBySlug(slug);
        return brand != null && brand.isActive();
    }

    public Brand findBySlug(String slug){
        return brandRepository.findBySlug(slug);
    }

    public void save(Brand brand){
        brandRepository.save(brand);
    }

    public boolean validate(Brand brand , BindingResult result){
        getAllBrands().stream().filter((br)->br.getName().equalsIgnoreCase(brand.getName())).findAny().
                ifPresent((br)->result.rejectValue("name", "duplicate", "Brand name already exists"));

        if (brand.getSlug() != null && findBySlug(brand.getSlug()) != null) {
            result.rejectValue("slug", "duplicate", "Slug already exists");
        }
        return !result.hasErrors();
    }



}
