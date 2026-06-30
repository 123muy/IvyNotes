import java.sql.*;

public class DbCheck {
    public static void main(String[] args) throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        Connection conn = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/chunteng?useUnicode=true&serverTimezone=Asia/Shanghai",
            "root", "123456");
        
        Statement st = conn.createStatement();
        ResultSet rs;
        
        System.out.println("=== note: id,status,user_id,title,type ===");
        rs = st.executeQuery("SELECT id, status, user_id, title, type FROM note LIMIT 5");
        while (rs.next()) {
            System.out.printf("id=%d status=%d user_id=%d title=%s type=%s%n",
                rs.getLong(1), rs.getInt(2), rs.getLong(3), rs.getString(4), rs.getString(5));
        }
        rs.close();
        
        System.out.println("\n=== note status distribution ===");
        rs = st.executeQuery("SELECT status, COUNT(*) FROM note GROUP BY status");
        while (rs.next()) {
            System.out.printf("status=%d count=%d%n", rs.getInt(1), rs.getLong(2));
        }
        rs.close();
        
        System.out.println("\n=== sys_user ===");
        rs = st.executeQuery("SELECT id, username, status, real_name FROM sys_user LIMIT 5");
        while (rs.next()) {
            System.out.printf("id=%d username=%s status=%d real_name=%s%n",
                rs.getLong(1), rs.getString(2), rs.getInt(3), rs.getString(4));
        }
        rs.close();
        
        System.out.println("\n=== Simulated MyBatis-Plus: WHERE status=1 LIMIT 10 ===");
        rs = st.executeQuery("SELECT id,title,status,user_id FROM note WHERE status=1 ORDER BY create_time DESC LIMIT 10");
        int cnt = 0;
        while (rs.next()) { cnt++; }
        System.out.printf("Records returned: %d%n", cnt);
        rs.close();
        
        st.close();
        conn.close();
    }
}