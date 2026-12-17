package com.complaint.server;

import com.complaint.dao.AnalyticsDAO;
import com.complaint.dao.ComplaintDAO;
import com.complaint.dao.DBConnection;
import com.complaint.model.Complaint;
import com.complaint.model.User;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;

/**
 * Built-in Web Server for Student Complaint Management System.
 * Runs on port 8085 with full session authentication, REST APIs, and SQL workbench.
 */
public class StudentComplaintServer {

    private static final int PORT = 8085;
    private static final ComplaintDAO complaintDAO = ComplaintDAO.getInstance();
    private static final AnalyticsDAO analyticsDAO = AnalyticsDAO.getInstance();
    private static final Map<String, User> sessionStore = new ConcurrentHashMap<>();

    private static Path webDir;

    public static void main(String[] args) throws IOException {
        Path cwd = Paths.get("").toAbsolutePath();
        if (Files.exists(cwd.resolve("web"))) {
            webDir = cwd.resolve("web");
        } else if (Files.exists(cwd.resolve("StudentComplaintSystem-fixed/web"))) {
            webDir = cwd.resolve("StudentComplaintSystem-fixed/web");
        } else if (Files.exists(cwd.resolve("StudentComplaintSystem/web"))) {
            webDir = cwd.resolve("StudentComplaintSystem/web");
        } else {
            Path desktopWeb = Paths.get("C:/Users/Arya TC/Desktop/StudentComplaintSystem-fixed/web");
            if (Files.exists(desktopWeb)) {
                webDir = desktopWeb;
            } else {
                webDir = Paths.get("C:/Users/Arya TC/.gemini/antigravity/scratch/StudentComplaintSystem/web");
            }
        }

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.setExecutor(Executors.newFixedThreadPool(10));

        // Route bindings
        server.createContext("/", new StaticHandler());
        server.createContext("/login", new LoginHandler());
        server.createContext("/logout", new LogoutHandler());
        server.createContext("/register", new RegisterHandler());
        server.createContext("/api/complaints", new ComplaintApiHandler());
        server.createContext("/api/resolve", new ResolveHandler());
        server.createContext("/api/rate", new RateHandler());
        server.createContext("/api/metrics", new MetricsHandler());
        server.createContext("/api/workbench", new WorkbenchHandler());
        server.createContext("/api/current-user", new CurrentUserHandler());

        server.start();

        System.out.println("==================================================================");
        System.out.println("  🎓 STUDENT COMPLAINT MANAGEMENT SYSTEM (ADBMS 26MCD1L211)");
        System.out.println("  🌐 Web Interface: http://localhost:" + PORT);
        System.out.println("  🗄️ MySQL Connector: " + (DBConnection.isMySqlActive() ? "MySQL Active" : "Relational Engine Active"));
        System.out.println("  👤 Student Demo: 26MCA001 / student123 | 26MCA014 / student123");
        System.out.println("  🛡️ Officer Demo: warden@university.edu / officer123 | admin@university.edu");
        System.out.println("==================================================================");
    }

    private static String getSessionId(HttpExchange exchange) {
        List<String> cookies = exchange.getRequestHeaders().get("Cookie");
        if (cookies != null) {
            for (String cookie : cookies) {
                for (String part : cookie.split(";")) {
                    String[] kv = part.trim().split("=", 2);
                    if (kv.length == 2 && "COMPLAINT_SESSION".equalsIgnoreCase(kv[0])) {
                        return kv[1];
                    }
                }
            }
        }
        return null;
    }

    private static User getAuthUser(HttpExchange exchange) {
        String sid = getSessionId(exchange);
        if (sid == null) return null;
        return sessionStore.get(sid);
    }

    private static void setSessionCookie(HttpExchange exchange, String sid) {
        exchange.getResponseHeaders().set("Set-Cookie", "COMPLAINT_SESSION=" + sid + "; Path=/; HttpOnly");
    }

    private static void clearSessionCookie(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Set-Cookie", "COMPLAINT_SESSION=deleted; Path=/; Expires=Thu, 01 Jan 1970 00:00:00 GMT");
    }

