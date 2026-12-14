package indira.yessimova.learn.securityapp.controllers;

import indira.yessimova.learn.securityapp.security.SecurityConfig;
import indira.yessimova.learn.securityapp.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Slice test for the {@code GET /info} REST endpoint in {@link GenericController}.
 * <p>
 * Verifies:
 * <ul>
 *     <li>a user with the {@code VIEW_INFO} authority receives 200 and the expected JSON body;</li>
 *     <li>a user without {@code VIEW_INFO} is rejected with 403 (access control from {@link SecurityConfig});</li>
 *     <li>an anonymous/unauthenticated request is rejected (redirected to the login page).</li>
 * </ul>
 */
@WebMvcTest(GenericController.class)
@Import(SecurityConfig.class)
class GenericControllerInfoTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    @WithMockUser(roles = "VIEW_INFO")
    void infoReturnsAppStatsForUserWithViewInfoRole() throws Exception {
        mockMvc.perform(get("/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.appName").value("learn-homeTask-4"))
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @WithMockUser(roles = "VIEW_ADMIN")
    void infoIsForbiddenForUserWithoutViewInfoRole() throws Exception {
        mockMvc.perform(get("/info"))
                .andExpect(status().isForbidden());
    }

    @Test
    void infoIsRejectedForAnonymousUser() throws Exception {
        mockMvc.perform(get("/info").with(anonymous()))
                .andExpect(status().is3xxRedirection());
    }
}
