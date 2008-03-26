package com.feedsky.classify.command;

import java.io.FileInputStream;
import java.util.Properties;

import org.apache.log4j.Logger;

import com.feedsky.classify.domain.ClassifyInfo;
import com.feedsky.classify.train.index.TrainIndex;
import com.feedsky.classify.train.naivebayes.GeneratorDirectory;
import com.feedsky.classify.util.ConfigFileUtil;
import com.feedsky.command.util.Command;
import com.feedsky.command.util.Parameter;


/**
 * 第一次二维表的生成，根据目录生成索引，并提取二维表文件
 * LearnerByType.java
 *
 * @author <a href="mailto:ttitfly@gmail.com">mahaibo</a>
 */

public class BaseIndexAndGeneratorDict  extends Parameter implements Command{

//	 Logger
	private static Logger logger = Logger.getLogger(BaseIndexAndGeneratorDict.class);
	private ClassifyInfo classifyInfo = new ClassifyInfo();
	
	public boolean startup() {
		try {
			/* 初始化日志服务 */
			
			initLog4j("baseIndexAndGeneratorDict");
			
		} catch (Exception e) {
			logger.error(e);
			e.printStackTrace();
			return false;
		} 
		return true;
	}
	
	
	
	
	
	/**
	 * 安全停止运行
	 * @return
	 */
	public boolean shutdown() {
		try {
			logger.info("controller shutdown......completed");
		} catch (Exception e) {
			e.printStackTrace();
			logger.error(e);
			return false;
		}
		return true;
	}
	

	
	
	/**
	 * 从配置文件中读取参数变量值到程序中
	 * @param path
	 * @return
	 */
	private boolean initParamsFromConfigFile(String path) {
		try {
			String configFile ="D:\\projectsvn\\trunk\\classify\\conf\\baseIndexAndGeneratorDict_config.properties";
			ConfigFileUtil config = ConfigFileUtil.getInstance();
			Properties pro = null;
			if (path != null && !path.equals("")) {
				pro = config.getProperties(new FileInputStream(path));
			} else {
				config.setConfigFile(configFile);
				pro = config.getProperties();
			}
			if (pro != null) {
				//读取配置文件中所有的参数变量值

				//log4j
				log4jConfiguration = pro.getProperty("log4j.Configuration");
				
				//classifyer
				classifyInfo.codeFile = pro.getProperty("codeFile");//对照表文件
				classifyInfo.newClazzFile = pro.getProperty("newClazzFile");;//生成的新的二维表文件
				classifyInfo.dictDir = pro.getProperty("dictDir");;//猎兔分词文件
				classifyInfo.indexDir = pro.getProperty("indexDir") ;//原索引目录
				classifyInfo.firstClassFile =  pro.getProperty("firstClassFile");//第一次索引的原始数据目录，有一定格式限制
				
				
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

	public void executeTask(){
		TrainIndex index = new TrainIndex();
//		index.optimize("c:\\train\\index\\");
		index.generatorIndex(classifyInfo.firstClassFile, classifyInfo.indexDir,classifyInfo.dictDir);
		
		GeneratorDirectory mm = new GeneratorDirectory();
		mm.generatorClazzFile(classifyInfo.indexDir, classifyInfo.newClazzFile, classifyInfo.codeFile);
	}
	
	/**
	 * @param args
	 */
	public static void main(String[] args) {
		BaseIndexAndGeneratorDict work = new BaseIndexAndGeneratorDict();
		String confPath = null;
		//接收参数
		if (args != null && args.length > 0) {
			System.out.println(args[0]);
			confPath = args[0];
		}
		if (work.initParamsFromConfigFile(confPath)){
			if (work.startup()){
				logger.info("BaseIndexAndGeneratorDict startup......completed");
				work.executeTask();
				
			} else {
				work.shutdown();
				logger.info("BaseIndexAndGeneratorDict startup......failed");
			}
		}
		Runtime.getRuntime().addShutdownHook(new ShutdownHook(work));
	}
}
