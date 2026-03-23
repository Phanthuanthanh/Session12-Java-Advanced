package b2;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import DBContext.connectionMySql;

/**
 * 1. Tại sao setDouble(), setInt() giúp tránh lỗi định dạng hệ điều hành?
 * - Khi nối chuỗi, Java tự ép kiểu số sang String dựa trên Locale (vùng miền),
 * dẫn đến việc số 37.5 bị biến thành "37,5" (dấu phẩy) gây lỗi cú pháp SQL.
 * - Các phương thức setDouble(), setInt() truyền dữ liệu dưới dạng giá trị nguyên bản (binary).
 * - Driver JDBC và Database sẽ tự hiểu giá trị số thực mà không quan tâm đến dấu chấm hay dấu phẩy.
 * 2. Lợi ích:
 * - Code chạy ổn định trên mọi máy tính (Việt Nam, Pháp, Mỹ...) mà không cần cấu hình lại hệ thống.
 * - Đảm bảo tính toàn vẹn dữ liệu, tránh việc nhập nhầm ký tự không phải là số vào Database.
 */

public class VitalsUpdateModule {

    public void updateVitals(int patientId, double temp, int heartRate) {
        Connection conn = connectionMySql.connectionMySql();
        String sql = "UPDATE Vitals SET temperature = ?, heart_rate = ? WHERE p_id = ?";

        if (conn != null) {
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setDouble(1, temp);
                pstmt.setInt(2, heartRate);
                pstmt.setInt(3, patientId);

                int rowsAffected = pstmt.executeUpdate();

                if (rowsAffected > 0) {
                    System.out.println("Cập nhật thành công");
                } else {
                    System.out.println("Không tìm thấy ID bệnh nhân");
                }

            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                try {
                    if (conn != null) conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
