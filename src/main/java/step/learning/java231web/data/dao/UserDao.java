/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package step.learning.java231web.data.dao;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import step.learning.java231web.data.dto.UserAccess;
import step.learning.java231web.data.dto.UserDto;
import step.learning.java231web.data.models.UserSignupFormModel;
import step.learning.java231web.services.db.IDbService;
import step.learning.java231web.services.kdf.IKdfService;
import step.learning.java231web.servlets.DbServlet;

/**
 *
 * @author vira
 */
@Singleton
public class UserDao {
    private final IDbService dbService;
    private final Logger logger;
    private final IKdfService kdfService;
    
    @Inject
public UserDao (IDbService dbService, Logger logger, IKdfService kdfService)
{
    this.dbService = dbService;
    this.logger = logger;
    this.kdfService = kdfService;
}
public UserAccess authenticate(String login, String password) throws SQLException {
    String sql = "SELECT * FROM user_accesses ua WHERE ua.login = ?";
UserAccess ua = null;
    try (PreparedStatement prep =
            dbService.getConnection().prepareStatement(sql)) {
        prep.setString(1, login);
        try(ResultSet rs = prep.executeQuery())
        {ua = UserAccess.fromResultSet(rs); }
    }
    catch (SQLException ex) {
        logger.log(Level.WARNING, sql, ex);
        throw ex;
    }
    if(ua!=null)
    {
        String dk = kdfService.dk(password, ua.getSalt());
        if(!dk.equals(ua.getDk()))
        {
            ua = null;
        }
    }
    return ua;
}

    /**
     * Пошук доступу за id (токен, що видається при автентифікації)
     */
    public UserAccess getUserAccessById(String id) throws SQLException {
        String sql = "SELECT * FROM user_accesses ua WHERE ua.id = ?";
        try (PreparedStatement prep =
                dbService.getConnection().prepareStatement(sql)) {
            prep.setString(1, id);
            try (ResultSet rs = prep.executeQuery()) {
                return UserAccess.fromResultSet(rs);
            }
        }
        catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
    }

    /**
     * Користувач за id (null - не знайдено або видалений)
     */
    public UserDto getUserById(UUID id) throws SQLException {
        String sql = "SELECT * FROM users u WHERE u.id = ? AND u.deleted_at IS NULL";
        try (PreparedStatement prep =
                dbService.getConnection().prepareStatement(sql)) {
            prep.setString(1, id.toString());
            try (ResultSet rs = prep.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                UserDto user = new UserDto();
                user.setId(id);
                user.setName(rs.getString("name"));
                user.setEmail(rs.getString("email"));
                user.setCreatedAt(rs.getTimestamp("created_at"));
                return user;
            }
        }
        catch (SQLException ex) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
    }

    public void signupUser(UserSignupFormModel formModel) throws SQLException {
            signupUser(formModel,"guest");
        }
    
    public void signupUser(UserSignupFormModel formModel,String role) throws SQLException {
        String sql = "INSERT INTO users(id, name, email) VALUES (?, ?, ?)";
        String userId = UUID.randomUUID().toString();
        try(PreparedStatement prep = dbService.getConnection().prepareStatement(sql)) {
            prep.setString(1, userId);
            prep.setString(2, formModel.getName());
            prep.setString(3, formModel.getEmail());
            prep.executeUpdate();
        }
        catch( SQLException ex ) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
        sql = "INSERT INTO user_accesses(id,user_id, `login`, salt, dk, role)"
        +"VALUES (UUID(),?,?,?,?,?)";
        String salt = UUID
                .randomUUID()
                .toString()
                .replace("-","")
                .substring(0,16);
        String dk = kdfService.dk(formModel.getPassword(), salt);
        try(PreparedStatement prep = dbService.getConnection().prepareStatement(sql)) {
            prep.setString(1, userId);
            prep.setString(2, formModel.getLogin());
            prep.setString(3, salt);
            prep.setString(4, dk);
            prep.setString(5, role);
            prep.executeUpdate();
        }
        catch( SQLException ex ) {
            logger.log(Level.WARNING, sql, ex);
            deleteUser(userId);   // не лишаємо користувача без доступу
            throw ex;
        }
    }

