package com.tylerandrews.lcg.config;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.tylerandrews.lcg.model.Game;
import com.tylerandrews.lcg.model.Genre;
import com.tylerandrews.lcg.model.JobPosting;
import com.tylerandrews.lcg.model.NewsPost;
import com.tylerandrews.lcg.model.Platform;
import com.tylerandrews.lcg.model.TeamMember;
import com.tylerandrews.lcg.repository.GameRepository;
import com.tylerandrews.lcg.repository.GenreRepository;
import com.tylerandrews.lcg.repository.JobPostingRepository;
import com.tylerandrews.lcg.repository.NewsPostRepository;
import com.tylerandrews.lcg.repository.PlatformRepository;
import com.tylerandrews.lcg.repository.TeamMemberRepository;
import com.tylerandrews.lcg.service.UserService;

// Seeds starter data through JPA repositories after the full application
// context (and schema) exists. Safe to run repeatedly: every insert checks
// for an existing row first.
//
// Game titles are placeholders: the proposal describes the studio's games
// generically as "Coming Soon" with no names/lore committed yet.
//
// An admin account is created only when lcg.admin.password is set:
//  - dev profile (./start.sh): application-dev.properties sets a throwaway password
//  - production: set LCG_ADMIN_PASSWORD in /etc/lcg/app.env on the server
// LAYER: back end | config | Seeds starter records and an optional admin account.
/**
 * Configures or initializes DataSeeder as part of the application context.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final String PLACEHOLDER_DESCRIPTION =
        "Details to be revealed as development progresses.";

    private final GenreRepository genreRepository;
    private final PlatformRepository platformRepository;
    private final GameRepository gameRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final NewsPostRepository newsPostRepository;
    private final JobPostingRepository jobPostingRepository;
    private final UserService userService;
    private final String adminUsername;
    private final String adminPassword;

    public DataSeeder(GenreRepository genreRepository,
                      PlatformRepository platformRepository,
                      GameRepository gameRepository,
                      TeamMemberRepository teamMemberRepository,
                      NewsPostRepository newsPostRepository,
                      JobPostingRepository jobPostingRepository,
                      UserService userService,
                      @Value("${lcg.admin.username:admin}") String adminUsername,
                      @Value("${lcg.admin.password:}") String adminPassword) {
        this.genreRepository = genreRepository;
        this.platformRepository = platformRepository;
        this.gameRepository = gameRepository;
        this.teamMemberRepository = teamMemberRepository;
        this.newsPostRepository = newsPostRepository;
        this.jobPostingRepository = jobPostingRepository;
        this.userService = userService;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        // Lookup values first, so they exist even if no game uses them yet.
        for (String name : List.of("Action", "Adventure", "Puzzle", "Platformer")) {
            genre(name);
        }
        for (String name : List.of("PC", "PlayStation", "Xbox", "Switch")) {
            platform(name);
        }

        seedGame(
            "Wired", 
            "wired", 
            "2D Pixel Art, Metroidvania, Platformer, Side Scrolling Exploration, Shooter",
            Game.ReleaseStatus.IN_DEV, 
            "E10+",
            List.of("Action", "Adventure", "Platformer", "Puzzle"), 
            List.of("PC"), 
            null, 
            "Explore a 2D pixel art Metroidvania space station as Rivet," +
            " a space engineer with a trusty blaster and wrench. Discover why" +
            " the station has become decrepit, who the dangerous aliens are," +
            " the mystery of the Wires, and how these colored cables can perform fantastic," +
            " logic-defying feats when plugged into all sorts of weapons, tools, and technology." +
            " Will Rivet survive the Socket Space Station, or be consumed by The Infestation?!", 
            "/images/Wired_Box_Art.jpg"
        );

        seedGame(
            "Tales on the Wind", 
            "tales-on-the-wind", 
            "Top-down Isometric, Turn-based Tactical Combat, RPG, Point-and-Click, Post Apocalyptic, Western, Steam Punk, Adventure",
            Game.ReleaseStatus.IN_DEV, 
            "T",
            List.of("Action", "Adventure"), 
            List.of("PC", "Switch"), 
            null, 
            "Discover the lands of Windfell in this top-down isometric," +
            " exploration, shooter. Set in the post apocalyptic desert wastelands" +
            " of the Midwest. Survive the wastes, bandits, monsters, and cults." +
            " Create your own path and become a wandering law-man, a brutal bandit" +
            " king, or even a strategic cult leader. What tales are to be told on the winds in Windfell?!", 
            "/images/Tales_On_The_Wind_Box_Art.jpg"
        );

        seedGame(
            "Magus: The Summoner Wars", 
            "magus-the-summoner-wars", 
            "Third-person RPG, magic, Real Time Combat, 3D Exploration, Action, Adventure",
            Game.ReleaseStatus.IN_DEV, 
            "M",
            List.of("Action", "Adventure"), 
            List.of("PlayStation", "Xbox"), 
            null, 
            "In the world of Etha, some people are born with powerful magic that " +
            "allows them to summon forth the powers of nature, the elements, " +
            "magical creatures, light and shadow. But now, the lands of Etha are in " +
            "danger as a cult of mages turned warlocks are trying to plunge Etha into " +
            "chaos and darkness! Rise up! And become the greatest Magus and fight " +
            "back against the evil forces of Marloch and his minions!",
            "/images/Magus_The_Summoner_Wars_Box_Art.jpg"
        );

        seedGame(
            "Query", 
            "query", 
            "Single Player, RPG, Mystery, Puzzle, Exploration, Story Rich, Kids on Bikes, Retro",
            Game.ReleaseStatus.ANNOUNCED, 
            "T",
            List.of("Action", "Adventure", "Puzzle"), 
            List.of("PC", "Switch"), 
            null, 
            "Strange things are happening in Query, Oregon. Disappearances, false " +
            "memories, shady people, and more to be discovered. Jeanne, a girl " +
            "somehow granted multiversal powers, and her friends must solve the " +
            "mysteries of the town.",
            "/images/Query.png"
        );

        if (teamMemberRepository.count() == 0) {
            // Seed the leadership and development team only when the table is empty.
            TeamMember t1 = new TeamMember();
            t1.setName("Alex Rivera");
            t1.setRoleTitle("Founder & Creative Director");
            t1.setBio("Started Loose Cannon Games to make original, all-ages worlds.");
            t1.setSortOrder(1);

            TeamMember t2 = new TeamMember();
            t2.setName("Sam Park");
            t2.setRoleTitle("Lead Engineer");
            t2.setBio("Builds the systems that hold everything together.");
            t2.setSortOrder(2);

            TeamMember t3 = new TeamMember();
            t3.setName("Mia Chen");
            t3.setRoleTitle("Art Director");
            t3.setBio("Shapes the studio's visual identity and leads environment and character art.");
            t3.setSortOrder(3);

            TeamMember t4 = new TeamMember();
            t4.setName("Jordan Kim");
            t4.setRoleTitle("Narrative Designer");
            t4.setBio("Creates characters, quests, and worlds that give every game a memorable story.");
            t4.setSortOrder(4);

            TeamMember t5 = new TeamMember();
            t5.setName("Taylor Brooks");
            t5.setRoleTitle("Community Manager");
            t5.setBio("Connects players with the studio and keeps the community informed and involved.");
            t5.setSortOrder(5);

            teamMemberRepository.saveAll(List.of(t1, t2, t3, t4, t5));
        }

        if (newsPostRepository.count() == 0) {
            NewsPost devlog = new NewsPost();
            devlog.setTitle("Production update: prototype playtest week");
            devlog.setSlug("production-update-prototype-playtest-week");
            devlog.setBody("Our team wrapped a full prototype playtest and captured notes on pacing, combat clarity, and onboarding. We’re tuning the early loop before we lock the next milestone.");
            devlog.setTags("devlog,production,prototype");
            devlog.setImage("/images/community-orbit.svg");
            newsPostRepository.save(devlog);

            NewsPost announcement = new NewsPost();
            announcement.setTitle("Studio roadmap: worldbuilding and art direction");
            announcement.setSlug("studio-roadmap-worldbuilding-and-art-direction");
            announcement.setBody("We’re expanding the world bible, refining our visual direction, and preparing a larger set of playable screens for the next build.");
            announcement.setTags("announcement,art,design");
            announcement.setImage("/images/community-orbit.svg");
            newsPostRepository.save(announcement);
        }
        replaceLegacyNewsArt("production-update-prototype-playtest-week", "/images/devlog-placeholder.jpg");
        replaceLegacyNewsArt("studio-roadmap-worldbuilding-and-art-direction", "/images/announcement-placeholder.jpg");

        if (jobPostingRepository.count() == 0) {
            JobPosting job = new JobPosting();
            job.setTitle("Gameplay Engineer");
            job.setDepartment("Engineering");
            job.setLocation("Remote");
            job.setDescription("Build and ship gameplay systems.");
            job.setRequirements("2+ years of game development experience.");
            job.setOpen(true);
            jobPostingRepository.save(job);

            JobPosting narrative = new JobPosting();
            narrative.setTitle("Narrative Designer");
            narrative.setDepartment("Design");
            narrative.setLocation("Austin, TX");
            narrative.setDescription("Design quests, characters, and world events for an all-ages adventure.");
            narrative.setRequirements("Strong writing samples and a love of player-driven storytelling.");
            narrative.setOpen(true);
            jobPostingRepository.save(narrative);
        }

        if (!adminPassword.isBlank() && !userService.usernameTaken(adminUsername, null)) {
            userService.createAdmin(adminUsername, adminUsername + "@loosecannongames.example", adminPassword);
        }
    }

    private Genre genre(String name) {
        return genreRepository.findByName(name)
            .orElseGet(() -> genreRepository.save(new Genre(name)));
    }

    private Platform platform(String name) {
        return platformRepository.findByName(name)
            .orElseGet(() -> platformRepository.save(new Platform(name)));
    }

    private void seedGame(
        String title, 
        String slug, 
        String tagline,
        Game.ReleaseStatus status, 
        String esrbRating,
        List<String> genreNames, 
        List<String> platformNames,
        LocalDate releaseDate, 
        String description,
        String imageURL
    ) {
        // Look the game up instead of just skipping it
        Optional<Game> existing = gameRepository.findBySlug(slug);
        if (existing.isPresent()) {
            Game g = existing.get();
            String current = g.getCoverImage();
            // Replace only blank or placeholder art, so images set later through the admin page survive
            if (current == null || current.isBlank() || current.endsWith("game-world.svg")) {
                g.setCoverImage(imageURL);
                gameRepository.save(g);
            }
            return;
        }
        Game game = new Game();
        game.setTitle(title);
        game.setSlug(slug);
        game.setTagline(tagline);
        game.setDescription(description);
        game.setReleaseStatus(status);
        game.setEsrbRating(esrbRating);
        if (releaseDate != null) {
            game.setReleaseDate(releaseDate);
        }
        game.setCoverImage(imageURL);
        for (String name : genreNames) {
            game.getGenres().add(genre(name));
        }
        for (String name : platformNames) {
            game.getPlatforms().add(platform(name));
        }
        gameRepository.save(game);
    }

    private void replaceLegacyNewsArt(String slug, String legacyImage) {
        newsPostRepository.findBySlug(slug)
            .filter(post -> legacyImage.equals(post.getImage()))
            .ifPresent(post -> {
                post.setImage("/images/community-orbit.svg");
                newsPostRepository.save(post);
            });
    }
}