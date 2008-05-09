/*
 * Copyright 2004 Sun Microsystems, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */
package com.feedsky.indexserver.utils;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.text.ParsePosition;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import java.util.Locale;

import org.apache.log4j.Logger;
import org.apache.regexp.RE;

import com.sun.syndication.io.impl.PropertiesLoader;

/**informa
 * A helper class that parses Dates out of Strings with date time in RFC822 and W3CDateTime
 * formats plus the variants Atom (0.3) and RSS (0.9, 0.91, 0.92, 0.93, 0.94, 1.0 and 2.0)
 * specificators added to those formats.
 * <p/>
 * It uses the JDK java.text.SimpleDateFormat class attemtping the parse using a mask for
 * each one of the possible formats.
 * <p/>
 *
 * @author Alejandro Abdelnur
 *
 */
public class DateParser {

    private static String[] ADDITIONAL_MASKS;
    private static Logger logger = Logger.getLogger(DateParser.class);
    
    private static SimpleDateFormat[] dateFormats = null;
    static {
      final String[] possibleDateFormats = {
    	  "MM/dd/yyyy HH:mm:ss a",
          "EEE, dd MMM yyyy HH:mm:ss zzz", //RFC_822
  		  "EEE, dd MMM yyyy HH:mm:ss z", //RFC_822
  		  "EEE, dd MMM yyyy HH:mm zzzz",
  		  "yyyy-MM-dd'T'HH:mm:ssZ",
  		  "yyyy-MM-dd'T'HH:mm:sszzzz",
  		  "yyyy-MM-dd'T'HH:mm:ss z",
  		  "yyyy-MM-dd'T'HH:mm:ssz", //ISO_8601
  		  "yyyy-MM-dd'T'HH:mm:ss",
  		  "yyyy-MM-dd'T'HHmmss.SSSz",
  		  "yyyy-MM-dd'T'HH:mm:ss",
  		  "yyyy-MM-dd HH:mm:ss",
  		  "yyyy-MM-dd HH:mm",
  		  "yyyy-MM-dd",
  		  "yyyy/MM/dd",
  		  "yyyy.MM.dd",
  		  "yyyy'年'MM'月'dd'日'",
  		  "EEE,dd MMM yyyy HH:mm:ss zzz", //容错
  		  "EEE,dd MM yyyy HH:mm:ss",//容错Sun,30 07 2006 21:31:50
  		  "EEE, dd MMM yyyy HH:mm:ss", //RFC_822
  		  "dd MMM yyyy HH:mm:ss zzz", //容错
  		  "dd MM yyyy HH:mm:ss zzz", //容错
  		  "EEE, dd MM yyyy HH:mm:ss", //RFC_822
  		  "dd MM yyyy HH:mm:ss", //容错
  		  "EEE MMM dd HH:mm:ss zzz yyyy",  //bokee 的时间格式 Tue Mar 28 02:25:45 CST 2006
  		  "EEE, dd MMM yyyy HH:mm:ss zzzz",	//Sun, 08 Oct 2006 21:37:12 +0800
  		  "yyyy-MMM-dd HH:mm:ss",	//2006-Oct-05 16:20:39
  		  "MM/dd yyyy, HH:mm:ss ",//01/17 2006, 13:59:11 +0000
  		  "yyyy MM dd HH:mm:ss",// 		  2006 10 09 12:02
  		  "yyyy MM dd HH:mm",
  		  "EEE,dd MMM yyyy HH:mm:ss",
  		  "EEE, dd MMM yyyy HH:mm:ss",
  		  "EEE, d MMM yyyy HH:mm:ss Z",
  		  "EEE, MMM dd yyyy HH:mm:ss"//Mon, Mar 19 2007 15:02:26 EDT
  		  };

      dateFormats = new SimpleDateFormat[possibleDateFormats.length];
      TimeZone gmtTZ = TimeZone.getTimeZone("GMT");
	  Locale locale = Locale.US;
	  for (int i = 0; i < possibleDateFormats.length; i++) {
	  	  dateFormats[i] = new SimpleDateFormat(possibleDateFormats[i],locale);
	  	  //dateFormats[i].setTimeZone(gmtTZ);
	  }
    }
    
