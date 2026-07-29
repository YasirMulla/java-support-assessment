public class ReportDAO {

    private DataSource dataSource;

    public List<ReportEntry> fetchMonthlyReport(String accountId,
                                                int month, int year)
                                                throws SQLException {

        List<ReportEntry> entries = new ArrayList<>();

        // FIX: I have used try-with-resources to automatically close Connection and PreparedStatement.
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT * FROM report_entries " +
                 "WHERE account_id = ? AND MONTH(entry_date) = ? " +
                 "AND YEAR(entry_date) = ?")) {

            ps.setString(1, accountId);
            ps.setInt(2, month);
            ps.setInt(3, year);

            // FIX: I have used try-with-resources to automatically close ResultSet.
            try (ResultSet rs = ps.executeQuery()) {

                // FIX: Declare the entries list only once to avoid duplicate variable declaration
// and unnecessary variable shadowing. The same list is used throughout the method.

                while (rs.next()) {
                    entries.add(mapRow(rs));
                }

                return entries;
            }
        }
    }
}