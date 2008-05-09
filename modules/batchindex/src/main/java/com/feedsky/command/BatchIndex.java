package com.feedsky.command;

import java.io.File;
import java.io.FileInputStream;
import java.util.Properties;

import org.apache.log4j.Logger;

import com.feedsky.IceClientFactory;
import com.feedsky.command.util.Command;
import com.feedsky.command.util.Parameter;
import com.feedsky.dbdao.DBConnectionManager;
import com.feedsky.jms.Sender;
import com.feedsky.jms.mcc.MCCJMSConnectionFactory;
import com.feedsky.jms.mcc.MCCJMSSender;
import com.feedsky.jms.openjms.JMSConnectionFactory;
import com.feedsky.jms.openjms.JMSSender;
import com.feedsky.threadpool.BaseThreadPool;
import com.feedsky.util.ConfigFileUtil;
import com.feedsky.work.ExecuteTask;

/**
 * 批量索引主程序
 */
public final class BatchIndex extends Parameter implements Command{
	// Logger
	private static Logger logger = Logger.getLogger(BatchIndex.class);
	/*应用名称*/
	public static final String COMMAND_NAME = "batchIndex";
	/*工作线程池*/
	private BaseThreadPool threadPool = null;
	private static Sender sender = null;
	private  String feedIds;
	private  int isPoint = 1;
	private long minItemId = 1;
	private long maxItemId = 800000;
	
	
	/**
	 * 批量索引启动(分步骤初始化启动进启，并启动)
	 */
	public boolean startup() {
		try {
			initLog4j(COMMAND_NAME);
			
			/* 初始化线程池 */
			initThreadPool();
			
			/* 初始化DB */
			initDatabase();
		
			initIceClient();
			
			initMCC();
			
		} catch (Exception e) {
			logger.error(e);
			e.printStackTrace();
			return false;
		}
		return true;
	}
	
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
	 * 安全停止运行
	 * @return
	 */
	public boolean shutdown() {
		try {
			logger.info("batchIndex begin shutdown...");
			
			//停止工作线程池
			if ( threadPool != null){
				threadPool.shutdownAfterProcessingCurrentlyQueuedTasks();
				threadPool.shutdownNow();
				threadPool = null;
			}
			// close db pool
			if ( isUseProxool )
				DBConnectionManager.closeProxool();
			
			//关闭到消息中心的所有连接
			if ( jmsType.equals("mcc")) 
				MCCJMSConnectionFactory.close();
			else
				JMSConnectionFactory.close();
			
			//关闭到ICE的连接
			IceClientFactory.getInstance().destroy();
			
			logger.info("batchIndex shutdown......completed");
		} catch (Exception e) {
			e.printStackTrace();
			logger.info("batchIndex shutdown......failed");
			logger.error(e);
			return false;
		}
		return true;
	}
	/**
	 * 初始化ICE Client
	 *
	 */
	public void initIceClient(){
		//设置ICE连接对象
		IceClientFactory.getInstance().initIce(iceClientConfig);
	}
	
	public void initMCC(){
		
		//使用MCC消息中心
		if ( jmsType.equals("mcc")){
			//设置消息发送对象
			sender = new MCCJMSSender(resultDestName);
			//初始化连接工厂
			MCCJMSConnectionFactory.rebuildJMSConnectionFactory(mccHostName, mccPort);
		} else { //使用openjms
			//设置消息发送对象
			sender = new JMSSender(resultDestName);
			//初始化连接工厂
			try{
				JMSConnectionFactory.rebuildJMSConnectionFactory(namingFactoryInitial, providerUrl, factoryName);
			}catch(Exception e){
				logger.info(e);
			}
		}
		
	}
	/**
	 * 初始化工作线程池
	 */
	private void initThreadPool() {
		threadPool = new BaseThreadPool(minPoolSize,maximumPoolSize);
	}
	
	/**
	 * 从配置文件中读取参数变量值到程序中
	 * @param path
	 * @return
	 */
	private boolean initParamsFromConfigFile(String path) {
		try {
			String configFile ="D:/projectsvn/trunk/batchIndex2/"+
				"conf" + File.separator + "batchindex_config.properties";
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
				//jms
				providerUrl = pro.getProperty("java.naming.provider.url");
				namingFactoryInitial = pro.getProperty("java.naming.factory.initial");
				factoryName = pro.getProperty("factoryName");
				
				resultDestName=pro.getProperty("resultDestName");
				//mcc
				mccHostName = pro.getProperty("mcc.hostname");
				
				try {
					mccPort = Integer.valueOf(pro.getProperty("mcc.port")).intValue();
				}catch(Exception e){}
				//判断使用的是什么类型的消息中心
				if ( mccHostName == null || mccHostName.equals(""))
					jmsType = "openjms";
				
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
	
				//log4j
				log4jConfiguration = pro.getProperty("log4j.Configuration");
				
				// ice 
				proxySourceFeed = pro.getProperty("ice.proxy");
				iceClientConfig = pro.getProperty("ice.client.config");
				
//				db 
				driverClass = pro.getProperty("driverClass");
				jdbcUrl = pro.getProperty("jdbcUrl");
				userName = pro.getProperty("userName");
				password = pro.getProperty("password");
				jndiName = pro.getProperty("db.jndi.name");
				jndiInitFactory = pro.getProperty("db.jndi.Initial.Factory");
				jndiProviderUrl = pro.getProperty("db.jndi.provider.url");
				isUseProxool = Boolean.valueOf(pro.getProperty("isUseProxool"));
				
				//point feed
				
				feedIds = pro.getProperty("feedIds");
				

				try{
					minItemId = Long.valueOf(pro.getProperty("minItemId")).longValue();
				} catch(Exception e){}//ig
				

				try{
					maxItemId = Long.valueOf(pro.getProperty("maxItemId")).longValue();
				} catch(Exception e){}//ig
//				isPoint = Boolean.valueOf(pro.getProperty("isPoint"));
				isPoint = Integer.valueOf(pro.getProperty("isPoint")).intValue();
				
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
		BatchIndex work = new BatchIndex();
		String confPath = null;
		//接收参数
		if (args != null && args.length > 0) {
			System.out.println(args[0]);
			confPath = args[0];
		}
		if (work.initParamsFromConfigFile(confPath)){
			if (work.startup()){
				logger.info("batchIndex startup......completed");	
				ExecuteTask eTask = new ExecuteTask(work.threadPool,work.proxySourceFeed,work.sender,work.feedIds,work.isPoint,work.minItemId,work.maxItemId);
				eTask.work();
			} else {
				work.shutdown();
				logger.info("batchIndex startup......failed");
			}
		}
		Runtime.getRuntime().addShutdownHook(new ShutdownHook(work));
	}
}
