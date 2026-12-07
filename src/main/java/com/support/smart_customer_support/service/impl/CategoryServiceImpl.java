package com.support.smart_customer_support.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.support.smart_customer_support.entity.Category;
import com.support.smart_customer_support.exception.ResourceNotFoundException;
import com.support.smart_customer_support.repo.CategoryRepo;
import com.support.smart_customer_support.service.CategoryService;

@Service
public class CategoryServiceImpl implements CategoryService {
	private final CategoryRepo categoryRepo;

	public CategoryServiceImpl(CategoryRepo categoryRepo) {
		this.categoryRepo = categoryRepo;
	}

	@Override
	public Category createCategory(Category category) {
		return categoryRepo.save(category);
	}

	@Override
	public List<Category> getAllCategories() {
		return categoryRepo.findAll();
	}

	@Override
	public Category getCategoryById(Long id) {
		return categoryRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));
	}

	@Override
	public Category updateCategory(Long id, Category category) {
		Category existingCustomer = categoryRepo.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Category not found with Id: " + id));
		existingCustomer.setName(category.getName());
		existingCustomer.setDescription(category.getDescription());
		existingCustomer.setActive(category.getActive());
		return categoryRepo.save(existingCustomer);
	}

	@Override
	public void deleteCategory(Long id) {
		categoryRepo.deleteById(id);
	}

}
