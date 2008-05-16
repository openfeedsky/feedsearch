package com.feedsky.web.classify;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.feedsky.classify.dao.DBConnectionManager;
import com.feedsky.classify.train.naivebayes.ClazzResult;
import com.feedsky.classify.util.FileUtil;
import com.feedsky.classify.work.naivebayes.Classifyer;
import com.feedsky.web.util.PropertiesUtil;
/*
 * @author <a href="mailto:ttitfly@gmail.com">mahaibo</a>
 */
public class Classify extends HttpServlet {
	private Classifyer c;
	private HashMap clazzMap = new HashMap();
	private String clazzPath ;
	private String codePath;
	private String dictPath;
	
	
	private String driverClass = "com.mysql.jdbc.Driver";
	private String jdbcUrl = "jdbc:mysql://192.168.40.6:3306/crawler";
	private String userName = "root";
	private String password = "feedsky";
	private String jndiName = null;
	private boolean isUseProxool = false;
	protected String jndiInitFactory = "com.feedsky.mcc.jndi.InitialCtxFactory";
	protected String jndiProviderUrl = "ns://192.168.40.120:8001";
	
	
	public Classify() {
		super();
	}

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
		try{
			request.setCharacterEncoding("utf-8");
			response.setCharacterEncoding("utf-8");
			String content = request.getParameter("text");
			ClazzResult result =null;
			List clazzValueList = null;
			if(content!=null && content.trim()!=""){
				result = c.consider(content);
				clazzValueList = c.getClazzValueList(content);
			}
			
			if(result!=null){
				String clazz = result.clazz;
				clazz = (String)clazzMap.get(clazz);
				request.setAttribute("fenlei", clazz);
			}
			if(clazzValueList != null && clazzValueList.size() > 0){
				List clazzScoreList = new ArrayList();
				for (Iterator iter = clazzValueList.iterator(); iter.hasNext();) {
					ClazzResult element = (ClazzResult) iter.next();
					ClazzScore clazzScore = new ClazzScore();
					clazzScore.score = element.score;
					clazzScore.clazzChinese = (String)clazzMap.get(element.clazz);
					clazzScore.clazzCode = element.clazz;
					
					clazzScoreList.add(clazzScore);
					
				}
				
				request.setAttribute("clazzScoreList", clazzScoreList);
			}
			request.setAttribute("content", content);
	
			request.getRequestDispatcher("/view/classify.jsp").forward(request, response);
		}catch(Exception e){
			e.printStackTrace();
		}
	}

	public void init() throws ServletException {
		String configPath = getInitParameter("configPath");
		//读取properties文件，并获得属性值
		initProperties(configPath);
		initCodeFile();
		
		try{
			c = new Classifyer(clazzPath,codePath,dictPath);
		}catch(Exception e){
			e.printStackTrace();
		}
		
		initDatabase();
		System.out.println("ok");
		
		

	}
	
	
	/**
	 * 初始化数据库连接
	 */
	private void initDatabase() {
		if ( jndiName == null || jndiName.equals(""))
			if ( isUseProxool )
				DBConnectionManager.buildDBConnectionManagerWithPROXOOL(driverClass, jdbcUrl, userName, password);
			else
				DBConnectionManager.buildDBConnectionManagerWithJDBC(driverClass, jdbcUrl, userName, password);
		else
			DBConnectionManager.buildDBConnectionManagerWithJNDI(jndiInitFactory,jndiProviderUrl,jndiName);
	}
	
	
	
	/**
	 * 初始化属性文件
	 * @param configPath
	 */
	private void initProperties(String configPath)
	{
		//读取properties文件，并获得属性值
		Properties pro = PropertiesUtil.getProperties(configPath);
		clazzPath = pro.getProperty("clazz.path");
		codePath = pro.getProperty("code.path");
		dictPath = pro.getProperty("dict.path");
		
		//db
		
//		db
		driverClass = pro.getProperty("driverClass");
		jdbcUrl = pro.getProperty("jdbcUrl");
		userName = pro.getProperty("userName");
		password = pro.getProperty("password");
		jndiName = pro.getProperty("db.jndi.name");
		jndiInitFactory = pro.getProperty("db.jndi.Initial.Factory");
		jndiProviderUrl = pro.getProperty("db.jndi.provider.url");
		isUseProxool = Boolean.valueOf(pro.getProperty("isUseProxool"));
	}
	/**
	 * 初始化code文件
	 *
	 */
	public void initCodeFile(){
		
		List lines = FileUtil.LoadLines(codePath);
		for (Iterator iter = lines.iterator(); iter.hasNext();) {
			String line = (String) iter.next();
			if((!line.equals("")) && (line.indexOf(",") != -1)){
				 String str[] = line.trim().split(",");
				
				 if(str.length > 1){
					 String code = str[0].trim();
					 String value = str[1].trim();
					 clazzMap.put(code, value);
				 }
			 }
			
		}
		
		ClazzCode.setClazzCode(clazzMap);
		System.out.println("OK");
	}

}
