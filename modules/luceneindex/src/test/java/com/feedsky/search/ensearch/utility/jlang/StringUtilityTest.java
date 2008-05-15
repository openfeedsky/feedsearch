package com.feedsky.search.ensearch.utility.jlang;

import java.util.Vector;

/**
 * Created by IntelliJ IDEA.
 * User: Jordan
 * Date: 2005-10-8
 * Time: 15:05:26
 * To change this template use File | Settings | File Templates.
 */
public class StringUtilityTest
{
  public static void main(String[] args)
  {
    //testSpliteEnglishChinese();
  }

  public static void testGetMiddleRecord()
  {
    String strSource = "AAA=$AA$$CC$ or BBB=$BB$";

    Vector<String> vctRecord = StringUtility.getMiddleRecord(strSource, '$');

    for ( int i = 0; i < vctRecord.size(); i++)
    {
      System.out.println(vctRecord.get(i));
    }
  }

/*
  public static void testSpliteEnglishChinese()
  {
    //String strSource ="United States美国";
    //String strSource1 ="United States      美国";
    String strSource2 ="美国";

    String[] strTarget =StringUtility.splitEnglishChinese(strSource2);

    System.out.println(strTarget[0] + ":" + strTarget[1]);
  }
*/
}
