package com.electronicstore.service;

import com.electronicstore.model.Product;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Service cung cap du lieu mau cac san pham dien tu (khai bao trong Java, khong dung SQL).
 */
@Service
public class ProductService {

    public static final List<String> CATEGORIES = List.of(
            "Laptop",
            "Điện thoại",
            "Tai nghe",
            "Bàn phím",
            "Chuột máy tính",
            "Màn hình",
            "Phụ kiện công nghệ"
    );

    private final List<Product> products;

    public ProductService() {
        this.products = new ArrayList<>(initSampleProducts());
    }

    /**
     * Them moi san pham (Y4 - Create). Tu dong sinh ID tang dan va bo sung
     * gia tri mac dinh cho anh neu nguoi dung khong nhap.
     */
    public synchronized Product create(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Product must not be null");
        }
        long nextId = products.stream()
                .map(Product::getId)
                .filter(id -> id != null)
                .mapToLong(Long::longValue)
                .max()
                .orElse(0L) + 1L;
        product.setId(nextId);
        if (product.getImageUrl() == null || product.getImageUrl().isBlank()) {
            product.setImageUrl("/images/products/laptop-macbook.svg");
        }
        products.add(product);
        return product;
    }

    public List<String> getAllCategories() {
        return CATEGORIES;
    }

    public List<Product> findAll() {
        return List.copyOf(products);
    }

    public Optional<Product> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return products.stream()
                .filter(product -> product.getId().equals(id))
                .findFirst();
    }

    public List<Product> searchProducts(String category, String keyword) {
        String normalizedCategory = category != null ? category.trim() : "";
        String normalizedKeyword = keyword != null ? keyword.trim().toLowerCase(Locale.ROOT) : "";

        return products.stream()
                .filter(product -> normalizedCategory.isEmpty()
                        || product.getCategory().equalsIgnoreCase(normalizedCategory))
                .filter(product -> normalizedKeyword.isEmpty()
                        || containsIgnoreCase(product.getName(), normalizedKeyword)
                        || containsIgnoreCase(product.getBrand(), normalizedKeyword)
                        || containsIgnoreCase(product.getCategory(), normalizedKeyword)
                        || containsIgnoreCase(product.getShortDescription(), normalizedKeyword))
                .toList();
    }

    public List<Product> findRelatedProducts(Product currentProduct, int limit) {
        if (currentProduct == null) {
            return List.of();
        }
        List<Product> sameCategory = new ArrayList<>(
                products.stream()
                        .filter(p -> !p.getId().equals(currentProduct.getId()))
                        .filter(p -> p.getCategory().equalsIgnoreCase(currentProduct.getCategory()))
                        .toList()
        );
        if (sameCategory.size() < limit) {
            for (Product candidate : products) {
                if (!candidate.getId().equals(currentProduct.getId()) && !sameCategory.contains(candidate)) {
                    sameCategory.add(candidate);
                    if (sameCategory.size() >= limit) {
                        break;
                    }
                }
            }
        }
        return sameCategory.stream().limit(limit).toList();
    }

    private boolean containsIgnoreCase(String value, String keywordLower) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(keywordLower);
    }

    private List<Product> initSampleProducts() {
        return List.of(
                new Product(
                        1L,
                        "MacBook Pro 14\" M3 Pro 18GB/512GB",
                        "Laptop",
                        "Apple",
                        45990000L,
                        49990000L,
                        "/images/products/laptop-macbook.svg",
                        "Chip Apple M3 Pro 11 nhân, màn hình Liquid Retina XDR 120Hz siêu sắc nét.",
                        "MacBook Pro 14 inch M3 Pro mang đến hiệu năng vượt trội cho lập trình viên, nhà sáng tạo nội dung và kỹ sư phần mềm. Thiết kế nhôm nguyên khối cao cấp, pin sử dụng lên đến 18 giờ cùng hệ thống tản nhiệt êm ái.",
                        List.of(
                                "CPU: Apple M3 Pro 11-core CPU, 14-core GPU",
                                "RAM: 18GB Unified Memory",
                                "Ổ cứng: 512GB SSD NVMe tốc độ cao",
                                "Màn hình: 14.2\" Liquid Retina XDR 120Hz",
                                "Cổng kết nối: 3x Thunderbolt 4, HDMI, SDXC, MagSafe 3"
                        ),
                        true,
                        true
                ),
                new Product(
                        2L,
                        "ASUS ROG Strix G16 RTX 4060",
                        "Laptop",
                        "ASUS",
                        34490000L,
                        37990000L,
                        "/images/products/laptop-rog.svg",
                        "Intel Core i7-13650HX, RTX 4060 8GB, màn hình 16 inch 165Hz chuẩn màu.",
                        "ASUS ROG Strix G16 được trang bị vi xử lý Intel Core i7 Gen 13 hiệu năng cao kết hợp card đồ họa NVIDIA GeForce RTX 4060 8GB GDDR6, đáp ứng mượt mà cả tác vụ gaming AAA lẫn đồ họa 3D và AI.",
                        List.of(
                                "CPU: Intel Core i7-13650HX (14 nhân, 20 luồng)",
                                "GPU: NVIDIA GeForce RTX 4060 8GB GDDR6",
                                "RAM: 16GB DDR5 4800MHz",
                                "Ổ cứng: 1TB PCIe 4.0 NVMe SSD",
                                "Màn hình: 16\" FHD+ 165Hz 100% sRGB"
                        ),
                        true,
                        true
                ),
                new Product(
                        3L,
                        "iPhone 16 Pro Max 256GB Titan",
                        "Điện thoại",
                        "Apple",
                        32990000L,
                        34990000L,
                        "/images/products/phone-iphone.svg",
                        "Khung viền Titan chuẩn hàng không, chip A18 Pro mạnh mẽ, camera 48MP ProRAW.",
                        "iPhone 16 Pro Max sở hữu màn hình Super Retina XDR 6.9 inch viền siêu mỏng, nút Camera Control chuyên dụng và sức mạnh xử lý đỉnh cao từ chip A18 Pro tiến trình 3nm.",
                        List.of(
                                "Màn hình: 6.9\" Super Retina XDR OLED 120Hz",
                                "Chip xử lý: Apple A18 Pro 3nm",
                                "Bộ nhớ trong: 256GB",
                                "Camera sau: 48MP Chính + 48MP Góc siêu rộng + 12MP Tele 5x",
                                "Kết nối: USB-C 3.2, Wi-Fi 7, 5G"
                        ),
                        true,
                        true
                ),
                new Product(
                        4L,
                        "Samsung Galaxy S24 Ultra 5G 256GB",
                        "Điện thoại",
                        "Samsung",
                        27490000L,
                        33990000L,
                        "/images/products/phone-samsung.svg",
                        "Bút S-Pen tích hợp, Galaxy AI thông minh, camera zoom quang 200MP sắc nét.",
                        "Galaxy S24 Ultra kết hợp khung Titan bền bỉ cùng màn hình Dynamic AMOLED 2X độ sáng 2600 nits chống chói xuất sắc và hệ sinh thái Galaxy AI hỗ trợ công việc tối đa.",
                        List.of(
                                "Màn hình: 6.8\" Dynamic AMOLED 2X QHD+ 120Hz",
                                "Chip xử lý: Snapdragon 8 Gen 3 for Galaxy",
                                "RAM / ROM: 12GB / 256GB",
                                "Camera chính: 200MP OIS + Zoom 100x",
                                "Pin: 5000mAh, sạc nhanh 45W, tích hợp bút S-Pen"
                        ),
                        false,
                        true
                ),
                new Product(
                        5L,
                        "Sony WH-1000XM5 Chống Ồn Chủ Động",
                        "Tai nghe",
                        "Sony",
                        7490000L,
                        8990000L,
                        "/images/products/headphone-sony.svg",
                        "Chống ồn hàng đầu thế giới với 8 micro, âm thanh Hi-Res Audio LDAC, pin 30 giờ.",
                        "Tai nghe chụp tai Sony WH-1000XM5 sử dụng bộ xử lý chống ồn kép V1 và QN1 mang lại không gian yên tĩnh tuyệt đối khi làm việc hay di chuyển, cùng đệm tai da mềm siêu êm ái.",
                        List.of(
                                "Driver: 30mm thiết kế đặc biệt",
                                "Chống ồn: ANC kép 8 micro tự động tối ưu",
                                "Codec hỗ trợ: LDAC, AAC, SBC (Hi-Res Audio)",
                                "Thời lượng pin: Lên đến 30 giờ (bật ANC)",
                                "Kết nối: Bluetooth 5.2 đa điểm, jack 3.5mm"
                        ),
                        true,
                        true
                ),
                new Product(
                        6L,
                        "Apple AirPods Pro 2 USB-C",
                        "Tai nghe",
                        "Apple",
                        5790000L,
                        6490000L,
                        "/images/products/earbuds-airpods.svg",
                        "Chip H2 chống ồn chủ động gấp 2 lần, âm thanh không gian cá nhân hóa, kháng bụi IP54.",
                        "AirPods Pro thế hệ thứ 2 với cổng sạc USB-C hỗ trợ âm thanh thích ứng Adaptive Audio thông minh, tự động giảm âm lượng khi trò chuyện và kết nối liền mạch với thiết bị Apple.",
                        List.of(
                                "Chip âm thanh: Apple H2",
                                "Chế độ: Chống ồn chủ động, Xuyên âm, Thích ứng",
                                "Kháng nước & bụi: Chuẩn IP54",
                                "Pin: 6 giờ nghe liên tục, 30 giờ cùng hộp sạc MagSafe",
                                "Cổng sạc: USB-C & sạc không dây"
                        ),
                        false,
                        true
                ),
                new Product(
                        7L,
                        "Keychron Q1 Pro QMK/VIA Wireless",
                        "Bàn phím",
                        "Keychron",
                        4290000L,
                        4790000L,
                        "/images/products/keyboard-keychron.svg",
                        "Bàn phím cơ custom vỏ nhôm CNC, Gasket Mount, kết nối Bluetooth 5.1 & USB-C.",
                        "Keychron Q1 Pro layout 75% được gia công từ nhôm 6063 nguyên khối với cấu trúc Double-Gasket êm ái, hỗ trợ Hot-swap thay switch dễ dàng và tùy biến keymap qua QMK/VIA.",
                        List.of(
                                "Layout: 75% (84 phím) + Núm xoay kim loại",
                                "Chất liệu: Nhôm CNC nguyên khối",
                                "Keycap: PBT Double-shot profile KSA",
                                "Kết nối: Bluetooth 5.1 (3 thiết bị) & Cáp USB-C",
                                "Tính năng: Hot-swappable, QMK/VIA, pin 4000mAh"
                        ),
                        true,
                        true
                ),
                new Product(
                        8L,
                        "Logitech G Pro X TKL Lightspeed",
                        "Bàn phím",
                        "Logitech",
                        3890000L,
                        4390000L,
                        "/images/products/keyboard-logitech.svg",
                        "Bàn phím cơ eSports không dây Lightspeed độ trễ siêu thấp, keycap PBT bền bỉ.",
                        "Được thiết kế cùng các tuyển thủ eSports chuyên nghiệp, Logitech G Pro X TKL sở hữu công nghệ không dây LIGHTSPEED ổn định, đèn RGB LIGHTSYNC và hộp đựng du lịch tiện lợi.",
                        List.of(
                                "Layout: Tenkeyless (TKL)",
                                "Switch: GX Tactile / Linear",
                                "Kết nối: LIGHTSPEED 2.4GHz, Bluetooth, USB-C",
                                "Keycap: Dual-shot PBT chống bóng",
                                "Thời lượng pin: Lên đến 50 giờ sử dụng"
                        ),
                        false,
                        true
                ),
                new Product(
                        9L,
                        "Logitech MX Master 3S Không Dây",
                        "Chuột máy tính",
                        "Logitech",
                        2390000L,
                        2690000L,
                        "/images/products/mouse-mx.svg",
                        "Cảm biến 8000 DPI hoạt động trên mặt kính, cuộn MagSpeed siêu êm, click giảm ồn 90%.",
                        "Logitech MX Master 3S là chuẩn mực chuột công thái học dành cho lập trình viên và dân văn phòng. Con lăn điện từ MagSpeed cuộn 1.000 dòng mỗi giây cùng khả năng chuyển đổi nhanh giữa 3 máy tính.",
                        List.of(
                                "Cảm biến: Darkfield 8000 DPI (chạy được trên kính)",
                                "Con lăn: MagSpeed Electromagnetic siêu mượt",
                                "Switch: Quiet Click giảm tiếng ồn đến 90%",
                                "Kết nối: Logi Bolt USB & Bluetooth (3 thiết bị)",
                                "Pin: Sạc nhanh USB-C, dùng tới 70 ngày"
                        ),
                        true,
                        true
                ),
                new Product(
                        10L,
                        "LG UltraGear 27GS75Q 27\" QHD 180Hz",
                        "Màn hình",
                        "LG",
                        6890000L,
                        7990000L,
                        "/images/products/monitor-lg.svg",
                        "Tấm nền IPS 2K QHD sắc nét, tần số quét 180Hz, phản hồi 1ms GtG chuẩn màu sRGB 99%.",
                        "Màn hình LG UltraGear 27GS75Q mang lại hình ảnh sắc nét vượt trội ở độ phân giải 2560x1440, tương thích NVIDIA G-SYNC và AMD FreeSync, chân đế công thái học xoay dọc linh hoạt.",
                        List.of(
                                "Kích thước: 27 inch phẳng, viền mỏng 3 cạnh",
                                "Độ phân giải: QHD (2560 x 1440) IPS",
                                "Tần số quét: 180Hz (OC 200Hz), 1ms GtG",
                                "Độ phủ màu: 99% sRGB, HDR10",
                                "Cổng kết nối: 2x HDMI 2.0, 1x DisplayPort 1.4"
                        ),
                        true,
                        true
                ),
                new Product(
                        11L,
                        "Dell UltraSharp U2723QE 27\" 4K IPS Black",
                        "Màn hình",
                        "Dell",
                        13490000L,
                        14990000L,
                        "/images/products/monitor-dell.svg",
                        "Độ phân giải 4K UHD, công nghệ IPS Black tương phản 2000:1, USB-C Hub sạc 90W.",
                        "Dell UltraSharp U2723QE là lựa chọn hàng đầu cho thiết kế đồ họa và lập trình với độ phủ màu DCI-P3 98%, tích hợp sẵn Hub USB-C cấp nguồn 90W và cổng mạng RJ45 tiện lợi.",
                        List.of(
                                "Kích thước & Tấm nền: 27\" 4K UHD IPS Black",
                                "Độ tương phản: 2000:1, VESA DisplayHDR 400",
                                "Độ chuẩn màu: 100% sRGB, 98% DCI-P3",
                                "Hub tích hợp: USB-C 90W PD, LAN RJ45, 4x USB-A",
                                "Chân đế: Nâng hạ, xoay ngang dọc 90°"
                        ),
                        false,
                        true
                ),
                new Product(
                        12L,
                        "Bộ Sạc Anker Prime 100W GaN & Hub USB-C",
                        "Phụ kiện công nghệ",
                        "Anker",
                        1890000L,
                        2290000L,
                        "/images/products/accessory-anker.svg",
                        "Combo củ sạc GaN 100W 3 cổng nhỏ gọn kèm Hub chuyển đổi 7-in-1 xuất hình 4K 60Hz.",
                        "Giải pháp năng lượng và mở rộng kết nối gọn nhẹ cho người dùng laptop hiện đại. Công nghệ GaN thế hệ mới giúp sạc đồng thời MacBook, iPhone và tai nghe mà vẫn mát mẻ an toàn.",
                        List.of(
                                "Công suất sạc: 100W Max (2x USB-C + 1x USB-A)",
                                "Công nghệ an toàn: ActiveShield 2.0 kiểm soát nhiệt",
                                "Hub mở rộng: HDMI 4K@60Hz, SD/TF, 2x USB 3.0, PD 100W",
                                "Chất liệu: Vỏ hợp kim tản nhiệt bền bỉ",
                                "Bảo hành chính hãng: 18 tháng 1 đổi 1"
                        ),
                        true,
                        true
                )
        );
    }
}
