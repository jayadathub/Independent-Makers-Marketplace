package edu.sst.independentmakersmarketplace;

import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class IndependentMakersMarketplaceApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private SellerProfileRepository sellerProfileRepository;

	@BeforeEach
	void setUp() {
		productRepository.deleteAll();
		sellerProfileRepository.deleteAll();
	}

	@Test
	void contextLoads() {
	}

	@Test
	void sampleWalkthrough_createClayStudioAndGlazedTeaMug_searchByTagAndRetrieveViaOwner() throws Exception {
		String sellerPayload = """
				{
				  "shopName": "Clay Studio",
				  "contactEmail": "clay@example.test",
				  "shopDescription": "Makes ceramic kitchenware",
				  "makerCategories": ["ceramics"]
				}
				""";

		MvcResult sellerResult = mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content(sellerPayload))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.shopName").value("Clay Studio"))
				.andExpect(jsonPath("$.contactEmail").value("clay@example.test"))
				.andExpect(jsonPath("$.shopDescription").value("Makes ceramic kitchenware"))
				.andExpect(jsonPath("$.makerCategories", hasItem("ceramics")))
				.andReturn();

		JsonNode sellerJson = objectMapper.readTree(sellerResult.getResponse().getContentAsString());
		long sellerId = sellerJson.get("id").asLong();

		String productPayload = """
				{
				  "productName": "Glazed tea mug",
				  "description": "Handmade blue stoneware mug",
				  "categoryTags": ["drinkware"],
				  "sellerId": %d
				}
				""".formatted(sellerId);

		MvcResult productResult = mockMvc.perform(post("/api/v1/products")
						.contentType(MediaType.APPLICATION_JSON)
						.content(productPayload))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.productName").value("Glazed tea mug"))
				.andExpect(jsonPath("$.description").value("Handmade blue stoneware mug"))
				.andExpect(jsonPath("$.categoryTags", hasItem("drinkware")))
				.andExpect(jsonPath("$.sellerId").value(sellerId))
				.andExpect(jsonPath("$.sellerShopName").value("Clay Studio"))
				.andReturn();

		JsonNode productJson = objectMapper.readTree(productResult.getResponse().getContentAsString());
		long productId = productJson.get("id").asLong();

		// Find seller by tag ("ceramics", case-insensitive)
		mockMvc.perform(get("/api/profiles/search").param("tag", "CERAMICS"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].id").value(sellerId))
				.andExpect(jsonPath("$[0].shopName").value("Clay Studio"))
				.andExpect(jsonPath("$[0].productCount").value(1));

		// Find product by tag ("drinkware", case-insensitive)
		mockMvc.perform(get("/api/v1/products/search").param("tag", "Drinkware"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].id").value(productId))
				.andExpect(jsonPath("$[0].productName").value("Glazed tea mug"))
				.andExpect(jsonPath("$[0].sellerId").value(sellerId));

		// Retrieve listing through its owner
		mockMvc.perform(get("/api/v1/products/seller/{sellerId}", sellerId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].id").value(productId))
				.andExpect(jsonPath("$[0].productName").value("Glazed tea mug"))
				.andExpect(jsonPath("$[0].sellerId").value(sellerId));

		// Verify list and get-by-id endpoints for both modules
		mockMvc.perform(get("/api/profiles"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)));

		mockMvc.perform(get("/api/profiles/{id}", sellerId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.shopName").value("Clay Studio"));

		mockMvc.perform(get("/api/v1/products"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)));

		mockMvc.perform(get("/api/v1/products/{id}", productId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.productName").value("Glazed tea mug"));
	}

	@Test
	void duplicateContactEmail_returnsConflict() throws Exception {
		String sellerPayload = """
				{
				  "shopName": "Clay Studio",
				  "contactEmail": "clay@example.test",
				  "shopDescription": "Makes ceramic kitchenware",
				  "makerCategories": ["ceramics"]
				}
				""";

		mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content(sellerPayload))
				.andExpect(status().isCreated());

		mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content(sellerPayload))
				.andExpect(status().isConflict());
	}

	@Test
	void createProduct_withUnknownSeller_returnsNotFound() throws Exception {
		String productPayload = """
				{
				  "productName": "Glazed tea mug",
				  "description": "Handmade blue stoneware mug",
				  "categoryTags": ["drinkware"],
				  "sellerId": 9999
				}
				""";

		mockMvc.perform(post("/api/v1/products")
						.contentType(MediaType.APPLICATION_JSON)
						.content(productPayload))
				.andExpect(status().isNotFound());
	}

	@Test
	void createSeller_withInvalidInput_returnsBadRequest() throws Exception {
		String invalidPayload = """
				{
				  "shopName": "",
				  "contactEmail": "not-an-email",
				  "shopDescription": "",
				  "makerCategories": []
				}
				""";

		mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content(invalidPayload))
				.andExpect(status().isBadRequest());
	}

	@Test
	void replacePatchAndProductUpdates_workAsExpected() throws Exception {
		MvcResult sellerResult = mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "shopName": "Clay Studio",
								  "contactEmail": "clay@example.test",
								  "shopDescription": "Makes ceramic kitchenware",
								  "makerCategories": ["ceramics"]
								}
								"""))
				.andExpect(status().isCreated())
				.andReturn();

		long sellerId = objectMapper.readTree(sellerResult.getResponse().getContentAsString()).get("id").asLong();

		MvcResult productResult = mockMvc.perform(post("/api/v1/products")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "productName": "Glazed tea mug",
								  "description": "Handmade blue stoneware mug",
								  "categoryTags": ["drinkware"],
								  "sellerId": %d
								}
								""".formatted(sellerId)))
				.andExpect(status().isCreated())
				.andReturn();

		long productId = objectMapper.readTree(productResult.getResponse().getContentAsString()).get("id").asLong();

		// Replace seller (PUT)
		mockMvc.perform(put("/api/profiles/{id}", sellerId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "shopName": "Clay Studio Collective",
								  "contactEmail": "clay@example.test",
								  "shopDescription": "Handmade ceramic kitchenware and tableware",
								  "makerCategories": ["ceramics", "pottery"]
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.shopName").value("Clay Studio Collective"))
				.andExpect(jsonPath("$.makerCategories", hasSize(2)));

		// Patch seller (PATCH - partial update)
		mockMvc.perform(patch("/api/profiles/{id}", sellerId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "shopDescription": "Wheel-thrown stoneware and ceramic tableware"
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.shopName").value("Clay Studio Collective"))
				.andExpect(jsonPath("$.contactEmail").value("clay@example.test"))
				.andExpect(jsonPath("$.shopDescription").value("Wheel-thrown stoneware and ceramic tableware"))
				.andExpect(jsonPath("$.makerCategories", hasSize(2)));

		// Update and delete product
		mockMvc.perform(put("/api/v1/products/{id}", productId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "productName": "Speckled Glazed Tea Mug",
								  "description": "Handmade blue speckled stoneware mug",
								  "categoryTags": ["drinkware", "kitchenware"],
								  "sellerId": %d
								}
								""".formatted(sellerId)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.productName").value("Speckled Glazed Tea Mug"))
				.andExpect(jsonPath("$.categoryTags", hasSize(2)));

		mockMvc.perform(delete("/api/v1/products/{id}", productId))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/api/v1/products/{id}", productId))
				.andExpect(status().isNotFound());
	}
}
