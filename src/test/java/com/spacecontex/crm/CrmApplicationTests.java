package com.spacecontex.crm;

import com.spacecontext.crm.CrmApplication;
import com.spacecontext.crm.repository.CrmUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = CrmApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CrmApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private CrmUserRepository userRepository;

	@Test
	void anonymousRequestsCannotReadCrmData() throws Exception {
		mockMvc.perform(get("/api/leads"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void administratorCanSignInAndAccessCrmData() throws Exception {
		assertNotNull(userRepository.findByEmailIgnoreCase("admin@example.test").orElse(null));

		MockHttpSession session = loginAsAdmin();

		mockMvc.perform(get("/api/auth/me").session(session))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("admin@example.test"))
				.andExpect(jsonPath("$.role").value("ADMIN"));

		mockMvc.perform(get("/api/leads").session(session))
				.andExpect(status().isOk());
	}

	@Test
	void administratorCanCreateATeamAccount() throws Exception {
		MvcResult initialCsrfResult = mockMvc.perform(get("/api/auth/csrf"))
				.andExpect(status().isOk())
				.andReturn();
		CsrfToken initialCsrf = (CsrfToken) initialCsrfResult.getRequest()
				.getAttribute(CsrfToken.class.getName());
		String initialCsrfToken = initialCsrf.getToken();
		MockHttpSession initialSession = (MockHttpSession) initialCsrfResult.getRequest().getSession(false);

		MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
					.session(initialSession)
					.header("X-CSRF-TOKEN", initialCsrfToken)
					.contentType(MediaType.APPLICATION_FORM_URLENCODED)
					.param("username", "admin@example.test")
					.param("password", "test-admin-password-123"))
				.andExpect(status().isNoContent())
				.andReturn();
		MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
		assertNotNull(session);

		MvcResult refreshedCsrfResult = mockMvc.perform(get("/api/auth/csrf").session(session))
				.andExpect(status().isOk())
				.andReturn();
		CsrfToken refreshedCsrf = (CsrfToken) refreshedCsrfResult.getRequest()
				.getAttribute(CsrfToken.class.getName());
		String refreshedCsrfToken = refreshedCsrf.getToken();

		mockMvc.perform(post("/api/admin/users")
					.session(session)
					.header("X-CSRF-TOKEN", refreshedCsrfToken)
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"email\":\"member@example.test\",\"password\":\"test-team-password-123\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("member@example.test"))
				.andExpect(jsonPath("$.role").value("TEAM"));
	}

	@Test
	void unsafeRequestsRequireCsrfToken() throws Exception {
		mockMvc.perform(post("/api/contacts")
					.contentType(MediaType.APPLICATION_JSON)
					.content("{}"))
				.andExpect(status().isForbidden());
	}

	private MockHttpSession loginAsAdmin() throws Exception {
		MvcResult result = mockMvc.perform(post("/api/auth/login")
					.with(SecurityMockMvcRequestPostProcessors.csrf())
					.contentType(MediaType.APPLICATION_FORM_URLENCODED)
					.param("username", "admin@example.test")
					.param("password", "test-admin-password-123"))
				.andExpect(status().isNoContent())
				.andReturn();

		MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
		assertNotNull(session);
		return session;
	}

}
