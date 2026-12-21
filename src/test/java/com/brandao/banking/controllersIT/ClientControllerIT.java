package com.brandao.banking.controllersIT;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.brandao.banking.dtos.ClientRequestDto;
import com.brandao.banking.factory.Factory;
import com.brandao.banking.repositories.ClientRepository;

import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
public class ClientControllerIT {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @Autowired
        private ClientRepository clientRepository;

        @AfterEach
        void tearDown() {
                clientRepository.deleteAll();
        }

        @Test
        void insertNewClientShouldInsertClientWhenValidData() throws Exception {

                ClientRequestDto request = Factory.requestDto();
                String jsonBody = objectMapper.writeValueAsString(request);

                mockMvc.perform(post("/api/v1/clients")
                                .content(jsonBody)
                                .contentType(MediaType.APPLICATION_JSON)
                                .accept(MediaType.APPLICATION_JSON))

                                .andExpect(status().isCreated())
                                .andExpect(header().string("Location", containsString("/api/v1/clients/")))
                                .andExpect(jsonPath("$.id").exists())
                                .andExpect(jsonPath("$.name").value(request.name()))
                                .andExpect(jsonPath("$.document").value(request.document()))
                                .andExpect(jsonPath("$.email").value(request.email()))
                                .andExpect(jsonPath("$.phone").value(request.phone()));
        }

        @Test
        void insertNewClientShouldReturnIsConflictWhenEmailAlreadyExists() throws Exception {

                ClientRequestDto request = Factory.requestDto();
                String jsonBody = objectMapper.writeValueAsString(request);

                mockMvc.perform(post("/api/v1/clients")
                                .content(jsonBody)
                                .contentType(MediaType.APPLICATION_JSON)
                                .accept(MediaType.APPLICATION_JSON))

                                .andExpect(status().isCreated());

                ClientRequestDto secondRequest = new ClientRequestDto("Nivaldo", "39053344705", "albertina@email.com",
                                "+5514998136822");

                jsonBody = objectMapper.writeValueAsString(secondRequest);

                mockMvc.perform(post("/api/v1/clients")
                                .content(jsonBody)
                                .contentType(MediaType.APPLICATION_JSON)
                                .accept(MediaType.APPLICATION_JSON))

                                .andExpect(status().isConflict())
                                .andExpect(jsonPath("$.error").exists());

        }

        @Test
        void insertNewClientShouldReturnIsConflictWhenCpfAlreadyExists() throws Exception {

                ClientRequestDto firstRequest = Factory.requestDto();
                String jsonBody = objectMapper.writeValueAsString(firstRequest);

                mockMvc.perform(post("/api/v1/clients")
                                .content(jsonBody)
                                .contentType(MediaType.APPLICATION_JSON)
                                .accept(MediaType.APPLICATION_JSON))
                                .andExpect(status().isCreated());

                String existantDocument = firstRequest.document();

                ClientRequestDto secondRequest = new ClientRequestDto("Nivaldo", existantDocument, "nivaldo@email.com",
                                "+5514998136822");

                jsonBody = objectMapper.writeValueAsString(secondRequest);

                mockMvc.perform(post("/api/v1/clients")
                                .content(jsonBody)
                                .contentType(MediaType.APPLICATION_JSON)
                                .accept(MediaType.APPLICATION_JSON))

                                .andExpect(status().isConflict())
                                .andExpect(jsonPath("$.error").exists());

        }

        @Test
        void insertNewClientShouldReturnIsBadRequestWhenInvalidInput() throws Exception {

                String blankName = ""; // BLANK VARIABLE TO SERVE AS INVALID OUTPUT

                ClientRequestDto secondRequest = new ClientRequestDto(blankName, "52998224725", "nivaldo@email.com",
                                "+5514998136822");

                String jsonBody = objectMapper.writeValueAsString(secondRequest);

                mockMvc.perform(post("/api/v1/clients")
                                .content(jsonBody)
                                .contentType(MediaType.APPLICATION_JSON)
                                .accept(MediaType.APPLICATION_JSON))

                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error").value("Validation failed"))
                                .andExpect(jsonPath("$.errors").isArray())
                                .andExpect(jsonPath("$.errors[0].fieldName").value("name"))
                                .andExpect(jsonPath("$.errors[0].message").exists());

        }

