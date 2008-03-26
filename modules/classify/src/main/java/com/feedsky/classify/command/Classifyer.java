package com.feedsky.classify.command;

import java.io.FileInputStream;
import java.util.Properties;

import javax.naming.NamingException;

import org.apache.log4j.Logger;

import com.feedsky.classify.dao.DBConnectionManager;
import com.feedsky.classify.domain.ClassifyInfo;
import com.feedsky.classify.listener.ClassifyerListener;
import com.feedsky.classify.util.ConfigFileUtil;
import com.feedsky.command.util.Command;
import com.feedsky.command.util.Parameter;
import com.feedsky.jms.Listener;
import com.feedsky.jms.mcc.MCCJMSConnectionFactory;
import com.feedsky.jms.mcc.MCCJMSListener;
import com.feedsky.jms.openjms.JMSConnectionFactory;
import com.feedsky.jms.openjms.JMSListener;
import com.feedsky.threadpool.BaseThreadPool;


/**
 * 从爬虫发的lucene_classify队列里取item信息，并判断其是哪个分类
 * Classifyer.java
 *
 * @author <a href="mailto:ttitfly@gmail.com">mahaibo</a>
 */

public class Classifyer  extends Parameter implements Command{

//	 Logger
	private static Logger logger = Logger.getLogger(Classifyer.class);
	private ClassifyInfo classifyInfo = new ClassifyInfo();
	
	
	/*定义一个线程池*/
	private BaseThreadPool threadPool = null;
	
	private Listener listener = null;
	
	public boolean startup() {
		try {
			/* 初始化日志服务 */
			
			initLog4j("classifyer");
			
			initThreadPool();
			
			/* 初始化DB */
			initDatabase();
			
//			初始化消息监听器
			initListener();
			//开始接收任务
			listener.listen();
		} catch (Exception e) {
			logger.error(e);
			e.printStackTrace();
			return false;
		} 
		return true;
	}
	
	
	/**
	 * 初始化消息监听器
	 * @throws NamingException 
	 */
	private void initListener() throws NamingException {
		/*初始化消息监听处理对象*/
		ClassifyerListener messageListener = new ClassifyerListener(threadPool,classifyInfo);
		
		
		/* 初始化监听器 */
		//使用MCC消息中心
		if ( jmsType.equals("mcc")){
		//初始化listener
			listener = new MCCJMSListener(listenDestName,messageListener);
			//初始化连接工厂
			MCCJMSConnectionFactory.rebuildJMSConnectionFactory(mccHostName, mccPort);
		} else { //使用openjms
			//初始化listener
			listener = new JMSListener(listenDestName,messageListener);
			//初始化连接工厂
			JMSConnectionFactory.rebuildJMSConnectionFactory(namingFactoryInitial, providerUrl, factoryName);
		}
	}
	
	/**
	 * 初始化爬虫工作线程池
	 */
	private void initThreadPool() {
		threadPool = new BaseThreadPool(minPoolSize,maximumPoolSize);
	}
	
	
	/**
	 * 安全停止运行
	 * @return
	 */
	public boolean shutdown() {
		try {
//			停止消息监听
			if (listener != null) {
				listener.stop();
			}
			//停止工作线程池
			if ( threadPool != null){
				threadPool.shutdownAfterProcessingCurrentlyQueuedTasks();
				threadPool.shutdownNow();
				threadPool = null;
			}
			//关闭到消息中心的所有连接
			if ( jmsType.equals("mcc")) 
				MCCJMSConnectionFactory.close();
			else
				JMSConnectionFactory.close();
			
			//等待五秒，完成已经工作的任务
			Thread.sleep(5000);
			// close db pool
			if ( isUseProxool )
				DBConnectionManager.closeProxool();
			
			logger.info("controller shutdown......completed");
		} catch (Exception e) {
			e.printStackTrace();
			logger.error(e);
			return false;
		}
		return true;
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
	 * 从配置文件中读取参数变量值到程序中
	 * @param path
	 * @return
	 */
	private boolean initParamsFromConfigFile(String path) {
		try {
			String configFile ="D:\\projectsvn\\trunk\\classify\\conf\\classify_config.properties";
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
//				读取配置文件中所有的参数变量值
				//jms
				providerUrl = pro.getProperty("java.naming.provider.url");
				namingFactoryInitial = pro.getProperty("java.naming.factory.initial");
				factoryName = pro.getProperty("factoryName");
				listenDestName=pro.getProperty("listenDestName");
				//mcc
				mccHostName = pro.getProperty("mcc.hostname");
				try {
					mccPort = Integer.valueOf(pro.getProperty("mcc.port")).intValue();
				}catch(Exception e){}
				//判断使用的是什么类型的消息中心
				if ( mccHostName == null || mccHostName.equals(""))
					jmsType = "openjms";
				
				//thread pool
				minPoolSize = Integer.valueOf(pro.getProperty("minPoolSize")).intValue();
				maximumPoolSize = Integer.valueOf(pro.getProperty("maximumPoolSize")).intValue();
				keepAliveTime = Integer.valueOf(pro.getProperty("keepAliveTime")).intValue();
				//log4j
				log4jConfiguration = pro.getProperty("log4j.Configuration");
				//db
				driverClass = pro.getProperty("driverClass");
				jdbcUrl = pro.getProperty("jdbcUrl");
				userName = pro.getProperty("userName");
				password = pro.getProperty("password");
				jndiName = pro.getProperty("db.jndi.name");
				jndiInitFactory = pro.getProperty("db.jndi.Initial.Factory");
				jndiProviderUrl = pro.getProperty("db.jndi.provider.url");
				isUseProxool = Boolean.valueOf(pro.getProperty("isUseProxool"));
				
				//classifyer
				classifyInfo.codeFile = pro.getProperty("codeFile");//对照表文件
				classifyInfo.dictDir = pro.getProperty("dictDir");;//猎兔分词文件
				classifyInfo.newClazzFile = pro.getProperty("newClazzFile");;//生成的新的二维表文件
			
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

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		Classifyer work = new Classifyer();
		String confPath = null;
		//接收参数
		if (args != null && args.length > 0) {
			System.out.println(args[0]);
			confPath = args[0];
		}
		if (work.initParamsFromConfigFile(confPath)){
			if (work.startup()){
				logger.info("classifyer startup......completed");
				
			} else {
				work.shutdown();
				logger.info("classifyer startup......failed");
			}
		}
		Runtime.getRuntime().addShutdownHook(new ShutdownHook(work));
	}
}
