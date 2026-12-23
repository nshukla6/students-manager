package com.vinsguru;

import static org.assertj.core.api.Assertions.assertThat;

import com.vinsguru.dto.StudentRequest;
import com.vinsguru.dto.StudentResponse;
import com.vinsguru.repository.StudentRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class StudentApiIntegrationTest {

    @LocalServerPort
    int port;

    @Autowired
    StudentRepository repository;

    RestClient client;

    @BeforeEach
    void setUp() {
        // server runs in another thread, so test-managed rollback is not possible; clean explicitly
        repository.deleteAll();
        client = RestClient.builder().baseUrl("http://localhost:" + port).build();
    }

    private ResponseEntity<StudentResponse> create(StudentRequest r) {
        return client.post().uri("/api/students").body(r).retrieve().toEntity(StudentResponse.class);
    }

    @Test
    @DisplayName("Should create a student and return 201")
    void shouldCreateStudent() {
        ResponseEntity<StudentResponse> res = create(new StudentRequest("Alice", 12, "7A"));

        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(res.getBody()).isNotNull();
        assertThat(res.getBody().id()).isNotNull();
        assertThat(res.getBody().studentClass()).isEqualTo("7A");
    }

    @Test
    @DisplayName("Should return all students")
    void shouldReturnAllStudents() {
        create(new StudentRequest("Alice", 12, "7A"));
        create(new StudentRequest("Bob", 13, "8B"));

        List<StudentResponse> list = client.get().uri("/api/students").retrieve()
                .body(new ParameterizedTypeReference<>() {});

        assertThat(list).extracting(StudentResponse::name).containsExactlyInAnyOrder("Alice", "Bob");
    }

    @Test
    @DisplayName("Should update an existing student")
    void shouldUpdateStudent() {
        Long id = create(new StudentRequest("Alice", 12, "7A")).getBody().id();

        StudentResponse updated = client.put().uri("/api/students/{id}", id)
                .body(new StudentRequest("Alicia", 13, "8A")).retrieve().body(StudentResponse.class);

        assertThat(updated).isEqualTo(new StudentResponse(id, "Alicia", 13, "8A"));
    }

    @Test
    @DisplayName("Should delete a student and return 204")
    void shouldDeleteStudent() {
        Long id = create(new StudentRequest("Alice", 12, "7A")).getBody().id();

        ResponseEntity<Void> res = client.delete().uri("/api/students/{id}", id).retrieve().toBodilessEntity();

        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(repository.count()).isZero();
    }

    @Test
    @DisplayName("Should return 404 ProblemDetail when student does not exist")
    void shouldReturn404WhenNotFound() {
        ProblemDetail pd = client.get().uri("/api/students/9999")
                .exchange((req, res) -> {
                    assertThat(res.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                    return res.bodyTo(ProblemDetail.class);
                });

        assertThat(pd).isNotNull();
        assertThat(pd.getStatus()).isEqualTo(404);
    }

    @Test
    @DisplayName("Should return 400 ProblemDetail when request is invalid")
    void shouldReturn400WhenInvalid() {
        ProblemDetail pd = client.post().uri("/api/students").body(new StudentRequest(" ", 0, ""))
                .exchange((req, res) -> {
                    assertThat(res.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                    return res.bodyTo(ProblemDetail.class);
                });

        assertThat(pd).isNotNull();
        assertThat(pd.getStatus()).isEqualTo(400);
        assertThat(pd.getProperties()).containsKey("errors");
    }
}
