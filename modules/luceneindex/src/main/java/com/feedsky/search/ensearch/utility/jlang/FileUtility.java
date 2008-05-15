/*
 * Created by IntelliJ IDEA.
 * User: cn579908
 * Date: 2003-9-23
 * Time: 14:10:07
 * To change template for new class use
 * Code Style | Class Templates options (Tools | IDE Options).
 */
package com.feedsky.search.ensearch.utility.jlang;

import java.io.*;
import java.util.logging.Logger;

public class FileUtility
{
  static Logger s_objLogger = Logger.getLogger(FileUtility.class.getName());

  /**
   * 检测strPath是否存在
   *
   * @param strPath
   * @return
   */
  public static boolean exist(String strPath)
  {
    File objF = new File(strPath);
    return objF.exists();
  }

  public static String readFile(File objFile)
  {
    FileReader objFR = null;
    BufferedReader objBR = null;

    try
    {
      objFR = new FileReader(objFile);
      objBR = new BufferedReader(objFR);
      StringBuffer objSB = new StringBuffer();
      String strLine;

      while ( (strLine = objBR.readLine()) != null)
      {
        objSB.append(strLine);
      }

      return objSB.toString();
    }
    catch(FileNotFoundException e)
    {
      s_objLogger.warning("File not found!");
    }
    catch(IOException e)
    {
      s_objLogger.warning("Read file failed!");
    }
    finally
    {
      try
      {
        if ( objFR != null )  objFR.close();
        if ( objBR != null )  objBR.close();
      }
      catch(IOException e)
      {
        s_objLogger.warning("Close file failed!");
      }
    }
    return null;
  }

  public static void createFile(String strDirectory,
                                String strFilename,
                                String strFileContent)
  {
    try
    {
      File newFile = new File(strDirectory, strFilename);
      FileWriter fw = new FileWriter(newFile);
      fw.write(strFileContent);
      fw.close();
    }
    catch (Exception e)
    {
      System.out.println(e.toString());
    }
  }

  public static boolean copy(String input, String output) throws Exception
  {
    int BUFSIZE = 65536;
    FileInputStream fis = new FileInputStream(input);
    FileOutputStream fos = new FileOutputStream(output);

    try
    {
      int s;
      byte[] buf = new byte[BUFSIZE];
      while ((s = fis.read(buf)) > -1)
      {
        fos.write(buf, 0, s);
      }
    }
    catch (Exception ex)
    {
      throw new Exception("copy:" + ex.getMessage());
    }
    finally
    {
      fis.close();
      fos.close();
    }
    return true;
  }

  public static void CopyDir(String sourcedir, String destdir) throws Exception
  {
    File source = new File(sourcedir);
    File dest = new File(destdir);

    //system.out.println(">>>>"+source.getPath());
    //system.out.println(">>>>"+dest.getPath());

    String[] files = source.list();
    try
    {
      makehome(destdir);
    }
    catch (Exception ex)
    {
      throw new Exception("CopyDir:" + ex.getMessage());
    }

    for (int i = 0; i < files.length; i++)
    {
      String sourcefile = source + File.separator + files[i];
      String destfile = dest + File.separator + files[i];
      File temp = new File(sourcefile);
      if (temp.isFile())
      {
        try
        {
          copy(sourcefile, destfile);
        }
        catch (Exception ex)
        {
          throw new Exception("CopyDir:" + ex.getMessage());
        }
      }
      else if (temp.isDirectory())
      {
        //system.out.println(temp.getPath());
        //system.out.println(destfile);

        CopyDir(temp.getPath(), destfile);
      }
    }
  }

  public static void makehome(String home) throws Exception
  {
    File homedir = new File(home);
    //system.out.println(">>>>>>>>>>>>>>"+homedir.getAbsolutePath());
    //system.out.println(">>>>>>>>>>>>>>"+homedir.exists());
    if (!homedir.exists())
    {
      try
      {
        homedir.mkdirs();
      }
      catch (Exception ex)
      {
        throw new Exception("Can not mkdir :" + home + " Maybe include special charactor!");
      }
    }
  }

  public static void main(String arg[])
  {
    FileUtility fk = new FileUtility();
    fk.createFile("d:", "a.htm", "xxxxxxxxxxx\r\ndddddddd");
  }
}
