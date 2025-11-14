package tasktrackersystem;

import Config.config;
import java.util.*;

public class TASKTRACKERSYSTEM{

    // ----------- VIEW ALL USERS ----------- 
    public static void viewAllUsers() {
        config db = new config();
        String query = "SELECT * FROM tbl_users";
        List<Map<String, Object>> records = db.fetchRecords(query);

        if (records.isEmpty()) {
            System.out.println("\nNo users found.");
            return;
        }

        System.out.println("\n===================== USER LIST =====================");
        System.out.printf("%-5s │ %-20s │ %-25s │ %-12s │ %-10s%n",
                "ID", "Name", "Email", "Role", "Status");
        System.out.println("------------------------------------------------------");

        records.forEach((row) -> {
            System.out.printf("%-5s │ %-20s │ %-25s │ %-12s │ %-10s%n",
                    row.get("u_id"),
                    row.get("u_name"),
                    row.get("u_email"),
                    row.get("u_type"),
                    row.get("u_status"));
        });
        System.out.println("------------------------------------------------------");
    }

    // ----------- VIEW PROJECTS ----------- 
    public static void viewProjects() {
        config db = new config();
        String query = "SELECT * FROM tbl_projects";
        List<Map<String, Object>> records = db.fetchRecords(query);

        if (records.isEmpty()) {
            System.out.println("\nNo projects found.");
            return;
        }

        System.out.println("\n===================== PROJECT LIST =====================");
        System.out.printf("%-5s │ %-20s │ %-20s │ %-15s │ %-15s%n",
                "ID", "Name", "Status", "Created By", "Assigned To");
        System.out.println("---------------------------------------------------------------");

        records.forEach((row) -> {
            System.out.printf("%-5s │ %-20s │ %-20s │ %-15s │ %-15s%n",
                    row.get("p_id"),
                    row.get("p_name"),
                    row.get("p_status"),
                    row.get("p_created_by"),
                    row.get("p_assigned_to") == null ? "Unassigned" : row.get("p_assigned_to"));
        });
        System.out.println("---------------------------------------------------------------");
    }

    // ----------- VIEW TASKS ----------- 
    public static void viewTasks() {
        config db = new config();
        String query = "SELECT * FROM tbl_tasks";
        List<Map<String, Object>> records = db.fetchRecords(query);

        if (records.isEmpty()) {
            System.out.println("\nNo tasks found.");
            return;
        }

        System.out.println("\n===================== TASK LIST =====================");
        System.out.printf("%-5s │ %-20s │ %-20s │ %-15s │ %-10s%n",
                "ID", "Name", "Project", "Assigned To", "Status");
        System.out.println("------------------------------------------------------");

        records.forEach((row) -> {
            System.out.printf("%-5s │ %-20s │ %-20s │ %-15s │ %-10s%n",
                    row.get("t_id"),
                    row.get("t_name"),
                    row.get("t_project"),
                    row.get("t_assigned_to") == null ? "Unassigned" : row.get("t_assigned_to"),
                    row.get("t_status"));
        });
        System.out.println("------------------------------------------------------");
    }

