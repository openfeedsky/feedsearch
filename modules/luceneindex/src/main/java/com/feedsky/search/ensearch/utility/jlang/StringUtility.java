/**
 * com.sinotrans.eai.financialserver.general.HTMLUtility.jbdefinition Thu May 29 16:31:05 CST 2003
 *
 * @author jbgen (Java Bean Generater)
 * @version 1.0
 */

package com.feedsky.search.ensearch.utility.jlang;

import java.util.Hashtable;
import java.util.StringTokenizer;
import java.util.Vector;

public class StringUtility
{
//  /**
//   * 将一个字符串转变为SQL语句中的字段，即如果是空则不改变，如果非
//   * 空则两边加单引号（仅针对字符型字段）
//   *
//   * @param strSource
//   * @return
//   */
//  public static String toSQLField(String strSource)
//  {
//    if (strSource == null)
//      return strSource;
//    else
//    {
//      strSource = strSource.replace("'", "''");
//      strSource = strSource.replace("&", "\\&");
//
//      // 字符集变换
//      if (JavaDBConfig.getCharsetConvert())
//        strSource = CharsetConvert.GBToUnicode(strSource);
//
//      return "'" + strSource + "'";
//    }
//  }

  /**
   * 对即将进行数据库操作的值进行内部过滤
   * 1.变双自己维单字节
   * 2.变单引号为双单引号
   * 3.字符集变换
   *
   * @param strSource
   * @return
   */
//  public static String filterStringForDB(String strSource)
//  {
//    /* 原来曾经自动去掉空格，但是发现不可，因为有些字段如文章前面
//    必然空两个格，去掉是不对的
//    // 首先去掉两边的空格
//    // strSource = strSource.trim(); */
//
//    if (!isNull(strSource))
//    {
//      // 将双字节括号变为单字节括号，这样防止查询不到指定内容
//      strSource = strSource.replace('（', '(');
//      strSource = strSource.replace('）', ')');
//
//      // 将一个单引号变为双单引号，这样数据库才认为是字符串内部的引号
//      strSource = strSource.replace("'", "''");
//
//      // 字符集变换
//      if (JavaDBConfig.getCharsetConvert())
//        strSource = CharsetConvert.GBToUnicode(strSource);
//
//      return strSource;
//    }
//    else return "";
//  }

  /**
   * 对in型查询条件进行变换，与DB变换相比只是不将单引号变为双单引号，
   * 这是因为in ( 'A', 'B', 'C' )这种形式如果变单引号为双引号将产生问题
   *
   * @param strSource
   * @return
   */
//  public static String filterStringForConditonIn(String strSource)
//  {
//    /* 原来曾经自动去掉空格，但是发现不可，因为有些字段如文章前面
//    必然空两个格，去掉是不对的
//    // 首先去掉两边的空格
//    strSource.trim(); */
//
//    if (!isNull(strSource))
//    {
//      // 将双字节括号变为单字节括号，这样防止查询不到指定内容
//      strSource = strSource.replace('（', '(');
//      strSource = strSource.replace('）', ')');
//
//      // 字符集变换
//      if (JavaDBConfig.getCharsetConvert())
//        strSource = CharsetConvert.GBToUnicode(strSource);
//
//      return strSource;
//    }
//    else
//      return "";
//  }

  public static String nullToEmpty(String strInput)
  {
    if (strInput == null)
      return "";
    else
      return strInput;
  }

  public static String nullToSpace(String strInput)
  {
    if (strInput == null)
      return "&nbsp";
    else
      return strInput;
  }

  /**
   * 返回字符串strSource在字符c前面的部分
   *
   * @param strSource 原始字符串
   * @param c         切分字符
   * @return 原始字符串切分字符前的字符串
   */
  public static String getPrefix(String strSource, char c)
  {
    int i = strSource.indexOf(c);

    if (i != -1)
      return strSource.substring(0, i);
    else
      return strSource;
  }

