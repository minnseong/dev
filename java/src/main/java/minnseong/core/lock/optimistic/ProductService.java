package minnseong.core.lock.optimistic;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductMapper productMapper;

    private static final int MAX_RETRIES = 3;

    @Transactional
    public Product decreaseStock(Long productId, int quantity) {

        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            Product product = productMapper.findById(productId);
            if (product == null) {
                throw new IllegalArgumentException("Product not found: " + productId);
            }

            product.decreaseStock(quantity);

            if (productMapper.updateWithVersion(product) > 0) {
                return productMapper.findById(productId);
            }
        }

        throw new OptimisticLockException("Failed to acquire lock after " + MAX_RETRIES + " retries for product " + productId);
    }
}
