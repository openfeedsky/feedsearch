package com.feedsky.check.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;



/**
 * 日期Util类
 *
 * @author calvin
 */
public class DateUtil {
    private static String defaultDatePattern = "yyyy-MM-dd";
    private static String defaultDateHourPattern = "yyyy-MM-dd HH:mm:ss";
    private static String defaultDateHourStrPattern = "yyyyMMddHHmmss";
    
    private static String DatePattern = "yyyyMMdd";
    private static String DateHourStrPattern="HHmmss";
    
    public static void main(String[] args) {
		Date date = new Date();
/*		try {
			Date day = getDay(date);
			System.out.println(day);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}*/
		
		/*try {
			Date dated = parse("2005-12-22");
			System.out.println(dated);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}*/
		
		String day = formatForDay(date);
		String hour = formatForHour(date);
		System.out.println(day);
		System.out.println(hour);
		
	}

    /**
     * 获得默认的 date pattern
     */
    public static String getDatePattern() {
        return defaultDatePattern;
    }
    
    /**
     * 获得默认带时的 date pattern
     */
    public static String getDateHourPattern() {
        return defaultDateHourPattern;
    }
    
    public static String getDateHourPatternStr() {
        return defaultDateHourStrPattern;
    }
    
    /**
     * 使用预设Format格式化Day成字符串 yyyyMMdd
     */
    public static String formatForDay(Date date) {
        return date == null ? "" : format(date, DatePattern);
    }
    
    /**
     * 使用预设Format格式化Hour成字符串 yyyyMMddHHmm
     */
    public static String formatForHour(Date date) {
        return date == null ? "" : format(date, DateHourStrPattern);
    }
    
    

    /**
     * 返回预设Format的当前日期字符串
     */
    public static String getToday() {
        Date today = new Date();
        return format(today);
    }
    
    /**
     * 返回Format的当前日期带小时分的字符串
     */
    public static String getTodayHour() {
        Date today = new Date();
        return formatHour(today);
    }


    /**
     * 使用预设Format格式化Date成字符串
     */
    public static String format(Date date) {
        return date == null ? "" : format(date, getDatePattern());
    }
    

    
    /**
     * 得到日期信息
     * @throws ParseException 
     */
    public static Date getDay(Date date) throws ParseException{
    	String day = format(date);
    	Date date1 = parse(day, getDatePattern());
    	return date1;
    }
    

    
    /**
     * 使用Format格式化Date成带时字符串
     */
    public static String formatHour(Date date) {
        return date == null ? "" : format(date, getDateHourPattern());
    }
    
    public static String formatHourString(Date date) {
        return date == null ? "" : format(date, getDateHourPatternStr());
    }

    /**
     * 使用参数Format格式化Date成字符串
     */
    public static String format(Date date, String pattern) {
        return date == null ? "" : new SimpleDateFormat(pattern).format(date);
    }

    /**
     * 使用预设格式将字符串转为Date
     */
    public static Date parse(String strDate) throws ParseException {
        return isBlank(strDate) ? null : parse(strDate, getDatePattern());
    }
    
    /**
     * 使用预设格式将字符串转为Date
     */
    public static Date parseHour(String strDate) throws ParseException {
        return isBlank(strDate) ? null : parse(strDate, getDateHourPattern());
    }
    
    public static Date parseHourStr(String strDate) throws ParseException {
        return isBlank(strDate) ? null : parse(strDate, getDateHourPatternStr());
    }

    /**
     * 使用参数Format将字符串转为Date
     */
    public static Date parse(String strDate, String pattern) throws ParseException {
        return isBlank(strDate) ? null : new SimpleDateFormat(pattern).parse(strDate);
    }
    
    public static boolean isBlank(String str)
    {
        int strLen;
        if(str == null || (strLen = str.length()) == 0)
            return true;
        for(int i = 0; i < strLen; i++)
            if(!Character.isWhitespace(str.charAt(i)))
                return false;

        return true;
    }
    
    public static Date addYear(Date date, int n) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.YEAR, n);
        return cal.getTime();
    }

    /**
     * 在日期上增加数个整月
     */
    public static Date addMonth(Date date, int n) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.MONTH, n);
        return cal.getTime();
    }
    
    public static Date addDay(Date date, int n) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DAY_OF_MONTH, n);
        return cal.getTime();
    }
    
    public static Date addHour(Date date, int n) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.HOUR_OF_DAY, n);
        return cal.getTime();
    }
       
}