package com.support.smart_customer_support.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.support.smart_customer_support.entity.Category;
import com.support.smart_customer_support.entity.Ticket;
import com.support.smart_customer_support.service.CategoryService;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
	private final CategoryService categoryService;

	public CategoryController(CategoryService categoryService) {
		super();
		this.categoryService = categoryService;
	}

//1. create a category
	@PostMapping
	public Category createCategory(@RequestBody Category category) {
		return categoryService.createCategory(category);
	}

//2. View all categories
	@GetMapping
	public List<Category> getAllTickets() {
		return categoryService.getAllCategories();
	}

// 3. View category by ID
	@GetMapping("/{id}")
	public Category getCategorytById(@PathVariable Long id) {
		return categoryService.getCategoryById(id);
	}

// 4. Update category
	@PutMapping("/{id}")
	public Category updateCategory(@PathVariable Long id, Category category) {
		return categoryService.updateCategory(id, category);
	}
// 5. Delete ticket
		@DeleteMapping("/{id}")
		public String deleteTicket(@PathVariable Long id) {
			categoryService.deleteCategory(id);
			return "Category Deleted: " + id;
		}	

}