    // ----------- EMAIL VALIDATION -----------
    public static boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        return email.matches(emailRegex);
    }

    // ============================================================== 
    // MAIN MENU
    // ============================================================== 
    public static void main(String[] args) {
        config.connectDB(); 
        config db = new config();
        Scanner sc = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n====== TASK TRACKER SYSTEM ======");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");
            int option = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (option) {

                // ===================== LOGIN =======================
                case 1:
                    System.out.print("Enter Email: ");
                    String email = sc.nextLine();
                    System.out.print("Enter Password: ");
                    String pass = sc.nextLine();

                    // Check if email exists
                    String checkEmailSQL = "SELECT * FROM tbl_users WHERE u_email = ?";
                    List<Map<String, Object>> checkEmail = db.fetchRecords(checkEmailSQL, email);

                    if (checkEmail.isEmpty()) {
                        System.out.println("\nEmail not found. Please try again.");
                        break;
                    }

                    // Check password
                    String sql = "SELECT * FROM tbl_users WHERE u_email = ? AND u_pass = ?";
                    List<Map<String, Object>> userData = db.fetchRecords(sql, email, pass);

                    if (userData.isEmpty()) {
                        System.out.println("\nIncorrect password. Please try again.");
                        break;
                    }

                    // Get user found
                    Map<String, Object> user = userData.get(0);
                    String role = user.get("u_type").toString();
                    String status = user.get("u_status").toString();

                    if (status.equalsIgnoreCase("Pending")) {
                        System.out.println("Account pending approval. Contact admin.");
                        break;
                    }

                    System.out.println("\nWelcome, " + user.get("u_name") + " (" + role + ")");

                    // ================= ADMIN DASHBOARD =================
                    if (role.equalsIgnoreCase("Admin")) {
                        boolean adminLoggedIn = true;

                        while (adminLoggedIn) {
                            System.out.println("\n--- ADMIN DASHBOARD ---");
                            System.out.println("1. View All Users");
                            System.out.println("2. Approve Accounts");
                            System.out.println("3. View Projects");
                            System.out.println("4. Add Project");
                            System.out.println("5. View Tasks");
                            System.out.println("6. Logout");
                            System.out.println("7. Delete User");
                            System.out.println("8. Delete Project");
                            System.out.print("Select option: ");
                            int adminOpt = sc.nextInt();
                            sc.nextLine();

                            switch (adminOpt) {
                                case 1:
                                    viewAllUsers();
                                    break;

                                case 2:
                                    viewAllUsers();
                                    System.out.print("Enter User ID to approve: ");
                                    int id = sc.nextInt();
                                    sc.nextLine();
                                    String upd = "UPDATE tbl_users SET u_status = 'Approved' WHERE u_id = ?";
                                    db.updateRecord(upd, id);
                                    break;

                                case 3:
                                    viewProjects();
                                    break;

                                case 4:
                                    System.out.print("Enter Project Name: ");
                                    String pname = sc.nextLine();
                                    System.out.print("Enter Description: ");
                                    String desc = sc.nextLine();
                                    String ins = "INSERT INTO tbl_projects(p_name, p_description, p_status, p_created_by) VALUES (?, ?, ?, ?)";
                                    db.addRecord(ins, pname, desc, "Ongoing", user.get("u_name"));
                                    break;

                                case 5:
                                    viewTasks();
                                    break;

                                case 6:
                                    System.out.println("Logging out...");
                                    adminLoggedIn = false;
                                    break;

                                case 7:
                                    viewAllUsers();
                                    System.out.print("Enter User ID to delete: ");
                                    int deleteUserId = sc.nextInt();
                                    sc.nextLine();
                                    String deleteUserSQL = "DELETE FROM tbl_users WHERE u_id = ?";
                                    db.updateRecord(deleteUserSQL, deleteUserId);
                                    System.out.println("User deleted successfully.");
                                    break;

                                case 8:
                                    viewProjects();
                                    System.out.print("Enter Project ID to delete: ");
                                    int deleteProjectId = sc.nextInt();
                                    sc.nextLine();
                                    String deleteProjectSQL = "DELETE FROM tbl_projects WHERE p_id = ?";
                                    db.updateRecord(deleteProjectSQL, deleteProjectId);
                                    System.out.println("Project deleted successfully.");
                                    break;

                                default:
                                    System.out.println("Invalid option. Please try again.");
                            }
                        }
                    }

                    // ================= MANAGER DASHBOARD =================
                    else if (role.equalsIgnoreCase("Manager")) {
                        boolean managerLoggedIn = true;

                        while (managerLoggedIn) {
                            System.out.println("\n--- MANAGER DASHBOARD ---");
                            System.out.println("1. View Projects");
                            System.out.println("2. Add Task");
                            System.out.println("3. Assign Task to Employee");
                            System.out.println("4. Assign Project to Employee");
                            System.out.println("5. Delete Task");
                            System.out.println("6. Logout");
                            System.out.print("Select option: ");
                            int managerOpt = sc.nextInt();
                            sc.nextLine();

                            switch (managerOpt) {
                                case 1:
                                    viewProjects();
                                    break;

                                case 2:
                                    System.out.print("Enter Task Name: ");
                                    String tname = sc.nextLine();
                                    System.out.print("Enter Project Name: ");
                                    String tproj = sc.nextLine();
                                    System.out.print("Enter Deadline (YYYY-MM-DD): ");
                                    String deadline = sc.nextLine();
                                    String addTask = "INSERT INTO tbl_tasks(t_name, t_project, t_deadline, t_status) VALUES (?, ?, ?, ?)";
                                    db.addRecord(addTask, tname, tproj, deadline, "Pending");
                                    break;

                                case 3:
                                    viewTasks();
                                    viewAllUsers();
                                    System.out.print("Enter Task ID to assign: ");
                                    int tid = sc.nextInt();
                                    System.out.print("Enter Employee ID: ");
                                    int empid = sc.nextInt();
                                    sc.nextLine();

                                    String empSQL = "SELECT u_name FROM tbl_users WHERE u_id = ? AND u_type = 'Employee'";
                                    List<Map<String, Object>> empData = db.fetchRecords(empSQL, empid);

                                    if (empData.isEmpty()) {
                                        System.out.println("Invalid Employee ID.");
                                    } else {
                                        String empName = empData.get(0).get("u_name").toString();
                                        String assign = "UPDATE tbl_tasks SET t_assigned_to = ? WHERE t_id = ?";
                                        db.updateRecord(assign, empName, tid);
                                        System.out.println("Assigned task to " + empName);
                                    }
                                    break;

                                case 4:  // Assign Project
                                    viewProjects();
                                    viewAllUsers();
                                    System.out.print("Enter Project ID to assign: ");
                                    int pid = sc.nextInt();
                                    System.out.print("Enter Employee ID: ");
                                    int empProjId = sc.nextInt();
                                    sc.nextLine();

                                    String empProjSQL = "SELECT u_name FROM tbl_users WHERE u_id = ? AND u_type = 'Employee'";
                                    List<Map<String, Object>> empProjData = db.fetchRecords(empProjSQL, empProjId);

                                    if (empProjData.isEmpty()) {
                                        System.out.println("Invalid Employee ID.");
                                    } else {
                                        String empName = empProjData.get(0).get("u_name").toString();
                                        String assignProjSQL = "UPDATE tbl_projects SET p_assigned_to = ? WHERE p_id = ?";
                                        db.updateRecord(assignProjSQL, empName, pid);
                                        System.out.println("Assigned project to " + empName);
                                    }
                                    break;

                                case 5:
                                    viewTasks();
                                    System.out.print("Enter Task ID to delete: ");
                                    int deleteTaskId = sc.nextInt();
                                    sc.nextLine();
                                    String deleteTaskSQL = "DELETE FROM tbl_tasks WHERE t_id = ?";
                                    db.updateRecord(deleteTaskSQL, deleteTaskId);
                                    System.out.println("Task deleted successfully.");
                                    break;

                                case 6:
                                    System.out.println("Logging out...");
                                    managerLoggedIn = false;
                                    break;

                                default:
                                    System.out.println("Invalid option. Please try again.");
                            }
                        }
                    }

                    // ================= EMPLOYEE DASHBOARD =================
                    else if (role.equalsIgnoreCase("Employee")) {
                        boolean employeeLoggedIn = true;

                        while (employeeLoggedIn) {
                            System.out.println("\n--- EMPLOYEE DASHBOARD ---");
                            System.out.println("1. View Assigned Tasks");
                            System.out.println("2. Update Task Status");
                            System.out.println("3. View Assigned Projects");
                            System.out.println("4. Update Project Status");
                            System.out.println("5. Logout");
                            System.out.print("Select option: ");
                            int empOpt = sc.nextInt();
                            sc.nextLine();

                            switch (empOpt) {
                                case 1:
                                    String taskSQL = "SELECT * FROM tbl_tasks WHERE t_assigned_to = ?";
                                    List<Map<String, Object>> myTasks = db.fetchRecords(taskSQL, user.get("u_name"));
                                    if (myTasks.isEmpty()) {
                                        System.out.println("No assigned tasks.");
                                    } else {
                                        System.out.println("\n--- My Tasks ---");
                                        myTasks.forEach((row) -> {
                                            System.out.println("Task ID: " + row.get("t_id") + ", Name: " + row.get("t_name") + ", Status: " + row.get("t_status"));
                                        });
                                    }
                                    break;

                                case 2:
                                    System.out.print("Enter Task ID to update: ");
                                    int uptask = sc.nextInt();
                                    sc.nextLine();
                                    System.out.println("1 - Completed");
                                    System.out.println("2 - In Progress");
                                    System.out.print("Choice: ");
                                    int choice = sc.nextInt();
                                    sc.nextLine();
                                    String newStatus = (choice == 1) ? "Completed" : "In Progress";

                                    String upts = "UPDATE tbl_tasks SET t_status = ? WHERE t_id = ?";
                                    db.updateRecord(upts, newStatus, uptask);
                                    System.out.println("Task updated successfully.");
                                    break;

                                case 3:
                                    String projSQL = "SELECT * FROM tbl_projects WHERE p_assigned_to = ?";
                                    List<Map<String, Object>> myProjects = db.fetchRecords(projSQL, user.get("u_name"));
                                    if (myProjects.isEmpty()) {
                                        System.out.println("No assigned projects.");
                                    } else {
                                        System.out.println("\n--- My Projects ---");
                                        myProjects.forEach((row) -> {
                                            System.out.println("Project ID: " + row.get("p_id") + ", Name: " + row.get("p_name") + ", Status: " + row.get("p_status"));
                                        });
                                    }
                                    break;

                                case 4:
                                    System.out.print("Enter Project ID to update: ");
                                    int upProjId = sc.nextInt();
                                    sc.nextLine();
                                    System.out.println("1 - Ongoing");
                                    System.out.println("2 - Completed");
                                    System.out.print("Choice: ");
                                    int projChoice = sc.nextInt();
                                    sc.nextLine();
                                    String projStatus = (projChoice == 1) ? "Ongoing" : "Completed";

                                    String updProjSQL = "UPDATE tbl_projects SET p_status = ? WHERE p_id = ?";
                                    db.updateRecord(updProjSQL, projStatus, upProjId);
                                    System.out.println("Project status updated successfully.");
                                    break;

                                case 5:
                                    employeeLoggedIn = false;
                                    break;

                                default:
                                    System.out.println("Invalid option. Try again.");
                            }
                        }
                    }
                    break;

                // ======================= REGISTER ========================
                case 2:
                    System.out.println("\n===== Register New User =====");
                    System.out.print("Enter Name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter Email: ");
                    String regEmail = sc.nextLine();

                    // Validate email format
                    if (!isValidEmail(regEmail)) {
                        System.out.println("Invalid email format. Registration cannot proceed.");
                        break;
                    }

                    // Check if email already exists
                    String emailCheckSQL = "SELECT * FROM tbl_users WHERE u_email = ?";
                    List<Map<String, Object>> existingUser = db.fetchRecords(emailCheckSQL, regEmail);

                    if (!existingUser.isEmpty()) {
                        System.out.println("Email already in use. Please try a different one.");
                        break;
                    }

                    System.out.print("Enter Password: ");
                    String regPassword = sc.nextLine();

                    System.out.println("\nSelect Role:");
                    System.out.println("1 - Admin");
                    System.out.println("2 - Manager");
                    System.out.println("3 - Employee");
                    System.out.print("Enter choice: ");
                    int roleChoiceNum = sc.nextInt();
                    sc.nextLine();

                    String roleChoice = "";
                    switch (roleChoiceNum) {
                        case 1: roleChoice = "Admin"; break;
                        case 2: roleChoice = "Manager"; break;
                        case 3: roleChoice = "Employee"; break;
                        default:
                            System.out.println("Invalid role. Defaulting to Employee.");
                            roleChoice = "Employee";
                    }

                    String defaultStatus = "Pending";

                    String insertSQL = "INSERT INTO tbl_users (u_name, u_email, u_pass, u_type, u_status) VALUES (?, ?, ?, ?, ?)";
                    db.addRecord(insertSQL, name, regEmail, regPassword, roleChoice, defaultStatus);

                    System.out.println("Registration successful! Your account is pending approval.");
                    break;

                case 3:
                    System.out.println("Exiting...");
                    running = false;
                    break;

                default:
                    System.out.println("Invalid option. Please try again.");
            }

            // Only ask to continue if not exiting
            if (running) {
                System.out.print("\nWould you like to try again? (Y/N): ");
                char again = sc.next().charAt(0);
                sc.nextLine();
                if (again != 'Y' && again != 'y') {
                    running = false;
                }
            }
        }

        sc.close();
        System.out.println("Program terminated.");
    }
}
