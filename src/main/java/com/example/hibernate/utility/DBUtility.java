package com.example.hibernate.utility;

import com.example.hibernate.constants.DBConstants;
import com.example.hibernate.utility.tableUtility.*;

import java.sql.*;

public class DBUtility {

    // restricting object creation to this class
    private DBUtility(){}

    public static String singleQuoted(String str) {
        return new StringBuilder()
                .append(DBConstants.SINGLE_QUOTE).append(str).append(DBConstants.SINGLE_QUOTE).toString();
    }

    public static String doubleQuoted(String str) {
        return new StringBuilder()
                .append(DBConstants.DOUBLE_QUOTE).append(str).append(DBConstants.DOUBLE_QUOTE).toString();
    }

    public static void prepareDB() throws SQLException {
        HibernateUtil.getSessionFactory();
    }

    public static synchronized Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DBConstants.URL, DBConstants.USER, DBConstants.PASSWORD);
    }

}
