package edu.fdzcxy.shop.service;

import edu.fdzcxy.shop.entity.Product;
import edu.fdzcxy.shop.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商品服务实现类
 */
@Service
public class ProductService {

    @Autowired
    private ProductMapper productMapper;

    /**
     * 根据ID查询商品
     */
    public Product getById(Integer id) {
        return productMapper.selectById(id);
    }

    /**
     * 查询所有商品
     */
    public List<Product> getAll() {
        return productMapper.selectAll();
    }

    /**
     * 根据状态查询商品
     */
    public List<Product> getByStatus(Boolean status) {
        return productMapper.selectByStatus(status);
    }

    /**
     * 根据商品名称模糊查询
     */
    public List<Product> searchByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return getAll();
        }
        return productMapper.selectByName(name.trim());
    }

    /**
     * 创建商品
     */
    @Transactional
    public int create(Product product) {
        validateProduct(product);
        return productMapper.insert(product);
    }

    /**
     * 更新商品信息
     */
    @Transactional
    public int update(Product product) {
        if (product.getId() == null) {
            throw new IllegalArgumentException("商品ID不能为空");
        }
        validateProduct(product);
        return productMapper.update(product);
    }

    /**
     * 删除商品
     */
    @Transactional
    public int deleteById(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("商品ID不能为空");
        }
        return productMapper.deleteById(id);
    }





    /**
     * 分页查询商品
     */
    public List<Product> getByPage(Integer page, Integer pageSize) {
        if (page == null || page < 1) {
            page = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }
        int offset = (page - 1) * pageSize;
        return productMapper.selectByPage(offset, pageSize);
    }

    /**
     * 统计活跃商品总数
     */
    public Long countActiveProducts() {
        return productMapper.countActiveProducts();
    }


    /**
     * 验证商品信息
     */
    private void validateProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("商品信息不能为空");
        }
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("商品名称不能为空");
        }
        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("商品价格不能为负数");
        }
        if (product.getStock() == null || product.getStock() < 0) {
            throw new IllegalArgumentException("商品库存不能为负数");
        }
    }

    /**
     * 检查商品是否存在且可用
     */
    public boolean isProductAvailable(Integer id) {
        if (id == null) {
            return false;
        }
        Product product = productMapper.selectById(id);
        return product != null && Boolean.TRUE.equals(product.getStatus()) && product.getStock() > 0;
    }

    /**
     * 减少商品库存
     */
    @Transactional
    public int decreaseStock(Integer id, Integer quantity) {
        if (id == null || quantity == null) {
            throw new IllegalArgumentException("商品ID和数量不能为空");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("减少数量必须大于0");
        }

        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new IllegalArgumentException("商品不存在");
        }
        if (Boolean.FALSE.equals(product.getStatus())) {
            throw new IllegalArgumentException("商品已下架");
        }
        if (product.getStock() < quantity) {
            throw new IllegalArgumentException("商品库存不足");
        }

        int newStock = product.getStock() - quantity;
        return productMapper.updateStock(id, newStock);
    }

    /**
     * 增加商品库存
     */
    @Transactional
    public int increaseStock(Integer id, Integer quantity) {
        if (id == null || quantity == null) {
            throw new IllegalArgumentException("商品ID和数量不能为空");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("增加数量必须大于0");
        }

        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new IllegalArgumentException("商品不存在");
        }

        int newStock = product.getStock() + quantity;
        return productMapper.updateStock(id, newStock);
    }

    /**
     * 获取所有上架商品
     */
    public List<Product> getAvailableProducts() {
        return productMapper.selectByStatus(true);
    }



    /**
     * 获取商品分页信息（包含总数）
     */
    public ProductPageResult getProductsByPage(Integer page, Integer pageSize) {
        List<Product> products = getByPage(page, pageSize);
        Long total = countActiveProducts();
        return new ProductPageResult(products, total);
    }

    /**
     * 分页结果类
     */
    public static class ProductPageResult {
        private List<Product> products;
        private Long total;

        public ProductPageResult(List<Product> products, Long total) {
            this.products = products;
            this.total = total;
        }

        // getter and setter
        public List<Product> getProducts() {
            return products;
        }

        public void setProducts(List<Product> products) {
            this.products = products;
        }

        public Long getTotal() {
            return total;
        }

        public void setTotal(Long total) {
            this.total = total;
        }
    }
}