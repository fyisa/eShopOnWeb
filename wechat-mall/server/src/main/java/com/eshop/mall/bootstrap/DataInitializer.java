package com.eshop.mall.bootstrap;

import com.eshop.mall.domain.Address;
import com.eshop.mall.domain.Banner;
import com.eshop.mall.domain.Category;
import com.eshop.mall.domain.Product;
import com.eshop.mall.domain.User;
import com.eshop.mall.repo.AddressRepository;
import com.eshop.mall.repo.BannerRepository;
import com.eshop.mall.repo.CategoryRepository;
import com.eshop.mall.repo.ProductRepository;
import com.eshop.mall.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final BannerRepository bannerRepository;
    private final AddressRepository addressRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           CategoryRepository categoryRepository,
                           ProductRepository productRepository,
                           BannerRepository bannerRepository,
                           AddressRepository addressRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.bannerRepository = bannerRepository;
        this.addressRepository = addressRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        User demo = userRepository.findByUsername("13800138000").orElseGet(() -> {
            User user = new User();
            user.setUsername("13800138000");
            user.setPassword(passwordEncoder.encode("123456"));
            user.setNickname("演示用户");
            user.setPhone("13800138000");
            user.setRole("USER");
            return userRepository.save(user);
        });

        if (addressRepository.findByUserOrderByDefaultAddressDescIdDesc(demo).isEmpty()) {
            Address address = new Address();
            address.setUser(demo);
            address.setReceiver("张三");
            address.setPhone("13800138000");
            address.setProvince("北京市");
            address.setCity("北京市");
            address.setDistrict("海淀区");
            address.setDetail("中关村大街 1 号 eShop 园区");
            address.setDefaultAddress(true);
            addressRepository.save(address);
        }

        if (categoryRepository.count() > 0) {
            return;
        }

        Category hoodie = category("卫衣", "🧥", 1);
        Category shirt = category("T恤", "👕", 2);
        Category mug = category("杯子", "☕", 3);
        Category sheet = category("家居", "🛏️", 4);
        categoryRepository.saveAll(List.of(hoodie, shirt, mug, sheet));

        productRepository.saveAll(List.of(
                product(hoodie, ".NET 机器人黑色卫衣", "经典 .NET Bot 图案，全棉加绒，适合日常出行。", "199.00", "259.00", "/images/products/1.png", ".NET", "热销,加绒", 88, 326),
                product(mug, ".NET 黑白马克杯", "双色釉面马克杯，办公桌必备周边。", "49.00", "69.00", "/images/products/2.png", ".NET", "周边", 200, 512),
                product(shirt, "Prism 白色 T 恤", "轻薄透气纯棉短袖，简约 Prism 图案。", "99.00", "129.00", "/images/products/3.png", "Prism", "基础款", 150, 210),
                product(hoodie, ".NET Foundation 卫衣", "开源社区联名款，胸口刺绣 Logo。", "229.00", "299.00", "/images/products/4.png", ".NET", "联名", 60, 98),
                product(sheet, "Roslyn 红色床单", "亲肤磨毛面料，宿舍和出租屋都能用。", "129.00", "169.00", "/images/products/5.png", "Roslyn", "家居", 40, 73),
                product(hoodie, ".NET 蓝色卫衣", "克莱因蓝配色，秋季出街更有层次。", "199.00", "259.00", "/images/products/6.png", ".NET", "热销", 70, 188),
                product(shirt, "Roslyn 红色 T 恤", "高饱和红色，Roslyn 编译器主题图案。", "99.00", "129.00", "/images/products/7.png", "Roslyn", "新品", 120, 64),
                product(hoodie, "Kudu 紫色卫衣", "Azure Kudu 主题，宽松落肩剪裁。", "189.00", "249.00", "/images/products/8.png", "Azure", "限量", 45, 41),
                product(mug, "Cup<T> 白色马克杯", "给泛型爱好者的杯子，容量 350ml。", "59.00", "79.00", "/images/products/9.png", ".NET", "极客", 180, 277),
                product(sheet, ".NET Foundation 床单", "开源基金会联名家纺，四件套单品。", "159.00", "199.00", "/images/products/10.png", ".NET", "家居", 35, 29),
                product(sheet, "Cup<T> 床单", "极客风床品，宿舍装饰更有辨识度。", "139.00", "179.00", "/images/products/11.png", ".NET", "趣味", 38, 22),
                product(shirt, "Prism 白色短袖", "修身版短袖，夏季通勤轻松穿。", "89.00", "119.00", "/images/products/12.png", "Prism", "基础款", 160, 143)
        ));

        bannerRepository.saveAll(List.of(
                banner("秋季卫衣上新", "/images/products/1.png", 1L, 1),
                banner("极客马克杯专场", "/images/products/2.png", 2L, 2),
                banner("T 恤 2 件 9 折", "/images/products/3.png", 3L, 3)
        ));
    }

    private Category category(String name, String icon, int sort) {
        Category category = new Category();
        category.setName(name);
        category.setIcon(icon);
        category.setSortOrder(sort);
        return category;
    }

    private Product product(Category category, String name, String description, String price, String original,
                            String picture, String brand, String tags, int stock, int sales) {
        Product product = new Product();
        product.setCategory(category);
        product.setName(name);
        product.setDescription(description);
        product.setPrice(new BigDecimal(price));
        product.setOriginalPrice(new BigDecimal(original));
        product.setPictureUri(picture);
        product.setBrand(brand);
        product.setTags(tags);
        product.setStock(stock);
        product.setSales(sales);
        return product;
    }

    private Banner banner(String title, String image, Long productId, int sort) {
        Banner banner = new Banner();
        banner.setTitle(title);
        banner.setImageUrl(image);
        banner.setProductId(productId);
        banner.setSortOrder(sort);
        return banner;
    }
}
