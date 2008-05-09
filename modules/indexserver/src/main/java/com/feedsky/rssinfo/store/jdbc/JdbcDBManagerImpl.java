package com.feedsky.rssinfo.store.jdbc;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Date;

import org.apache.log4j.Logger;

import com.feedsky.indexserver.utils.DateUtil;
import com.feedsky.jdbc.dao.DBConnectionManager;
import com.feedsky.jms.Sender;
import com.feedsky.luceneindex.domain.IndexFeed;
import com.feedsky.model.Rss;
import com.feedsky.rssinfo.store.DBManager;

public class JdbcDBManagerImpl implements DBManager{
	private static Logger logger = Logger.getLogger(JdbcDBManagerImpl.class);
	private  int updateBlogFeedNum = 2;
	private  int updateNewsFeedNum = 200;
	private Sender sender;
	
	//test 测试
	public static void main(String[] args) {
		//**************** init database ******************//
		String jdbc_driver = "com.mysql.jdbc.Driver";
		String jdbc_url = "jdbc:mysql://192.168.40.5:3306/rss_center?useUnicode=true&characterEncoding=UTF-8";
		String jdbc_username = "spider";
		String jdbc_password = "crawler";
		DBConnectionManager.buildDBConnectionManagerWithJDBC(jdbc_driver, jdbc_url, jdbc_username, jdbc_password);
		
		Rss rss = new Rss();
		rss.setRssId(1l);
		rss.setTitle("Test");
		rss.setRssLink("http://blog.sina.com.cn/rss/1002323303.xml");
		rss.setRssLinkMd5("346dc06af7e4ffd29c632441e886e019");
		rss.setLink("http://blog.sina.com.cn/u/1002323303/");
		rss.setLinkMd5("ee12107fe3d34e90cb7578c682c21ef7");
		
		rss.setSite("blog.sina.com.cn");
		rss.setRssType("blog");
		
		
		RssInfoDAOImpl rssInfoDao = new RssInfoDAOImpl();
		rssInfoDao.update(rss); 
		//RssInfo 更新
		//*************** init mcc **********************//
		/*String destName = "rssInfo_update";
		String mccHostName ="192.168.40.6";
		int mccPort = 8888;
		long  pollSync = 10l;
		long pollAsync = 10l;
		MCCJMSConnectionFactory.rebuildJMSConnectionFactory(mccHostName, mccPort,pollSync,pollAsync);
		Sender sender = new MCCJMSSender(destName);
		
		DBManager jdbcDBManager = new JdbcDBManagerImpl(2,200,sender);
		
		for (int i = 0; i < 1000; i++) {
			String id = ""+i;
			jdbcDBManager.update(id);
			logger.info(new StringBuilder("update")+id);
		}*/
		
	}
	
	public JdbcDBManagerImpl(int updateBlogFeedNum, int updateNewsFeedNum, Sender sender) {
		super();
		this.updateBlogFeedNum = updateBlogFeedNum;
		this.updateNewsFeedNum = updateNewsFeedNum;
		this.sender = sender;
	}

	public boolean insertRss(Rss rss) {
		Connection conn = null;
		Statement stmt = null;
		String sql = entityToSQL(rss);
			try {
				conn =  DBConnectionManager.getConnection();
				stmt = conn.prepareStatement("");
				logger.info(sql);
				stmt.execute(sql);
				
			} catch (SQLException e) {
				logger.error(new StringBuilder("insert rss error! sql: ").append(sql));
				e.printStackTrace();
			}finally {
	        	if (stmt != null) {
		        	try {
		        		stmt.close();
		        	} catch (SQLException sqlex) {
		        	}
		        	stmt = null;
	        	}
	        	if (conn != null) {
		        	try {
		        	conn.close();
		        	} catch (SQLException sqlex) {
		        	}
		        	conn = null;
	        	}
	        }
		
		return false;
	}

	public boolean modifyRss(Rss rss) {
		// TODO Auto-generated method stub
		return false;
	}
	
	public static final String ALL_FEIELD_NAMES = "("
		+ "rssId"+ "," +"link"+ "," + "linkMd5" + ","
	    + "rssLink" + "," + "rssLinkMd5" + "," + "createTime" +","+ "isActive" +","+"crawlerLevel"+","+"site"
	    +","+"updates"+ ") ";

		public static final String TABLE_NAME = "rss";

		private static String entityToSQL(Rss rss) {
			//	构建 SQL 语句
			StringBuffer sqlBuf = new StringBuffer();
			sqlBuf.append("INSERT INTO ");
			sqlBuf.append(TABLE_NAME);
			sqlBuf.append(ALL_FEIELD_NAMES);
			sqlBuf.append("VALUES(");
			
			sqlBuf.append(rss.getRssId() == null ? "''," : ("'" +rss.getRssId() + "',"));
			sqlBuf.append(rss.getLink() == null ? "''," : ("'" +rss.getLink() + "',"));
			sqlBuf.append(rss.getLinkMd5() == null ? "''," : ("'" + rss.getLinkMd5() + "',"));
			sqlBuf.append(rss.getRssLink()  == null ? "''," : ("'" + rss.getRssLink() + "',"));
			sqlBuf.append(rss.getRssLinkMd5() == null ? "''," : ("'" + rss.getRssLinkMd5()+"',"));
			sqlBuf.append(rss.getCreateTime() == null ? "'"+DateUtil.formatHour(new Date())+"'," : ("'" + rss.getCreateTime()+"',"));
			sqlBuf.append("'1',");
			sqlBuf.append("'0',");
			sqlBuf.append(rss.getSite() == null ? "''," : ("'" + rss.getSite()+"'"));
			sqlBuf.append("'0'");
			sqlBuf.append(")");
			//sqlBuf.append(rss.getLink()  == null ? "''," : ("'" + StringUtils.toSqlStr(result.getItemTitle()) + "',"));
			return sqlBuf.toString();
		}

