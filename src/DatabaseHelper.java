import java.sql.*;
import java.time.LocalDate;

public class DatabaseHelper {

    
    private static final String URL  = "jdbc:mysql://localhost:3306/employmentdb?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "Password_here";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL driver not found", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

   
    public static int insertApplicant(String fullName,
                                      String contactNumber,
                                      String education,
                                      LocalDate dateAvailable,
                                      String salary) throws SQLException {

        String sql = "INSERT INTO ApplicantTable " +
                     "(full_name, contact_number, highest_education, date_available, salary) " +
                     "VALUES (?,?,?,?,?)";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, fullName);
            ps.setString(2, contactNumber);
            ps.setString(3, education);
            ps.setDate(4, Date.valueOf(dateAvailable));
            ps.setString(5, salary);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
            throw new SQLException("No generated key returned for ApplicantTable");
        }
    }

   
    public static void insertEmployment(int applicantId,
                                        String position,
                                        String authorizedYN,
                                        String relativesYN,
                                        String relativesDetails) throws SQLException {

        String sql = "INSERT INTO EmploymentTable " +
                     "(applicant_id, position, authorized_to_work, relatives_working_here, relatives_details) " +
                     "VALUES (?,?,?,?,?)";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, applicantId);
            ps.setString(2, position == null ? "" : position.trim());
            ps.setString(3, authorizedYN);          // 'YES' or 'NO'
            ps.setString(4, relativesYN);           // 'YES' or 'NO'
            if (relativesDetails == null || relativesDetails.isBlank())
                ps.setNull(5, Types.VARCHAR);
            else
                ps.setString(5, relativesDetails.trim());

            ps.executeUpdate();
        }
    }
}




