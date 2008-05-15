package com.feedsky.search.ensearch.utility.jlang;

import java.util.GregorianCalendar;
import java.util.Date;
import java.text.DateFormat;

/**
 * Created by IntelliJ IDEA.
 * User: Jordan
 * Date: 2006-4-1
 * Time: 11:00:16
 * To change this template use File | Settings | File Templates.
 */
public class DateUtility
{
  /**
   * 获得当前日期移动i天后的日期的字符串
   *
   * @return
   */
  public static String getMoveDate(int i)
  {
    GregorianCalendar gcCheckIn = new GregorianCalendar();
    gcCheckIn.add(GregorianCalendar.DATE, i);

    Date dtPost = gcCheckIn.getTime();
    DateFormat objDF = DateFormat.getDateInstance();
    String strMoveDate = objDF.format(dtPost);

    return strMoveDate;
  }
}
