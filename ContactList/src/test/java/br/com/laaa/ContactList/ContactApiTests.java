package br.com.laaa.ContactList;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ContactApiTests {
    @Autowired MockMvc api;
    @Autowired ObjectMapper json;

    @Test
    void createsAndReplacesNestedContactsAndUpdatesPersonDetails() throws Exception {
        ObjectNode person = json.createObjectNode().put("name", "Test Person")
                .put("email", "test@example.com").put("phone", "11999999999")
                .put("active", true).put("contactType", 1);
        person.putArray("contacts").addObject().put("contact", "first").put("contactType", 1);

        String created = api.perform(post("/api/people").contentType(MediaType.APPLICATION_JSON).content(person.toString()))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.contacts[0].contact").value("first"))
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(created).get("id").asLong();

        person.put("email", "updated@example.com").put("active", false);
        person.putArray("contacts").addObject().put("contact", "replacement").put("contactType", 2);
        api.perform(put("/api/people/{id}", id).contentType(MediaType.APPLICATION_JSON).content(person.toString()))
                .andExpect(status().isOk());
        api.perform(get("/api/people/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("updated@example.com"))
                .andExpect(jsonPath("$.active").value(false))
                .andExpect(jsonPath("$.contacts.length()").value(1))
                .andExpect(jsonPath("$.contacts[0].contact").value("replacement"))
                .andExpect(jsonPath("$.contacts[0].personId").value((int) id));
    }

    @Test
    void returnsClientErrorsForInvalidInputAndMissingPeople() throws Exception {
        api.perform(post("/api/people").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        api.perform(post("/api/people").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400));
        api.perform(get("/api/people/not-a-number")).andExpect(status().isBadRequest());
        api.perform(get("/api/people/{id}", Long.MAX_VALUE)).andExpect(status().isNotFound());
        api.perform(post("/api/contacts").contentType(MediaType.APPLICATION_JSON)
                .content(json.createObjectNode().put("personId", Long.MAX_VALUE).put("contact", "test")
                        .put("contactType", 1).toString()))
                .andExpect(status().isNotFound());
    }
}
