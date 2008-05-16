package com.feedsky.web.classify;

import java.awt.Color;
import java.text.SimpleDateFormat;
import java.util.Iterator;
import java.util.Map;

import javax.servlet.http.HttpSession;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.chart.servlet.ServletUtilities;
import org.jfree.data.time.Day;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;
import org.jfree.data.xy.XYDataset;

import com.feedsky.classify.service.DayCount;
import com.feedsky.classify.service.ItemClassifyService;
import com.feedsky.classify.service.ServiceFactory;
/*
 * @author <a href="mailto:ttitfly@gmail.com">mahaibo</a>
 */
public class BaseJFreeChart {

	public static XYDataset createDataset(int num)
    {
//		String clazzCode = "C000007";
		ItemClassifyService itemService = ServiceFactory.getItemClassifyService();
		Map clazzMap = ClazzCode.getClazzCode();
		TimeSeriesCollection timeseriescollection = new TimeSeriesCollection();
		
		
		Iterator it = clazzMap.keySet().iterator();
	    while (it.hasNext()) {
	        // Get key
	        String key = (String)it.next();
//	        String clazzCode = (String)clazzMap.get(key);
	        String clazzCode = key; 
	        
	        DayCount dayCount = itemService.getCountByDate(clazzCode, num);
			
			
			Map dayMap = dayCount.dayMap;
			Map countMap = dayCount.countMap;
			
			String clazzChinese = (String)clazzMap.get(clazzCode);
			TimeSeries timeseries = new TimeSeries(clazzChinese,Day.class);
			for(int i=num;i>=0;i--){
				
				String dateStr = (String)dayMap.get(i);
				String[] str = dateStr.split("-");
				String monthStr = str[1];
				String dayStr = str[2];
				String yearStr = str[0];
				
				Integer count = (Integer)countMap.get(i);
				
				
				timeseries.add(new Day(Integer.parseInt(dayStr), Integer.parseInt(monthStr),Integer.parseInt(yearStr)), count.intValue());
				
			}
			
	        timeseriescollection.addSeries(timeseries);
	    }
		

        timeseriescollection.setDomainIsPointsInTime(true); //domain轴上的刻度点代表的是时间点而不是时间段
		
		
		
//        TimeSeries timeseries = new TimeSeries("娱乐",Month.class);
		

//        timeseries.add(new Month(2, 2001), 181.8D);//这里用的是Month.class，同样还有Day.class Year.class 等等
//        timeseries.add(new Month(3, 2001), 167.3D);
//        timeseries.add(new Month(4, 2001), 153.8D);
//        timeseries.add(new Month(5, 2001), 167.6D);
//        timeseries.add(new Month(6, 2001), 158.8D);
//        timeseries.add(new Month(7, 2001), 148.3D);
//        timeseries.add(new Month(8, 2001), 153.9D);
//        timeseries.add(new Month(9, 2001), 142.7D);
//        timeseries.add(new Month(10, 2001), 123.2D);
//        timeseries.add(new Month(11, 2001), 131.8D);
//        timeseries.add(new Month(12, 2001), 139.6D);
//        timeseries.add(new Month(1, 2002), 142.9D);
//        timeseries.add(new Month(2, 2002), 138.7D);
//        timeseries.add(new Month(3, 2002), 137.3D);
//        timeseries.add(new Month(4, 2002), 143.9D);
//        timeseries.add(new Month(5, 2002), 139.8D);
//        timeseries.add(new Month(6, 2002), 137D);
//        timeseries.add(new Month(7, 2002), 132.8D);
//        
//        TimeSeries timeseries1 = new TimeSeries("财经",Month.class);
//        timeseries1.add(new Month(2, 2001), 129.6D);
//        timeseries1.add(new Month(3, 2001), 123.2D);
//        timeseries1.add(new Month(4, 2001), 117.2D);
//        timeseries1.add(new Month(5, 2001), 124.1D);
////        timeseries1.add(new Month(6, 2001), 122.6D);
//        timeseries1.add(new Month(7, 2001), 119.2D);
//        timeseries1.add(new Month(8, 2001), 116.5D);
//        timeseries1.add(new Month(9, 2001), 112.7D);
//        timeseries1.add(new Month(10, 2001), 101.5D);
//        timeseries1.add(new Month(11, 2001), 106.1D);
//        timeseries1.add(new Month(12, 2001), 110.3D);
//        timeseries1.add(new Month(1, 2002), 111.7D);
//        timeseries1.add(new Month(2, 2002), 111D);
//        timeseries1.add(new Month(3, 2002), 109.6D);
//        timeseries1.add(new Month(4, 2002), 113.2D);
//        timeseries1.add(new Month(5, 2002), 111.6D);
//        timeseries1.add(new Month(6, 2002), 108.8D);
//        timeseries1.add(new Month(7, 2002), 101.6D);
//        
//        
//        TimeSeries timeseries2 = new TimeSeries("音乐",Month.class);
//        timeseries2.add(new Month(2, 2001), 145.6D);
//        timeseries2.add(new Month(3, 2001), 110.2D);
//        timeseries2.add(new Month(4, 2001), 120.2D);
//        timeseries2.add(new Month(5, 2001), 122.1D);
//        timeseries2.add(new Month(6, 2001), 124.6D);
//        timeseries2.add(new Month(7, 2001), 116.2D);
//        timeseries2.add(new Month(8, 2001), 119.5D);
//        timeseries2.add(new Month(9, 2001), 101.7D);
//        timeseries2.add(new Month(10, 2001), 126.5D);
//        timeseries2.add(new Month(11, 2001), 136.1D);
//        timeseries2.add(new Month(12, 2001), 108.3D);
//        timeseries2.add(new Month(1, 2002), 190.7D);
//        timeseries2.add(new Month(2, 2002), 100D);
//        timeseries2.add(new Month(3, 2002), 123.6D);
//        timeseries2.add(new Month(4, 2002), 109.2D);
//        timeseries2.add(new Month(5, 2002), 120.6D);
//        timeseries2.add(new Month(6, 2002), 104.8D);
//        timeseries2.add(new Month(7, 2002), 100.6D);
        
        
        
//        timeseriescollection.addSeries(timeseries);
////        timeseriescollection.addSeries(timeseries1);
////        timeseriescollection.addSeries(timeseries2);
//        timeseriescollection.setDomainIsPointsInTime(true); //domain轴上的刻度点代表的是时间点而不是时间段
        
        
        

        return timeseriescollection;
    }
	
	
	public static XYDataset createDatasetByOne(int num,String clazzCode,String clazzChinese)
    {
		ItemClassifyService itemService = ServiceFactory.getItemClassifyService();
		TimeSeriesCollection timeseriescollection = new TimeSeriesCollection();
		
	        
	    DayCount dayCount = itemService.getCountByDate(clazzCode, num);
			
			
		Map dayMap = dayCount.dayMap;
		Map countMap = dayCount.countMap;
			
		TimeSeries timeseries = new TimeSeries(clazzChinese,Day.class);
		for(int i=num;i>=0;i--){
			
			String dateStr = (String)dayMap.get(i);
			String[] str = dateStr.split("-");
			String monthStr = str[1];
			String dayStr = str[2];
			String yearStr = str[0];
			
			Integer count = (Integer)countMap.get(i);
			
			
			timeseries.add(new Day(Integer.parseInt(dayStr), Integer.parseInt(monthStr),Integer.parseInt(yearStr)), count.intValue());
			
		}
		
        timeseriescollection.addSeries(timeseries);
	    
		

        timeseriescollection.setDomainIsPointsInTime(true); //domain轴上的刻度点代表的是时间点而不是时间段 

        return timeseriescollection;
    }
	
	
	public static JFreeChart createChartByOne(XYDataset xydataset)
    {
        JFreeChart jfreechart = ChartFactory.createTimeSeriesChart("单个Item分类曲线图", 
                                                                   "Date", 
                                                                   "Item数量", 
                                                                   xydataset, 
                                                                   true, 
                                                                   true, 
                                                                   false);
        jfreechart.setBackgroundPaint(Color.white);
        XYPlot xyplot = (XYPlot)jfreechart.getPlot(); //获得 plot : XYPlot!!
        xyplot.setBackgroundPaint(Color.lightGray);
        xyplot.setDomainGridlinePaint(Color.white);
        xyplot.setRangeGridlinePaint(Color.white);
//        xyplot.setAxisOffset(new RectangleInsets(5D, 5D, 5D, 5D));
        xyplot.setDomainCrosshairVisible(true);
        xyplot.setRangeCrosshairVisible(true);
        org.jfree.chart.renderer.xy.XYItemRenderer xyitemrenderer = xyplot.getRenderer();
        
        
        if(xyitemrenderer instanceof XYLineAndShapeRenderer)
        {
            XYLineAndShapeRenderer xylineandshaperenderer = (XYLineAndShapeRenderer)xyitemrenderer;
            xylineandshaperenderer.setDefaultShapesVisible(true); //数据点可见
            xylineandshaperenderer.setDefaultShapesFilled(true);  //数据点是实心点
        }
        DateAxis dateaxis = (DateAxis)xyplot.getDomainAxis(); //对domain 轴上日期显示格式定义
        dateaxis.setDateFormatOverride(new SimpleDateFormat("dd-MMM-yyyy"));
        return jfreechart;
    }
	
	
	
	
	public static JFreeChart createChart(XYDataset xydataset)
    {
        JFreeChart jfreechart = ChartFactory.createTimeSeriesChart("Item分类曲线图", 
                                                                   "Date", 
                                                                   "Item数量", 
                                                                   xydataset, 
                                                                   true, 
                                                                   true, 
                                                                   false);
        jfreechart.setBackgroundPaint(Color.white);
        XYPlot xyplot = (XYPlot)jfreechart.getPlot(); //获得 plot : XYPlot!!
        xyplot.setBackgroundPaint(Color.lightGray);
        xyplot.setDomainGridlinePaint(Color.white);
        xyplot.setRangeGridlinePaint(Color.white);
//        xyplot.setAxisOffset(new RectangleInsets(5D, 5D, 5D, 5D));
        xyplot.setDomainCrosshairVisible(true);
        xyplot.setRangeCrosshairVisible(true);
        org.jfree.chart.renderer.xy.XYItemRenderer xyitemrenderer = xyplot.getRenderer();
        
        
        if(xyitemrenderer instanceof XYLineAndShapeRenderer)
        {
            XYLineAndShapeRenderer xylineandshaperenderer = (XYLineAndShapeRenderer)xyitemrenderer;
            xylineandshaperenderer.setDefaultShapesVisible(true); //数据点可见
            xylineandshaperenderer.setDefaultShapesFilled(true);  //数据点是实心点
        }
        DateAxis dateaxis = (DateAxis)xyplot.getDomainAxis(); //对domain 轴上日期显示格式定义
        dateaxis.setDateFormatOverride(new SimpleDateFormat("dd-MMM"));
        return jfreechart;
    }
	
	public static String getFileName(JFreeChart chart,HttpSession session){
		try{
			String filename = ServletUtilities.saveChartAsPNG(chart, 600, 700, null, session);
			return filename;
		}catch(Exception e){
			e.printStackTrace();
			return null;
		}
	}


}
