import java.io.*;
import java.net.*;
import java.sql.*;
import java.util.*;

public class ResumeImproverBackend {

    // Database connection details
    private static final String DB_URL = "jdbc:mysql://localhost:3306/resume_improver";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "your_password_here";

    private Connection conn;

    // Initialize DB connection
    public ResumeImproverBackend() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found", e);
        }
        conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    // Store resume text in DB
    public boolean saveResume(String userEmail, String resumeText) {
        String sql = "INSERT INTO resumes (email, resume_text, updated_at) VALUES (?, ?, NOW()) ON DUPLICATE KEY UPDATE resume_text=?, updated_at=NOW()";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userEmail);
            stmt.setString(2, resumeText);
            stmt.setString(3, resumeText);
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Retrieve resume by email
    public String getResume(String userEmail) {
        String sql = "SELECT resume_text FROM resumes WHERE email = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userEmail);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("resume_text");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Dummy resume improvement logic: Capitalizes all letters (replace with actual AI/ML logic)
    public String improveResume(String resumeText) {
        // Placeholder for resume improvement logic
        return resumeText.toUpperCase();
    }

    // Example HTTP server (very basic, for demonstration)
    public void startServer(int port) throws IOException {
        ServerSocket serverSocket = new ServerSocket(port);
        System.out.println("Backend server running on port " + port);

        while (true) {
            Socket clientSocket = serverSocket.accept();
            new Thread(() -> handleClient(clientSocket)).start();
        }
    }

    private void handleClient(Socket clientSocket) {
        try (
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)
        ) {
            String inputLine;
            StringBuilder requestBody = new StringBuilder();
            boolean isPost = false;
            String userEmail = null;

            // Simple HTTP parsing
            while ((inputLine = in.readLine()) != null && !inputLine.isEmpty()) {
                if (inputLine.startsWith("POST")) isPost = true;
                if (inputLine.startsWith("GET")) isPost = false;
                if (inputLine.toLowerCase().startsWith("email:")) {
                    userEmail = inputLine.split(":", 2)[1].trim();
                }
            }

            if (isPost) {
                String line;
                while (in.ready() && (line = in.readLine()) != null) {
                    requestBody.append(line).append("\n");
                }
            }
            String resumeText = requestBody.toString().trim();

            String response = "";
            if (isPost && userEmail != null && !resumeText.isEmpty()) {
                // Save and improve resume
                saveResume(userEmail, resumeText);
                String improved = improveResume(resumeText);
                response = "HTTP/1.1 200 OK\r\nContent-Type: text/plain\r\n\r\n" + improved;
            } else if (!isPost && userEmail != null) {
                // Get existing resume
                String original = getResume(userEmail);
                if (original != null) {
                    response = "HTTP/1.1 200 OK\r\nContent-Type: text/plain\r\n\r\n" + original;
                } else {
                    response = "HTTP/1.1 404 Not Found\r\nContent-Type: text/plain\r\n\r\nResume not found.";
                }
            } else {
                response = "HTTP/1.1 400 Bad Request\r\nContent-Type: text/plain\r\n\r\nInvalid request.";
            }
            out.write(response);
            out.flush();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Entry point
    public static void main(String[] args) {
        try {
            ResumeImproverBackend backend = new ResumeImproverBackend();
            backend.startServer(8080);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}