    static {
        ADDITIONAL_MASKS = PropertiesLoader.getPropertiesLoader().getTokenizedProperty("datetime.extra.masks","|");
    }

    // order is like this because the SimpleDateFormat.parse does not fail with exception
    // if it can parse a valid date out of a substring of the full string given the mask
    // so we have to check the most complete format first, then it fails with exception
    private static final String[] RFC822_MASKS = {
            "EEE, dd MMM yy HH:mm:ss z",
            "EEE, dd MMM yy HH:mm z",
            "dd MMM yy HH:mm:ss z",
            "dd MMM yy HH:mm z"
        };



    // order is like this because the SimpleDateFormat.parse does not fail with exception
    // if it can parse a valid date out of a substring of the full string given the mask
    // so we have to check the most complete format first, then it fails with exception
    private static final String[] W3CDATETIME_MASKS = {
        "yyyy-MM-dd'T'HH:mm:ss.SSSz",
        "yyyy-MM-dd't'HH:mm:ss.SSSz",
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd't'HH:mm:ss.SSS'z'",
        "yyyy-MM-dd'T'HH:mm:ssz",
        "yyyy-MM-dd't'HH:mm:ssz",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd't'HH:mm:ss'z'",
        "yyyy-MM-dd'T'HH:mmz",   // together with logic in the parseW3CDateTime they
        "yyyy-MM'T'HH:mmz",      // handle W3C dates without time forcing them to be GMT
        "yyyy'T'HH:mmz",          
        "yyyy-MM-dd't'HH:mmz", 
        "yyyy-MM-dd'T'HH:mm'Z'", 
        "yyyy-MM-dd't'HH:mm'z'", 
        "yyyy-MM-dd",
        "yyyy-MM",
        "yyyy"
    };
    
    
    
      /**
   * The masks used to validate and parse the input to this Atom date.
   * These are a lot more forgiving than what the Atom spec allows.  
   * The forms that are invalid according to the spec are indicated.
   */
  private static final String[] masks = {
    "yyyy-MM-dd'T'HH:mm:ss.SSSz",
    "yyyy-MM-dd't'HH:mm:ss.SSSz",                         // invalid
    "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
    "yyyy-MM-dd't'HH:mm:ss.SSS'z'",                       // invalid
    "yyyy-MM-dd'T'HH:mm:ssz",
    "yyyy-MM-dd't'HH:mm:ssz",                             // invalid
    "yyyy-MM-dd'T'HH:mm:ss'Z'",
    "yyyy-MM-dd't'HH:mm:ss'z'",                           // invalid
    "yyyy-MM-dd'T'HH:mmz",                                // invalid
    "yyyy-MM-dd't'HH:mmz",                                // invalid
    "yyyy-MM-dd'T'HH:mm'Z'",                              // invalid
    "yyyy-MM-dd't'HH:mm'z'",                              // invalid
    "yyyy-MM-dd",
    "yyyy-MM",
    "yyyy"
  };
    
    
    

    /**
     * Private constructor to avoid DateParser instances creation.
     */
    private DateParser() {
    }

    /**
     * Parses a Date out of a string using an array of masks.
     * <p/>
     * It uses the masks in order until one of them succedes or all fail.
     * <p/>
     *
     * @param masks array of masks to use for parsing the string
     * @param sDate string to parse for a date.
     * @return the Date represented by the given string using one of the given masks.
     * It returns <b>null</b> if it was not possible to parse the the string with any of the masks.
     *
     */
    private static Date parseUsingMask(String[] masks,String sDate) {
        sDate = (sDate!=null) ? sDate.trim() : null;
        ParsePosition pp = null;
        Date d = null;
        for (int i=0;d==null && i<masks.length;i++) {
            DateFormat df = new SimpleDateFormat(masks[i],Locale.US);
            //df.setLenient(false);
            df.setLenient(true);
            try {
                pp = new ParsePosition(0);
                d = df.parse(sDate,pp);
                if (pp.getIndex()!=sDate.length()) {
                    d = null;
                }
                //System.out.println("pp["+pp.getIndex()+"] s["+sDate+" m["+masks[i]+"] d["+d+"]");
            }
            catch (Exception ex1) {
                //System.out.println("s: "+sDate+" m: "+masks[i]+" d: "+null);
            }
        }
        return d;
    }