    private void deleteUser(String userId) {
        String sql = "DELETE FROM users WHERE id = ?";
        try(PreparedStatement prep = dbService.getConnection().prepareStatement(sql)) {
            prep.setString(1, userId);
            prep.executeUpdate();
        }
        catch( SQLException ex ) {
            logger.log(Level.WARNING, sql, ex);
        }
    }

    public boolean isLoginAvailable(String login) throws SQLException {
    String sql = "SELECT COUNT(*) FROM user_accesses WHERE `login` = ?";

    try (PreparedStatement prep =
            dbService.getConnection().prepareStatement(sql)) {

        prep.setString(1, login);

        try (ResultSet rs = prep.executeQuery()) {
            rs.next();

            return rs.getInt(1) == 0;
        }
    }
    catch (SQLException ex) {
        logger.log(Level.WARNING, sql, ex);
        throw ex;
    }
}
   
    public void seedData() throws SQLException
    {
        String sql = "INSERT INTO users(id, name, email)  "
        + "VALUES ('d5729c2b-b653-11f1-8a8b-985f41617221', "
        + " 'Default Administrator', 'change_me@some.mail') "
        + "ON DUPLICATE KEY UPDATE "
        + "name = 'Default Administrator', "
        + "email = 'change_me@some.mail'";
        try(Statement stmt = dbService.getConnection().createStatement()) {
            stmt.executeUpdate(sql);
        }
        catch( SQLException ex ) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
         sql = "INSERT INTO user_accesses(id,user_id, `login`, salt, dk, role) "
        +"VALUES ('39674d23-b653-11f1-8a8b-985f41617221', "
                 + "'d5729c2b-b653-11f1-8a8b-985f41617221', "
                 + "'admin',?,?,'admin') "
                 + "ON DUPLICATE KEY UPDATE "
+ "user_id = 'd5729c2b-b653-11f1-8a8b-985f41617221', "
+ "`login` = 'admin', "
+ "role = 'admin', "
+ "salt = ?, "
+ "dk = ?";
        String salt = UUID
                .randomUUID()
                .toString()
                .replace("-","")
                .substring(0,16);
        String dk = kdfService.dk("root", salt);
        try(PreparedStatement prep = dbService.getConnection().prepareStatement(sql)) {
            prep.setString(1, salt);
            prep.setString(2, dk);
            prep.setString(3, salt);
            prep.setString(4, dk);
            prep.executeUpdate();
        }
        catch( SQLException ex ) {
            logger.log(Level.WARNING, sql, ex);
            throw ex;
        }
    }
    
    public void createTable() throws SQLException
    {
        String sql = "CREATE TABLE IF NOT EXISTS users ("
                    + "id CHAR(36) NOT NULL PRIMARY KEY,"
                    + "`name` VARCHAR(64) NOT NULL,"
                    + "email VARCHAR(128),"
                    + "created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                    + "deleted_at DATETIME"
                    + ")ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci";
            try( Statement statement = dbService.getConnection().createStatement() ) {
                statement.executeUpdate(sql);
            }
            catch( SQLException ex ) {
                logger.log(Level.WARNING, sql,ex);
                throw ex;
            }
sql = "CREATE TABLE IF NOT EXISTS user_accesses ("
        + "id      CHAR(36) NOT NULL PRIMARY KEY,"
        + "user_id CHAR(36) NOT NULL,"
        + "`login` VARCHAR(64) NOT NULL UNIQUE,"
        + "salt    CHAR(16) NOT NULL,"
        + "dk      CHAR(32) NOT NULL,"
        + "role    VARCHAR(64)"
        + ")ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci";
            try( Statement statement = dbService.getConnection().createStatement() ) {
                statement.executeUpdate(sql);
            }
            catch( SQLException ex ) {
                logger.log(Level.WARNING, sql,ex);
                throw ex;
            }
    }
}
