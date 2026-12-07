package com.goflash.api.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.goflash.api.config.AppProperties;
import com.goflash.api.entity.*;
import com.goflash.api.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {
    private static final Random RAND = new Random();

    private final AppProperties appProperties;
    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;
    private final BrandMapper brandMapper;
    private final StoreMapper storeMapper;
    private final DealMapper dealMapper;
    private final DealCategoryMapper dealCategoryMapper;
    private final BannerMapper bannerMapper;
    private final OrderMapper orderMapper;
    private final MediaMapper mediaMapper;
    private final MediaService mediaService;
    private final RbacService rbacService;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        String superUsername = appProperties.getSuperAdmin().getUsername();
        String superPassword = appProperties.getSuperAdmin().getPassword();

        User creator = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getIsCreator, true).last("LIMIT 1"));
        if (creator == null) {
            creator = new User();
            creator.setId(UUID.randomUUID().toString());
            creator.setUsername(superUsername);
            creator.setNickname("admin");
            creator.setPassword(passwordEncoder.encode(superPassword));
            creator.setActived(true);
            creator.setIsCreator(true);
            creator.setEarned(15.0);
            creator.setRedeemed(15.0);
            creator.setCreatedAt(LocalDateTime.now());
            creator.setUpdatedAt(LocalDateTime.now());
            userMapper.insert(creator);
            log.info("Created super admin user: {}", superUsername);
        }

        if (appProperties.isRunSeed()) {
            seedDemoData(creator);
        }

        rbacService.syncSystemRbac(creator.getUsername());
        log.info("RBAC roles & permissions synced.");
    }

    private void seedDemoData(User creator) {
        if (userMapper.selectCount(null) < 2) {
            createUser("xiaoming", "小明", "+86.18605853847", "123456aA$");
            createUser("lige", "李哥", "+86.15955959999", "123456aA$");
        }

        if (categoryMapper.selectCount(null) == 0) {
            List<String[]> cats = List.of(
                    new String[]{"New", "https://api.iconify.design/carbon:assembly-cluster.svg"},
                    new String[]{"Fashion & Clothing", "https://api.iconify.design/carbon:ai-results-low.svg"},
                    new String[]{"Beauty", "https://api.iconify.design/carbon:3d-mpr-toggle.svg"},
                    new String[]{"Electronics", "https://api.iconify.design/carbon:account.svg"},
                    new String[]{"Teenager/College Students", "https://api.iconify.design/carbon:baggage-claim.svg"},
                    new String[]{"Kids & Babies", "https://api.iconify.design/carbon:airport-01.svg"},
                    new String[]{"Home", "https://api.iconify.design/carbon:block-storage.svg"},
                    new String[]{"Others", "https://api.iconify.design/carbon:bottles-container.svg"}
            );
            int order = 0;
            for (String[] item : cats) {
                Category c = new Category();
                c.setId(UUID.randomUUID().toString());
                c.setName(item[0]);
                c.setIcon(item[1]);
                c.setCustomOrder(order++);
                categoryMapper.insert(c);
            }
        }

        if (brandMapper.selectCount(null) == 0) {
            Brand b = new Brand();
            b.setId(UUID.randomUUID().toString());
            b.setName("nick");
            brandMapper.insert(b);
            Media logo = mediaService.saveFromClasspath("nick.jpg", "brands", creator.getId());
            logo.setBrandId(b.getId());
            mediaMapper.updateById(logo);
        }

        if (storeMapper.selectCount(null) == 0) {
            Store s = new Store();
            s.setId(UUID.randomUUID().toString());
            s.setName("Amazon");
            s.setScript("https://www.amazon.com");
            s.setCashbackSetting(5.0);
            s.setCountry("US");
            s.setAllianceName("Amazon Associates");
            s.setUrl("https://www.amazon.com");
            storeMapper.insert(s);
        }

        List<Category> allCategories = categoryMapper.selectList(null);
        List<Brand> allBrands = brandMapper.selectList(null);
        List<Store> allStores = storeMapper.selectList(null);
        List<User> allUsers = userMapper.selectList(null);

        if (dealMapper.selectCount(null) == 0 && !allBrands.isEmpty() && !allStores.isEmpty()) {
            String[] sampleTitles = {
                    "Apple AirPods Pro (2nd Gen) Wireless Earbuds with USB-C",
                    "Sony WH-1000XM5 Noise Canceling Headphones Flash Deal",
                    "Nike Air Zoom Pegasus Running Shoes Limited Discount",
                    "Dyson V12 Detect Slim Cordless Vacuum Cleaner",
                    "Samsung 27-Inch 4K UHD Gaming Monitor 144Hz",
                    "Instant Pot Duo 7-in-1 Electric Pressure Cooker",
                    "L'Oreal Paris Revitalift Vitamin C Serum Set",
                    "Anker 737 Power Bank 24,000mAh 140W Fast Charging"
            };
            for (int i = 0; i < 40; i++) {
                Deal d = new Deal();
                d.setId(UUID.randomUUID().toString());
                d.setTitle(sampleTitles[i % sampleTitles.length] + " #" + (i + 1));
                d.setDescription("Flash deal curated on GoFlashDeals. Save big with verified merchant cashback and instant discount.");
                double price = Math.round((19.99 + RAND.nextDouble() * 250.0) * 100.0) / 100.0;
                d.setPrice(price);
                d.setOldPrice(Math.round((price + 15.0 + RAND.nextDouble() * 60.0) * 100.0) / 100.0);
                d.setLink("https://www.amazon.com");
                d.setIsTop(i < 5);
                d.setEndedAt(Instant.now().plus(5 + RAND.nextInt(25), ChronoUnit.DAYS).toString());
                d.setSource("amazon");
                d.setShow(true);
                d.setCustomOrder(i);
                d.setBrandId(allBrands.get(i % allBrands.size()).getId());
                d.setStoreId(allStores.get(i % allStores.size()).getId());
                d.setCreatedAt(LocalDateTime.now().minusHours(i));
                d.setUpdatedAt(LocalDateTime.now());
                dealMapper.insert(d);

                Media img = mediaService.saveFromClasspath("deal-" + (i % 8) + ".webp", "deals", creator.getId());
                img.setDealId(d.getId());
                mediaMapper.updateById(img);

                if (!allCategories.isEmpty()) {
                    Category cat = allCategories.get(i % allCategories.size());
                    dealCategoryMapper.insert(new DealCategory(d.getId(), cat.getId()));
                }
            }
            log.info("Seeded 40 sample deals.");
        }

        if (bannerMapper.selectCount(null) == 0 && !allStores.isEmpty()) {
            for (int i = 0; i < 3; i++) {
                Banner b = new Banner();
                b.setId(UUID.randomUUID().toString());
                b.setName("Featured Flash Sale #" + (i + 1));
                b.setLink("https://www.amazon.com");
                b.setDiscountInfo("Up to " + (30 + i * 10) + "% OFF");
                b.setStoreId(allStores.get(0).getId());
                b.setCustomOrder(i);
                b.setCreatedAt(LocalDateTime.now());
                b.setUpdatedAt(LocalDateTime.now());
                bannerMapper.insert(b);

                Media img = mediaService.saveFromClasspath("deal-" + i + ".webp", "banners", creator.getId());
                img.setBannerId(b.getId());
                mediaMapper.updateById(img);
            }
        }

        if (orderMapper.selectCount(null) == 0 && !allStores.isEmpty() && !allBrands.isEmpty() && !allUsers.isEmpty()) {
            List<Deal> allDeals = dealMapper.selectList(null);
            for (int i = 0; i < 20 && !allDeals.isEmpty(); i++) {
                Deal d = allDeals.get(i % allDeals.size());
                Order o = new Order();
                o.setId(UUID.randomUUID().toString());
                o.setNumerical("GF" + System.currentTimeMillis() + String.format("%03d", i));
                o.setAmount(d.getPrice());
                o.setStatus(i % 5 == 0);
                o.setDealId(d.getId());
                o.setBrandId(allBrands.get(0).getId());
                o.setStoreId(allStores.get(0).getId());
                o.setUserId(allUsers.get(i % allUsers.size()).getId());
                o.setCreatedAt(LocalDateTime.now().minusDays(i));
                orderMapper.insert(o);
            }
        }
    }

    private void createUser(String username, String nickname, String phone, String password) {
        User u = new User();
        u.setId(UUID.randomUUID().toString());
        u.setUsername(username);
        u.setNickname(nickname);
        u.setPhone(phone);
        u.setPassword(passwordEncoder.encode(password));
        u.setActived(true);
        u.setIsCreator(false);
        u.setEarned(15.0);
        u.setRedeemed(15.0);
        u.setCreatedAt(LocalDateTime.now());
        u.setUpdatedAt(LocalDateTime.now());
        userMapper.insert(u);
    }
}
