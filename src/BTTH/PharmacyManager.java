package BTTH;

import java.sql.*;
import DBContext.connectionMySql_BTTH;

public class PharmacyManager {

    // Bước 1: Cập nhật kho
    public void updateMedicineStock(int id, int addedQuantity) {
        String sql = "UPDATE medicines SET stock = stock + ? WHERE id = ?";
        try (Connection conn = connectionMySql_BTTH.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, addedQuantity);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
            System.out.println("Cập nhật kho thành công!");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // Bước 2: Tìm thuốc theo giá
    public void findMedicinesByPriceRange(double min, double max) {
        String sql = "SELECT * FROM medicines WHERE price BETWEEN ? AND ?";
        try (Connection conn = connectionMySql_BTTH.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, min);
            pstmt.setDouble(2, max);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    System.out.println("Thuốc: " + rs.getString("name") + " - Giá: " + rs.getDouble("price"));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // Bước 3: Tổng tiền đơn (OUT Parameter)
    public void calculateTotal(int p_id) {
        String sql = "{call CalculatePrescriptionTotal(?, ?)}";
        try (Connection conn = connectionMySql_BTTH.getConnection();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            cstmt.setInt(1, p_id);
            cstmt.registerOutParameter(2, Types.DECIMAL);
            cstmt.execute();
            System.out.println("Tổng tiền đơn " + p_id + ": " + cstmt.getDouble(2));
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // Bước 4: Doanh thu ngày (IN/OUT Parameter)
    public void getRevenue(String date) {
        String sql = "{call GetDailyRevenue(?, ?)}";
        try (Connection conn = connectionMySql_BTTH.getConnection();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            cstmt.setDate(1, Date.valueOf(date));
            cstmt.registerOutParameter(2, Types.DECIMAL);
            cstmt.execute();
            System.out.println("Doanh thu ngày " + date + ": " + cstmt.getDouble(2));
        } catch (SQLException e) { e.printStackTrace(); }
    }
}