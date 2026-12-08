package com.electronicstore.controller;

import com.electronicstore.model.Product;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Y2/Y3 - Integration test cho AdminProductController (Read/Search/Filter + Create).
 * Bao phu cac ky thuat phan vung tuong duong va phan tich gia tri bien.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Tag("integration")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@DisplayName("AdminProductController Integration Tests (Read/Search/Filter & Create)")
class AdminProductControllerIntegrationTest {

    private static final String VALID_PRODUCT_NAME = "Loa Bluetooth Integration Test";

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("GET /admin/products hiển thị danh sách và đủ 7 danh mục")
    void getList_returnsInitialProductListAndCategories() throws Exception {
        MvcResult result = mockMvc.perform(get("/admin/products"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/product-list"))
                .andExpect(model().attributeExists("products", "categories", "totalProducts"))
                .andReturn();

        List<Product> products = (List<Product>) result.getModelAndView().getModel().get("products");
        List<String> categories = (List<String>) result.getModelAndView().getModel().get("categories");

        assertThat(products).hasSizeGreaterThanOrEqualTo(12);
        assertThat(categories).hasSize(7);
    }

    @Test
    @DisplayName("GET /admin/products?keyword=macbook tìm không phân biệt hoa/thường")
    void getList_searchMacBook_returnsSingleProduct() throws Exception {
        MvcResult result = mockMvc.perform(get("/admin/products").param("keyword", "macbook"))
                .andExpect(status().isOk())
                .andReturn();

        List<Product> products = productsOf(result);
        assertThat(products).hasSize(1);
        assertThat(products.get(0).getName()).containsIgnoringCase("MacBook");
    }

    @Test
    @DisplayName("GET /admin/products?category=Laptop chỉ trả về sản phẩm Laptop")
    void getList_filterLaptop_returnsOnlyLaptopProducts() throws Exception {
        MvcResult result = mockMvc.perform(get("/admin/products").param("category", "Laptop"))
                .andExpect(status().isOk())
                .andReturn();

        List<Product> products = productsOf(result);
        assertThat(products).hasSize(2);
        assertThat(products).allMatch(product -> "Laptop".equals(product.getCategory()));
    }

    @Test
    @DisplayName("GET /admin/products kết hợp danh mục Tai nghe và từ khóa Sony")
    void getList_filterCategoryAndKeyword_returnsMatchingProduct() throws Exception {
        MvcResult result = mockMvc.perform(get("/admin/products")
                        .param("category", "Tai nghe")
                        .param("keyword", "Sony"))
                .andExpect(status().isOk())
                .andReturn();

        List<Product> products = productsOf(result);
        assertThat(products).hasSize(1);
        assertThat(products.get(0).getBrand()).isEqualToIgnoringCase("Sony");
    }

    @Test
    @DisplayName("GET /admin/products/create hiển thị form thêm sản phẩm")
    void getCreateForm_returnsFormView() throws Exception {
        mockMvc.perform(get("/admin/products/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/product-form"))
                .andExpect(model().attributeExists("productForm", "categories"));
    }

    @Test
    @DisplayName("POST /admin/products/create hợp lệ: redirect, flash thành công và lưu sản phẩm")
    void postCreate_validInput_redirectsAndPersistsProduct() throws Exception {
        mockMvc.perform(validCreateRequest())
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/products"))
                .andExpect(flash().attributeExists("successMessage"));

        MvcResult result = mockMvc.perform(get("/admin/products").param("keyword", VALID_PRODUCT_NAME))
                .andExpect(status().isOk())
                .andReturn();

        List<Product> products = productsOf(result);
        assertThat(products).hasSize(1);
        assertThat(products.get(0).getImageUrl()).isEqualTo("/images/products/laptop-macbook.svg");
        assertThat(products.get(0).getSpecs()).containsExactly("Bluetooth 5.3", "Pin 12 giờ");
    }

    @Test
    @DisplayName("POST /admin/products/create thiếu toàn bộ trường bắt buộc trả về form kèm lỗi")
    void postCreate_blankFields_returnsFormWithFieldErrors() throws Exception {
        mockMvc.perform(post("/admin/products/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/product-form"))
                .andExpect(model().attributeHasFieldErrors("productForm",
                        "name", "category", "brand", "price", "originalPrice",
                        "shortDescription", "description"))
                .andExpect(model().attributeExists("errorMessage"));
    }

    @Test
    @DisplayName("POST /admin/products/create giá bán = 0 vi phạm biên dưới @Min(1)")
    void postCreate_priceZero_returnsPriceFieldError() throws Exception {
        mockMvc.perform(createRequest(VALID_PRODUCT_NAME, "0", "1590000", DEFAULT_SHORT_DESCRIPTION))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/product-form"))
                .andExpect(model().attributeHasFieldErrors("productForm", "price"));
    }

    @Test
    @DisplayName("POST /admin/products/create giá gốc = -1 vi phạm biên dưới @Min(0)")
    void postCreate_negativeOriginalPrice_returnsOriginalPriceFieldError() throws Exception {
        mockMvc.perform(createRequest(VALID_PRODUCT_NAME, "1290000", "-1", DEFAULT_SHORT_DESCRIPTION))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/product-form"))
                .andExpect(model().attributeHasFieldErrors("productForm", "originalPrice"));
    }

    @Test
    @DisplayName("POST /admin/products/create tên 151 ký tự vượt biên @Size(max=150)")
    void postCreate_nameLength151_returnsNameFieldError() throws Exception {
        mockMvc.perform(createRequest("A".repeat(151), "1290000", "1590000", DEFAULT_SHORT_DESCRIPTION))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/product-form"))
                .andExpect(model().attributeHasFieldErrors("productForm", "name"));
    }

    @Test
    @DisplayName("POST /admin/products/create mô tả ngắn 256 ký tự vượt biên @Size(max=255)")
    void postCreate_shortDescriptionLength256_returnsShortDescriptionFieldError() throws Exception {
        mockMvc.perform(createRequest(VALID_PRODUCT_NAME, "1290000", "1590000", "A".repeat(256)))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/product-form"))
                .andExpect(model().attributeHasFieldErrors("productForm", "shortDescription"));
    }

    private static final String DEFAULT_SHORT_DESCRIPTION =
            "Loa Bluetooth mini chống nước cho bài kiểm thử tích hợp.";

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder validCreateRequest() {
        return createRequest(VALID_PRODUCT_NAME, "1290000", "1590000", DEFAULT_SHORT_DESCRIPTION);
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder createRequest(
            String name, String price, String originalPrice, String shortDescription) {
        return post("/admin/products/create")
                .param("name", name)
                .param("category", "Phụ kiện công nghệ")
                .param("brand", "Sony")
                .param("price", price)
                .param("originalPrice", originalPrice)
                .param("imageUrl", "")
                .param("shortDescription", shortDescription)
                .param("description", "Sản phẩm được tạo tự động bởi bài kiểm thử AdminProductController.")
                .param("specsText", "Bluetooth 5.3\nPin 12 giờ")
                .param("inStock", "true");
    }

    @SuppressWarnings("unchecked")
    private List<Product> productsOf(MvcResult result) {
        return (List<Product>) result.getModelAndView().getModel().get("products");
    }
}
