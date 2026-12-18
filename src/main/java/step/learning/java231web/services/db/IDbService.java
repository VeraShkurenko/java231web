/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package step.learning.java231web.services.db;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * db connection provider 
 * @author vira
 */
public interface IDbService {
    Connection getConnection() throws SQLException;
    /**
     * Окреме підключення для транзакцій (спільне з getConnection() для них
     * не підходить: ним одночасно користуються інші запити). Закриває той, хто відкрив
     */
    Connection openConnection() throws SQLException;
    boolean testConnection();
    void recconect ()throws SQLException;
}
