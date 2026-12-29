package directory;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DirectoryService {

    private final ReferenceCache<Long, Doctor> doctors;
    private final ReferenceCache<Long, MedicalService> services;

    public DirectoryService(DoctorRepository doctorRepository, MedicalServiceRepository serviceRepository) {
        doctors = new ReferenceCache<>(Doctor::getId, doctorRepository::findAll);
        services = new ReferenceCache<>(MedicalService::getId, serviceRepository::findAll);
    }

    public Doctor doctor(long id) {
        Doctor doctor = doctors.get(id);
        if (doctor == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "doctor " + id + " not found");
        }
        return doctor;
    }

    public MedicalService service(long id) {
        MedicalService service = services.get(id);
        if (service == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "service " + id + " not found");
        }
        return service;
    }
}
