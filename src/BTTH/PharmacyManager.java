package BTTH;

import java.sql.*;
import DBContext.connectionMySql_BTTH;

public class PharmacyManager {

    // Bước 1: Cập nhật kho
    public void updateMedicineStock(int id, int addedQuantity) {
        if (id <= 0) {
            System.out.println("ID thuốc phải > 0");
            return;
        }
        if (addedQuantity < 0) {
            System.out.println("Số lượng không thể âm");
            return;
        }
        
        String sql = "UPDATE medicines SET stock = stock + ? WHERE id = ?";
        try (Connection conn = connectionMySql_BTTH.getConnection()) {
            
            if (conn == null) {
                System.out.println("Không thể kết nối đến database");
                return;
            }
            
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, addedQuantity);
                pstmt.setInt(2, id);
                int rowsAffected = pstmt.executeUpdate();
                
                if (rowsAffected > 0) {
                    System.out.println("Cập nhật kho thành công! (ID: " + id + ", +Qty: " + addedQuantity + ")");
                } else {
                    System.out.println("Không tìm thấy ID thuốc " + id);
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi SQL: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Bước 2: Tìm thuốc theo giá
    public void findMedicinesByPriceRange(double min, double max) {
        if (min < 0 || max < 0) {
            System.out.println("Giá không thể âm");
            return;
        }
        if (min > max) {
            System.out.println("Giá min phải <= giá max");
            return;
        }
        
        String sql = "SELECT * FROM medicines WHERE price BETWEEN ? AND ?";
        try (Connection conn = connectionMySql_BTTH.getConnection()) {
            
            if (conn == null) {
                System.out.println("Không thể kết nối đến database");
                return;
            }
            
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setDouble(1, min);
                pstmt.setDouble(2, max);
                try (ResultSet rs = pstmt.executeQuery()) {
                    boolean found = false;
                    while (rs.next()) {
                        if (!found) {
                            System.out.println("Danh sách thuốc từ " + min + " đến " + max + ":");
                            found = true;
                        }
                        System.out.println("  - " + rs.getString("name") + " (ID: " + rs.getInt("id") + "): " + rs.getDouble("price") + " VNĐ");
                    }
                    if (!found) {
                        System.out.println("ℹKhông tìm thấy thuốc trong khoảng giá " + min + " - " + max);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi SQL: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Bước 3: Tổng tiền đơn (OUT Parameter)
    public void calculateTotal(int p_id) {
        if (p_id <= 0) {
            System.out.println("ID đơn thuốc phải > 0");
            return;
        }
        
        String sql = "{call CalculatePrescriptionTotal(?, ?)}";
        try (Connection conn = connectionMySql_BTTH.getConnection()) {
            
            if (conn == null) {
                System.out.println("Không thể kết nối đến database");
                return;
            }
            
            try (CallableStatement cstmt = conn.prepareCall(sql)) {
                cstmt.setInt(1, p_id);
                cstmt.registerOutParameter(2, Types.DECIMAL);
                cstmt.execute();
                
                double total = cstmt.getDouble(2);
                if (total >= 0) {
                    System.out.println("Tổng tiền đơn " + p_id + ": " + total + " VNĐ");
                } else {
                    System.out.println("Không tìm thấy đơn thuốc ID " + p_id);
                }
            }
        } catch (SQLException e) {
            System.out.println("Lỗi SQL: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Bước 4: Doanh thu ngày (IN/OUT Parameter)
    public void getRevenue(String date) {
        if (date == null || date.trim().isEmpty()) {
            System.out.println("Ngày không được để trống");
            return;
        }
        
        String sql = "{call GetDailyRevenue(?, ?)}";
        try (Connection conn = connectionMySql_BTTH.getConnection()) {
            
            if (conn == null) {
                System.out.println("Không thể kết nối đến database");
                return;
            }
            
            try (CallableStatement cstmt = conn.prepareCall(sql)) {
                cstmt.setDate(1, Date.valueOf(date));
                cstmt.registerOutParameter(2, Types.DECIMAL);
                cstmt.execute();
                
                double revenue = cstmt.getDouble(2);
                System.out.println("Doanh thu ngày " + date + ": " + revenue + " VNĐ");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Định dạng ngày không hợp lệ (yyyy-mm-dd)");
        } catch (SQLException e) {
            System.out.println("Lỗi SQL: " + e.getMessage());
            e.printStackTrace();
        }
    }
}