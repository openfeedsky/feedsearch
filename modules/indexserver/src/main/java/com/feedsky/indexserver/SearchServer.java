package com.feedsky.indexserver;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.rmi.RMISecurityManager;
import java.rmi.registry.LocateRegistry;
import java.util.List;
import java.util.Properties;

import org.apache.log4j.Logger;
import org.apache.log4j.PropertyConfigurator;

import com.feedsky.command.util.Command;
import com.feedsky.command.util.ConfigFileUtil;
import com.feedsky.indexserver.utils.FileUtil;
import com.feedsky.searchserver.SearcherSync;

public class SearchServer implements Command{
	private static Logger logger = Logger.getLogger(SearchServer.class);
	private Properties pro;
	
	public static void main(String[] args) {
		SearchServer app = new SearchServer();
        String confPath = null;
        if(args != null && args.length > 0)
        {
            System.out.println(args[0]);
            confPath = args[0];
        }
        int status = -1;
        if(app.initParamsFromConfigFile(confPath)){
        	if(app.startup()){
                Runtime.getRuntime().addShutdownHook(new ShutdownHook(app));
        		logger.info((new StringBuilder("Check SearchServer:")).append(" begin startup.....").toString());
        	}else{
        		app.shutdown();
        		logger.info((new StringBuilder("Check SearchServer:")).append("startup Error!.....").toString());
        		System.exit(status);
        	}
        }
        
	}
	
	/**
	 * 从配置文件中读取参数变量值到程序中
	 */
	private boolean initParamsFromConfigFile(String path) {
		try {
			String configFile ="D:/projectsvn/trunk/indexserver/conf"+File.separator + "generator_search_service_config.properties";
			ConfigFileUtil config = ConfigFileUtil.getInstance();
			pro = null;
			if (path != null && !path.equals("")) {
				pro = config.getProperties(new FileInputStream(path));
			} else {
				config.setConfigFile(configFile);
				pro = config.getProperties();
			}
			if (pro != null) {
				Parameter.log4jConfiguration = pro.getProperty("log4j.Configuration");
				String dirs = pro.getProperty("indexDirs");
				Parameter.indexDirs = dirs.split(" ");
				//RMI
				Parameter.hostIp = pro.getProperty("hostIp");
				Parameter.startPort = Integer.valueOf(pro.getProperty("startPort"));
				
				Parameter.bindName = pro.getProperty("bindName");				
				Parameter.syncTime =  Long.valueOf(pro.getProperty("syncTime"));
				//自动预热时使用
				Parameter.IDFPath = pro.getProperty("IDF.path");
				System.setProperty("IDF.path", Parameter.IDFPath);
			} else {
				System.out.println("Init para error!");
				logger.info("Init para error!");
				return false;
			}
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
		return true;
	}
	
	public boolean startup() {
		try {
			//initLog4j();
			initLog4j("IndexServer");
			startSearchServiceSync();
		} catch (Exception e) {
			logger.info("startup searchServer Error! "+e);
			return false;
		}
		return true;
	}
	
	public void startSearchServiceSync() throws InterruptedException{
		String [] indexDirs = Parameter.indexDirs;
		int port = Parameter.startPort;
		List keywords = FileUtil.LoadLines(System.getProperty("IDF.path"),"gbk");
		for (int i = 0; indexDirs!=null && i < indexDirs.length; i++) {
			initRMI(port);
			String serverUrl = Parameter.hostIp+":"+port;
			SearcherSync searcherSync = new SearcherSync("//" + serverUrl + "/" + Parameter.bindName,indexDirs[i],keywords);
			searcherSync.setINTERVAL_BETWEEN_CHECK(Parameter.syncTime);
			Thread thread = new Thread(searcherSync);
			thread.start();
			logger.info("init indexDir:"+indexDirs[i] +" serverURL:"+serverUrl);
			
			Thread.sleep(1000);
			++port;
			
		}
		
		logger.info("start sync success...");
	}
	
	private void initRMI(int port) {
		//第一安全配置
    	if (System.getSecurityManager() == null) {
            System.setSecurityManager( new RMISecurityManager() );
        }
    	try{
			LocateRegistry.createRegistry(port);
	     }catch(Exception e){
	    	 logger.info(e);
	     }
		
	}

	
	private void initLog4j(String fileName)
    {
        Properties props = new Properties();
        try
        {
            FileInputStream istream = new FileInputStream(Parameter.log4jConfiguration);
            props.load(istream);
            istream.close();
        }
        catch(IOException e)
        {
            e.printStackTrace();
            return;
        }
        String basePath = ((String)props.get("log4j.appender.R.File")).trim();
        if(basePath.substring(basePath.length() - 1, basePath.length()).equals("/"))
        {
            basePath = (new StringBuilder(String.valueOf(basePath))).append(fileName).append(".log").toString();
            props.put("log4j.appender.R.File", basePath);
        } else
        {
            System.out.println(basePath);
        }
        PropertyConfigurator.configure(props);
    }

	public boolean shutdown() {
		return true;
	}

    static class Parameter
    {
		public static String IDFPath;
		public static String bindName;
		public static String hostIp;
		public static int startPort;
		static String [] indexDirs;
		static String log4jConfiguration;
		private static long syncTime;

    }

}