    /**
     * Parses a Date out of a String with a date in RFC822 format.
     * <p/>
     * It parsers the following formats:
     * <ul>
     *   <li>"EEE, dd MMM yyyy HH:mm:ss z"</li>
     *   <li>"EEE, dd MMM yyyy HH:mm z"</li>
     *   <li>"EEE, dd MMM yy HH:mm:ss z"</li>
     *   <li>"EEE, dd MMM yy HH:mm z"</li>
     *   <li>"dd MMM yyyy HH:mm:ss z"</li>
     *   <li>"dd MMM yyyy HH:mm z"</li>
     *   <li>"dd MMM yy HH:mm:ss z"</li>
     *   <li>"dd MMM yy HH:mm z"</li>
     * </ul>
     * <p/>
     * Refer to the java.text.SimpleDateFormat javadocs for details on the format of each element.
     * <p/>
     * @param sDate string to parse for a date.
     * @return the Date represented by the given RFC822 string.
     *         It returns <b>null</b> if it was not possible to parse the given string into a Date.
     *
     */
    public static Date parseRFC822(String sDate) {
        int utIndex = sDate.indexOf(" UT");
        if (utIndex>-1) {
            String pre = sDate.substring(0,utIndex);
            String post = sDate.substring(utIndex+3);
            sDate = pre + " GMT" + post;
        }
        return parseUsingMask(RFC822_MASKS,sDate);
    }


    public static Date parsePossibleDateFormats(String strdate) {
      	
        Date result = null;
        strdate = strdate.trim();
        if (strdate.length() > 10) {

          // TODO deal with +4:00 (no zero before hour)
          if ((strdate.substring(strdate.length() - 5).indexOf("+") == 0 || strdate
              .substring(strdate.length() - 5).indexOf("-") == 0)
              && strdate.substring(strdate.length() - 5).indexOf(":") == 2) {

            String sign = strdate.substring(strdate.length() - 5,
                strdate.length() - 4);

            strdate = strdate.substring(0, strdate.length() - 5) + sign + "0"
                + strdate.substring(strdate.length() - 4);
            // logger.debug("CASE1 : new date " + strdate + " ? "
            //    + strdate.substring(0, strdate.length() - 5));

          }

          String dateEnd = strdate.substring(strdate.length() - 6);

          // try to deal with -05:00 or +02:00 at end of date
          // replace with -0500 or +0200
          if ((dateEnd.indexOf("-") == 0 || dateEnd.indexOf("+") == 0)
              && dateEnd.indexOf(":") == 3) {
            // TODO deal with GMT-00:03
            if ("GMT".equals(strdate.substring(strdate.length() - 9, strdate
                .length() - 6))) {
              logger.debug("General time zone with offset, no change ");
            } else {
              // continue treatment
              String oldDate = strdate;
              String newEnd = dateEnd.substring(0, 3) + dateEnd.substring(4);
              strdate = oldDate.substring(0, oldDate.length() - 6) + newEnd;
              // logger.debug("!!modifying string ->"+strdate);
            }
          }
        }
        int i = 0;
        while (i < dateFormats.length) {
          try {
            result = dateFormats[i].parse(strdate);
             //System.out.println("******Parsing Success "+strdate+"->"+result+" with"+dateFormats[i].toPattern());
            break;
          } catch (java.text.ParseException eA) {
            //logger.debug("parsing " + strdate + " ["
            //    + dateFormats[i].toPattern() + "] without success, trying again.");
            i++;
          }
        }
        return result;
    }
    /**
     * Parses a Date out of a String with a date in W3C date-time format.
     * <p/>
     * It parsers the following formats:
     * <ul>
     *   <li>"yyyy-MM-dd'T'HH:mm:ssz"</li>
     *   <li>"yyyy-MM-dd'T'HH:mmz"</li>
     *   <li>"yyyy-MM-dd"</li>
     *   <li>"yyyy-MM"</li>
     *   <li>"yyyy"</li>
     * </ul>
     * <p/>
     * Refer to the java.text.SimpleDateFormat javadocs for details on the format of each element.
     * <p/>
     * @param sDate string to parse for a date.
     * @return the Date represented by the given W3C date-time string.
     *         It returns <b>null</b> if it was not possible to parse the given string into a Date.
     *
     */
    public static Date parseW3CDateTime(String sDate) {
        // if sDate has time on it, it injects 'GTM' before de TZ displacement to
        // allow the SimpleDateFormat parser to parse it properly
        int tIndex = sDate.indexOf("T");
        if (tIndex>-1) {
            if (sDate.endsWith("Z")) {
                sDate = sDate.substring(0,sDate.length()-1)+"+00:00";
            }
            int tzdIndex = sDate.indexOf("+",tIndex);
            if (tzdIndex==-1) {
                tzdIndex = sDate.indexOf("-",tIndex);
            }
            if (tzdIndex>-1) {
                String pre = sDate.substring(0,tzdIndex);
                int secFraction = pre.indexOf(",");
                if (secFraction>-1) {
                    pre = pre.substring(0,secFraction);
                }
                String post = sDate.substring(tzdIndex);
                sDate = pre + "GMT" + post;
            }
        }
        else {
            sDate += "T00:00GMT";
        }
        return parseUsingMask(W3CDATETIME_MASKS,sDate);
    }


