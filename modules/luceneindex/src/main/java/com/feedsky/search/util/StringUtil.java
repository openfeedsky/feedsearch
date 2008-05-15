package com.feedsky.search.util;

import java.text.SimpleDateFormat;
import java.text.DateFormat;
import java.util.Date;
import java.util.List;


public class StringUtil
{

  public static boolean isBlackNull(String strSource)
  {
    if (strSource == null || "".equals(strSource.trim()))
      return true;
    else
      return false;
  }

  /**
   * 判断容器的内容是否为空
   */
  public static boolean isListNull(List objList)
  {
    if (objList == null || objList.size()== 0)
      return true;
    else
      return false;
  }

  /**
   *
   */
  public static String toSqlDate(String strDate)
  {
    int iEnd = strDate.indexOf(".");
    if (iEnd > 0)
      strDate = strDate.substring(0,strDate.indexOf("."));

    return "to_date('"+strDate+"','YYYY-MM-DD HH24:mi:ss')";
  }

  /**
   * sign:"+"为增加,为"-"是减少
   */
  public static String getSqlTimeBeforeMins(int iBeforeMins,char sign)
  {
    long lInterval = iBeforeMins * 1000 * 60;
    long lTime ;
    if (sign == '+')
    {
      lTime= System.currentTimeMillis() + lInterval;
    } else
    {
      lTime= System.currentTimeMillis() - lInterval;
    }
    //yyyyMMddHHmmss
    DateFormat objDF = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    String strTime = objDF.format(new Date(lTime));

    return "to_date('"+strTime+"','YYYY-MM-DD HH24:mi:ss')";
  }

  /**
   * 计算传入的时间和当前时间相差的毫秒数,
   * yyyy-MM-dd HH:mm:ss
   * 0123456789012345678
   */
  public static long timeInterval(String strTime) throws Exception
  {
    SimpleDateFormat objSDF=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    Date date=objSDF.parse(strTime);


    return  (new Date().getTime() - date.getTime());
  }


  public static String trimComma(String strInString)
  {
    StringBuffer resultString = new StringBuffer();
    String[] splitString = strInString.split(",");
    for (int i = 0; i < splitString.length; i++)
    {
      resultString.append(splitString[i]);
    }
    return resultString.toString();
  }

  public static String getBeforeMins(int iBeforeMins,char sign)
  {
    long lInterval = iBeforeMins * 1000 * 60;
    long lTime ;
    if (sign == '+')
    {
      lTime= System.currentTimeMillis() + lInterval;
    } else
    {
      lTime= System.currentTimeMillis() - lInterval;
    }

    DateFormat objDF = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    String strTime = objDF.format(new Date(lTime));

    return strTime;
  }

  /**
   * 翻页标签中使用,主要用来配合Apache重写
   */
  public static String genRewriteData(String strCondition)
  {
    StringBuffer strRewrite = new StringBuffer();
    String[] linkTokens = strCondition.split("=");

    for (int i = 1; i < linkTokens.length; i++)
    {
      int iIndex = linkTokens[i].indexOf("&");

      if (iIndex > 0)
      {
        strRewrite.append("_"+linkTokens[i].substring(0, iIndex));
      } else
      {
        strRewrite.append("_"+linkTokens[i]);

      }
    }

    return strRewrite.toString();
  }

  /**
   * 翻页标签中使用
   */
  public static void getPages(int[] resultData, int page, int totalpages,int PAGE)
  {
    if (totalpages <= resultData.length)
    {
      for (int i = 0; i < totalpages; i++)
      {
        resultData[i] = i + 1;
      }
    } else
    { // total pages > 10
      if (page <= PAGE/2)
      {
        for (int i = 0; i < resultData.length; i++)
        {
          resultData[i] = i + 1;
        }
      } else
      { //page >5
        int endcount = PAGE/2;
        if (totalpages - page < PAGE/2)
          endcount = totalpages - page;
        int start = page - PAGE + endcount + 1;
        for (int i = start; i < PAGE + start; i++)
        {
          resultData[i - start] = i;
        }
      }
    }
  }

  public static final String turnTextArea(String str)
  {

    if (str == null)
      return "";

    while (str.indexOf("\n") != -1)
    {
      str = str.substring(0, str.indexOf("\n")) + "<br>" +
            str.substring(str.indexOf("\n") + 1);
    }

    while (str.indexOf(" ") != -1)
    {
      str = str.substring(0, str.indexOf(" ")) + "&nbsp;" +
            str.substring(str.indexOf(" ") + 1);
    }
    return str;
  }
  
  /**
   * 对TextArea内容进行转换
   */
  public static final String formatTextArea(String value)
  {
	  String filter = StringUtil.HtmlFilter(value);
	  return StringUtil.turnTextArea(filter);
  }
  
  /**
   * html过滤
   */
  public static String HtmlFilter(String value) {

      if (value == null) {
          return (null);
      }
      char content[] = new char[value.length()];
      value.getChars(0, value.length(), content, 0);
      StringBuffer result = new StringBuffer(content.length + 50);

      for (int i = 0; i < content.length; i++) {
          switch (content[i]) {
              case '<':
                  result.append("&lt;");
                  break;
              case '>':
                  result.append("&gt;");
                  break;
              case '&':
                  result.append("&amp;");
                  break;
              case '"':
                  result.append("&quot;");
                  break;
              case '\'':
                  result.append("&#39;");
                  break;
              default:
                  result.append(content[i]);
          }
      }

      return result.toString();
  }

  public static void main(String[] args) throws Exception
  {
//    Date date1 = new Date("2007-03-09 19:43");
//     long l =date1.getTime();
//    long l = timeInterval("2007-03-09 21:09:03");
//    System.out.println("l:"+l);
//    System.out=.println( getSqlTimeBeforeMins(52));


    System.out.println("trimComma:"+trimComma("33,11"));
    ;
  }


}
