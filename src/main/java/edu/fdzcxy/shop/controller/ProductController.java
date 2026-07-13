package edu.fdzcxy.shop.controller;

import edu.fdzcxy.shop.entity.Product;
import edu.fdzcxy.shop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商品控制器
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    /**
     * 根据ID查询商品
     */
    @GetMapping("/{id}")
    public ResponseEntity<Product> getById(@PathVariable Integer id) {
        Product product = productService.getById(id);
        if (product == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(product);
    }

    /**
     * 查询所有商品
     */
    @GetMapping
    public ResponseEntity<List<Product>> getAll() {
        List<Product> products = productService.getAll();
        return ResponseEntity.ok(products);
    }

    /**
     * 根据状态查询商品
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Product>> getByStatus(@PathVariable Boolean status) {
        List<Product> products = productService.getByStatus(status);
        return ResponseEntity.ok(products);
    }

    /**
     * 根据商品名称模糊查询
     */
    @GetMapping("/search")
    public ResponseEntity<List<Product>> searchByName(@RequestParam String name) {
        List<Product> products = productService.searchByName(name);
        return ResponseEntity.ok(products);
    }

    /**
     * 创建商品
     */
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Product product) {
        try {
            int result = productService.create(product);
            if (result > 0) {
                return ResponseEntity.ok("商品创建成功");
            } else {
                return ResponseEntity.badRequest().body("商品创建失败");
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("服务器内部错误");
        }
    }

    /**
     * 更新商品信息
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Integer id, @RequestBody Product product) {
        try {
            product.setId(id);
            int result = productService.update(product);
            if (result > 0) {
                return ResponseEntity.ok("商品更新成功");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("服务器内部错误");
        }
    }

    /**
     * 删除商品
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteById(@PathVariable Integer id) {
        try {
            int result = productService.deleteById(id);
            if (result > 0) {
                return ResponseEntity.ok("商品删除成功");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("服务器内部错误");
        }
    }



    /**
     * 分页查询商品
     */
    @GetMapping("/page")
    public ResponseEntity<ProductService.ProductPageResult> getByPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        ProductService.ProductPageResult result = productService.getProductsByPage(page, pageSize);
        return ResponseEntity.ok(result);
    }


    /**
     * 检查商品是否存在且可用
     */
    @GetMapping("/{id}/available")
    public ResponseEntity<Boolean> isProductAvailable(@PathVariable Integer id) {
        boolean available = productService.isProductAvailable(id);
        return ResponseEntity.ok(available);
    }

    /**
     * 减少商品库存
     */
    @PostMapping("/{id}/decrease-stock")
    public ResponseEntity<?> decreaseStock(@PathVariable Integer id, @RequestParam Integer quantity) {
        try {
            int result = productService.decreaseStock(id, quantity);
            if (result > 0) {
                return ResponseEntity.ok("库存减少成功");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("服务器内部错误");
        }
    }

    /**
     * 增加商品库存
     */
    @PostMapping("/{id}/increase-stock")
    public ResponseEntity<?> increaseStock(@PathVariable Integer id, @RequestParam Integer quantity) {
        try {
            int result = productService.increaseStock(id, quantity);
            if (result > 0) {
                return ResponseEntity.ok("库存增加成功");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("服务器内部错误");
        }
    }

    /**
     * 获取所有上架商品
     */
    @GetMapping("/available")
    public ResponseEntity<List<Product>> getAvailableProducts() {
        List<Product> products = productService.getAvailableProducts();
        return ResponseEntity.ok(products);
    }

}