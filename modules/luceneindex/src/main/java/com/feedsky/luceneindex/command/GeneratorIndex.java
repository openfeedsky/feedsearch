package com.feedsky.luceneindex.command;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.rmi.RMISecurityManager;
import java.rmi.registry.LocateRegistry;
import java.util.Properties;

import javax.naming.NamingException;

import org.apache.log4j.Logger;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import FeedCenter.FeedManagerPrx;

import com.feedsky.appice.SrcFeedDatabaseManagerPrx;
import com.feedsky.classify.work.naivebayes.Classifyer;
import com.feedsky.command.util.Command;
import com.feedsky.command.util.Parameter;
import com.feedsky.jms.Listener;
import com.feedsky.jms.Sender;
import com.feedsky.jms.mcc.MCCJMSConnectionFactory;
import com.feedsky.jms.mcc.MCCJMSListener;
import com.feedsky.jms.mcc.MCCJMSSender;
import com.feedsky.jms.openjms.JMSConnectionFactory;
import com.feedsky.jms.openjms.JMSListener;
import com.feedsky.jms.openjms.JMSSender;
import com.feedsky.luceneindex.info.FeedInfoCreator;
import com.feedsky.luceneindex.info.ItemInfoCreator;
import com.feedsky.luceneindex.listener.LuceneMessageListener;
import com.feedsky.luceneindex.sync.SearcherSync;
import com.feedsky.search.rmi.SearcherWork;
import com.feedsky.util.ConfigFileUtil;
/**
 * @author <a href="mailto:ttitfly@163.com">haibo</a>
 */ 
public class GeneratorIndex extends Parameter implements Command{

//	 Logger
	private static Logger logger = Logger.getLogger(GeneratorIndex.class);
	/*应用名称*/
	//public static final String COMMAND_NAME = "generatorIndex";
	/*消息中心监听器*/
	private Listener listener = null;
	private LuceneMessageListener luceneListener;
	private String indexDir;
	private String sendMiningDestName;
	
	//=====================//
	private String classPath;
	private String codePath;
	private String IDFPath;
	private String type; //程序类型 itemIndex feedIndex?
	
	private int mergeFactor = 100;
	private int maxMergeDocs = 1000;
	private int minMergeDocs = 1000;
	private int maxFieldLength = 2000;
	private int maxBufferedDocs = 10000;
	//rmi Server url
	private String serverUrl ;
	//rmi 绑定的名字
	private String bindName;
	private Directory directory;
	private String dicitionaryPath;
	private SearcherSync searcherSync;
	private Classifyer classifyer;
	private FeedInfoCreator feedInfoCreator;
	private String 	iceProxy;
	private String feedManagerProxy;
	
	/**
	 * 爬虫启动(分步骤初始化启动进启，并启动)
	 */
	public boolean startup() {
		try {
			/* 初始化日志服务 */
			
			initLog4j("generator-index");

			/* 初始化Directory */
			initDirectory();
			
			initSegements();
			
			initClassifyer();
			
			if(type.equalsIgnoreCase("feedIndex")){
				initInfoCreator();
			}
			
//			初始化消息接收器
			initListener();
			
//			开始接收任务
			listener.listen();
			//初始化RMI Server
			initRMI();
			
			startSync();
			
		} catch (Exception e) {
			logger.error(e);
			e.printStackTrace();
			return false;
		}
		return true;
	}
	
	//假如配置信息中 设置为 IndexFeed 程序 则 初始化以下信息
	private void initInfoCreator() {
		com.feedsky.luceneindex.info.IceClientFactory.getInstance().initIce("");
		SrcFeedDatabaseManagerPrx iceClient = com.feedsky.luceneindex.info.IceClientFactory.getInstance().getSrcFeedDatabaseManagerPrx(iceProxy);
		FeedManagerPrx iceFeedManager = com.feedsky.luceneindex.info.IceClientFactory.getInstance().getFeedManagerPrx(feedManagerProxy);
		
		ItemInfoCreator itemInfoCreator = new ItemInfoCreator();
		itemInfoCreator.setClassifyer(classifyer);
		
		feedInfoCreator = new FeedInfoCreator(iceClient, iceFeedManager, itemInfoCreator);
	}

	private void initClassifyer() {
		System.setProperty("clazz.path", classPath);
		System.setProperty("code.path", codePath);
		System.setProperty("IDF.path", IDFPath);
		classifyer = new Classifyer("clazz.db");
		
	}

	public void startSync(){
		searcherSync = new SearcherSync("//" + serverUrl + "/" + bindName,indexDir);
		Thread thread = new Thread(searcherSync);
		thread.start();
		logger.info("start sync success...");
	}
	