		public String getRssTypeByFeedId(String feedId) {
			Connection conn = null;
			Statement stmt = null;
			StringBuffer sqlBuf = new StringBuffer();
			sqlBuf.append("SELECT rssType FROM");
			sqlBuf.append(TABLE_NAME);
			sqlBuf.append("WHERE rssId=");
			sqlBuf.append(feedId);
			sqlBuf.append(" LIMIT 1;");
			
				try {
					conn =  DBConnectionManager.getConnection();
					stmt = conn.prepareStatement("");
					ResultSet rs = stmt.executeQuery(sqlBuf.toString());
					logger.info(sqlBuf);
					if(rs!=null&&rs.next()){
						return rs.findColumn("rssType")==-1?null:rs.getString("rssType");
					}
				} catch (SQLException e) {
					logger.error("insert rss error! "+e);
					e.printStackTrace();
				}finally {
		        	if (stmt != null) {
			        	try {
			        		stmt.close();
			        	} catch (SQLException sqlex) {
			        	}
			        	stmt = null;
		        	}
		        	if (conn != null) {
			        	try {
			        	conn.close();
			        	} catch (SQLException sqlex) {
			        	}
			        	conn = null;
		        	}
		        }
			return null;
		}

		public String getRssTypeByFeedUrl(String feedUrl) {
			// TODO Auto-generated method stub
			return null;
		}

		public boolean update(String rssId) {
			Connection conn = null;
			Statement stmt = null;
			StringBuffer sqlBuf = new StringBuffer();
			sqlBuf.append("SELECT rssId,rssType,updates,state FROM ");
			sqlBuf.append(TABLE_NAME);
			sqlBuf.append(" WHERE rssId=");
			sqlBuf.append(rssId);
			sqlBuf.append(" LIMIT 1;");
			
				try {
					conn =  DBConnectionManager.getConnection();
					if(conn!=null){
						stmt = conn.prepareStatement("");
					}else{
						return false;
					}
					
					logger.info(sqlBuf.toString());
					
					ResultSet rs = stmt.executeQuery(sqlBuf.toString());
					if(rs!=null&&rs.next()){
						int updates = rs.findColumn("updates")==-1?0:rs.getInt("updates");
						String rssType = rs.findColumn("rssType")==-1?"":rs.getString("rssType");
						String state = rs.findColumn("state")==-1?"none":rs.getString("state"); //none,doing,done
						if(null==rssType){
							//发送更新rssType 请求 
							//这里存在问题 重复多次发送
							updateFeed(rssId,state,updates,updateBlogFeedNum,stmt);
							if(!"doing".equals(state)){
								
								IndexFeed feed = new IndexFeed();
								feed.setFeedId(new Long(rssId));
								if(updateField("state","doing",rssId,stmt))sender.send(feed);
							}							
							return true;
						}
						
						if("blog".equals(rssType)){
							return  updateFeed(rssId,state,updates,updateBlogFeedNum,stmt);
						}else if("news".equals(rssType)){
							return  updateFeed(rssId,state,updates,updateNewsFeedNum,stmt);
						}
					}else{
						//这个rss 还没有索引 发送索引请求到 MCC
						//往数据库插入一条记录
						Rss rss = new Rss();
						rss.setRssId(new Long(rssId));
						rss.setUpdates(1);
						insertRss(rss);
						
						//发送任务
						//标记上任务已经在处理中标记
						IndexFeed feed = new IndexFeed();
						feed.setFeedId(new Long(rssId));
						if(updateField("state","doing",rssId,stmt))sender.send(feed);
						
					}
				} catch (SQLException e) {
					logger.error("insert rss error! "+e);
					e.printStackTrace();
				}finally {
		        	if (stmt != null) {
			        	try {
			        		stmt.close();
			        	} catch (SQLException sqlex) {
			        	}
			        	stmt = null;
		        	}
		        	if (conn != null) {
			        	try {
			        	conn.close();
			        	} catch (SQLException sqlex) {
			        	}
			        	conn = null;
		        	}
		        }
			return false;
		}
		
		private boolean updateFeed(String rssId,String state,int updates,int updateFeedNum,Statement stmt) 
		throws SQLException{
			if(updates>=updateFeedNum){
				//发送再次索引请求到MCC,清空updates
				if(!"doing".equals(state)&&sender!=null){
					
					//标记上任务已经在处理中标记
					IndexFeed feed = new IndexFeed();
					feed.setFeedId(new Long(rssId));
					if(updateField("state","doing",rssId,stmt))sender.send(feed);
				}
				return updateField("updates",1,rssId,stmt);
			}else{
				// 修改一次 update
				return updateField("updates",updates+1,rssId,stmt);
			}
		}
		
		private boolean updateField(String field,Object value,String rssId,Statement stmt) throws SQLException{
			StringBuffer sqlBuf = new StringBuffer();
			sqlBuf.append("UPDATE ");
			sqlBuf.append(TABLE_NAME);
			sqlBuf.append(" SET ");
			sqlBuf.append(field+"=").append("'").append(value).append("'");
			sqlBuf.append(" WHERE rssId=");
			sqlBuf.append(rssId);
			sqlBuf.append(" LIMIT 1;");
			
			logger.info(sqlBuf.toString());
			stmt.execute(sqlBuf.toString());
			return true;
		}
}