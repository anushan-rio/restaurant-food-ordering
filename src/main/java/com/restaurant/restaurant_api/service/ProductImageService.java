package com.restaurant.restaurant_api.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.restaurant.restaurant_api.model.Product;
import com.restaurant.restaurant_api.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Service
public class ProductImageService {

    @Autowired
    private Cloudinary cloudinary;

    @Autowired
    private ProductRepository productRepository;

    public String uploadProductImage(Long productId, MultipartFile file) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        try {
            Map uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", "product_images",
                            "public_id", "product_" + productId,
                            "overwrite", true
                    )
            );

            String imageUrl = (String) uploadResult.get("secure_url");
            product.setImageUrl(imageUrl);
            productRepository.save(product);

            return imageUrl;
        } catch (Exception e) {
            throw new RuntimeException("Failed to upload product image: " + e.getMessage());
        }
    }
}