package com.sdcp.module.product.controller;

import com.sdcp.common.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for PortalProductController.
 * Tests product listing, detail, and category endpoints.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Sql(scripts = {"classpath:schema.sql", "classpath:data.sql"},
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class PortalProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtil jwtUtil;

    @Test
    void testGetProductList() throws Exception {
        mockMvc.perform(get("/api/portal/product/list")
                        .param("pageNum", "1")
                        .param("pageSize", "10")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray())
                .andExpect(jsonPath("$.data.records", hasSize(2)))
                .andExpect(jsonPath("$.data.total").value(2))
                .andExpect(jsonPath("$.data.records[0].productName").isNotEmpty());
    }

    @Test
    void testGetProductList_WithKeyword() throws Exception {
        mockMvc.perform(get("/api/portal/product/list")
                        .param("pageNum", "1")
                        .param("pageSize", "10")
                        .param("keyword", "A100")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records", hasSize(1)))
                .andExpect(jsonPath("$.data.records[0].productName", containsString("A100")));
    }

    @Test
    void testGetProductList_WithCategoryFilter() throws Exception {
        mockMvc.perform(get("/api/portal/product/list")
                        .param("pageNum", "1")
                        .param("pageSize", "10")
                        .param("categoryId", "1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray())
                .andExpect(jsonPath("$.data.records", hasSize(2)));
    }

    @Test
    void testGetProductList_WithRegionFilter() throws Exception {
        mockMvc.perform(get("/api/portal/product/list")
                        .param("pageNum", "1")
                        .param("pageSize", "10")
                        .param("regionId", "4")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records", hasSize(1)))
                .andExpect(jsonPath("$.data.records[0].productName", containsString("A100")));
    }

    @Test
    void testGetProductList_EmptyResult() throws Exception {
        mockMvc.perform(get("/api/portal/product/list")
                        .param("pageNum", "1")
                        .param("pageSize", "10")
                        .param("keyword", "nonexistentproduct")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records", hasSize(0)))
                .andExpect(jsonPath("$.data.total").value(0));
    }

    @Test
    void testGetProductDetail() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/portal/product/1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.price").value(9.90))
                .andExpect(jsonPath("$.data.gpuModel").value("NVIDIA A100"))
                .andExpect(jsonPath("$.data.gpuCount").value(8))
                .andExpect(jsonPath("$.data.specList").isArray())
                .andExpect(jsonPath("$.data.specList", hasSize(3)))
                .andReturn();

        // Verify Chinese content via UTF-8 decoded response
        String json = new String(result.getResponse().getContentAsByteArray(), StandardCharsets.UTF_8);
        assertTrue(json.contains("A100 GPU"));
        assertTrue(json.contains("NVIDIA A100 80GB"));
    }

    @Test
    void testGetProductDetail_NotFound() throws Exception {
        mockMvc.perform(get("/api/portal/product/9999")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void testGetCategories() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/portal/product/categories")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].children").isArray())
                .andExpect(jsonPath("$.data[0].children", hasSize(1)))
                .andReturn();

        // Verify Chinese content via UTF-8 decoded response
        String json = new String(result.getResponse().getContentAsByteArray(), StandardCharsets.UTF_8);
        assertTrue(json.contains("GPU"));
        assertTrue(json.contains("CPU"));
    }

    @Test
    void testGetRegions() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/portal/product/regions")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andReturn();

        // Verify the response contains expected region data
        String json = new String(result.getResponse().getContentAsByteArray(), StandardCharsets.UTF_8);
        assertTrue(json.contains("categoryName"));
        assertTrue(json.contains("region"));
    }

    @Test
    void testGetProductList_Pagination() throws Exception {
        mockMvc.perform(get("/api/portal/product/list")
                        .param("pageNum", "1")
                        .param("pageSize", "1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records", hasSize(1)))
                .andExpect(jsonPath("$.data.total").value(2))
                .andExpect(jsonPath("$.data.totalPages").value(2));
    }

    @Test
    void testGetProductList_SortByPrice() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/portal/product/list")
                        .param("pageNum", "1")
                        .param("pageSize", "10")
                        .param("sortBy", "price")
                        .param("sortDir", "ASC")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records", hasSize(2)))
                .andReturn();

        // Verify V100 (cheaper) comes first when sorted by price ASC
        String json = new String(result.getResponse().getContentAsByteArray(), StandardCharsets.UTF_8);
        int v100Pos = json.indexOf("V100");
        int a100Pos = json.indexOf("A100");
        assertTrue(v100Pos < a100Pos, "V100 (5.50) should come before A100 (9.90) in ASC price sort");
    }
}