    /**
     * Parses a Date out of a String with a date in W3C date-time format or
     * in a RFC822 format.
     * <p>
     * @param sDate string to parse for a date.
     * @return the Date represented by the given W3C date-time string.
     *         It returns <b>null</b> if it was not possible to parse the given string into a Date.
     *
     * */
    public static Date parseDate(String sDate) {
        Date d = parseW3CDateTime(sDate);
        if (d==null) {
            d = parseRFC822(sDate);
            if (d==null){
            	d = parsePossibleDateFormats(sDate);
	            if (d==null && ADDITIONAL_MASKS.length>0) {
	                d = parseUsingMask(ADDITIONAL_MASKS,sDate);
	                if ( d==null){
	                	d = parserDateByPatter(sDate);
	                }
	            }
            }
        }
        if(d == null)
        {
        	logger.error(sDate);
        	d = new Date();
        }
        return d;
    }

    /**
     * create a RFC822 representation of a date.
     * <p/>
     * Refer to the java.text.SimpleDateFormat javadocs for details on the format of each element.
     * <p/>
     * @param date Date to parse
     * @return the RFC822 represented by the given Date
     *         It returns <b>null</b> if it was not possible to parse the date.
     *
     */
    public static String formatRFC822(Date date) {
        SimpleDateFormat dateFormater = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss 'GMT'",Locale.US);
        dateFormater.setTimeZone(TimeZone.getTimeZone("GMT"));
        return dateFormater.format(date);
    }

    /**
     * create a W3C Date Time representation of a date.
     * <p/>
     * Refer to the java.text.SimpleDateFormat javadocs for details on the format of each element.
     * <p/>
     * @param date Date to parse
     * @return the W3C Date Time represented by the given Date
     *         It returns <b>null</b> if it was not possible to parse the date.
     *
     */
    public static String formatW3CDateTime(Date date) {
        SimpleDateFormat dateFormater = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'",Locale.US);
        dateFormater.setTimeZone(TimeZone.getTimeZone("GMT"));
        return dateFormater.format(date);
    }
    
