package com.feedsky.work;

import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;

import com.feedsky.IceClientFactory;
import com.feedsky.appice.SrcItem;
import com.feedsky.bdb.MutiThreadTask;
import com.feedsky.bdb.ProcessItemIndex;
import com.feedsky.domain.Feed;
import com.feedsky.jms.Sender;
import com.feedsky.service.FeedService;
import com.feedsky.service.ServiceFactory;
import com.feedsky.threadpool.BaseThreadPool;

public class ExecuteTask {
	
//	 Logger
	private static Logger logger = Logger.getLogger(ExecuteTask.class);
	private static int numOfGroup = 2000;//每组数据取多少条
	private Sender sender;
	/**
	 * 线程池
	 */
	private BaseThreadPool pool = null;
	private String iceProxy = null;
	private String feedIds = null;
	private int isPoint = 1;
	private long minItemId = 1;
	private long maxItemId = 800000;
	
	public ExecuteTask(BaseThreadPool pool,String iceProxy,Sender sender,String feedIds,int isPoint,long minItemId,long maxItemId){
		this.sender = sender;
		this.pool = pool;
		this.iceProxy = iceProxy;
		this.feedIds = feedIds;
		this.isPoint = isPoint;
		this.minItemId = minItemId;
		this.maxItemId = maxItemId;
	}

	
	/**
	 * 分批获得Feed表里的Feed源
	 */
	public void work()
	{
		try{
			FeedService feedService = ServiceFactory.getFeedService();
			
//			获取数据
			List feeds = null;
			if(isPoint == 1){//所有feed
				
				//根据Feed从数据库里取多少次
				int getNumbers = feedService.getNumber(numOfGroup);
				int count = feedService.getCount();
				for(int i=1;i<=getNumbers;i++){
					feeds = new ArrayList();
					feeds = feedService.loadFromFeedByGroup(i, numOfGroup, getNumbers, count);
					logger.info(" feed  size:" + feeds.size());
					if( feeds.size() < 1)
						return;
					
				    final MutiThreadTask httpMethod = new MutiThreadTask(feeds,iceProxy,sender);
			        pool.executor(httpMethod);
				}
			}else if(isPoint == 0){//指定feed
				String feedIdArray[] = feedIds.split(",");
				feeds = new ArrayList();
				for(int i=0;i<feedIdArray.length;i++){
					try{
						long id = Long.parseLong(feedIdArray[i]);
						Feed feed = feedService.loadById(id);
						if(feed != null){
							feeds.add(feed);
						}else{
							logger.info("feedId:" + id + " is not exist...");
						}
					}catch(Exception e){
						logger.info(e);
						e.printStackTrace();
					}
					
				}
				
				if( feeds.size() < 1)
					return;
				
				final MutiThreadTask httpMethod = new MutiThreadTask(feeds,iceProxy,sender);
		        pool.executor(httpMethod);
				
			}else if(isPoint == 2){ //指定Item min max
				for(long i=minItemId;i<maxItemId;i++){
					SrcItem srcItem = IceClientFactory.getInstance().getSrcFeedDatabaseManagerPrx(iceProxy).loadSrcItemForStat(0, i);
					if(srcItem != null){
						final ProcessItemIndex httpMethod = new ProcessItemIndex(srcItem,sender);
						pool.executor(httpMethod);
					}
					
				}
			}else if(isPoint == 3){ //根据Feed从数据库里取多少次
				int getNumbers = feedService.getNumber(numOfGroup);
				int count = feedService.getCount();
				for(int i=1;i<=getNumbers;i++){
					feeds = new ArrayList();
					feeds = feedService.loadFromFeedByGroup(i, numOfGroup, getNumbers, count);
					logger.info(" feed  size:" + feeds.size());
					if( feeds.size() < 1)
						return;
					
				    final MutiThreadTask httpMethod = new MutiThreadTask(feeds,iceProxy,sender,"feedHomePage");
			        pool.executor(httpMethod);
				}
			}else if(isPoint == 4){ //根据Feed从数据库里取多少次
				int getNumbers = feedService.getNumber(numOfGroup);
				int count = feedService.getCount();
				for(int i=1;i<=getNumbers;i++){
					feeds = new ArrayList();
					feeds = feedService.loadFromFeedByGroup(i, numOfGroup, getNumbers, count);
					logger.info(" feed  size:" + feeds.size());
					if( feeds.size() < 1)
						return;
					
				    final MutiThreadTask httpMethod = new MutiThreadTask(feeds,iceProxy,sender,"feedIndex");
			        pool.executor(httpMethod);
				}
			}
			
			
		} catch(Exception e){
			logger.error(e);
			e.printStackTrace();
			return;
		}
	}
	

}