    private static Map<String, String> parseForm(HttpExchange exchange) throws IOException {
        Map<String, String> map = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
            if (sb.length() > 0) {
                for (String pair : sb.toString().split("&")) {
                    String[] kv = pair.split("=", 2);
                    String k = URLDecoder.decode(kv[0], StandardCharsets.UTF_8.toString());
                    String v = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8.toString()) : "";
                    map.put(k, v);
                }
            }
        }
        return map;
    }

    private static void sendJson(HttpExchange exchange, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void sendRedirect(HttpExchange exchange, String target) throws IOException {
        exchange.getResponseHeaders().set("Location", target);
        exchange.sendResponseHeaders(302, -1);
        exchange.close();
    }

    // Static Asset Handler
    static class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/") || path.isEmpty()) path = "/index.html";

            Path file = webDir.resolve(path.substring(1)).normalize();
            if (!file.startsWith(webDir) || !Files.exists(file) || Files.isDirectory(file)) {
                String msg = "<h1>404 Not Found</h1>";
                exchange.sendResponseHeaders(404, msg.length());
                exchange.getResponseBody().write(msg.getBytes());
                exchange.close();
                return;
            }

            String cType = "text/plain";
            if (path.endsWith(".html")) cType = "text/html; charset=UTF-8";
            else if (path.endsWith(".css")) cType = "text/css; charset=UTF-8";
            else if (path.endsWith(".js")) cType = "application/javascript; charset=UTF-8";
            else if (path.endsWith(".json")) cType = "application/json; charset=UTF-8";

            byte[] data = Files.readAllBytes(file);
            exchange.getResponseHeaders().set("Content-Type", cType);
            exchange.sendResponseHeaders(200, data.length);
            exchange.getResponseBody().write(data);
            exchange.close();
        }
    }

    // Login Handler
    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendRedirect(exchange, "/login.html");
                return;
            }

            Map<String, String> form = parseForm(exchange);
            String id = form.get("identifier");
            String pass = form.get("password");

            User user = complaintDAO.authenticateUser(id, pass);
            if (user != null) {
                String sid = UUID.randomUUID().toString();
                sessionStore.put(sid, user);
                setSessionCookie(exchange, sid);

                if ("STUDENT".equalsIgnoreCase(user.getRole())) {
                    sendRedirect(exchange, "/student-dashboard.html");
                } else {
                    sendRedirect(exchange, "/admin-portal.html");
                }
            } else {
                sendRedirect(exchange, "/login.html?error=" + URLEncoder.encode("Invalid Roll No / Email or Password", StandardCharsets.UTF_8.toString()));
            }
        }
    }

    // Register Handler
    static class RegisterHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            Map<String, String> form = parseForm(exchange);
            String roll = form.get("rollNo");
            String name = form.get("fullName");
            String email = form.get("email");
            String dept = form.get("department");

            if (roll != null && !roll.trim().isEmpty()) {
                complaintDAO.registerStudent(roll, name, email, dept);
                User user = complaintDAO.authenticateUser(roll, "student123");
                String sid = UUID.randomUUID().toString();
                sessionStore.put(sid, user);
                setSessionCookie(exchange, sid);
                sendRedirect(exchange, "/student-dashboard.html?welcome=true");
                return;
            }
            sendRedirect(exchange, "/register.html?error=" + URLEncoder.encode("Registration failed. Please check inputs.", StandardCharsets.UTF_8.toString()));
        }
    }

    // Logout Handler
    static class LogoutHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String sid = getSessionId(exchange);
            if (sid != null) sessionStore.remove(sid);
            clearSessionCookie(exchange);
            sendRedirect(exchange, "/login.html?loggedOut=true");
        }
    }

    // Current User Info API
    static class CurrentUserHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            User user = getAuthUser(exchange);
            if (user == null) {
                sendJson(exchange, "{\"authenticated\":false}");
                return;
            }
            String json = String.format("{\"authenticated\":true,\"id\":%d,\"identifier\":\"%s\",\"fullName\":\"%s\",\"email\":\"%s\",\"role\":\"%s\",\"department\":\"%s\"}",
                    user.getId(), user.getIdentifier(), user.getFullName(), user.getEmail(), user.getRole(), user.getDepartment());
            sendJson(exchange, json);
        }
    }

    // Complaints REST API
    static class ComplaintApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            User user = getAuthUser(exchange);
            String method = exchange.getRequestMethod();

            if ("GET".equalsIgnoreCase(method)) {
                List<Complaint> list;
                if (user != null && "STUDENT".equalsIgnoreCase(user.getRole())) {
                    list = complaintDAO.getComplaintsByStudent(user.getId());
                } else {
                    list = complaintDAO.getAllComplaints();
                }

                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < list.size(); i++) {
                    Complaint c = list.get(i);
                    sb.append(String.format("{\"id\":%d,\"trackingId\":\"%s\",\"studentName\":\"%s\",\"rollNo\":\"%s\",\"category\":\"%s\",\"department\":\"%s\",\"title\":\"%s\",\"description\":\"%s\",\"status\":\"%s\",\"priority\":\"%s\",\"officer\":\"%s\",\"createdAt\":\"%s\",\"slaStatus\":\"%s\",\"resolution\":\"%s\",\"rating\":%s,\"feedback\":\"%s\"}",
                            c.getComplaintId(), c.getTrackingId(), c.getStudentName(), c.getRollNo(),
                            c.getCategoryName(), c.getDepartmentName(),
                            escape(c.getTitle()), escape(c.getDescription()),
                            c.getStatus(), c.getPriority(),
                            c.getAssignedOfficerName() != null ? c.getAssignedOfficerName() : "Unassigned",
                            c.getCreatedAt(), c.getSlaStatus(),
                            c.getResolutionSummary() != null ? escape(c.getResolutionSummary()) : "",
                            c.getStudentRating() != null ? c.getStudentRating() : "null",
                            c.getStudentFeedback() != null ? escape(c.getStudentFeedback()) : ""));
                    if (i < list.size() - 1) sb.append(",");
                }
                sb.append("]");
                sendJson(exchange, sb.toString());

            } else if ("POST".equalsIgnoreCase(method)) {
                if (user == null) {
                    sendJson(exchange, "{\"success\":false,\"message\":\"Unauthorized\"}");
                    return;
                }
                Map<String, String> form = parseForm(exchange);
                String title = form.get("title");
                String desc = form.get("description");
                String priority = form.get("priority");
                int catId = Integer.parseInt(form.getOrDefault("categoryId", "1"));

                String catName = "Hostel Maintenance";
                int deptId = 3;
                String deptName = "Hostel & Residential";

                if (catId == 2) { catName = "Mess & Cafeteria Food Quality"; deptId = 3; deptName = "Hostel & Residential"; }
                else if (catId == 3) { catName = "Lab Equipment & PC Fault"; deptId = 1; deptName = "Computer Science & IT"; }
                else if (catId == 4) { catName = "Campus WiFi & Internet Outage"; deptId = 5; deptName = "Campus Network & IT"; }
                else if (catId == 5) { catName = "Fee Receipt & Scholarship"; deptId = 4; deptName = "Accounts & Finance"; }
                else if (catId == 6) { catName = "Exam Hall Ticket Correction"; deptId = 6; deptName = "Examination Cell"; }

                Complaint c = complaintDAO.registerComplaint(user.getId(), user.getFullName(), user.getIdentifier(),
                        catId, catName, deptId, deptName, title, desc, priority);

                sendJson(exchange, String.format("{\"success\":true,\"trackingId\":\"%s\",\"id\":%d}", c.getTrackingId(), c.getComplaintId()));
            }
        }
    }

    // Resolve Handler (Phase 4 Transaction)
    static class ResolveHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            User user = getAuthUser(exchange);
            if (user == null || "STUDENT".equalsIgnoreCase(user.getRole())) {
                sendJson(exchange, "{\"success\":false,\"message\":\"Unauthorized\"}");
                return;
            }
            Map<String, String> form = parseForm(exchange);
            int id = Integer.parseInt(form.get("complaintId"));
            String summary = form.get("summary");
            boolean ok = complaintDAO.resolveComplaint(id, user.getId(), user.getFullName(), summary);
            sendJson(exchange, String.format("{\"success\":%b}", ok));
        }
    }

    // Rate Handler
    static class RateHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            Map<String, String> form = parseForm(exchange);
            int id = Integer.parseInt(form.get("complaintId"));
            int rating = Integer.parseInt(form.get("rating"));
            String feedback = form.get("feedback");
            boolean ok = complaintDAO.rateResolution(id, rating, feedback);
            sendJson(exchange, String.format("{\"success\":%b}", ok));
        }
    }

    // Metrics API
    static class MetricsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            Map<String, Object> m = analyticsDAO.getDashboardMetrics();
            String json = String.format("{\"total\":%s,\"pending\":%s,\"inProgress\":%s,\"resolved\":%s,\"critical\":%s,\"avgRating\":%s,\"resolutionRate\":%s}",
                    m.get("totalComplaints"), m.get("pendingComplaints"), m.get("inProgressComplaints"),
                    m.get("resolvedComplaints"), m.get("criticalOpen"), m.get("avgRating"), m.get("resolutionRate"));
            sendJson(exchange, json);
        }
    }

    // SQL Workbench API (Phase 2, 3, 4 Interactive Query Runner)
    static class WorkbenchHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String query = exchange.getRequestURI().getQuery();
            String type = "phase2_aggregates";
            if (query != null && query.contains("type=")) {
                type = query.split("type=")[1].split("&")[0];
            }
            List<Map<String, Object>> rows = analyticsDAO.executeWorkbenchQuery(type);

            StringBuilder sb = new StringBuilder("{\"rows\":[");
            for (int i = 0; i < rows.size(); i++) {
                Map<String, Object> r = rows.get(i);
                sb.append("{");
                int j = 0;
                for (Map.Entry<String, Object> entry : r.entrySet()) {
                    sb.append("\"").append(escape(entry.getKey())).append("\":\"").append(escape(String.valueOf(entry.getValue()))).append("\"");
                    if (j < r.size() - 1) sb.append(",");
                    j++;
                }
                sb.append("}");
                if (i < rows.size() - 1) sb.append(",");
            }
            sb.append("]}");
            sendJson(exchange, sb.toString());
        }
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\"", "\\\"").replace("\n", " ").replace("\r", "");
    }
}
