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

            int choice = Integer.parseInt(sc.nextLine());
            switch (choice) {
                case 1: showPatients(); break;
                case 2: addPatient(); break;
                case 3: updateMedicalRecord(); break;
                case 4: dischargeAndFee(); break;
                case 5: System.exit(0);
                default: System.out.println("Lựa chọn không hợp lệ");
            }
        }
    }
    private static void showPatients() {
        String sql = "SELECT * FROM Patients";
        try (Connection conn = connectionMySql.connectionMySql();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\nDANH SÁCH BỆNH NHÂN NỘI TRÚ");
            System.out.printf("%-10s %-20s %-10s %-20s\n", "Mã BN", "Họ Tên", "Tuổi", "Khoa Điều Trị");
            while (rs.next()) {
                System.out.printf("%-10d %-20s %-10d %-20s\n",
                        rs.getInt("id"), rs.getString("name"), rs.getInt("age"), rs.getString("department"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private static void addPatient() {
        System.out.print("Nhập tên bệnh nhân (Ví dụ: L'Oréal): ");
        String name = sc.nextLine();
        System.out.print("Nhập tuổi: ");
        int age = Integer.parseInt(sc.nextLine());
        System.out.print("Nhập khoa: ");
        String dept = sc.nextLine();

        String sql = "INSERT INTO Patients(name, age, department) VALUES(?, ?, ?)";
        try (Connection conn = connectionMySql.connectionMySql();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            pstmt.setInt(2, age);
            pstmt.setString(3, dept);
            pstmt.executeUpdate();
            System.out.println("Tiếp nhận bệnh nhân thành công");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private static void updateMedicalRecord() {
        System.out.print("Nhập ID bệnh nhân cần cập nhật: ");
        int id = Integer.parseInt(sc.nextLine());
        System.out.print("Nhập thông tin bệnh lý mới: ");
        String record = sc.nextLine();

        String sql = "UPDATE Patients SET medical_record = ? WHERE id = ?";
        try (Connection conn = connectionMySql.connectionMySql();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, record);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
            System.out.println("Cập nhật bệnh án thành công");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private static void dischargeAndFee() {
        System.out.print("Nhập ID bệnh nhân xuất viện: ");
        int id = Integer.parseInt(sc.nextLine());

        String sql = "{call CALCULATE_DISCHARGE_FEE(?, ?)}";
        try (Connection conn = connectionMySql.connectionMySql();
             CallableStatement cstmt = conn.prepareCall(sql)) {

            cstmt.setInt(1, id);
            cstmt.registerOutParameter(2, Types.DECIMAL);
            cstmt.execute();

            double totalFee = cstmt.getDouble(2);
            System.out.println("Tổng viện phí cần thanh toán: " + totalFee + " VNĐ");
            System.out.println("Bệnh nhân đã làm thủ tục xuất viện");
        } catch (SQLException e) { e.printStackTrace(); }
    }
}
