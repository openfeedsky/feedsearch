package com.feedsky.web.searchmanager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.jfree.chart.JFreeChart;
import org.jfree.data.xy.XYDataset;

import com.feedsky.classify.service.DayCount;
import com.feedsky.classify.service.ItemClassifyService;
import com.feedsky.classify.service.ServiceFactory;
import com.feedsky.web.classify.BaseJFreeChart;
import com.feedsky.web.classify.ClazzCode;
/*
 * @author <a href="mailto:ttitfly@gmail.com">mahaibo</a>
 */
public class CurveServlet extends HttpServlet {

	
	public void destroy() {
		super.destroy(); 
	}

	protected void doGet(
			HttpServletRequest request,
			HttpServletResponse response)
			throws ServletException, IOException {
			doPost(request, response);
		}

	public void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.setCharacterEncoding("utf-8");
		response.setCharacterEncoding("utf-8");
		
		String dayNumStr = (String)request.getParameter("dayNum");
		
		int dayNum = 7;
		try{
			dayNum = Integer.parseInt(dayNumStr);
		}catch(Exception e){
			dayNum = 7;
		}
		
		
		XYDataset dataset = BaseJFreeChart.createDataset(dayNum);
		JFreeChart chart = BaseJFreeChart.createChart(dataset);
		String fileName = BaseJFreeChart.getFileName(chart,request.getSession());
		
		
		
		String graphURL = request.getContextPath() + "/servlet/DisplayChart?filename=" + fileName;
		request.setAttribute("graphURL", graphURL);
		request.setAttribute("dayNum", dayNum);
		
		
		List listGraphs = new ArrayList();
		Map clazzMap = ClazzCode.getClazzCode();
		Iterator it = clazzMap.keySet().iterator();
	    while (it.hasNext()) {
	        String clazzCode = (String)it.next();
	        String clazzChinese = (String)clazzMap.get(clazzCode);
	        
	        XYDataset datasetOne = BaseJFreeChart.createDatasetByOne(dayNum,clazzCode,clazzChinese);
			JFreeChart chartOne = BaseJFreeChart.createChartByOne(datasetOne);
			String fileNameOne = BaseJFreeChart.getFileName(chartOne,request.getSession());
			
			
			
			String graphURLOne = request.getContextPath() + "/servlet/DisplayChart?filename=" + fileNameOne;
			listGraphs.add(graphURLOne);
	   }
		
		
		request.setAttribute("graphs", listGraphs);
		request.getRequestDispatcher("/view/curve.jsp").forward(request, response);
		
	}
	
	public void process(){
		ItemClassifyService itemService = ServiceFactory.getItemClassifyService();
		Map clazzMap = ClazzCode.getClazzCode();
		DayCount dayCount = itemService.getCountByDate("C00077", 7);
	}
	
}
