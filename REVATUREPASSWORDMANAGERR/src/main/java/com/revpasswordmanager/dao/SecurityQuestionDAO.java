package com.revpasswordmanager.dao;

import com.revpasswordmanager.model.SecurityQuestion;
import com.revpasswordmanager.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class SecurityQuestionDAO {
    public boolean verifyAnswer(int userId, String question, String answer) {

        String sql =
                "SELECT * FROM security_questions WHERE user_id = ? AND question = ? AND answer = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, userId);
            pst.setString(2, question);
            pst.setString(3, answer);

            ResultSet rs = pst.executeQuery();
            return rs.next();   // true if correct answer

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public String getFirstQuestion(int userId) {

        String sql = "SELECT question FROM security_questions WHERE user_id = ? LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, userId);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return rs.getString("question");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }


    // ADD QUESTION
    public boolean addQuestion(SecurityQuestion sq) {

        String sql = "INSERT INTO security_questions (user_id, question, answer) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, sq.getUserId());
            pst.setString(2, sq.getQuestion());
            pst.setString(3, sq.getAnswer());

            return pst.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // VIEW QUESTIONS
    public List<String> getQuestions(int userId) {

        List<String> list = new ArrayList<>();

        String sql = "SELECT question_id, question FROM security_questions WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, userId);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                list.add(
                        rs.getInt("question_id") + ". " + rs.getString("question")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // UPDATE ANSWER
    public boolean updateAnswer(int questionId, String newAnswer) {

        String sql = "UPDATE security_questions SET answer = ? WHERE question_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, newAnswer);
            pst.setInt(2, questionId);

            return pst.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // DELETE QUESTION
    public boolean deleteQuestion(int questionId) {

        String sql = "DELETE FROM security_questions WHERE question_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, questionId);
            return pst.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
