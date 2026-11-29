package com.support.smart_customer_support.service;

import java.util.List;

import com.support.smart_customer_support.entity.Category;

public interface CategoryService {

	Category createCategory(Category category);
	List<Category> getAllCategories();
	Category getCategoryById(Long id);
	Category updateCategory(Long id, Category category);
	void deleteCategory(Long id);
}
