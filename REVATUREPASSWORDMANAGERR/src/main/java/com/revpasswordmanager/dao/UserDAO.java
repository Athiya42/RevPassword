package com.revpasswordmanager.dao;

import com.revpasswordmanager.model.User;
import com.revpasswordmanager.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;



public class UserDAO {
    public String getEmailByUserId(int userId) {



        String sql = "SELECT email FROM users WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, userId);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return rs.getString("email");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateMasterPassword(int userId, String newPassword) {


        String sql = "UPDATE users SET master_password = ? WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, newPassword);
            pst.setInt(2, userId);

            return pst.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    public int getUserIdByEmail(String email) {

        String sql = "SELECT user_id FROM users WHERE email = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, email);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return rs.getInt("user_id");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }


    public int getUserIdByEmailAndPassword(String email, String masterPassword) {

        String sql = "SELECT user_id FROM users WHERE email = ? AND master_password = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, email);
            pst.setString(2, masterPassword);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return rs.getInt("user_id");   // return real user ID
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1; // means login failed
    }

    public boolean emailExists(String email) {

        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, email);
            ResultSet rs = pst.executeQuery();

            return rs.next(); // true if email already exists

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    public boolean registerUser(User user) {
        String sql = "INSERT INTO users (name, email, master_password) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, user.getName());
            pst.setString(2, user.getEmail());
            pst.setString(3, user.getMasterPassword());

            int rows = pst.executeUpdate();
            return rows > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean loginUser(String email, String masterPassword) {

        String sql = "SELECT * FROM users WHERE email = ? AND master_password = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, email);
            pst.setString(2, masterPassword);

            ResultSet rs = pst.executeQuery();

            return rs.next();   // true if user exists

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

}
