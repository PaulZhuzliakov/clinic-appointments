package appointments;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private long doctorId;
    private long serviceId;
    private LocalDate date;
    private LocalTime time;
    private String patientName;
    private String patientPhone;
    private String status;

    public Appointment() {
    }

    public Appointment(BookRequest request) {
        this.doctorId = request.doctorId();
        this.serviceId = request.serviceId();
        this.date = request.date();
        this.time = request.time();
        this.patientName = request.patientName();
        this.patientPhone = request.patientPhone();
        this.status = "NEW";
    }

    public long getId() {
        return id;
    }

    public long getDoctorId() {
        return doctorId;
    }

    public long getServiceId() {
        return serviceId;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getTime() {
        return time;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getPatientPhone() {
        return patientPhone;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
