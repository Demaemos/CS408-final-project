package com.tylerandrews.lcg;

import com.tylerandrews.lcg.config.SessionKeys;
import com.tylerandrews.lcg.model.Game;
import com.tylerandrews.lcg.model.JobApplication;
import com.tylerandrews.lcg.model.JobPosting;
import com.tylerandrews.lcg.model.NewsPost;
import com.tylerandrews.lcg.model.User;
import com.tylerandrews.lcg.repository.GameRepository;
import com.tylerandrews.lcg.repository.JobApplicationRepository;
import com.tylerandrews.lcg.repository.JobPostingRepository;
import com.tylerandrews.lcg.repository.NewsPostRepository;
import com.tylerandrews.lcg.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

// LAYER: back end | test | Tests admin access and management actions.
@SpringBootTest
@Transactional
class AdminControllerTest {

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private UserService userService;
    @Autowired
    private GameRepository gameRepository;
    @Autowired
    private NewsPostRepository newsPostRepository;
    @Autowired
    private JobPostingRepository jobPostingRepository;
    @Autowired
    private JobApplicationRepository jobApplicationRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void adminRoutesRedirectGuestsAndRejectRegularUsers() throws Exception {
        User user = userService.register("adminrouteuser", "adminrouteuser@example.com", "regular-password");

        mockMvc.perform(get("/admin"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/account"));
        mockMvc.perform(get("/admin").session(sessionFor(user)))
            .andExpect(status().isForbidden());
        mockMvc.perform(post("/admin/games").session(sessionFor(user)))
            .andExpect(status().isForbidden());
    }

    @Test
    void adminCanOpenDashboardAndCreateEditAndDeleteGames() throws Exception {
        User admin = userService.createAdmin("admincruduser", "admincruduser@example.com", "admin-password");
        MockHttpSession session = sessionFor(admin);

        mockMvc.perform(get("/admin").session(session))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/dashboard"));
        mockMvc.perform(get("/admin/games/new").session(session))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/game-form"));

        mockMvc.perform(post("/admin/games").session(session)
                .param("title", "Admin Managed Game")
                .param("slug", "admin-managed-game")
                .param("releaseStatus", "ANNOUNCED"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin"));

        Game created = gameRepository.findBySlug("admin-managed-game").orElseThrow();
        assertThat(created.getTitle()).isEqualTo("Admin Managed Game");

        mockMvc.perform(get("/admin/games/" + created.getId() + "/edit").session(session))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/game-form"));
        mockMvc.perform(post("/admin/games/" + created.getId()).session(session)
                .param("title", "Updated Admin Game")
                .param("slug", "admin-managed-game")
                .param("releaseStatus", "RELEASED"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin"));
        assertThat(gameRepository.findById(created.getId()).orElseThrow().getTitle())
            .isEqualTo("Updated Admin Game");

        mockMvc.perform(post("/admin/games/" + created.getId() + "/delete").session(session))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin"));
        assertThat(gameRepository.findById(created.getId())).isEmpty();
    }

    @Test
    void adminDashboardRendersApplications() throws Exception {
        User admin = userService.createAdmin("applicationdashboardadmin", "applicationdashboardadmin@example.com", "admin-password");
        JobPosting job = new JobPosting();
        job.setTitle("Dashboard Test Role");
        job.setDescription("Role description");
        job.setRequirements("Role requirements");
        job = jobPostingRepository.save(job);

        JobApplication application = new JobApplication();
        application.setJob(job);
        application.setApplicantName("Dashboard Test Applicant");
        application.setEmail("applicant@example.com");
        application.setReferenceCode("LCG-DASH123");
        jobApplicationRepository.save(application);

        mockMvc.perform(get("/admin").session(sessionFor(admin)))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/dashboard"))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Dashboard Test Applicant")))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Dashboard Test Role")));
    }

    @Test
    void adminsCanRemoveOnlyRejectedApplications() throws Exception {
        User admin = userService.createAdmin("applicationremoveadmin", "applicationremoveadmin@example.com", "admin-password");
        JobPosting job = new JobPosting();
        job.setTitle("Application Removal Role");
        job = jobPostingRepository.save(job);

        JobApplication application = new JobApplication();
        application.setJob(job);
        application.setApplicantName("Applicant to Remove");
        application.setEmail("remove@example.com");
        application.setReferenceCode("LCG-REMOVE1");
        application = jobApplicationRepository.save(application);
        MockHttpSession session = sessionFor(admin);

        mockMvc.perform(post("/admin/applications/" + application.getId() + "/delete").session(session))
            .andExpect(status().is3xxRedirection());
        assertThat(jobApplicationRepository.findById(application.getId())).isPresent();

        mockMvc.perform(post("/admin/applications/" + application.getId() + "/status")
                .session(session)
                .param("status", "REJECTED"))
            .andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/admin/applications/" + application.getId() + "/delete").session(session))
            .andExpect(status().is3xxRedirection());
        assertThat(jobApplicationRepository.findById(application.getId())).isEmpty();
    }

    @Test
    void deletingAJobAlsoDeletesItsApplicationsAndShowsWarning() throws Exception {
        User admin = userService.createAdmin("jobdeleteadmin", "jobdeleteadmin@example.com", "admin-password");
        JobPosting job = new JobPosting();
        job.setTitle("Job With Applicants");
        job = jobPostingRepository.save(job);
        JobApplication application = new JobApplication();
        application.setJob(job);
        application.setApplicantName("Applicant Record");
        application.setEmail("jobapplicant@example.com");
        application.setReferenceCode("LCG-JOBDEL1");
        application = jobApplicationRepository.save(application);
        MockHttpSession session = sessionFor(admin);

        mockMvc.perform(get("/admin").session(session))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Deleting it will also permanently remove the associated applicant records.")));

        mockMvc.perform(post("/admin/jobs/" + job.getId() + "/delete").session(session))
            .andExpect(status().is3xxRedirection());
        assertThat(jobPostingRepository.findById(job.getId())).isEmpty();
        assertThat(jobApplicationRepository.findById(application.getId())).isEmpty();
    }

    @Test
    void adminCanCreateEditAndDeleteNewsPosts() throws Exception {
        User admin = userService.createAdmin("newsadmin", "newsadmin@example.com", "admin-password");
        MockHttpSession session = sessionFor(admin);

        mockMvc.perform(get("/admin/news/new").session(session))
            .andExpect(status().isOk())
            .andExpect(view().name("admin/news-form"));

        mockMvc.perform(post("/admin/news").session(session)
                .param("title", "Admin News")
                .param("slug", "admin-news")
                .param("body", "Initial content")
                .param("tags", " devlog, production "))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin"));

        NewsPost created = newsPostRepository.findBySlug("admin-news").orElseThrow();
        assertThat(created.getTags()).isEqualTo("devlog,production");

        mockMvc.perform(post("/admin/news/" + created.getId()).session(session)
                .param("title", "Updated Admin News")
                .param("slug", "admin-news")
                .param("body", "Updated content")
                .param("tags", "announcement"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin"));
        assertThat(newsPostRepository.findById(created.getId()).orElseThrow().getTitle())
            .isEqualTo("Updated Admin News");

        mockMvc.perform(post("/admin/news/" + created.getId() + "/delete").session(session))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/admin"));
        assertThat(newsPostRepository.findById(created.getId())).isEmpty();
    }

    private MockHttpSession sessionFor(User user) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(SessionKeys.USER_ID, user.getId());
        session.setAttribute(SessionKeys.USERNAME, user.getUsername());
        session.setAttribute(SessionKeys.ROLE, user.getRole().name());
        return session;
    }
}