  /**
   * 返回字符串strSource在字符c后面的部分。
   * CodeGenerator解析查询语句时需要将查询字段前的表信息去掉用到此方法。
   *
   * @param strSource 原始字符串
   * @param c         切分字符
   * @return 原始字符串切分字符后的字符串
   */
  public static String cutPrefix(String strSource, char c)
  {
    int i = strSource.indexOf(c);

    return strSource.substring(i + 1);
  }

  /**
   * 获取字符串strSource中最后一个c后面的字符串
   *
   * @param strSource
   * @param c
   * @return
   */
  public static String getLast(String strSource, char c)
  {
    int i = strSource.lastIndexOf(c);

    if (i != -1)
      return strSource.substring(i + 1);
    else
      return strSource;
  }

  /**
   * 获得字符串strSource中在两个字符c中间的部分。
   * 例如源字符串为“Temp is $Temp$”，字符为‘$’，则结果为Temp.
   *
   * @param strSource 原始字符串
   * @param c         切分字符
   * @return 原始字符串介于切分字符之间的部分
   */
  public static String getMiddleString(String strSource, char c)
  {
    int i = strSource.indexOf(c);
    int j = strSource.indexOf(c, i + 1);

    return strSource.substring(i + 1, j);
  }

  /**
   * 获取被字符c夹在中间的字符串
   *
   * @param strSource
   * @param c
   * @return
   */
  public static Vector<String> getMiddleRecord(String strSource, char c)
  {
    Vector<String> vctRecord = new Vector<String>();

    if (!StringUtility.isNull(strSource))
    {
      int i = strSource.indexOf(c, 0);
      int j = strSource.indexOf(c, i + 1);

      while (i != -1 && j != -1 && j < strSource.length())
      {
//System.out.println(i + ":" + j);
        vctRecord.add(strSource.substring(i + 1, j));
        i = strSource.indexOf(c, j + 1);
        j = strSource.indexOf(c, i + 1);
      }
    }

    return vctRecord;
  }

  /**
   * 将字符串中夹在字符c中间的部分去掉
   *
   * @param strSource
   * @param c
   * @return
   */
  public static String removeMiddleString(String strSource, char c)
  {
    String strPrefix = getPrefix(strSource, c);
    String strSuffix = cutPrefix(strSource, c);

    return strPrefix + strSuffix;
  }

  /**
   * 获得字符串strSource中在字符串c1和c2之间的部分
   * 例如：源字符串为"max(a,b)"，切分字符串1为'('，切分字符串2为')',则结果为a,b
   *
   * @param strSource 原始字符串
   * @param c1        切分字符1
   * @param c2        切分字符2
   * @return 原始字符串介于切分字符1和切分字符2之间的部分
   */
  public static String getMiddleString(String strSource, char c1, char c2)
  {
    int i = strSource.indexOf(c1);
    int j = strSource.indexOf(c2, i);

//system.out.println(i + ":" + j);
    if (i != -1 && j != -1)
      return strSource.substring(i + 1, j);
    else
      return strSource;
  }

  /**
   * 将字符串的首字母大写其他字母小写。
   * CodeGenerator生成方法或类名时用到此方法。
   */
  public static String initCap(String strSource)
  {
    return initCapOnly(strSource.toLowerCase());
  }

  /**
   * 将字符串的首字母大写，其他字母保留原状
   */
  private static String initCapOnly(String strSource)
  {
    StringBuffer strBuffer = new StringBuffer(strSource);
    strBuffer.setCharAt(0, Character.toUpperCase(strBuffer.charAt(0)));
    return strBuffer.toString();
  }

  /**
   * 获得在strElement中从iFrom到iTo的字符ch的数量
   *
   * @param strElement
   * @param ch
   * @param iFrom
   * @param iTo
   * @return
   */
  public static int getCharTimes(String strElement, char ch, int iFrom, int iTo)
  {
    int iIndex, iTimes;
    String strTemp;

    iTimes = 0;
    strTemp = strElement.substring(iFrom, iTo);

    while ((iIndex = strTemp.indexOf(ch)) >= 0)
    {
      iTimes++;
      strTemp = strTemp.substring(iIndex + 1);
    }
    return iTimes;
  }

