package com.example.hibernate.exceptions;

public class DBException extends RuntimeException {
  public DBException(String message, Exception e) {
    super(message);
  }
  public DBException(String message) {
    super(message);
  }
}
