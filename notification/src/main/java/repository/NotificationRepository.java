package repository;

import model.Notification;
import util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationRepository {

    public long save(
        String event,
        String recipient,
        String channel,
        String message,
        String status
) throws Exception {

    String sql =
            "INSERT INTO notifications " +
            "(event,recipient,channel,message,status,created_at) " +
            "VALUES(?,?,?,?,?,NOW())";

    try(
            Connection conn =
                    DatabaseConnection.getConnection();

            PreparedStatement ps =
                    conn.prepareStatement(
                            sql,
                            Statement.RETURN_GENERATED_KEYS
                    )
    ){

        ps.setString(1,event);
        ps.setString(2,recipient);
        ps.setString(3,channel);
        ps.setString(4,message);
        ps.setString(5,status);

        ps.executeUpdate();

        ResultSet rs =
                ps.getGeneratedKeys();

        if(rs.next()){

            return rs.getLong(1);
        }

        return -1;
    }
}

    public List<Notification> findAll() throws Exception{

        List<Notification> list = new ArrayList<>();

        String sql =
        "SELECT * FROM notifications ORDER BY created_at DESC";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)){

            ResultSet rs = ps.executeQuery();

            while(rs.next()){
                list.add(mapRow(rs));
            }
        }

        return list;
    }

    private Notification mapRow(ResultSet rs)throws SQLException{

        Notification n = new Notification();

        n.setId(rs.getLong("id"));
        n.setEvent(rs.getString("event"));
        n.setRecipient(rs.getString("recipient"));
        n.setChannel(rs.getString("channel"));
        n.setMessage(rs.getString("message"));
        n.setStatus(rs.getString("status"));
        n.setCreatedAt(rs.getString("created_at"));

        return n;
    }
}
