package com.feedsky.luceneindex.command;

import java.io.File;
import java.io.FileInputStream;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;

import org.apache.log4j.Logger;
import org.apache.lucene.analysis.cw.SegmenterUtils;
import org.apache.lucene.analysis.cw.segmenter;

import com.feedsky.command.util.Command;
import com.feedsky.command.util.Parameter;
import com.feedsky.util.ConfigFileUtil;
import com.feedsky.util.FileUtil;

public class AddWordToDictionary  extends Parameter implements Command{
//	 Logger
	private static Logger logger = Logger.getLogger(AddWordToDictionary.class);
	private String addDicitionaryFile;
	
	/**
	 * @param args
	 */
	public static void main(String[] args) {
		AddWordToDictionary addWordToDictionary = new AddWordToDictionary();
		String confPath = null;
		// 接收参数
		if (args != null && args.length > 0) {
			System.out.println(args[0]);
			confPath = args[0];
		}
		if (addWordToDictionary.initParamsFromConfigFile(confPath)) {
			if (addWordToDictionary.startup()) {
				logger.info("AddWordToDictionary startup......completed");
				
				addWordToDictionary.executeAdd();

			} else {
				addWordToDictionary.shutdown();
				logger.info("AddWordToDictionary  startup......failed");
			}
		}
		Runtime.getRuntime().addShutdownHook(new ShutdownHook(addWordToDictionary));
	}
	
	/**
	 * 从配置文件中读取参数变量值到程序中
	 * 
	 * @param path
	 * @return
	 */
	private boolean initParamsFromConfigFile(String path) {
		try {
			String configFile = "D:/projectsvn/trunk/luceneindex/conf/"
					+ File.separator + "addword_to_dictionary.properties";
			ConfigFileUtil config = ConfigFileUtil.getInstance();
			Properties pro = null;
			if (path != null && !path.equals("")) {
				pro = config.getProperties(new FileInputStream(path));
			} else {
				config.setConfigFile(configFile);
				pro = config.getProperties();
			}
			if (pro != null) {
//				 log4j
				log4jConfiguration = pro.getProperty("log4j.Configuration");
				// 读取配置文件中所有的参数变量值
				addDicitionaryFile = pro.getProperty("addDicitionaryFile");
				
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
	
	
	public boolean startup() {
		try {
			/* 初始化日志服务 */
			initLog4j("generator-mining");
		} catch (Exception e) {
			logger.error(e);
			e.printStackTrace();
			return false;
		}
		return true;
	}

	public boolean shutdown() {
		return true;
	}
	
	public void executeAdd(){
		List list = FileUtil.LoadLines(addDicitionaryFile);
//		Segment segment = new Segment(1,dicitionaryBathPath);
		for (Iterator iter = list.iterator(); iter.hasNext();) {
			try{
				String word = (String) iter.next();
//				word = new String(word.getBytes(),"UTF-8");
				segmenter mainsegmenter = SegmenterUtils.getSegmenter("zword.obj");
				mainsegmenter.addword(word);
				
				System.out.println(word+"add dictionary success");
				logger.info(word+"add dictionary success");
			}catch(Exception e){
				logger.info(e);
			}
		}
	}
	
	
}
