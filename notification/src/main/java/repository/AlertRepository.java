package repository;

import model.Alert;
import util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlertRepository {

    public long save(
            String title,
            String message,
            String type,
            String status
    ) throws Exception {

        String sql =
                "INSERT INTO alerts(title,message,type,status,created_at) " +
                "VALUES(?,?,?,?,NOW())";

        try(
                Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(
                        sql,
                        Statement.RETURN_GENERATED_KEYS
                )
        ){

            ps.setString(1,title);
            ps.setString(2,message);
            ps.setString(3,type);
            ps.setString(4,status);

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();

            if(rs.next()){
                return rs.getLong(1);
            }

            return -1;
        }
    }

    public List<Alert> findAll() throws Exception{

        List<Alert> list = new ArrayList<>();

        String sql =
                "SELECT * FROM alerts ORDER BY created_at DESC";

        try(
                Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ){

            ResultSet rs = ps.executeQuery();

            while(rs.next()){
                list.add(mapRow(rs));
            }
        }

        return list;
    }

    private Alert mapRow(ResultSet rs)
            throws SQLException {

        Alert a = new Alert();

        a.setId(rs.getLong("id"));
        a.setTitle(rs.getString("title"));
        a.setMessage(rs.getString("message"));
        a.setType(rs.getString("type"));
        a.setStatus(rs.getString("status"));
        a.setCreatedAt(rs.getString("created_at"));

        return a;
    }
    
    public boolean resolveAlert(long id)
        throws Exception {

    String sql =
            "UPDATE alerts " +
            "SET status='RESOLVED' " +
            "WHERE id=?";

    try(
            Connection conn =
                    DatabaseConnection.getConnection();

            PreparedStatement ps =
                    conn.prepareStatement(sql)
    ){

        ps.setLong(1,id);

        return ps.executeUpdate() > 0;
    }
}
}