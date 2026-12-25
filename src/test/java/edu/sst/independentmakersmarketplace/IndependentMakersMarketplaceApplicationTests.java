package edu.sst.independentmakersmarketplace;

import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import edu.sst.independentmakersmarketplace.service.ProductService;
import edu.sst.independentmakersmarketplace.service.SellerProfileService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
	void contextLoadsAndServicesAreConcreteSpringServices() {
		assertFalse(SellerProfileService.class.isInterface());
		assertFalse(ProductService.class.isInterface());
		assertTrue(SellerProfileService.class.isAnnotationPresent(Service.class));
		assertTrue(ProductService.class.isAnnotationPresent(Service.class));
	}

	@Test
	void emptyListsAndNoMatchSearches_returnEmptyArraysWith200() throws Exception {
		mockMvc.perform(get("/api/profiles"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));

		mockMvc.perform(get("/api/listings"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));

		mockMvc.perform(get("/api/profiles/search").param("tag", "nonexistent"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));

		mockMvc.perform(get("/api/listings/search").param("tag", "nonexistent"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void sampleWalkthrough_createClayStudioAndGlazedTeaMug_searchByTagAndRetrieveByOwner() throws Exception {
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

		// Owner exists with 0 listings initially -> returns empty array
		mockMvc.perform(get("/api/listings/by-owner/{ownerId}", sellerId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));

		String productPayload = """
				{
				  "productName": "Glazed tea mug",
				  "description": "Handmade blue stoneware mug",
				  "categoryTags": ["drinkware"],
				  "sellerId": %d
				}
				""".formatted(sellerId);

		MvcResult productResult = mockMvc.perform(post("/api/listings")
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
		mockMvc.perform(get("/api/listings/search").param("tag", "Drinkware"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].id").value(productId))
				.andExpect(jsonPath("$[0].productName").value("Glazed tea mug"))
				.andExpect(jsonPath("$[0].sellerId").value(sellerId));

		// Retrieve listing through its owner
		mockMvc.perform(get("/api/listings/by-owner/{ownerId}", sellerId))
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

		mockMvc.perform(get("/api/listings"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)));

		mockMvc.perform(get("/api/listings/{id}", productId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.productName").value("Glazed tea mug"));
	}

	@Test
	void replaceAndPatch_preserveIdsAndApplyUpdateRules() throws Exception {
		long firstSellerId = createSeller("Clay Studio", "clay@example.test", "Ceramics", "ceramics");
		long secondSellerId = createSeller("Wood Craft", "wood@example.test", "Woodwork", "woodworking");

		MvcResult productResult = mockMvc.perform(post("/api/listings")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "productName": "Glazed tea mug",
								  "description": "Handmade blue stoneware mug",
								  "categoryTags": ["drinkware"],
								  "sellerId": %d
								}
								""".formatted(firstSellerId)))
				.andExpect(status().isCreated())
				.andReturn();
		long productId = objectMapper.readTree(productResult.getResponse().getContentAsString()).get("id").asLong();

		// Replace seller (PUT) preserves id
		mockMvc.perform(put("/api/profiles/{id}", firstSellerId)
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
				.andExpect(jsonPath("$.id").value(firstSellerId))
				.andExpect(jsonPath("$.shopName").value("Clay Studio Collective"))
				.andExpect(jsonPath("$.makerCategories", hasSize(2)));

		// Patch seller (PATCH) updates only provided fields and preserves id
		mockMvc.perform(patch("/api/profiles/{id}", firstSellerId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "shopName": null,
								  "shopDescription": "Wheel-thrown stoneware"
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(firstSellerId))
				.andExpect(jsonPath("$.shopName").value("Clay Studio Collective"))
				.andExpect(jsonPath("$.contactEmail").value("clay@example.test"))
				.andExpect(jsonPath("$.shopDescription").value("Wheel-thrown stoneware"))
				.andExpect(jsonPath("$.makerCategories", hasSize(2)));

		// Replace product (PUT) preserves id
		mockMvc.perform(put("/api/listings/{id}", productId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "productName": "Speckled Glazed Tea Mug",
								  "description": "Handmade blue speckled stoneware mug",
								  "categoryTags": ["drinkware", "kitchenware"],
								  "sellerId": %d
								}
								""".formatted(firstSellerId)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(productId))
				.andExpect(jsonPath("$.productName").value("Speckled Glazed Tea Mug"))
				.andExpect(jsonPath("$.categoryTags", hasSize(2)));

		// Patch product (PATCH) updates description and reassigns owner while preserving id
		mockMvc.perform(patch("/api/listings/{id}", productId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "description": "Updated mug description",
								  "sellerId": %d
								}
								""".formatted(secondSellerId)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(productId))
				.andExpect(jsonPath("$.productName").value("Speckled Glazed Tea Mug"))
				.andExpect(jsonPath("$.description").value("Updated mug description"))
				.andExpect(jsonPath("$.sellerId").value(secondSellerId))
				.andExpect(jsonPath("$.sellerShopName").value("Wood Craft"));

		mockMvc.perform(get("/api/listings/by-owner/{ownerId}", firstSellerId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));

		mockMvc.perform(get("/api/listings/by-owner/{ownerId}", secondSellerId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].id").value(productId));
	}

	@Test
	void conflictMissingAndInvalidRequests_returnExpectedStatusCodes() throws Exception {
		long firstSellerId = createSeller("Clay Studio", "clay@example.test", "Ceramics", "ceramics");
		long secondSellerId = createSeller("Wood Craft", "wood@example.test", "Woodwork", "woodworking");

		// 409 Conflict on duplicate contact email (create, replace, patch)
		mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "shopName": "Another Studio",
								  "contactEmail": "CLAY@example.test",
								  "shopDescription": "Also ceramics",
								  "makerCategories": ["ceramics"]
								}
								"""))
				.andExpect(status().isConflict());

		mockMvc.perform(put("/api/profiles/{id}", secondSellerId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "shopName": "Wood Craft",
								  "contactEmail": "clay@example.test",
								  "shopDescription": "Woodwork",
								  "makerCategories": ["woodworking"]
								}
								"""))
				.andExpect(status().isConflict());

		mockMvc.perform(patch("/api/profiles/{id}", secondSellerId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "contactEmail": "clay@example.test"
								}
								"""))
				.andExpect(status().isConflict());

		// 404 Not Found for missing records and missing owners
		mockMvc.perform(get("/api/profiles/{id}", 9999))
				.andExpect(status().isNotFound());

		mockMvc.perform(get("/api/listings/{id}", 9999))
				.andExpect(status().isNotFound());

		mockMvc.perform(get("/api/listings/by-owner/{ownerId}", 9999))
				.andExpect(status().isNotFound());

		mockMvc.perform(post("/api/listings")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "productName": "Glazed tea mug",
								  "description": "Handmade blue stoneware mug",
								  "categoryTags": ["drinkware"],
								  "sellerId": 9999
								}
								"""))
				.andExpect(status().isNotFound());

		// 400 Bad Request for invalid inputs and blank search queries
		mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "shopName": "",
								  "contactEmail": "not-an-email",
								  "shopDescription": "",
								  "makerCategories": []
								}
								"""))
				.andExpect(status().isBadRequest());

		mockMvc.perform(post("/api/listings")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "productName": "",
								  "description": "",
								  "categoryTags": [],
								  "sellerId": null
								}
								"""))
				.andExpect(status().isBadRequest());

		mockMvc.perform(patch("/api/profiles/{id}", firstSellerId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "shopName": "   "
								}
								"""))
				.andExpect(status().isBadRequest());

		mockMvc.perform(get("/api/profiles/search"))
				.andExpect(status().isBadRequest());

		mockMvc.perform(get("/api/listings/search").param("tag", "   "))
				.andExpect(status().isBadRequest());
	}

	private long createSeller(
			String shopName,
			String contactEmail,
			String shopDescription,
			String category
	) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "shopName": "%s",
								  "contactEmail": "%s",
								  "shopDescription": "%s",
								  "makerCategories": ["%s"]
								}
								""".formatted(shopName, contactEmail, shopDescription, category)))
				.andExpect(status().isCreated())
				.andReturn();
		return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
	}
}