        @Test
        void findByIdShouldReturnClientWhenValidId() throws Exception {

                ClientRequestDto request = Factory.requestDto();
                String jsonBody = objectMapper.writeValueAsString(request);

                String responseBody = mockMvc.perform(post("/api/v1/clients")
                                .content(jsonBody)
                                .contentType(MediaType.APPLICATION_JSON)
                                .accept(MediaType.APPLICATION_JSON))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").exists())
                                .andReturn()
                                .getResponse()
                                .getContentAsString();

                var responseObjectId = objectMapper.readTree(responseBody).get("id").asLong();

                mockMvc.perform(get("/api/v1/clients/{id}", responseObjectId)// VALID ID
                                .accept(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").exists())
                                .andExpect(jsonPath("$.name").value(request.name()))
                                .andExpect(jsonPath("$.document").value(request.document()))
                                .andExpect(jsonPath("$.email").value(request.email()))
                                .andExpect(jsonPath("$.phone").value(request.phone()));
        }

        @Test
        void findByIdShouldReturnNotFoundWhenInvalidId() throws Exception {

                ClientRequestDto request = Factory.requestDto();
                String jsonBody = objectMapper.writeValueAsString(request);

                mockMvc.perform(post("/api/v1/clients")
                                .content(jsonBody)
                                .contentType(MediaType.APPLICATION_JSON)
                                .accept(MediaType.APPLICATION_JSON))
                                .andExpect(status().isCreated());

                mockMvc.perform(get("/api/v1/clients/{id}", 999L) // INVALID ID
                                .accept(MediaType.APPLICATION_JSON))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.error").exists());
        }

        @Test
        void insertNewClientShouldReturnBadRequestWhenJsonIsMalformed() throws Exception {

                String malformedJson = "{ \"name\": \"Albertina\", "; // broken JSON syntax

                mockMvc.perform(post("/api/v1/clients")
                                .content(malformedJson)
                                .contentType(MediaType.APPLICATION_JSON)
                                .accept(MediaType.APPLICATION_JSON))

                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error").value("Malformed JSON request or invalid field format"));
        }

        @Test
        void findByIdShouldReturnBadRequestWhenIdIsNotNumeric() throws Exception {

                mockMvc.perform(get("/api/v1/clients/{id}", "abc")
                                .accept(MediaType.APPLICATION_JSON))

                                .andExpect(status().isBadRequest())
                                .andExpect(jsonPath("$.error").exists());
        }

        @Test
        void insertNewClientShouldReturnConflictWhenEmailDiffersOnlyByCase() throws Exception {

                ClientRequestDto firstRequest = Factory.requestDto(); // albertina@email.com
                String firstJsonBody = objectMapper.writeValueAsString(firstRequest);

                mockMvc.perform(post("/api/v1/clients")
                                .content(firstJsonBody)
                                .contentType(MediaType.APPLICATION_JSON)
                                .accept(MediaType.APPLICATION_JSON))
                                .andExpect(status().isCreated());

                // Same email with mixed casing, different valid CPF
                ClientRequestDto secondRequest = new ClientRequestDto(
                                "Nivaldo",
                                "39053344705",
                                "Albertina@Email.com",
                                "+5514998136822");
                String secondJsonBody = objectMapper.writeValueAsString(secondRequest);

                mockMvc.perform(post("/api/v1/clients")
                                .content(secondJsonBody)
                                .contentType(MediaType.APPLICATION_JSON)
                                .accept(MediaType.APPLICATION_JSON))

                                .andExpect(status().isConflict())
                                .andExpect(jsonPath("$.error").exists());
        }

        @Test
        void insertNewClientShouldStripFormattingFromPhone() throws Exception {

                ClientRequestDto requestWithFormattedPhone = new ClientRequestDto(
                                "Albertina",
                                "52998224725",
                                "albertina@email.com",
                                "+55 (11) 99874-5522");
                String jsonBody = objectMapper.writeValueAsString(requestWithFormattedPhone);

                mockMvc.perform(post("/api/v1/clients")
                                .content(jsonBody)
                                .contentType(MediaType.APPLICATION_JSON)
                                .accept(MediaType.APPLICATION_JSON))

                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.phone").value("+5511998745522"));
        }

}
