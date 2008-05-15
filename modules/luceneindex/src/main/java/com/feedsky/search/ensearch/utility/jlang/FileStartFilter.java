package com.feedsky.search.ensearch.utility.jlang;

import java.io.File;
import java.io.FilenameFilter;

/**
 * 文件名过滤器，接收文件名以m_strFilter为开始的文件。
 *
 * User: Jordan
 * Date: 2006-6-29
 * Time: 16:58:17
 */
public class FileStartFilter implements FilenameFilter
{
  String m_strFilter;

  public FileStartFilter(String strFilter)
  {
    m_strFilter = strFilter;
  }

  /**
   * 检查文件名objName是否以m_strFilter开始，如果是则接受，否则不
   * 接受。
   *
   * @param objFile
   * @param objName
   * @return
   */
  public boolean accept(File objFile, String objName)
  {
    return objName.startsWith(m_strFilter);
  }
}
