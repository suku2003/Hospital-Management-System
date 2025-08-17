import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;


public class hospitalmanagementsystem {

    private static final Scanner scanner = new Scanner(System.in);
    private static final String PATIENTS_FILE = "patients.dat";
    private static final String DOCTORS_FILE = "doctors.dat";
    private static final String APPOINTMENTS_FILE = "appointments.dat";

    private Map<Integer, Patient> patients = new TreeMap<>();
    private Map<Integer, Doctor> doctors = new TreeMap<>();
    private Map<Integer, Appointment> appointments = new TreeMap<>();

    private int patientCounter = 1;
    private int doctorCounter = 1;
    private int appointmentCounter = 1;

    private DateTimeFormatter dtFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void main(String[] args) {
        hospitalmanagementsystem app = new hospitalmanagementsystem();
        app.loadAll();
        app.bootstrapSampleIfEmpty();
        app.runMainMenu();
        app.saveAll();
        System.out.println("Exiting. Data saved.");
    }

    //Main menu 

    private void runMainMenu() {
        while (true) {
            System.out.println("\n=== Hospital Management System ===");
            System.out.println("1. Manage Patients");
            System.out.println("2. Manage Doctors");
            System.out.println("3. Manage Appointments");
            System.out.println("4. Reports");
            System.out.println("5. Save Data");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1": patientsMenu(); break;
                case "2": doctorsMenu(); break;
                case "3": appointmentsMenu(); break;
                case "4": reportsMenu(); break;
                case "5": saveAll(); System.out.println("Data saved."); break;
                case "0": return;
                default: System.out.println("Invalid choice. Try again.");
            }
        }
    }

    //Patients

    private void patientsMenu() {
        while (true) {
            System.out.println("\n--- Patients ---");
            System.out.println("1. Add Patient");
            System.out.println("2. List Patients");
            System.out.println("3. View Patient Details");
            System.out.println("4. Update Patient");
            System.out.println("5. Delete Patient");
            System.out.println("0. Back");
            System.out.print("Choose: ");
            String c = scanner.nextLine().trim();
            switch (c) {
                case "1": addPatient(); break;
                case "2": listPatients(); break;
                case "3": viewPatient(); break;
                case "4": updatePatient(); break;
                case "5": deletePatient(); break;
                case "0": return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private void addPatient() {
        System.out.println("\nAdd Patient");
        System.out.print("First name: "); String fn = scanner.nextLine().trim();
        System.out.print("Last name: "); String ln = scanner.nextLine().trim();
        System.out.print("DOB (yyyy-MM-dd) or blank: "); String dob = scanner.nextLine().trim();
        System.out.print("Gender: "); String gender = scanner.nextLine().trim();
        System.out.print("Phone: "); String phone = scanner.nextLine().trim();
        System.out.print("Email: "); String email = scanner.nextLine().trim();
        System.out.print("Address: "); String address = scanner.nextLine().trim();

        Patient p = new Patient(patientCounter++, fn, ln, dob, gender, phone, email, address, LocalDateTime.now());
        patients.put(p.getId(), p);
        System.out.println("Patient added with ID: " + p.getId());
    }

    private void listPatients() {
        if (patients.isEmpty()) { System.out.println("No patients found."); return; }
        System.out.println("\nPatients:");
        System.out.printf("%-4s %-20s %-12s %-12s%n", "ID", "Name", "Phone", "DOB");
        for (Patient p : patients.values()) {
            System.out.printf("%-4d %-20s %-12s %-12s%n", p.getId(), p.getFullName(), optional(p.getPhone()), optional(p.getDob()));
        }
    }

    private void viewPatient() {
        int id = promptInt("Enter Patient ID: ");
        Patient p = patients.get(id);
        if (p == null) { System.out.println("Patient not found."); return; }
        System.out.println("\nPatient Details:");
        System.out.println(p.detailedString());
        // Show appointments for this patient
        System.out.println("\nAppointments for patient:");
        appointments.values().stream()
                .filter(a -> a.getPatientId() == id)
                .sorted(Comparator.comparing(Appointment::getAppointmentTime))
                .forEach(a -> System.out.println(a.briefString(patients.get(a.getPatientId()), doctors.get(a.getDoctorId()))));
    }

    private void updatePatient() {
        int id = promptInt("Enter Patient ID to update: ");
        Patient p = patients.get(id);
        if (p == null) { System.out.println("Not found."); return; }
        System.out.println("Leave blank to keep current value.");
        System.out.print("First name (" + p.getFirstName() + "): "); String fn = scanner.nextLine().trim();
        System.out.print("Last name (" + p.getLastName() + "): "); String ln = scanner.nextLine().trim();
        System.out.print("DOB (" + optional(p.getDob()) + "): "); String dob = scanner.nextLine().trim();
        System.out.print("Gender (" + optional(p.getGender()) + "): "); String gender = scanner.nextLine().trim();
        System.out.print("Phone (" + optional(p.getPhone()) + "): "); String phone = scanner.nextLine().trim();
        System.out.print("Email (" + optional(p.getEmail()) + "): "); String email = scanner.nextLine().trim();
        System.out.print("Address (" + optional(p.getAddress()) + "): "); String addr = scanner.nextLine().trim();

        if (!fn.isEmpty()) p.setFirstName(fn);
        if (!ln.isEmpty()) p.setLastName(ln);
        if (!dob.isEmpty()) p.setDob(dob);
        if (!gender.isEmpty()) p.setGender(gender);
        if (!phone.isEmpty()) p.setPhone(phone);
        if (!email.isEmpty()) p.setEmail(email);
        if (!addr.isEmpty()) p.setAddress(addr);

        System.out.println("Patient updated.");
    }

    private void deletePatient() {
        int id = promptInt("Enter Patient ID to delete: ");
        if (!patients.containsKey(id)) { System.out.println("Not found."); return; }
        // Prevent deleting if appointments exist
        boolean hasAppts = appointments.values().stream().anyMatch(a -> a.getPatientId() == id);
        if (hasAppts) {
            System.out.println("Cannot delete patient with scheduled appointments. Cancel/delete appointments first.");
            return;
        }
        patients.remove(id);
        System.out.println("Patient deleted.");
    }

    // Doctors

    private void doctorsMenu() {
        while (true) {
            System.out.println("\n--- Doctors ---");
            System.out.println("1. Add Doctor");
            System.out.println("2. List Doctors");
            System.out.println("3. View Doctor");
            System.out.println("4. Update Doctor");
            System.out.println("5. Delete Doctor");
            System.out.println("0. Back");
            System.out.print("Choose: ");
            String c = scanner.nextLine().trim();
            switch (c) {
                case "1": addDoctor(); break;
                case "2": listDoctors(); break;
                case "3": viewDoctor(); break;
                case "4": updateDoctor(); break;
                case "5": deleteDoctor(); break;
                case "0": return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private void addDoctor() {
        System.out.println("\nAdd Doctor");
        System.out.print("Name: "); String name = scanner.nextLine().trim();
        System.out.print("Specialization: "); String spec = scanner.nextLine().trim();
        System.out.print("Phone: "); String phone = scanner.nextLine().trim();
        System.out.print("Email: "); String email = scanner.nextLine().trim();
        System.out.print("Consultation Fee (number): "); String feeStr = scanner.nextLine().trim();
        double fee = 0;
        try { if (!feeStr.isEmpty()) fee = Double.parseDouble(feeStr); } catch (Exception ex){ fee = 0; }

        Doctor d = new Doctor(doctorCounter++, name, spec, phone, email, fee, LocalDateTime.now());
        doctors.put(d.getId(), d);
        System.out.println("Doctor added with ID: " + d.getId());
    }

    private void listDoctors() {
        if (doctors.isEmpty()) { System.out.println("No doctors found."); return; }
        System.out.println("\nDoctors:");
        System.out.printf("%-4s %-25s %-18s %-8s%n", "ID", "Name", "Specialization", "Fee");
        for (Doctor d : doctors.values()) {
            System.out.printf("%-4d %-25s %-18s %-8.2f%n", d.getId(), d.getName(), optional(d.getSpecialization()), d.getConsultationFee());
        }
    }

    private void viewDoctor() {
        int id = promptInt("Enter Doctor ID: ");
        Doctor d = doctors.get(id);
        if (d == null) { System.out.println("Not found."); return; }
        System.out.println("\nDoctor Details:");
        System.out.println(d.detailedString());

        System.out.println("\nAppointments for doctor:");
        appointments.values().stream()
                .filter(a -> a.getDoctorId() == id)
                .sorted(Comparator.comparing(Appointment::getAppointmentTime))
                .forEach(a -> System.out.println(a.briefString(patients.get(a.getPatientId()), doctors.get(a.getDoctorId()))));
    }

    private void updateDoctor() {
        int id = promptInt("Enter Doctor ID to update: ");
        Doctor d = doctors.get(id);
        if (d == null) { System.out.println("Not found."); return; }
        System.out.println("Leave blank to keep current value.");
        System.out.print("Name (" + d.getName() + "): "); String name = scanner.nextLine().trim();
        System.out.print("Specialization (" + optional(d.getSpecialization()) + "): "); String sp = scanner.nextLine().trim();
        System.out.print("Phone (" + optional(d.getPhone()) + "): "); String ph = scanner.nextLine().trim();
        System.out.print("Email (" + optional(d.getEmail()) + "): "); String em = scanner.nextLine().trim();
        System.out.print("Fee (" + d.getConsultationFee() + "): "); String feeStr = scanner.nextLine().trim();

        if (!name.isEmpty()) d.setName(name);
        if (!sp.isEmpty()) d.setSpecialization(sp);
        if (!ph.isEmpty()) d.setPhone(ph);
        if (!em.isEmpty()) d.setEmail(em);
        if (!feeStr.isEmpty()) {
            try { d.setConsultationFee(Double.parseDouble(feeStr)); } catch (Exception ex) { System.out.println("Invalid fee ignored."); }
        }
        System.out.println("Doctor updated.");
    }

    private void deleteDoctor() {
        int id = promptInt("Enter Doctor ID to delete: ");
        if (!doctors.containsKey(id)) { System.out.println("Not found."); return; }
        boolean hasAppts = appointments.values().stream().anyMatch(a -> a.getDoctorId() == id);
        if (hasAppts) {
            System.out.println("Cannot delete doctor with scheduled appointments. Cancel/delete appointments first.");
            return;
        }
        doctors.remove(id);
        System.out.println("Doctor deleted.");
    }

    // Appointments 

    private void appointmentsMenu() {
        while (true) {
            System.out.println("\n--- Appointments ---");
            System.out.println("1. Create Appointment");
            System.out.println("2. List Appointments");
            System.out.println("3. View Appointment");
            System.out.println("4. Update Appointment (status/notes)");
            System.out.println("5. Cancel/Delete Appointment");
            System.out.println("0. Back");
            System.out.print("Choose: ");
            String c = scanner.nextLine().trim();
            switch (c) {
                case "1": createAppointment(); break;
                case "2": listAppointments(); break;
                case "3": viewAppointment(); break;
                case "4": updateAppointment(); break;
                case "5": deleteAppointment(); break;
                case "0": return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private void createAppointment() {
        System.out.println("\nCreate Appointment");
        if (patients.isEmpty() || doctors.isEmpty()) {
            System.out.println("Need at least one patient and one doctor to create appointments.");
            return;
        }
        listPatients();
        int pid = promptInt("Enter Patient ID: ");
        if (!patients.containsKey(pid)) { System.out.println("Patient not found."); return; }
        listDoctors();
        int did = promptInt("Enter Doctor ID: ");
        if (!doctors.containsKey(did)) { System.out.println("Doctor not found."); return; }
        System.out.print("Appointment date & time (yyyy-MM-dd HH:mm) : ");
        String dt = scanner.nextLine().trim();
        LocalDateTime at;
        try {
            at = LocalDateTime.parse(dt, dtFormatter);
        } catch (Exception ex) {
            System.out.println("Invalid date/time format.");
            return;
        }
        Appointment a = new Appointment(appointmentCounter++, pid, did, at, "scheduled", "", LocalDateTime.now());
        appointments.put(a.getId(), a);
        System.out.println("Appointment created, ID: " + a.getId());
    }

    private void listAppointments() {
        if (appointments.isEmpty()) { System.out.println("No appointments."); return; }
        System.out.println("\nAppointments:");
        System.out.printf("%-4s %-16s %-20s %-20s %-10s%n", "ID", "When", "Patient", "Doctor", "Status");
        appointments.values().stream()
                .sorted(Comparator.comparing(Appointment::getAppointmentTime))
                .forEach(a -> System.out.printf("%-4d %-16s %-20s %-20s %-10s%n",
                        a.getId(),
                        a.getAppointmentTime().format(dtFormatter),
                        patientName(a.getPatientId()),
                        doctorName(a.getDoctorId()),
                        a.getStatus()));
    }

    private void viewAppointment() {
        int id = promptInt("Enter Appointment ID: ");
        Appointment a = appointments.get(id);
        if (a == null) { System.out.println("Not found."); return; }
        System.out.println("\nAppointment Details:");
        System.out.println(a.detailedString(patients.get(a.getPatientId()), doctors.get(a.getDoctorId()), dtFormatter));
    }

    private void updateAppointment() {
        int id = promptInt("Enter Appointment ID to update: ");
        Appointment a = appointments.get(id);
        if (a == null) { System.out.println("Not found."); return; }
        System.out.println("1. Update status");
        System.out.println("2. Add/Edit notes");
        System.out.println("3. Reschedule");
        System.out.print("Choose: ");
        String c = scanner.nextLine().trim();
        switch (c) {
            case "1":
                System.out.print("New status (scheduled/completed/cancelled): ");
                String st = scanner.nextLine().trim();
                if (!st.isEmpty()) { a.setStatus(st); System.out.println("Status updated."); }
                break;
            case "2":
                System.out.println("Current notes: " + optional(a.getNotes()));
                System.out.print("Enter notes: ");
                String notes = scanner.nextLine().trim();
                a.setNotes(notes);
                System.out.println("Notes saved.");
                break;
            case "3":
                System.out.print("New date & time (yyyy-MM-dd HH:mm): ");
                String dt = scanner.nextLine().trim();
                try {
                    a.setAppointmentTime(LocalDateTime.parse(dt, dtFormatter));
                    System.out.println("Rescheduled.");
                } catch (Exception ex) { System.out.println("Invalid date/time."); }
                break;
            default: System.out.println("Cancelled.");
        }
    }

    private void deleteAppointment() {
        int id = promptInt("Enter Appointment ID to delete/cancel: ");
        Appointment a = appointments.get(id);
        if (a == null) { System.out.println("Not found."); return; }
        appointments.remove(id);
        System.out.println("Appointment removed.");
    }

    // Reports

    private void reportsMenu() {
        while (true) {
            System.out.println("\n--- Reports ---");
            System.out.println("1. Appointments by date");
            System.out.println("2. Doctor schedule");
            System.out.println("0. Back");
            System.out.print("Choose: ");
            String c = scanner.nextLine().trim();
            switch (c) {
                case "1": reportAppointmentsByDate(); break;
                case "2": reportDoctorSchedule(); break;
                case "0": return;
                default: System.out.println("Invalid.");
            }
        }
    }

    private void reportAppointmentsByDate() {
        System.out.print("Enter date (yyyy-MM-dd): ");
        String dt = scanner.nextLine().trim();
        try {
            // parse local date prefix
            String prefix = dt;
            System.out.println("Appointments on " + dt + ":");
            appointments.values().stream()
                    .filter(a -> a.getAppointmentTime().toLocalDate().toString().equals(prefix))
                    .sorted(Comparator.comparing(Appointment::getAppointmentTime))
                    .forEach(a -> System.out.println(a.briefString(patients.get(a.getPatientId()), doctors.get(a.getDoctorId()))));
        } catch (Exception ex) { System.out.println("Invalid date format."); }
    }

    private void reportDoctorSchedule() {
        listDoctors();
        int id = promptInt("Enter Doctor ID: ");
        if (!doctors.containsKey(id)) { System.out.println("Doctor not found."); return; }
        System.out.println("Schedule for Dr. " + doctors.get(id).getName() + ":");
        appointments.values().stream()
                .filter(a -> a.getDoctorId() == id)
                .sorted(Comparator.comparing(Appointment::getAppointmentTime))
                .forEach(a -> System.out.println(a.briefString(patients.get(a.getPatientId()), doctors.get(a.getDoctorId()))));
    }

    // Persistence 

    @SuppressWarnings("unchecked")
    private void loadAll() {
        try { Object o = readObjectFromFile(PATIENTS_FILE); if (o instanceof Map) { patients = (Map<Integer, Patient>) o; setMaxPatientCounter(); } }
        catch (Exception ex) { /* ignore */ }
        try { Object o = readObjectFromFile(DOCTORS_FILE); if (o instanceof Map) { doctors = (Map<Integer, Doctor>) o; setMaxDoctorCounter(); } }
        catch (Exception ex) { /* ignore */ }
        try { Object o = readObjectFromFile(APPOINTMENTS_FILE); if (o instanceof Map) { appointments = (Map<Integer, Appointment>) o; setMaxAppointmentCounter(); } }
        catch (Exception ex) { /* ignore */ }
    }

    private void saveAll() {
        try { writeObjectToFile(PATIENTS_FILE, patients); } catch (Exception ex) { System.out.println("Failed to save patients: " + ex.getMessage()); }
        try { writeObjectToFile(DOCTORS_FILE, doctors); } catch (Exception ex) { System.out.println("Failed to save doctors: " + ex.getMessage()); }
        try { writeObjectToFile(APPOINTMENTS_FILE, appointments); } catch (Exception ex) { System.out.println("Failed to save appointments: " + ex.getMessage()); }
    }

    private void setMaxPatientCounter() {
        int max = patients.keySet().stream().mapToInt(i -> i).max().orElse(0);
        patientCounter = max + 1;
    }
    private void setMaxDoctorCounter() {
        int max = doctors.keySet().stream().mapToInt(i -> i).max().orElse(0);
        doctorCounter = max + 1;
    }
    private void setMaxAppointmentCounter() {
        int max = appointments.keySet().stream().mapToInt(i -> i).max().orElse(0);
        appointmentCounter = max + 1;
    }

    private void writeObjectToFile(String filename, Object obj) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(obj);
        }
    }

    private Object readObjectFromFile(String filename) throws IOException, ClassNotFoundException {
        File f = new File(filename);
        if (!f.exists()) return null;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            return ois.readObject();
        }
    }

    //Utilities

    private int promptInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();
            try { return Integer.parseInt(s); } catch (Exception ex) { System.out.println("Invalid number, try again."); }
        }
    }

    private String optional(String s) { return (s == null || s.isEmpty()) ? "-" : s; }

    private String patientName(int pid) {
        Patient p = patients.get(pid);
        return p == null ? ("[unknown:" + pid + "]") : p.getFullName();
    }
    private String doctorName(int did) {
        Doctor d = doctors.get(did);
        return d == null ? ("[unknown:" + did + "]") : d.getName();
    }

    private void bootstrapSampleIfEmpty() {
        if (doctors.isEmpty()) {
            Doctor d1 = new Doctor(doctorCounter++, "Dr. Kavita Rao", "General Medicine", "9991112222", "kavita@example.com", 500, LocalDateTime.now());
            Doctor d2 = new Doctor(doctorCounter++, "Dr. Arjun Mehta", "Pediatrics", "9992223333", "arjun@example.com", 400, LocalDateTime.now());
            doctors.put(d1.getId(), d1);
            doctors.put(d2.getId(), d2);
        }
        if (patients.isEmpty()) {
            Patient p1 = new Patient(patientCounter++, "Sunita", "Sharma", "1990-05-12", "Female", "9876543210", "sunita@example.com", "Mumbai", LocalDateTime.now());
            Patient p2 = new Patient(patientCounter++, "Ravi", "Kumar", "1985-11-02", "Male", "9876501234", "ravi@example.com", "Delhi", LocalDateTime.now());
            patients.put(p1.getId(), p1);
            patients.put(p2.getId(), p2);
        }
    }

    // Models

    private static class Patient implements Serializable {
        private static final long serialVersionUID = 1L;
        private int id;
        private String firstName;
        private String lastName;
        private String dob;
        private String gender;
        private String phone;
        private String email;
        private String address;
        private LocalDateTime createdAt;

        public Patient(int id, String firstName, String lastName, String dob, String gender, String phone, String email, String address, LocalDateTime createdAt) {
            this.id = id; this.firstName = firstName; this.lastName = lastName; this.dob = dob; this.gender = gender;
            this.phone = phone; this.email = email; this.address = address; this.createdAt = createdAt;
        }

        public int getId() { return id; }
        public String getFirstName() { return firstName; }
        public String getLastName() { return lastName; }
        public String getDob() { return dob; }
        public String getGender() { return gender; }
        public String getPhone() { return phone; }
        public String getEmail() { return email; }
        public String getAddress() { return address; }
        public LocalDateTime getCreatedAt() { return createdAt; }

        public void setFirstName(String n) { this.firstName = n; }
        public void setLastName(String n) { this.lastName = n; }
        public void setDob(String d) { this.dob = d; }
        public void setGender(String g) { this.gender = g; }
        public void setPhone(String p) { this.phone = p; }
        public void setEmail(String e) { this.email = e; }
        public void setAddress(String a) { this.address = a; }

        public String getFullName() { return firstName + (lastName == null || lastName.isEmpty() ? "" : " " + lastName); }

        public String detailedString() {
            return "ID: " + id + "\nName: " + getFullName() + "\nDOB: " + optionalStr(dob) + "\nGender: " + optionalStr(gender)
                    + "\nPhone: " + optionalStr(phone) + "\nEmail: " + optionalStr(email) + "\nAddress: " + optionalStr(address)
                    + "\nCreated: " + createdAt.toString();
        }
        private String optionalStr(String s) { return s == null || s.isEmpty() ? "-" : s; }
    }

    private static class Doctor implements Serializable {
        private static final long serialVersionUID = 1L;
        private int id;
        private String name;
        private String specialization;
        private String phone;
        private String email;
        private double consultationFee;
        private LocalDateTime createdAt;

        public Doctor(int id, String name, String specialization, String phone, String email, double consultationFee, LocalDateTime createdAt) {
            this.id = id; this.name = name; this.specialization = specialization; this.phone = phone; this.email = email; this.consultationFee = consultationFee; this.createdAt = createdAt;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public String getSpecialization() { return specialization; }
        public String getPhone() { return phone; }
        public String getEmail() { return email; }
        public double getConsultationFee() { return consultationFee; }
        public LocalDateTime getCreatedAt() { return createdAt; }

        public void setName(String n) { this.name = n; }
        public void setSpecialization(String s) { this.specialization = s; }
        public void setPhone(String p) { this.phone = p; }
        public void setEmail(String e) { this.email = e; }
        public void setConsultationFee(double f) { this.consultationFee = f; }

        public String detailedString() {
            return "ID: " + id + "\nName: " + name + "\nSpecialization: " + optionalStr(specialization)
                    + "\nPhone: " + optionalStr(phone) + "\nEmail: " + optionalStr(email) + "\nFee: " + consultationFee
                    + "\nCreated: " + createdAt.toString();
        }
        private String optionalStr(String s) { return s == null || s.isEmpty() ? "-" : s; }
    }

    private static class Appointment implements Serializable {
        private static final long serialVersionUID = 1L;
        private int id;
        private int patientId;
        private int doctorId;
        private LocalDateTime appointmentTime;
        private String status; // scheduled / completed / cancelled
        private String notes;
        private LocalDateTime createdAt;

        public Appointment(int id, int patientId, int doctorId, LocalDateTime appointmentTime, String status, String notes, LocalDateTime createdAt) {
            this.id = id; this.patientId = patientId; this.doctorId = doctorId; this.appointmentTime = appointmentTime; this.status = status; this.notes = notes; this.createdAt = createdAt;
        }

        public int getId() { return id; }
        public int getPatientId() { return patientId; }
        public int getDoctorId() { return doctorId; }
        public LocalDateTime getAppointmentTime() { return appointmentTime; }
        public String getStatus() { return status; }
        public String getNotes() { return notes; }
        public LocalDateTime getCreatedAt() { return createdAt; }

        public void setAppointmentTime(LocalDateTime t) { this.appointmentTime = t; }
        public void setStatus(String s) { this.status = s; }
        public void setNotes(String n) { this.notes = n; }

        public String briefString(Patient p, Doctor d) {
            String pName = (p == null) ? ("[unknown:" + patientId + "]") : p.getFullName();
            String dName = (d == null) ? ("[unknown:" + doctorId + "]") : d.getName();
            return String.format("ID:%d | %s | Patient: %s | Doctor: %s | %s", id, appointmentTime.toString(), pName, dName, status);
        }

        public String detailedString(Patient p, Doctor d, DateTimeFormatter fmt) {
            StringBuilder sb = new StringBuilder();
            sb.append("Appointment ID: ").append(id).append("\nWhen: ").append(appointmentTime.format(fmt)).append("\nStatus: ").append(status).append("\nNotes: ").append(optionalStr(notes)).append("\nCreated: ").append(createdAt.toString()).append("\nPatient: ");
            if (p != null) sb.append(p.getFullName()).append(" (ID ").append(p.getId()).append(")");
            else sb.append("[unknown]");
            sb.append("\nDoctor: ");
            if (d != null) sb.append(d.getName()).append(" (ID ").append(d.getId()).append(")");
            else sb.append("[unknown]");
            return sb.toString();
        }
        private String optionalStr(String s) { return s == null || s.isEmpty() ? "-" : s; }
    }
}
