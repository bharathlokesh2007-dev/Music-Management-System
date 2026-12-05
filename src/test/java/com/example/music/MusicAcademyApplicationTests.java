package com.example.music;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.example.music.Repository.MusicCourseRepository;

@SpringBootTest
class MusicAcademyApplicationTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private MusicCourseRepository repository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        repository.deleteAll();
    }

    @Test
    void contextLoads() {
    }

    @Test
    void fullMusicCourseCrudWorkflow() throws Exception {
        String createPayload = """
                {
                  "courseName": "Classical Guitar Mastery",
                  "instrumentName": "Guitar",
                  "instructorName": "Ravi Verma",
                  "skillLevel": "Beginner",
                  "durationMonths": 6,
                  "courseFee": 12000.0,
                  "courseMode": "Online"
                }
                """;

        // POST /api/music-courses
        MvcResult createdResult = mockMvc.perform(post("/api/music-courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.courseId").isNumber())
                .andExpect(jsonPath("$.courseName", is("Classical Guitar Mastery")))
                .andExpect(jsonPath("$.instrumentName", is("Guitar")))
                .andExpect(jsonPath("$.instructorName", is("Ravi Verma")))
                .andExpect(jsonPath("$.skillLevel", is("Beginner")))
                .andExpect(jsonPath("$.durationMonths", is(6)))
                .andExpect(jsonPath("$.courseFee", is(12000.0)))
                .andExpect(jsonPath("$.courseMode", is("Online")))
                .andReturn();

        String body = createdResult.getResponse().getContentAsString();
        String idStr = body.replaceAll(".*\"courseId\":(\\d+).*", "$1");

        // GET /api/music-courses
        mockMvc.perform(get("/api/music-courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].courseName", is("Classical Guitar Mastery")));

        // GET /api/music-courses/{id}
        mockMvc.perform(get("/api/music-courses/" + idStr))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.instrumentName", is("Guitar")));

        // GET /api/music-courses/instrument/{instrumentName} & /level/{skillLevel}
        mockMvc.perform(get("/api/music-courses/instrument/guit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/music-courses/level/beginner"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // PUT /api/music-courses/{id}
        String updatePayload = """
                {
                  "courseName": "Acoustic & Classical Guitar",
                  "instrumentName": "Guitar",
                  "instructorName": "Ravi Verma",
                  "skillLevel": "Intermediate",
                  "durationMonths": 9,
                  "courseFee": 15500.0,
                  "courseMode": "Hybrid"
                }
                """;

        mockMvc.perform(put("/api/music-courses/" + idStr)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseName", is("Acoustic & Classical Guitar")))
                .andExpect(jsonPath("$.skillLevel", is("Intermediate")))
                .andExpect(jsonPath("$.durationMonths", is(9)))
                .andExpect(jsonPath("$.courseFee", is(15500.0)))
                .andExpect(jsonPath("$.courseMode", is("Hybrid")));

        // DELETE /api/music-courses/{id}
        mockMvc.perform(delete("/api/music-courses/" + idStr))
                .andExpect(status().isOk());

        // GET missing -> 404
        mockMvc.perform(get("/api/music-courses/" + idStr))
                .andExpect(status().isNotFound());
    }

    @Test
    void validationRejectsBlankCourseName() throws Exception {
        String invalidPayload = """
                {
                  "courseName": "",
                  "instrumentName": "Piano",
                  "instructorName": "Meera Nair",
                  "skillLevel": "Beginner",
                  "durationMonths": 4,
                  "courseFee": 9000.0,
                  "courseMode": "Offline"
                }
                """;

        mockMvc.perform(post("/api/music-courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest());
    }
}
