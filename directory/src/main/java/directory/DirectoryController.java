package directory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Справочники", description = "врачи и услуги клиники")
@RestController
public class DirectoryController {

    private final DirectoryService service;

    public DirectoryController(DirectoryService service) {
        this.service = service;
    }

    @Operation(summary = "врач по id")
    @GetMapping("/doctors/{id}")
    public Doctor doctor(@PathVariable long id) {
        return service.doctor(id);
    }

    @Operation(summary = "услуга по id")
    @GetMapping("/services/{id}")
    public MedicalService service(@PathVariable long id) {
        return service.service(id);
    }
}
