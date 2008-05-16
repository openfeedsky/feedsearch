package com.feedsky.check;


public class Test {

	public static void main(String[] args) {
		
			/*Date date1 = DateUtil.parseHourStr("19900101080000");
			String date2 = DateUtil.format(date1, DateUtil.getDateHourPatternStr());
			String date3 = DateUtil.format(new Date(), DateUtil.getDateHourPatternStr());
			System.out.println(date2);*/
			/*boolean check = false;
			double pubdate  = Double.parseDouble("220871510701030816");
			System.out.println(pubdate);
			Double start = 19900101080000d;
			Double end = 20071030092208d;
			if(pubdate>end||pubdate<start)check = true;
			System.out.println(check);*/
			boolean check = false;
			try {
				String itemPubdateOld = "220871510701030816";
				String year = itemPubdateOld.substring(0,4);
				if(year.equals("2007")||year.equals("2006")||year.equals("2005")||year.equals("2004")||
						year.equals("2003")||year.equals("2002")||year.equals("2001")||year.equals("2000")){
					
				}else{
					 check = true;
				}
				
			System.out.println(check);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
/*		try {
			Date date = DateUtil.parseHourStr("19700101080000");
			Date dateStart = DateUtil.parseHour("1999-12-24 12:59:00");
			Date today = new Date();
			
			if(date.before(dateStart)||date.after(today)) {
				System.out.print(date);
			}
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}*/
		
	}

	private static void check(Boolean is) {
		is =false;
		System.out.println(is);
	}
	
	

}
