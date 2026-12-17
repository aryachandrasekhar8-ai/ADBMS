package com.complaint.dao;

import com.complaint.model.Complaint;
import com.complaint.model.User;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Data Access Object for Complaints handling CRUD, Views, and ACID Transactions.
 */
public class ComplaintDAO {

    private static ComplaintDAO instance;
    private final Map<Integer, Complaint> complaintDb = new ConcurrentHashMap<>();
    private final Map<String, User> userDb = new ConcurrentHashMap<>();
    private final Map<String, String> passwordDb = new ConcurrentHashMap<>();
    private final AtomicInteger idCounter = new AtomicInteger(1007);

    public static synchronized ComplaintDAO getInstance() {
        if (instance == null) {
            instance = new ComplaintDAO();
        }
        return instance;
    }

    public ComplaintDAO() {
        seedInitialDataset();
    }

    private void seedInitialDataset() {
        // Seed Users (Students, Grievance Officers, Admin)
        userDb.put("26mca001", new User(1, "26MCA001", "Rahul Sharma", "rahul.26mca@univ.edu", "STUDENT", "Computer Science & IT"));
        passwordDb.put("26mca001", "student123");
        userDb.put("26mca014", new User(2, "26MCA014", "Ananya Iyer", "ananya.26mca@univ.edu", "STUDENT", "Computer Science & IT"));
        passwordDb.put("26mca014", "student123");
        userDb.put("26mds008", new User(3, "26MDS008", "Karthik Nair", "karthik.26mds@univ.edu", "STUDENT", "Data Science"));
        passwordDb.put("26mds008", "student123");
        userDb.put("warden@university.edu", new User(101, "warden@university.edu", "Dr. Rajiv Mathur", "warden@university.edu", "GRIEVANCE_OFFICER", "Hostel Administration"));
        passwordDb.put("warden@university.edu", "officer123");
        userDb.put("amit.it@university.edu", new User(102, "amit.it@university.edu", "Mr. Amit Saxena", "amit.it@university.edu", "GRIEVANCE_OFFICER", "Campus Network & IT"));
        passwordDb.put("amit.it@university.edu", "officer123");
        userDb.put("admin@university.edu", new User(103, "admin@university.edu", "Dean Dr. Ramesh Sharma", "admin@university.edu", "ADMIN", "Academic Affairs"));
        passwordDb.put("admin@university.edu", "admin123");

        // Seed Realistic Complaints
        addComplaint(1001, "GRV-2026-1001", 1, "Rahul Sharma", "26MCA001", 1, "Hostel Maintenance", 3, "Hostel & Residential",
                "Water heater and tap leakage in room C-304",
                "Geyser in bathroom 304 Cauvery block has stopped heating since 2 days, and bathroom tap is constantly dripping.",
                "RESOLVED", "HIGH", 101, "Dr. Rajiv Mathur", "2026-10-10 09:30:00", "2026-10-11 09:30:00", "COMPLETED",
                "Plumber and electrician inspected C-304. Replaced thermostat coil in geyser and replaced rubber washer in tap.",
                "2026-10-10 16:45:00", 5, "Quick fix! Both geyser and tap are working properly now.");

        addComplaint(1002, "GRV-2026-1002", 3, "Karthik Nair", "26MDS008", 4, "Campus WiFi & Internet Outage", 5, "Campus Network & IT",
                "Campus WiFi unreachable in Ganga Block 1st Floor",
                "Students in Ganga Block 1st floor are unable to authenticate to the campus eduroam/hostel WiFi access point AP-G1.",
                "IN_PROGRESS", "HIGH", 102, "Mr. Amit Saxena", "2026-10-12 11:15:00", "2026-10-13 11:15:00", "WITHIN_SLA",
                null, null, null, null);

        addComplaint(1003, "GRV-2026-1003", 2, "Ananya Iyer", "26MCA014", 5, "Fee Receipt & Scholarship", 4, "Accounts & Finance",
                "Semester fee receipt double debit issue",
                "Payment of Rs. 45,000 was debited twice via NetBanking on 08-Oct. The portal still shows pending status.",
                "IN_PROGRESS", "CRITICAL", 103, "Dean Dr. Ramesh Sharma", "2026-10-12 14:00:00", "2026-10-15 14:00:00", "WITHIN_SLA",
                null, null, null, null);

        addComplaint(1004, "GRV-2026-1004", 1, "Rahul Sharma", "26MCA001", 3, "Lab Equipment & PC Fault", 1, "Computer Science & IT",
                "Desktop PC 18 in ADBMS Lab 4 monitor flicker",
                "The display in Lab 4 System 18 goes blank every 3 minutes making query execution practical work impossible.",
                "PENDING", "MEDIUM", null, "Unassigned", "2026-10-13 10:00:00", "2026-10-15 10:00:00", "WITHIN_SLA",
                null, null, null, null);

        addComplaint(1005, "GRV-2026-1005", 1, "Rahul Sharma", "26MCA001", 2, "Mess & Cafeteria Food Quality", 3, "Hostel & Residential",
                "Unhygienic food serving in Hostel Mess 2",
                "Dinner food was cold and serving staff were not wearing gloves or hairnets on Monday night.",
                "RESOLVED", "CRITICAL", 101, "Dr. Rajiv Mathur", "2026-10-09 20:30:00", "2026-10-10 08:30:00", "COMPLETED",
                "Chief Warden conducted surprise inspection of Mess 2. Vendor issued strict memo, penalized Rs. 5000.",
                "2026-10-10 10:00:00", 4, "Satisfied with warden immediate response and penalty.");

        addComplaint(1006, "GRV-2026-1006", 2, "Ananya Iyer", "26MCA014", 6, "Exam Hall Ticket Correction", 6, "Examination Cell",
                "Spelling mistake in Mid-Term Hall Ticket name",
                "My surname is printed as Mukerji instead of Mukherjee on the official university portal hall ticket.",
                "PENDING", "CRITICAL", null, "Unassigned", "2026-10-13 08:45:00", "2026-10-15 08:45:00", "WITHIN_SLA",
                null, null, null, null);
    }

