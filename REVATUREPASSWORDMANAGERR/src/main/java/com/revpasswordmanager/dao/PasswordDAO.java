package com.revpasswordmanager.dao;

import com.revpasswordmanager.model.PasswordEntry;
import com.revpasswordmanager.util.DBConnection;
import com.revpasswordmanager.util.PasswordEncryption;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PasswordDAO {

    // ADD PASSWORD
    public boolean addPassword(int userId, PasswordEntry entry) {

        String sql = "INSERT INTO passwords (user_id, account_name, username, encrypted_password) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, userId);
            pst.setString(2, entry.getAccountName());
            pst.setString(3, entry.getUsername());
            pst.setString(4, PasswordEncryption.encrypt(entry.getPassword()));


            int rows = pst.executeUpdate();
            return rows > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // VIEW ALL PASSWORDS
    public List<String> getAllPasswords(int userId) {

        List<String> list = new ArrayList<>();

        String sql = "SELECT account_name, username FROM passwords WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, userId);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                String record =
                        "Account: " + rs.getString("account_name") +
                                " | Username: " + rs.getString("username");
                list.add(record);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // VIEW SINGLE PASSWORD (DETAILS)
    public PasswordEntry getPasswordByAccount(int userId, String accountName) {

        String sql = "SELECT account_name, username, encrypted_password " +
                "FROM passwords WHERE user_id = ? AND account_name = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, userId);
            pst.setString(2, accountName);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return new PasswordEntry(
                        rs.getString("account_name"),
                        rs.getString("username"),
                        PasswordEncryption.decrypt(rs.getString("encrypted_password"))

                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // UPDATE PASSWORD
    public boolean updatePassword(int userId, String accountName, String newPassword) {

        String sql = "UPDATE passwords SET encrypted_password = ? " +
                "WHERE user_id = ? AND account_name = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, PasswordEncryption.encrypt(newPassword));

            pst.setInt(2, userId);
            pst.setString(3, accountName);

            int rows = pst.executeUpdate();
            return rows > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // DELETE PASSWORD
    public boolean deletePassword(int userId, String accountName) {

        String sql = "DELETE FROM passwords WHERE user_id = ? AND account_name = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, userId);
            pst.setString(2, accountName);

            int rows = pst.executeUpdate();
            return rows > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // SEARCH PASSWORD
    public List<String> searchPassword(int userId, String keyword) {

        List<String> list = new ArrayList<>();

        String sql = "SELECT account_name, username FROM passwords " +
                "WHERE user_id = ? AND account_name LIKE ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, userId);
            pst.setString(2, "%" + keyword + "%");

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                String record =
                        "Found: " + rs.getString("account_name") +
                                " | Username: " + rs.getString("username");
                list.add(record);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
