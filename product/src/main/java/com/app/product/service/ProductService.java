package com.app.product.service;

import java.time.LocalDate;
import java.util.Optional;

import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.app.product.dto.APIResponseDto;
import com.app.product.dto.ProductRequestDto;
import com.app.product.dto.ProductResponseDto;
import com.app.product.entity.Product;
import com.app.product.exception.ProductNotFoundException;
import com.app.product.repository.ProductRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class ProductService {
	
	private final ProductRepository productRepo;
	private final ModelMapper modelMapper;
	


	public APIResponseDto addProduct(ProductRequestDto product) {
		Product newProduct = modelMapper.map(product, Product.class);
		newProduct.setCreatedAt(LocalDate.now());
		newProduct.setCreateUser("Admin");
		Product AddedProduct = productRepo.save(newProduct);
		log.info("Product {} added", AddedProduct.getId());
		return new APIResponseDto("Product added successfully with id : " + AddedProduct.getId());
	}
	
	@Cacheable(value = "products" , key = "#id")
	public ProductResponseDto getProduct(int id) {
		log.info("Loading product {} from database", id);
		Product product = productRepo.findById(id)
				.orElseThrow(() -> new ProductNotFoundException("Product " + id + " not found"));
		return modelMapper.map(product,ProductResponseDto.class);		
		
	}
	
	@CachePut(value = "products" , key = "#result.id")
	public ProductResponseDto UpdateProduct(ProductRequestDto productReq) {
		Product product = productRepo.findByproductName(productReq.getProductName())
				.orElseThrow(() -> new ProductNotFoundException("Product " + productReq.getProductName() + " not found"));
		product.setQuantity(productReq.getQuantity());
		Product updatedProduct = productRepo.save(product);
		log.info("Product {} updated, quantity {}", updatedProduct.getId(), updatedProduct.getQuantity());
		return modelMapper.map(updatedProduct,ProductResponseDto.class);		
		
	}
	
	 

}
