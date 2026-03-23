package b5;

import java.sql.*;
import java.util.Scanner;
import DBContext.connectionMySql;

public class RHMS_Application {

    private static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\nHỆ THỐNG QUẢN LÝ NỘI TRÚ RIKKEI-HOSPITAL (RHMS)");
            System.out.println("1. Danh sách bệnh nhân");
            System.out.println("2. Tiếp nhận bệnh nhân mới");
            System.out.println("3. Cập nhật bệnh án");
            System.out.println("4. Xuất viện & Tính phí");
            System.out.println("5. Thoát");
            System.out.print("Chọn chức năng (1-5): ");

            try {
                int choice = Integer.parseInt(sc.nextLine());
                switch (choice) {
                    case 1: showPatients(); break;
                    case 2: addPatient(); break;
                    case 3: updateMedicalRecord(); break;
                    case 4: dischargeAndFee(); break;
                    case 5: System.exit(0);
                    default: System.out.println("Lựa chọn không hợp lệ (1-5)");
                }
            } catch (NumberFormatException e) {
                System.out.println("Vui lòng nhập số hợp lệ");
            }
        }
    }
    private static void showPatients() {
        String sql = "SELECT * FROM Patients";
        try (Connection conn = connectionMySql.connectionMySql()) {
            
            if (conn == null) {
                System.out.println("Không thể kết nối đến database");
                return;
            }
            
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                System.out.println("\nDANH SÁCH BỆNH NHÂN NỘI TRÚ");
                System.out.printf("%-10s %-20s %-10s %-20s\n", "Mã BN", "Họ Tên", "Tuổi", "Khoa Điều Trị");
                boolean found = false;
                while (rs.next()) {
                    found = true;
                    System.out.printf("%-10d %-20s %-10d %-20s\n",
                            rs.getInt("id"), rs.getString("name"), rs.getInt("age"), rs.getString("department"));
                }
                if (!found) {
                    System.out.println("Không có bệnh nhân nào trong hệ thống");
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi SQL: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void addPatient() {
        try {
            System.out.print("Nhập tên bệnh nhân (Ví dụ: L'Oréal): ");
            String name = sc.nextLine().trim();
            
            if (name.isEmpty()) {
                System.out.println("Tên bệnh nhân không được để trống");
                return;
            }
            
            System.out.print("Nhập tuổi: ");
            int age = Integer.parseInt(sc.nextLine());
            
            if (age <= 0 || age > 150) {
                System.out.println("Tuổi phải từ 1 đến 150");
                return;
            }
            
            System.out.print("Nhập khoa: ");
            String dept = sc.nextLine().trim();
            
            if (dept.isEmpty()) {
                System.out.println("Khoa không được để trống");
                return;
            }

            String sql = "INSERT INTO Patients(name, age, department) VALUES(?, ?, ?)";
            try (Connection conn = connectionMySql.connectionMySql()) {
                
                if (conn == null) {
                    System.out.println("Không thể kết nối đến database");
                    return;
                }
                
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, name);
                    pstmt.setInt(2, age);
                    pstmt.setString(3, dept);
                    pstmt.executeUpdate();
                    System.out.println("Tiếp nhận bệnh nhân thành công (Tên: " + name + ", Tuổi: " + age + ")");
                }
            } catch (SQLException e) {
                System.out.println("Lỗi SQL: " + e.getMessage());
                e.printStackTrace();
            }
        } catch (NumberFormatException e) {
            System.out.println("Tuổi phải là số nguyên hợp lệ");
        }
    }

    private static void updateMedicalRecord() {
        try {
            System.out.print("Nhập ID bệnh nhân cần cập nhật: ");
            int id = Integer.parseInt(sc.nextLine());
            
            if (id <= 0) {
                System.out.println("ID bệnh nhân phải > 0");
                return;
            }
            
            System.out.print("Nhập thông tin bệnh lý mới: ");
            String record = sc.nextLine().trim();
            
            if (record.isEmpty()) {
                System.out.println("Thông tin bệnh lý không được để trống");
                return;
            }

            String sql = "UPDATE Patients SET medical_record = ? WHERE id = ?";
            try (Connection conn = connectionMySql.connectionMySql()) {
                
                if (conn == null) {
                    System.out.println("Không thể kết nối đến database");
                    return;
                }
                
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, record);
                    pstmt.setInt(2, id);
                    int rowsAffected = pstmt.executeUpdate();
                    
                    if (rowsAffected > 0) {
                        System.out.println("Cập nhật bệnh án ID " + id + " thành công");
                    } else {
                        System.out.println("Lỗi: Không tìm thấy bệnh nhân ID " + id);
                    }
                }
            } catch (SQLException e) {
                System.out.println("Lỗi SQL: " + e.getMessage());
                e.printStackTrace();
            }
        } catch (NumberFormatException e) {
            System.out.println("ID phải là số nguyên hợp lệ");
        }
    }

    private static void dischargeAndFee() {
        try {
            System.out.print("Nhập ID bệnh nhân xuất viện: ");
            int id = Integer.parseInt(sc.nextLine());
            
            if (id <= 0) {
                System.out.println("ID bệnh nhân phải > 0");
                return;
            }

            String sql = "{call CALCULATE_DISCHARGE_FEE(?, ?)}";
            try (Connection conn = connectionMySql.connectionMySql()) {
                
                if (conn == null) {
                    System.out.println("Không thể kết nối đến database");
                    return;
                }
                
                try (CallableStatement cstmt = conn.prepareCall(sql)) {
                    cstmt.setInt(1, id);
                    cstmt.registerOutParameter(2, Types.DECIMAL);
                    cstmt.execute();

                    double totalFee = cstmt.getDouble(2);
                    
                    if (totalFee >= 0) {
                        System.out.println("Tổng viện phí cần thanh toán: " + totalFee + " VNĐ");
                        System.out.println("Bệnh nhân ID " + id + " đã làm thủ tục xuất viện");
                    } else {
                        System.out.println("Lỗi: Không tìm thấy bệnh nhân ID " + id);
                    }
                }
            } catch (SQLException e) {
                System.out.println("Lỗi SQL: " + e.getMessage());
                e.printStackTrace();
            }
        } catch (NumberFormatException e) {
            System.out.println("ID phải là số nguyên hợp lệ");
        }
    }
}
