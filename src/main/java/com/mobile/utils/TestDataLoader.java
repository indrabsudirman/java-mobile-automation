package com.mobile.utils;

import java.io.InputStream;
import java.io.IOException;
import java.util.Properties;

public class TestDataLoader {

  private static Properties properties = new Properties();

  static {
    try (InputStream input = TestDataLoader.class.getClassLoader()
        .getResourceAsStream("login.properties")) {
      properties.load(input);
    } catch (IOException e) {
      throw new RuntimeException("Error loading test data properties file", e);
    }
  }

  public static String get(String key) {
    return properties.getProperty(key);
  }
  
}