    /**
     * 预处理时间字符串
     * @param dateStr
     * @return
     */
    public final static String spiltStr1 = ",";
    public static String pretreatmentDateString(String dateStr) {
    	int begin = dateStr.indexOf(spiltStr1);
    	int end = dateStr.lastIndexOf("-");
    	return dateStr.substring(begin,end);
    }
    
    
    public static void main(String[] args) {
    	String[] sDate = {
    	"Wes, 28 Feb 2007 09:42:00 +0800",
    	"Sun,30 07 2006 21:31:50",
    	"Tue,20 03 2007 16:08:49",
    	"Mon, Mar 19 2007 15:02:26 EDT",
    	"2007 年 03 月 20 日 , 星期二, 北京时间 04:01:27",
    	"二, 20  3月 2007 10:18:20 +0000",
    	"Tue, Mar 20 2007 13:55:00 EDT",
    	"10/26/2007 4:04:12 PM",
    	"Fr, 02 Mar 2007 11:56:56 +0800",
    	"Fri, 02  Mar 2007 06:26:44 +0100",
    	"Fri , 02 Mar 2007 00:00:00 GMT",
    	"Fr, 02 Mar 2007 14:06:20 -0800",
    	"Wes, 14 Mar 2007 16:47:00 +0800",
    	"Wed 14 Mar 2007 23:39:29 -800",
    	"Thu,15 Mar 2007 02:17:02",
    	"Wen,24 Jan 2007 7:18:55 GMT",
    	"Thu, 15 Mar 2007 17:35:39 +0800"
    	};
    	
    	for (int i = 0; i < sDate.length; i++) {
    		System.out.println(sDate[i]);
    		System.out.println(DateUtil.formatForDay(DateParser.parseDate(sDate[i])));
    		System.out.println(parseDate(sDate[i]));
    		System.out.println("=======================");
		}
    	
    	//sDate = "9 Mar 2007 13:1:34";
      	
//      TimeZone zone = TimeZone.getTimeZone("GMT");
//  	  Locale locale = Locale.US;
//
//  	  SimpleDateFormat format = new SimpleDateFormat("dd MMM yyyy H:mm:ss",locale);
//  	  format.setTimeZone(zone);
//  	try {
//		System.out.println(format.parse(sDate));
//		
//	} catch (ParseException e) {
//		e.printStackTrace();
//	}
  	  //format.setTimeZone(gmtTZ);
  	  //String str = format.format(new Date());
  	  //System.out.println(str);    	
    }
    
	/*RE 模式 */
	private static RE patters[] = null;
	private static String months_word_3 [] = null;
	private static String months_num[] = null;
	static {
		  months_word_3 = new String[]{"JAN","FEB","MAR","APR","MAY","JUN","JUL","AUG","SEP","OCT","NOV","DEC"};
		  months_num = new String[]{"一","二","三","四","五","六","七","八","九","十","十一","十二"};
		  //基本的过滤正则
		  //28 Feb 2007 09:42:00
		  final String[] patternStrs = new String[]{
				  "(\\d{1,2})\\s+([a-zA-Z]{2,3})\\s+(\\d{4})\\s+(\\d{1,2}):(\\d{1,2}):(\\d{1,2})",
				  "(\\d{1,2})\\s+(\\u4E00|\\u4E8C|\\u4E09|\\u56DB|\\u4E94|\\u516D|\\u4E03|\\u516B|\\u4E5D|\\u5341|\\u5341\\u4E00|\\u5341\\u4E8C)+\\u6708+\\s+(\\d{4})\\s+(\\d{1,2}):(\\d{1,2}):(\\d{1,2})",
				  "(\\d{1,2})\\s+([a-zA-Z]{1,2})\\u56DB\\s+(\\d{4})\\s+(\\d{1,2}):(\\d{1,2}):(\\d{1,2})"
		  };
		  patters = new RE[patternStrs.length];
		  for(int i=0; i < patternStrs.length; i++){
			  patters[i] = new RE(patternStrs[i],RE.MATCH_CASEINDEPENDENT);
		  }
	}
	