	public void initSegements(){
		 boolean create = false;
		//判断是否为索引目录
		 if(!IndexReader.indexExists(indexDir)){
			create = true;
		 }
		 //如果是第一次，则生成segment文件
		 if(create == true){
			 try{
				 IndexWriter indexWriter = getIndexWriter(directory,create);
				 indexWriter.optimize();
				 indexWriter.close();				 
			 }catch(Exception e){
				 e.printStackTrace();
				 logger.info(e);
			 }
		 }
	}
	/**
	 * 安全停止爬虫运行
	 * @return
	 */
	public boolean shutdown() {
		try {
			logger.info("generator index begin shutdown...");
			
			//停止消息监听
			if (listener != null) {
				listener.stop();
			}
			
			
			//关闭到消息中心的所有连接
			if ( jmsType.equals("mcc")) 
				MCCJMSConnectionFactory.close();
			else
				JMSConnectionFactory.close();
			
			if(searcherSync != null){
				searcherSync.setRunning(false);
			}
			
			logger.info("generator indexshutdown......completed");
		} catch (Exception e) {
			e.printStackTrace();
			logger.info("generator index shutdown......failed");
			logger.error(e);
			return false;
		}
		return true;
	}
	
	
	private void initRMI(){
		//第一安全配置
    	if (System.getSecurityManager() == null) {
            System.setSecurityManager( new RMISecurityManager() );
        }
    	//注册
    	startRMIRegistry(serverUrl);
//    	try {
//    		String ports[] = serverUrl.split(":");
//    		int port = Integer.parseInt(ports[1]);
//    		LocateRegistry.createRegistry(port);
//    	} catch (Exception e) {
//    		e.printStackTrace();
//    	}

    	//用同一个Directory 就可以及时搜索到最新索引的信息了
    	SearcherWork searcherWork = new SearcherWork("//" + serverUrl + "/" + bindName, directory,indexDir);
    	
    	searcherWork.run();
//    	try{
//    		Thread.sleep(30000);
//    	}catch(Exception e){
//    		logger.info(e);
//    	}
    	
	}
	
	
	
	/**
	 * 初始化数据库连接
	 */
	private void initDirectory(){
		directory = this.getDirectory(indexDir);
		
		try {
			if(IndexReader.isLocked(directory)) directory.clearLock("write.lock");
		} catch (IOException e) {
			logger.error("clear lock file error!");
		}
	}