  /**
   * 获得strElement中iFrom后出现的strTag前面的字符ch的数量
   *
   * @param strElement
   * @param ch
   * @param strTag
   * @param iFrom
   * @return
   */
  public static int getCharTimes(String strElement, char ch, String strTag, int iFrom)
  {
    // 首先找到strTage最先出现的位置
    int iIndex;

    if ((iIndex = strElement.indexOf(strTag, iFrom)) >= 0)
      return getCharTimes(strElement, ch, 0, iIndex);
    else
      return -1;
  }

  /**
   * 找到字符串strElement中不被ch包围最早出现的strTag的索引
   *
   * @param strElement
   * @param strTag
   * @param ch
   * @return
   */
  public static int getIndex(String strElement, String strTag, char ch)
  {
    int iTimes, iIndex;

    iIndex = 0;
    iTimes = 0;

    do
    {
      iIndex = strElement.indexOf(strTag, iIndex);

      if (iIndex > 0)
      {
        iTimes = StringUtility.getCharTimes(strElement, ch, 0, iIndex);
      }
    }
    while (iIndex >= 0 && (iTimes % 2) == 1);

    return iIndex;
  }

  /**
   * 判断字符串是否为空字符串或null，如果是返回true，否则返回false。
   *
   * @param strSource
   * @return
   */
  public static boolean isNull(String strSource)
  {
    if (strSource == null || "".equals(strSource))
      return true;
    else
      return false;
  }

  /**
   * 比较两个字符串是否相同，支持字符串为null。相同返回true，否则返回
   * false。
   *
   * @param strA
   * @param strB
   * @return
   */
  public static boolean isEqual(String strA, String strB)
  {
    if (strA != null)
    {
      return strA.equals(strB);
    }
    else
    {
      if (strB == null)
        return true;
      else
        return false;
    }
  }

  /**
   * 判断字符串是否等于'Y'，如果是返回true，否则返回false。
   *
   * @param strSource
   * @return
   */
  public static boolean isTrue(String strSource)
  {
    if ("Y".equals(strSource))
      return true;
    else
      return false;
  }

  public static int length(String strSource)
  {
    if (strSource == null)
      return 0;
    else
      return strSource.length();
  }

  /**
   * 在CGen中用到此方法
   *
   * @param iLong
   * @return
   */
  public static String getLongString(int iLong)
  {
    char ch;
    StringBuffer sb = new StringBuffer();

    for (int i = 0; i < iLong; i++)
    {
      ch = (char) (128 * Math.random());
      sb.append(ch);
    }

    return sb.toString();
  }

  /**
   * 将以web访问方式的参数转换为HashMap
   *
   * @param strParameter
   * @return
   */
  public static Hashtable<String, String> transformParameter(String strParameter)
  {
    String strNVPair, strName, strValue;
    StringTokenizer stParameter;
    Hashtable<String, String> htParameter;

    stParameter = new StringTokenizer(strParameter, "&");
    htParameter = new Hashtable<String, String>();

    while (stParameter.hasMoreElements())
    {
      strNVPair = (String) stParameter.nextElement();

      strName = StringUtility.getPrefix(strNVPair, '=');
      strValue = StringUtility.cutPrefix(strNVPair, '=');
      htParameter.put(strName, strValue);
    }
    return htParameter;
  }

/*  public static String replaceAll(String strSource, String strOld, String strNew)
  {
    String strDest = "";
    int iOldLength = strOld.length();
    int iStartIndex = strSource.indexOf(strOld);

    while (iStartIndex >= 0)
    {
      String strTemp = strSource.substring(0, iStartIndex);
      strDest = strDest + strTemp + strNew;
      strSource = strSource.substring(iStartIndex + iOldLength, strSource.length());
      iStartIndex = strSource.indexOf(strOld);
    }
    strDest = strDest + strSource;
    return strDest;
  }

  /**
   * 将双字节的符号过滤为单字节符号，目前主要是括号。
   *

   * @return
   */
/*  public static String filterSymbol(String strSource)
  {
    strSource = strSource.replace('（', '(');
    strSource = strSource.replace('）', ')');

    return strSource;
  }
*/
}