	public static Date parserDateByPatter(String str) {
		Date date = null;
		try {
			for (int i=0; i < patters.length; i++) {
				if ( patters[i].match(str)){
					DateTimeDetail detail = new DateTimeDetail();
					detail.setDay(parserInteger(patters[i].getParen(1)));
					//System.out.println(patters[i].getParen(2));
					//detail.setMonth(parserInteger(patters[i].getParen(2)));
					detail.setMonth(getMonth(patters[i].getParen(2)));
					detail.setYear(parserInteger(patters[i].getParen(3)));
					detail.setHourOfDay(parserInteger(patters[i].getParen(4)));
					detail.setMinute(parserInteger(patters[i].getParen(5)));
					detail.setSecond(parserInteger(patters[i].getParen(6)));
					//获取时区
					String endStr = str.substring(patters[i].getParenEnd(0));
					String timeZone = "GMT";
					int start = endStr.indexOf("+");
					if( start >-1 ){
						timeZone += "+";
					}else{
						start = endStr.indexOf("-");
						if ( start >-1)
							timeZone += "-";
					}
					if ( start >-1) {
						try{
							int value = Integer.parseInt(endStr.substring(start));
							detail.setTimeZone(timeZone+value);
						}catch(Exception e){
							//不设置时区，用默认东8区
						}
					}
					date = coverDate(detail);
					break;
				}
			}
		}catch(Exception e){
			e.printStackTrace();
			date = null;
		}
		return date;
	}
	
	public static int getMonth(String str) {

		if( str.length() > 2){
			str = str.toUpperCase();
			for (int i=0 ; i< months_word_3.length; i++){
				if ( str.indexOf(months_word_3[i]) == 0){
					return i;
				}
			}
		} else{
			for (int i=0 ; i< months_num.length; i++){
				if ( str.equalsIgnoreCase(months_num[i])){
					return i;
				}
			}
		}
		try{
			return Integer.parseInt(str);
		}catch(Exception e){}
		
		return 0;
	}
	
	private static Date coverDate(DateTimeDetail detail) {
		TimeZone tz = TimeZone.getTimeZone("GMT+8");
		if ( detail.getTimeZone() != null && !detail.getTimeZone().equals(""))
			tz = TimeZone.getTimeZone(detail.getTimeZone());
		GregorianCalendar cal = new GregorianCalendar(tz); 
		cal.set(detail.getYear(),
				detail.getMonth(),
				detail.getDay(),
				detail.getHourOfDay(),
				detail.getMinute(),
				detail.getSecond());
		//System.out.println(cal.getTime());
		return cal.getTime();
	}
	
	private  static int parserInteger(String s){
		try{
			return Integer.parseInt(s);
		}catch(Exception e){
			return 0;
		}
	}
}
	class DateTimeDetail {
    	private int year=0;
    	private int month;
    	private int day;
    	private int hourOfDay;
    	private int minute=4;
    	private int second=2;
    	private String timeZone;
		public int getHourOfDay() {
			return hourOfDay;
		}
		public void setHourOfDay(int hourOfDay) {
			this.hourOfDay = hourOfDay;
		}
		public int getMinute() {
			return minute;
		}
		public void setMinute(int minute) {
			this.minute = minute;
		}
		public int getMonth() {
			return month;
		}
		public void setMonth(int month) {
			this.month = month;
		}
		public int getSecond() {
			return second;
		}
		public void setSecond(int second) {
			this.second = second;
		}
		public String getTimeZone() {
			return timeZone;
		}
		public void setTimeZone(String timeZone) {
			this.timeZone = timeZone;
		}
		public int getYear() {
			return year;
		}
		public void setYear(int year) {
			this.year = year;
		}
		public int getDay() {
			return day;
		}
		public void setDay(int day) {
			this.day = day;
		} 
    }