	/**
	 * 初始化消息监听器
	 * @throws NamingException 
	 */
	private void initListener() throws NamingException {

		/*初始化消息监听处理对象*/
		luceneListener =  new LuceneMessageListener(indexDir,directory,classifyer,feedInfoCreator);

		/*初始化监听器*/
		Sender sender;
		//使用MCC消息中心
		if ( jmsType.equals("mcc")){
			//设置消息发送对象
			sender = new MCCJMSSender(sendMiningDestName);
			luceneListener.setSender(sender);
			luceneListener.setMaxBufferedDocs(maxBufferedDocs);
			luceneListener.setMaxFieldLength(maxFieldLength);
			luceneListener.setMaxMergeDocs(maxMergeDocs);
			luceneListener.setMergeFactor(mergeFactor);
			luceneListener.setMinMergeDocs(minMergeDocs);
			//初始化listener
			//messageListener做为参数传递给MCCJMSListener,监听只需要传递监听类和监听的队列
			listener = new MCCJMSListener(listenDestName,luceneListener);
			
			//初始化连接工厂
			MCCJMSConnectionFactory.rebuildJMSConnectionFactory(mccHostName, mccPort);
			System.out.println(listenDestName + " "+mccHostName+" "+mccPort);
		} else { //使用openjms
			//设置消息发送对象
			sender = new JMSSender(resultDestName);
			//初始化listener
			listener = new JMSListener(listenDestName,luceneListener);
			//初始化连接工厂
			JMSConnectionFactory.rebuildJMSConnectionFactory(namingFactoryInitial, providerUrl, factoryName);
		}
		
	}
	
	
	/**
	 * 从配置文件中读取参数变量值到程序中
	 * @param path
	 * @return
	 */
	private boolean initParamsFromConfigFile(String path) {
		try {
			String configFile ="D:/projectsvn/trunk/luceneindex/conf/"+
				 File.separator + "generator_index_config.properties";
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
				
				//thread pool
				try{
					minPoolSize = Integer.valueOf(pro.getProperty("minPoolSize")).intValue();
				} catch(Exception e){}//ig
				try{
					maximumPoolSize = Integer.valueOf(pro.getProperty("maximumPoolSize")).intValue();
				} catch(Exception e){}//ig
				try{
					keepAliveTime = Integer.valueOf(pro.getProperty("keepAliveTime")).intValue();
				} catch(Exception e){}//ig]
				
				
				
				//log4j
				log4jConfiguration = pro.getProperty("log4j.Configuration");
				
				//jms
				providerUrl = pro.getProperty("java.naming.provider.url");
				namingFactoryInitial = pro.getProperty("java.naming.factory.initial");
				factoryName = pro.getProperty("factoryName");
				listenDestName=pro.getProperty("listenDestName");
				sendMiningDestName=pro.getProperty("sendMiningDestName");
				//mcc
				mccHostName = pro.getProperty("mcc.hostname");
				
				//分类 IDF
				classPath = pro.getProperty("clazz.path");
				codePath = pro.getProperty("code.path");
				IDFPath = pro.getProperty("IDF.path");
				type = pro.getProperty("type");
				
				//初始化 ICE 配置信息				
				iceProxy = pro.getProperty("ice.proxy");
				feedManagerProxy= pro.getProperty("feedManager.proxy");
				
				indexDir = pro.getProperty("indexDir");
				//oriSegmentFile = pro.getProperty("oriSegmentFile");
				try {
					mccPort = Integer.valueOf(pro.getProperty("mcc.port")).intValue();
				}catch(Exception e){}
				//判断使用的是什么类型的消息中心
				if ( mccHostName == null || mccHostName.equals(""))
					jmsType = "openjms";
				
				try{
					mergeFactor = Integer.valueOf(pro.getProperty("mergeFactor")).intValue();
				} catch(Exception e){}
				try{
					maxMergeDocs = Integer.valueOf(pro.getProperty("maxMergeDocs")).intValue();
				} catch(Exception e){}
				try{
					minMergeDocs = Integer.valueOf(pro.getProperty("minMergeDocs")).intValue();
				} catch(Exception e){}
				try{
					maxFieldLength = Integer.valueOf(pro.getProperty("maxFieldLength")).intValue();
				} catch(Exception e){}
				try{
					maxBufferedDocs = Integer.valueOf(pro.getProperty("maxBufferedDocs")).intValue();
				} catch(Exception e){}
				
				
				
				//RMI
				serverUrl = pro.getProperty("serverUrl");
				bindName = pro.getProperty("bindName");
				
				dicitionaryPath = pro.getProperty("dicitionaryPath");
				
				System.setProperty("dic.dir",dicitionaryPath );
				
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
		GeneratorIndex gerneratorIndex = new GeneratorIndex();
		String confPath = null;
		//接收参数
		if (args != null && args.length > 0) {
			System.out.println(args[0]);
			confPath = args[0];
		}
		if (gerneratorIndex.initParamsFromConfigFile(confPath)){
			if (gerneratorIndex.startup()){
				logger.info("generator index startup......completed");
			} else {
				gerneratorIndex.shutdown();
				logger.info("generator index  startup......failed");
			}
		}
		Runtime.getRuntime().addShutdownHook(new ShutdownHook(gerneratorIndex));
	}
	
	
	private  void startRMIRegistry(String address) {
		try{
			int portNum = getPortNum(address);
			LocateRegistry.createRegistry(portNum);
	     }catch(Exception e){
	    	 logger.info(e);
	     }
	     
	}
	/**
	 * 获得IndexWriter对象
	 * @param directory
	 * @param create
	 * @return
	 */
	public IndexWriter getIndexWriter(Directory directory,boolean create){
		IndexWriter iw = null;
		try{
		    iw = new IndexWriter(directory, new StandardAnalyzer() , create);
		}catch(Exception e){
			logger.info(e);
			e.printStackTrace();
			//clearLockFiles();
		}
		
		return iw;
	}
	
	private  int getPortNum(String address){
		if(address==null)
			return 2006; //Default port
		int index = address.lastIndexOf(':');
		if(index<0 || index==address.length()-1)
			return 2006;
		
		String portStr = address.substring(index+1);
		
		int portNum = Integer.parseInt(portStr);
		
		return portNum;
	}
	
	
	/**
	 * 获得Directory对象，供 IndexWriter对象使用
	 * @param indexDir
	 * @return
	 */
	public Directory getDirectory(String indexDir){
		Directory directory = null;
		try{
			directory = FSDirectory.getDirectory(indexDir);
		}catch(Exception e){
			logger.info(e);
			//clearLockFiles();
		}
		return directory;
	}
	
	public void copyFile(File in, File out) throws Exception {
	     FileInputStream fis  = new FileInputStream(in);
	     FileOutputStream fos = new FileOutputStream(out);
	     byte[] buf = new byte[1024];
	     int i = 0;
	     while((i=fis.read(buf))!=-1) {
	       fos.write(buf, 0, i);
	       }
	     fis.close();
	     fos.close();
	 }
	
	
}
