package br.com.laaa.ContactList.service;

import org.springframework.stereotype.Service;
import org.springframework.data.domain.Sort;

import br.com.laaa.ContactList.DTO.PersonDTO;
import br.com.laaa.ContactList.Mapper.PersonMapper;
import br.com.laaa.ContactList.model.Contact;
import br.com.laaa.ContactList.model.Person;
import br.com.laaa.ContactList.repository.PersonRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service responsible for managing people.
 * Allows creating, listing, retrieving, updating, and deleting person records.
 */
@Service
public class PersonService {
    private final PersonRepository personRepository;
    private final PersonMapper personMapper;

    public PersonService(PersonRepository personRepository, PersonMapper personMapper) {
        this.personRepository = personRepository;
        this.personMapper = personMapper;
    }

    public PersonDTO getPersonById(Long id) {
        return personRepository.findById(id)
                .map(personMapper::toDTO)
                .orElseThrow(() -> new EntityNotFoundException("Person not found"));
    }

    public List<PersonDTO> getAllPersons() {
        return personRepository.findAll(Sort.by("name", "id")).stream()
                .map(personMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public PersonDTO createPerson(PersonDTO personDTO) {
        validatePerson(personDTO);

        Person person = personMapper.toEntity(personDTO);

        if (personDTO.contacts() != null) {
            personDTO.contacts().forEach(contactDTO -> {
                Contact contact = new Contact();
                contact.setContact(contactDTO.contact());
                contact.setContactType(contactDTO.contactType());
                contact.setPerson(person);
                person.getContacts().add(contact);
            });
        }

        return personMapper.toDTO(personRepository.save(person));
    }


    @Transactional
    public PersonDTO updatePerson(Long id, PersonDTO personDTO) {
        validatePerson(personDTO);
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Person not found"));
        
        person.setName(personDTO.name());
        person.setEmail(personDTO.email());
        person.setPhone(personDTO.phone());
        person.setActive(personDTO.active());
        person.setContactType(personDTO.contactType());
        person.setAddress(personDTO.address());
        person.setZipCode(personDTO.zipCode());
        person.setCity(personDTO.city());
        person.setState(personDTO.state());

        if (personDTO.contacts() != null) {
           
            person.getContacts().clear();
            
            personDTO.contacts().forEach(contactDTO -> {
                Contact contact = new Contact();
                contact.setContact(contactDTO.contact());
                contact.setContactType(contactDTO.contactType());
                contact.setPerson(person); 
                person.getContacts().add(contact);
            });
        }
        
        return personMapper.toDTO(personRepository.save(person));
    }

    private static void validatePerson(PersonDTO person) {
        if (blank(person.name()) || blank(person.email()) || blank(person.phone())) {
            throw new IllegalArgumentException("Name, email and phone are required");
        }
        if (person.contacts() != null && person.contacts().stream()
                .anyMatch(contact -> contact == null || blank(contact.contact()) || contact.contactType() == null)) {
            throw new IllegalArgumentException("Each contact requires a value and type");
        }
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }

    public void deletePerson(Long id) {
        if (!personRepository.existsById(id)) throw new EntityNotFoundException("Person not found");
        personRepository.deleteById(id);
    }
}