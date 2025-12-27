package com.clinic.config;

import com.clinic.entity.Appointment;
import com.clinic.entity.Doctor;
import com.clinic.entity.DoctorSchedule;
import com.clinic.entity.Patient;
import com.clinic.enums.AppointmentStatus;
import com.clinic.enums.BloodType;
import com.clinic.enums.Gender;
import com.clinic.enums.Specialization;
import com.clinic.repository.AppointmentRepository;
import com.clinic.repository.DoctorRepository;
import com.clinic.repository.DoctorScheduleRepository;
import com.clinic.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DoctorScheduleRepository doctorScheduleRepository;
    private final AppointmentRepository appointmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (patientRepository.count() > 0 || doctorRepository.count() > 0) {
            return;
        }

        System.out.println("Seeding data...");

        // 1. Seed Patients
        List<Patient> patients = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Patient p = new Patient();
            p.setEmail("patient" + i + "@gmail.com");
            p.setPassword(passwordEncoder.encode("123456"));
            p.setFullName("Patient " + i);
            p.setPhoneNumber("090000000" + i);
            p.setGender(i % 2 == 0 ? Gender.FEMALE : Gender.MALE);
            p.setBloodType(BloodType.values()[i % 4]);
            p.setDateOfBirth(LocalDate.of(1990 + i, 1, 1));
            p.setAddress("Street " + i);
            patients.add(patientRepository.save(p));
        }

        // 2. Seed Doctors
        List<Doctor> doctors = new ArrayList<>();
        Specialization[] specs = Specialization.values();
        for (int i = 1; i <= 8; i++) {
            Doctor d = new Doctor();
            d.setEmail("doctor" + i + "@clinic.com");
            d.setPassword(passwordEncoder.encode("123456"));
            d.setFullName("Dr. Doctor " + i);
            d.setSpecialization(specs[i % specs.length]);
            d.setConsultationFee(new BigDecimal("500000"));
            d.setExperience(i * 2);
            d.setPhoneNumber("091000000" + i);
            doctors.add(doctorRepository.save(d));

            // Seed Schedule for each doctor
            DoctorSchedule s = new DoctorSchedule();
            s.setDoctor(d);
            s.setDayOfWeek(1); // Monday
            s.setStartTime("08:00");
            s.setEndTime("17:00");
            s.setIsAvailable(true);
            doctorScheduleRepository.save(s);

            // Add another day
            DoctorSchedule s2 = new DoctorSchedule();
            s2.setDoctor(d);
            s2.setDayOfWeek(2); // Tuesday
            s2.setStartTime("08:00");
            s2.setEndTime("17:00");
            s2.setIsAvailable(true);
            doctorScheduleRepository.save(s2);
        }

        // 3. Seed Appointments
        // 12 appointments
        LocalDate today = LocalDate.now();
        for (int i = 0; i < 12; i++) {
            Appointment a = new Appointment();
            a.setPatient(patients.get(i % patients.size()));
            a.setDoctor(doctors.get(i % doctors.size()));
            a.setAppointmentDate(today.plusDays(1 + i)); // Future dates
            a.setAppointmentTime(String.format("%02d:00", 9 + (i % 8))); // 09:00 to 16:00
            a.setReason("Regular checkup " + i);

            if (i < 3)
                a.setStatus(AppointmentStatus.completed);
            else if (i < 5)
                a.setStatus(AppointmentStatus.cancelled);
            else
                a.setStatus(AppointmentStatus.scheduled);

            appointmentRepository.save(a);
        }

        System.out.println("Data seeding completed.");
    }
}
