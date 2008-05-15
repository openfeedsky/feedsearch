package com.feedsky.search.util;

/**
 * History:
 * ========================================================
 * 功能：    读取配置文件类。
 * 作者:     Tony Luo
 * 创建日期： 2006-01-03
 */
import java.util.Properties;
import java.io.FileInputStream;

public class Configuration
{

  private static String fname = getFilepath();
  private static Properties systemGlob = new Properties();

  static
  {
    LoadFromFile(fname);
  }

  private static String getFilepath()
  {
    try
    {
      ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
      java.net.URL url = classLoader.getResource("smartweb.properties");
      return java.net.URLDecoder.decode(url.getFile(), "UTF-8");
    }
    catch (Exception e)
    {
      throw new RuntimeException(e);
    }
  }

  /*
   * 装载文件到Properties类
   * 如果文件不存在返回false,存在返回true
   */
  public static synchronized boolean LoadFromFile(String fname)
  {
    FileInputStream fstream = null;
    if (fname == null)
    {
      System.out.println("ERROR: Cannot open property file Soggle.properties");
      return true;
    }
    try
    {
      fstream = new FileInputStream(fname);
      Properties prps = new Properties();
      systemGlob.load(fstream);
      fstream.close();
    }
    catch (Exception e)
    {
      System.out.println("Cannot open property file " + fname + " " + e);
      return true;
    }
    return false;
  }

  /**
   * 取得属性的值,String类型
   **/
  public static String getValue(String field)
  {
    return systemGlob.getProperty(field, "");
  }

  /**
   * 取得属性的值,int类型
   */
  public static int getIntValue(String field)
  {
    return Integer.parseInt(getValue(field));
  }

  /**
   * 取得属性的值,double类型
   */
  public static double getDoubleValue(String field)
  {
    return Double.parseDouble(getValue(field));
  }


  /**
   * 取得属性的值,boolean类型
   */
  public static boolean getBoolValue(String field)
  {
    return "true".equals(getValue(field));
  }


}
