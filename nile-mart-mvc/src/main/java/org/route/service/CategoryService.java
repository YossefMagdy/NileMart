package org.route.service;


import org.route.model.Category;
import org.route.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public boolean isTopLevel(String slug){
         Category category = this.categoryRepository.findBySlug(slug);
        return category != null && Objects.equals(category.getParentSlug(), "");
    }

    public List<Category> getTopLevel(){
        return this.categoryRepository.findAll().stream()
                .filter((cat)->cat.getParentSlug().isEmpty())
                .sorted(Comparator.comparing(Category::getDisplayOrder))
                .toList();
    }

    public List<Category> getSubCategories(String parentSlug){
        return this.categoryRepository.findAll().stream()
                .filter((cat)->Objects.equals(cat.getParentSlug(), parentSlug))
                .sorted(Comparator.comparing(Category::getDisplayOrder))
                .toList();
    }

    public String getParentName(Category category){
        if (category == null || category.getParentSlug() == null || category.getParentSlug().isEmpty()) {
            return "";
        }
        Category parent = this.categoryRepository.findBySlug(category.getParentSlug());
        return parent != null ? parent.getName() : "";
    }

    public List<Category> getCategoriesInDisplayOrder(){
        List<Category> result = new ArrayList<>();
        for (Category parent : getTopLevel()) {
            result.add(parent);
            result.addAll(getSubCategories(parent.getSlug()));
        }
        return result;
    }

    public List<Category> getAllSubCategories(){
        List<Category> result = new ArrayList<>();
        for (Category parent : getTopLevel()) {
            result.addAll(getSubCategories(parent.getSlug()));
        }
        return result;
    }

    public Map<String, String> getCategoryNames(){
        Map<String, String> names = new HashMap<>();
        for (Category cat : this.categoryRepository.findAll()) {
            names.put(cat.getSlug(), cat.getName());
        }
        return names;
    }

    public Category findBySlug(String slug){
        return this.categoryRepository.findBySlug(slug);
    }

    public void save(Category category){
        if (category.getParentSlug() == null) {
            category.setParentSlug("");
        }
        this.categoryRepository.save(category);
    }

    public boolean validate(Category category, BindingResult result){
        String parentSlug = category.getParentSlug() == null ? "" : category.getParentSlug();

        if (!parentSlug.isEmpty() && !isTopLevel(parentSlug)) {
            result.rejectValue("parentSlug", "invalid", "Parent must be an existing top-level category");
        }

        boolean nameTaken = this.categoryRepository.findAll().stream()
                .anyMatch((cat)->Objects.equals(cat.getParentSlug(), parentSlug)
                        && cat.getName().equalsIgnoreCase(category.getName()));
        if (nameTaken) {
            Category parent = parentSlug.isEmpty() ? null : this.categoryRepository.findBySlug(parentSlug);
            String where = parent != null ? "under " + parent.getName() : "at the top level";
            result.rejectValue("name", "duplicate", "A category with this name already exists " + where);
        }

        if (category.getSlug() != null && this.categoryRepository.findBySlug(category.getSlug()) != null) {
            result.rejectValue("slug", "duplicate", "Slug already exists");
        }

        return !result.hasErrors();
    }


}