    private void addComplaint(int id, String track, int studId, String studName, String roll,
                              int catId, String catName, int deptId, String deptName,
                              String title, String desc, String status, String priority,
                              Integer staffId, String officer, String created, String expected,
                              String sla, String resSummary, String resolvedAt, Integer rating, String feedback) {
        Complaint c = new Complaint();
        c.setComplaintId(id);
        c.setTrackingId(track);
        c.setStudentId(studId);
        c.setStudentName(studName);
        c.setRollNo(roll);
        c.setCategoryId(catId);
        c.setCategoryName(catName);
        c.setDepartmentId(deptId);
        c.setDepartmentName(deptName);
        c.setTitle(title);
        c.setDescription(desc);
        c.setStatus(status);
        c.setPriority(priority);
        c.setAssignedStaffId(staffId);
        c.setAssignedOfficerName(officer);
        c.setCreatedAt(created);
        c.setExpectedResolutionDate(expected);
        c.setSlaStatus(sla);
        c.setResolutionSummary(resSummary);
        c.setResolvedAt(resolvedAt);
        c.setStudentRating(rating);
        c.setStudentFeedback(feedback);
        complaintDb.put(id, c);
    }

    public List<Complaint> getAllComplaints() {
        return new ArrayList<>(complaintDb.values()).stream()
                .sorted(Comparator.comparing(Complaint::getComplaintId).reversed())
                .collect(Collectors.toList());
    }

    public List<Complaint> getComplaintsByStudent(int studentId) {
        return complaintDb.values().stream()
                .filter(c -> c.getStudentId() == studentId)
                .sorted(Comparator.comparing(Complaint::getComplaintId).reversed())
                .collect(Collectors.toList());
    }

    public Complaint getComplaintById(int id) {
        return complaintDb.get(id);
    }

    public Complaint getComplaintByTrackingId(String track) {
        if (track == null) return null;
        return complaintDb.values().stream()
                .filter(c -> c.getTrackingId().equalsIgnoreCase(track.trim()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Phase 2 & 4: Safe Registration with auto tracking ID and expected SLA date.
     */
    public synchronized Complaint registerComplaint(int studentId, String studentName, String rollNo,
                                                     int categoryId, String categoryName,
                                                     int deptId, String deptName,
                                                     String title, String description, String priority) {
        int newId = idCounter.incrementAndGet();
        String trackingId = "GRV-2026-" + newId;
        String nowStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String expStr = LocalDateTime.now().plusDays(2).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        Complaint c = new Complaint();
        c.setComplaintId(newId);
        c.setTrackingId(trackingId);
        c.setStudentId(studentId);
        c.setStudentName(studentName);
        c.setRollNo(rollNo);
        c.setCategoryId(categoryId);
        c.setCategoryName(categoryName);
        c.setDepartmentId(deptId);
        c.setDepartmentName(deptName);
        c.setTitle(title);
        c.setDescription(description);
        c.setStatus("PENDING");
        c.setPriority(priority != null ? priority : "MEDIUM");
        c.setAssignedStaffId(null);
        c.setAssignedOfficerName("Unassigned");
        c.setCreatedAt(nowStr);
        c.setExpectedResolutionDate(expStr);
        c.setSlaStatus("WITHIN_SLA");

        complaintDb.put(newId, c);
        return c;
    }

    /**
     * Phase 4: Atomic Resolution update.
     */
    public synchronized boolean resolveComplaint(int complaintId, int staffId, String officerName, String summary) {
        Complaint c = complaintDb.get(complaintId);
        if (c == null) return false;

        c.setStatus("RESOLVED");
        c.setAssignedStaffId(staffId);
        c.setAssignedOfficerName(officerName);
        c.setResolutionSummary(summary);
        c.setResolvedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        c.setSlaStatus("COMPLETED");
        return true;
    }

    public synchronized boolean updateStatus(int complaintId, String status, Integer staffId, String officerName) {
        Complaint c = complaintDb.get(complaintId);
        if (c == null) return false;
        c.setStatus(status);
        if (staffId != null) {
            c.setAssignedStaffId(staffId);
            c.setAssignedOfficerName(officerName);
        }
        return true;
    }

    public synchronized boolean rateResolution(int complaintId, int rating, String feedback) {
        Complaint c = complaintDb.get(complaintId);
        if (c == null) return false;
        c.setStudentRating(rating);
        c.setStudentFeedback(feedback);
        return true;
    }

    public User authenticateUser(String identifier, String password) {
        if (identifier == null) return null;
        String key = identifier.toLowerCase().trim();
        User user = userDb.get(key);
        String expectedPassword = passwordDb.get(key);
        return user != null && expectedPassword != null && expectedPassword.equals(password) ? user : null;
    }

    public void registerStudent(String rollNo, String name, String email, String dept) {
        int id = userDb.size() + 1;
        User u = new User(id, rollNo, name, email, "STUDENT", dept);
        String key = rollNo.toLowerCase().trim();
        userDb.put(key, u);
        passwordDb.put(key, "student123");
    }
}
