package sadnex.is.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import sadnex.is.dto.request.ImportFileRequest;
import sadnex.is.dto.request.ImportLabWorkRequest;
import sadnex.is.dto.request.ImportPersonRequest;
import sadnex.is.dto.response.FieldErrorResponse;
import sadnex.is.entity.Coordinates;
import sadnex.is.entity.Discipline;
import sadnex.is.entity.LabWork;
import sadnex.is.entity.Location;
import sadnex.is.entity.Person;
import sadnex.is.entity.User;
import sadnex.is.event.ChangeAction;
import sadnex.is.event.ChangeEvent;
import sadnex.is.event.EntityType;
import sadnex.is.exception.UnauthorizedException;
import sadnex.is.mapper.CoordinatesMapper;
import sadnex.is.mapper.DisciplineMapper;
import sadnex.is.mapper.LabWorkMapper;
import sadnex.is.mapper.LocationMapper;
import sadnex.is.mapper.PersonMapper;
import sadnex.is.repository.CoordinatesRepository;
import sadnex.is.repository.DisciplineRepository;
import sadnex.is.repository.LabWorkRepository;
import sadnex.is.repository.LocationRepository;
import sadnex.is.repository.PersonRepository;
import sadnex.is.repository.UserRepository;
import sadnex.is.util.ImportFileReader;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class LabWorkImporter {
    private final LocationRepository locations;
    private final PersonRepository persons;
    private final CoordinatesRepository coordinates;
    private final DisciplineRepository disciplines;
    private final LabWorkRepository labWorks;
    private final LocationMapper locationMapper;
    private final PersonMapper personMapper;
    private final CoordinatesMapper coordinatesMapper;
    private final DisciplineMapper disciplineMapper;
    private final LabWorkMapper labWorkMapper;
    private final UserRepository users;

    public record Imported(int labWorkCount, List<ChangeEvent> events) {
    }

    private static final class Created {
        final List<Location> locations = new ArrayList<>();
        final List<Person> persons = new ArrayList<>();
        final List<Coordinates> coordinates = new ArrayList<>();
        final List<Discipline> disciplines = new ArrayList<>();
        final List<LabWork> labWorks = new ArrayList<>();
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Imported importAll(ImportFileRequest file, long ownerId) {
        User owner = users.findById(ownerId).orElseThrow(UnauthorizedException::new);
        checkUniqueness(file.labWorks());

        Created created = new Created();
        for (ImportLabWorkRequest record : file.labWorks()) {
            create(record, owner, created);
        }
        labWorks.flush();

        List<ChangeEvent> events = new ArrayList<>();
        created.locations.forEach(location -> events.add(new ChangeEvent(
                EntityType.LOCATION, ChangeAction.CREATED, location.getId(), locationMapper.toResponse(location))));
        created.persons.forEach(person -> events.add(new ChangeEvent(
                EntityType.PERSON, ChangeAction.CREATED, person.getId(), personMapper.toResponse(person))));
        created.coordinates.forEach(place -> events.add(new ChangeEvent(
                EntityType.COORDINATES, ChangeAction.CREATED, place.getId(), coordinatesMapper.toResponse(place))));
        created.disciplines.forEach(discipline -> events.add(new ChangeEvent(
                EntityType.DISCIPLINE, ChangeAction.CREATED, discipline.getId(),
                disciplineMapper.toResponse(discipline))));
        created.labWorks.forEach(labWork -> events.add(new ChangeEvent(
                EntityType.LABWORK, ChangeAction.CREATED, labWork.getId(), labWorkMapper.toResponse(labWork))));
        return new Imported(created.labWorks.size(), events);
    }

    private void checkUniqueness(List<ImportLabWorkRequest> records) {
        List<FieldErrorResponse> errors = new ArrayList<>();
        Map<String, Integer> passportIDs = new HashMap<>();
        Map<String, Integer> disciplineNames = new HashMap<>();
        for (int i = 0; i < records.size(); i++) {
            ImportLabWorkRequest record = records.get(i);
            String passportID = record.author().passportID();
            if (passportID != null) {
                Integer first = passportIDs.putIfAbsent(passportID, i);
                if (first != null) {
                    errors.add(new FieldErrorResponse(path(i, "author.passportID"),
                            "Repeats the passport ID of labWorks[" + first + "].author"));
                }
            }
            if (record.discipline() != null) {
                Integer first = disciplineNames.putIfAbsent(record.discipline().name(), i);
                if (first != null) {
                    errors.add(new FieldErrorResponse(path(i, "discipline.name"),
                            "Repeats the discipline name of labWorks[" + first + "]: every record creates"
                                    + " a new discipline, and discipline names are unique"));
                }
            }
        }

        Set<String> takenPassportIDs = passportIDs.isEmpty() ? Set.of()
                : new HashSet<>(persons.findPassportIDsIn(passportIDs.keySet()));
        Set<String> takenNames = disciplineNames.isEmpty() ? Set.of()
                : new HashSet<>(disciplines.findNamesIn(disciplineNames.keySet()));
        for (int i = 0; i < records.size(); i++) {
            ImportLabWorkRequest record = records.get(i);
            String passportID = record.author().passportID();
            if (passportID != null && takenPassportIDs.contains(passportID)) {
                errors.add(new FieldErrorResponse(path(i, "author.passportID"),
                        PersonService.PASSPORT_ID_TAKEN));
            }
            if (record.discipline() != null && takenNames.contains(record.discipline().name())) {
                errors.add(new FieldErrorResponse(path(i, "discipline.name"),
                        DisciplineService.NAME_TAKEN));
            }
        }
        if (!errors.isEmpty()) {
            errors.sort(ImportFileReader.BY_RECORD);
            throw ImportFileReader.invalid(errors);
        }
    }

    private void create(ImportLabWorkRequest record, User owner, Created created) {
        ImportPersonRequest authorRecord = record.author();
        Location location = null;
        if (authorRecord.location() != null) {
            location = new Location();
            location.setOwner(owner);
            locationMapper.apply(authorRecord.location(), location);
            created.locations.add(locations.save(location));
        }

        Person author = new Person();
        author.setOwner(owner);
        personMapper.apply(authorRecord, location, author);
        created.persons.add(persons.save(author));

        Coordinates place = new Coordinates();
        place.setOwner(owner);
        coordinatesMapper.apply(record.coordinates(), place);
        created.coordinates.add(coordinates.save(place));

        Discipline discipline = null;
        if (record.discipline() != null) {
            discipline = new Discipline();
            discipline.setOwner(owner);
            disciplineMapper.apply(record.discipline(), discipline);
            created.disciplines.add(disciplines.save(discipline));
        }

        LabWork labWork = new LabWork();
        labWork.setOwner(owner);
        labWorkMapper.apply(record, place, discipline, author, labWork);
        created.labWorks.add(labWorks.save(labWork));
    }

    private static String path(int index, String field) {
        return "labWorks[" + index + "]." + field;
    }
}
