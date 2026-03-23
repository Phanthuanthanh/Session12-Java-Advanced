package b3;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;
import DBContext.connectionMySql;

/**
 * 1. Tại sao bắt buộc phải gọi registerOutParameter() trước khi thực thi?
 * - JDBC cần biết trước kiểu dữ liệu của tham số đầu ra (OUT parameter) để cấp phát bộ nhớ
 * và ánh xạ (mapping) chính xác giữa kiểu dữ liệu SQL và kiểu dữ liệu Java
 * - Nếu không đăng ký, Driver sẽ không biết vị trí đó dùng để nhận giá trị trả về, dẫn đến lỗi
 * 2. Tham số DECIMAL trong SQL tương ứng với hằng số nào trong Java
 * - Nếu trong SQL là DECIMAL hoặc NUMERIC, trong Java ta phải đăng ký bằng hằng số: java.sql.Types.DECIMAL
 */

public class SurgeryFeeModule {

    public void getSurgeryFee(int surgeryId) {
        Connection conn = connectionMySql.connectionMySql();
        String sql = "{call GET_SURGERY_FEE(?, ?)}";

        if (conn != null) {
            try (CallableStatement cstmt = conn.prepareCall(sql)) {

                cstmt.setInt(1, surgeryId);
                cstmt.registerOutParameter(2, Types.DECIMAL);
                cstmt.execute();

                double totalCost = cstmt.getDouble(2);

                System.out.println("Chi phí phẫu thuật cho ca " + surgeryId + " là: " + totalCost);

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
