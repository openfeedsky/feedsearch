package com.feedsky.check.command;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

import org.apache.log4j.Logger;
import org.apache.log4j.PropertyConfigurator;

import Ice.Application;
import Ice.ObjectAdapter;

import com.feedsky.check.*;
import com.feedsky.check.appice.impl.CheckManagerImpl;
import com.feedsky.command.util.Command;
import com.feedsky.command.util.ConfigFileUtil;
import com.feedsky.command.util.Command.ShutdownHook;

public class CheckService extends Application implements Command{
	private static Logger logger = Logger.getLogger(CheckService.class);
	private Checker checker;
	private CheckManagerImpl checkManager;

	public static void main(String[] args) {
		CheckService app = new CheckService();
        String confPath = null;
        if(args != null && args.length > 0)
        {
            System.out.println(args[0]);
            confPath = args[0];
        }
        int status = -1;
        if(app.initParamsFromConfigFile(confPath)){
        	if(app.startup()){
        		status = app.main("Server", args, Parameter.iceServerConfig);
                Runtime.getRuntime().addShutdownHook(new ShutdownHook(app));
                
        		logger.info((new StringBuilder("Check Server:")).append(" begin startup.....").toString());
        		System.exit(status);
        	}else{
        		app.shutdown();
        		logger.info((new StringBuilder("Check Server:")).append("startup Error!.....").toString());
        	}
        }
        System.exit(status);
	}
	
	/**
	 * 从配置文件中读取参数变量值到程序中
	 * @param path
	 * @return
	 */
	private boolean initParamsFromConfigFile(String path) {
		try {
			String configFile ="E:/feedskback/search/trunk/base_system/checkserver4jdbm/conf/"+File.separator + "generator_check_service_config.properties";
			ConfigFileUtil config = ConfigFileUtil.getInstance();
			Properties pro = null;
			if (path != null && !path.equals("")) {
				pro = config.getProperties(new FileInputStream(path));
			} else {
				config.setConfigFile(configFile);
				pro = config.getProperties();
			}
			if (pro != null) {
				Parameter.log4jConfiguration = pro.getProperty("log4j.Configuration");
				Parameter.databaseName = pro.getProperty("databaseName");
				Parameter.iceServerConfig = pro.getProperty("iceServerConfig");
				try {
					Parameter.btreeBuffer = Integer.valueOf(pro.getProperty("btreeBuffer"));
				} catch (RuntimeException e) {
					Parameter.btreeBuffer = 1000;
				}
			} else {
				System.out.println("Init para error!");
				return false;
			}
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
		return true;
	}

	public boolean shutdown() {
		try {
			logger.info("generator check service begin shutdown...");
			if(checker!=null && checker.getDataManager()!=null) checker.getDataManager().commit();
			logger.info("generator check service shutdown......completed");
		} catch (Exception e) {
			e.printStackTrace();
			logger.info("generator check service shutdown......failed");
			logger.error(e);
			return false;
		}
		return true;
	}
	
	public void initDataBase(){
		checker = new Checker();
		try {
			checker.init(Parameter.databaseName, "md5_tree");
			checker.setBTreeBuffer(Parameter.btreeBuffer);
			//boolean is = checker.check("hello world");
		} catch (DataManagerException e1) {
			logger.info("create database error!");
			return;
		}
	}
		
	public boolean startup() {
		try {
			/* 初始化日志服务 */
			initLog4j("check");
			
			logger.info("init database!");
			initDataBase();
			
		} catch (Exception e) {
			logger.error(e);
			e.printStackTrace();
			return false;
		}
		return true;
	}
	
	 protected void initLog4j(String fileName)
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
	            props.put("log4j.appender.R.File", basePath);
	        } else
	        {
	            System.out.println(basePath);
	        }
	        PropertyConfigurator.configure(props);
	    }

	@Override
	public int run(String[] arg0) {
		logger.info("start init CheckServer ICE Adapter!");
		ObjectAdapter adapter = communicator().createObjectAdapter("CheckServer");
		//实例化服务程序
		checkManager = new CheckManagerImpl(checker);
		adapter.add(checkManager, communicator().stringToIdentity("CheckManager")); 
		adapter.activate();
		logger.info("init CheckServer ICE Success! object:"+adapter);
		communicator().waitForShutdown();
		return 0;
	}
	
    static class Parameter
    {
		static String databaseName;
		static int btreeBuffer;
		static String log4jConfiguration;
		static String iceServerConfig;
		
        Parameter()
        {
        }
    }

}