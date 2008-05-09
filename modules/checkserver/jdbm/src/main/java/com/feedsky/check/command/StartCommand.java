package com.feedsky.check.command;

import java.io.File;
import java.io.FileInputStream;
import java.util.Properties;

import org.apache.log4j.Logger;

import com.feedsky.check.Checker;
import com.feedsky.check.DataManagerException;
import com.feedsky.check.LuceneCheck;
import com.feedsky.command.util.Command;
import com.feedsky.command.util.ConfigFileUtil;
import com.feedsky.command.util.Parameter;
import com.feedsky.threadpool.BaseThreadPool;
import com.lietu.seg.result.Tagger;


public class StartCommand extends Parameter implements Command{
	private static Logger logger = Logger.getLogger(StartCommand.class);
	private Checker checker;
	private String [] indexDirs;
	private BaseThreadPool threadPool = null;
	private String databaseName;
	private int btreeBuffer;
	private String checkType;
	private Properties pro;
	private String dicPath;
	
	public static void main(String[] args) {
		StartCommand check = new StartCommand();
		String confPath = null;
		//接收参数
		if (args != null && args.length > 0) {
			System.out.println(args[0]);
			confPath = args[0];
		}
		if (check.initParamsFromConfigFile(confPath)){
			if (check.startup()){
				logger.info("generator check startup......completed");
			} else {
				check.shutdown();
				logger.info("generator check  startup......failed");
			}
		}
		Runtime.getRuntime().addShutdownHook(new ShutdownHook(check));
	}
	
	/**
	 * 从配置文件中读取参数变量值到程序中
	 * @param path
	 * @return
	 */
	private boolean initParamsFromConfigFile(String path) {
		try {
			String configFile ="E:/feedskback/search/trunk/base_system/checkserver4jdbm/conf"+File.separator + "generator_check_config.properties";
			ConfigFileUtil config = ConfigFileUtil.getInstance();
			pro = null;
			if (path != null && !path.equals("")) {
				pro = config.getProperties(new FileInputStream(path));
			} else {
				config.setConfigFile(configFile);
				pro = config.getProperties();
			}
			if (pro != null) {
				//thread pool
				try{
					minPoolSize = Integer.valueOf(pro.getProperty("minPoolSize")).intValue();
				} catch(Exception e){}//ig
				try{
					maximumPoolSize = Integer.valueOf(pro.getProperty("maximumPoolSize")).intValue();
				} catch(Exception e){}//ig
				
				try{
					keepAliveTime = Integer.valueOf(pro.getProperty("keepAliveTime")).intValue();
				} catch(Exception e){}//ig
				
				try{
					btreeBuffer = Integer.valueOf(pro.getProperty("btreeBuffer")).intValue();
				} catch(Exception e){}//ig
				
				//minPoolSize = Integer.valueOf(pro.getProperty("minPoolSize")).intValue();
				//log4j
				log4jConfiguration = pro.getProperty("log4j.Configuration");
				String dirs = pro.getProperty("indexDirs");
				databaseName = pro.getProperty("databaseName");
				checkType = pro.getProperty("checkType");
				indexDirs = dirs.split(",");
				
				dicPath = pro.getProperty("dic.dir");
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
			logger.info("generator check begin shutdown...");
			
			if ( threadPool != null){
				threadPool.shutdownAfterProcessingCurrentlyQueuedTasks();
				threadPool.shutdownNow();
				threadPool = null;
			}
			
			logger.info("generator checkshutdown......completed");
		} catch (Exception e) {
			e.printStackTrace();
			logger.info("generator check shutdown......failed");
			logger.error(e);
			return false;
		}
		return true;
	}
	
	public void initDataBase(){
		checker = new Checker();
		try {
			checker.init(databaseName, "md5_tree");
			checker.setBTreeBuffer(btreeBuffer);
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
			
			if("optimize".equals(checkType)){
				logger.info("do optimize  ................") ;
			}else{
				logger.info("init database!");
				initDataBase();
				System.setProperty("dic.dir", dicPath);
				Tagger.getFormatSegResult("分词初始化!");
				System.out.println("init segment! success!");
				
			}
			
			
			threadPool = new BaseThreadPool(minPoolSize,maximumPoolSize);
			
			logger.info("start check!");
			
			
			
			for (int i = 0; indexDirs != null && i < indexDirs.length; i++) {
				LuceneCheck check = new LuceneCheck(indexDirs[i],checker,checkType);
				if("optimize".equals(checkType)){
					check.run();
				}else{
					threadPool.executor(check);
				}
				
			}
			
		} catch (Exception e) {
			logger.error(e);
			e.printStackTrace();
			return false;
		}
		return true;
	}

}