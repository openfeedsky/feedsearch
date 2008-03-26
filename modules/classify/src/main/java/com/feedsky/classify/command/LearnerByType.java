package com.feedsky.classify.command;

import java.io.FileInputStream;
import java.util.Properties;

import org.apache.log4j.Logger;

import com.feedsky.classify.domain.ClassifyInfo;
import com.feedsky.classify.learning.clazz.Learner;
import com.feedsky.classify.learning.clazz.LearnerCycle;
import com.feedsky.classify.util.ConfigFileUtil;
import com.feedsky.command.util.Command;
import com.feedsky.command.util.Parameter;


/**
 * 自动学习类，添加一个新的分类，包含添加code对照表，并自动生成一个新的二维表文件
 * LearnerByType.java
 *
 * @author <a href="mailto:ttitfly@gmail.com">mahaibo</a>
 */

public class LearnerByType  extends Parameter implements Command{

//	 Logger
	private static Logger logger = Logger.getLogger(LearnerByType.class);
	private ClassifyInfo classifyInfo = new ClassifyInfo();
	
	
	private boolean isCycle = false;
	
	public boolean startup() {
		try {
			/* 初始化日志服务 */
			
			initLog4j("learnerbytype");
			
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
			String configFile ="D:\\projectsvn\\trunk\\classify\\conf\\learningByType_config.properties";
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
				classifyInfo.dictDir = pro.getProperty("dictDir");;//猎兔分词文件
				classifyInfo.newClazzFile = pro.getProperty("newClazzFile");;//生成的新的二维表文件
				
				
				classifyInfo.indexDir = pro.getProperty("indexDir") ;//原索引目录
				classifyInfo.srcDir = pro.getProperty("srcDir");//新分类的基础文件目录
				classifyInfo.codeNum = pro.getProperty("codeNum");//新分类的编号
				classifyInfo.codeChinese = pro.getProperty("codeChinese");//新分类的中文名称
				classifyInfo.sogouDir = pro.getProperty("sogouDir");//sogou语料库索引目录
				
				try{
					isCycle = Boolean.valueOf(pro.getProperty("isCycle"));
				}catch(Exception e){
					isCycle = false;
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

	public void executeTask(){
		if(isCycle){
			LearnerCycle learner = new LearnerCycle();
			learner.init(classifyInfo.codeFile, classifyInfo.dictDir, classifyInfo.indexDir, classifyInfo.newClazzFile, classifyInfo.srcDir, classifyInfo.codeNum, classifyInfo.codeChinese,classifyInfo.sogouDir);
			boolean isSuccess = learner.learning(0);
		}else{
			Learner learner = new Learner();
			learner.init(classifyInfo.codeFile, classifyInfo.dictDir, classifyInfo.indexDir, classifyInfo.newClazzFile, classifyInfo.srcDir, classifyInfo.codeNum, classifyInfo.codeChinese);
			boolean isSuccess = learner.learning();
		}
	}
	
	/**
	 * @param args
	 */
	public static void main(String[] args) {
		LearnerByType work = new LearnerByType();
		String confPath = null;
		//接收参数
		if (args != null && args.length > 0) {
			System.out.println(args[0]);
			confPath = args[0];
		}
		if (work.initParamsFromConfigFile(confPath)){
			if (work.startup()){
				logger.info("LearnerByType startup......completed");
				work.executeTask();
				
			} else {
				work.shutdown();
				logger.info("LearnerByType startup......failed");
			}
		}
		Runtime.getRuntime().addShutdownHook(new ShutdownHook(work));
	}
}
