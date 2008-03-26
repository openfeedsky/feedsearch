package com.feedsky.classify.dao.impl;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.List;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.feedsky.classify.dao.AbstractDAO;
import com.feedsky.classify.dao.DBConnectionManager;
import com.feedsky.classify.dao.ItemClassifyDAO;
import com.feedsky.classify.domain.ItemClassify;
import com.feedsky.classify.service.ItemClassifyService;
import com.feedsky.classify.service.ServiceFactory;
import com.feedsky.util.StringUtils;

/**
 * 
 * @author ttitfly(mhbjava)
 *
 */
public class ItemClassifyDAOImpl extends AbstractDAO implements ItemClassifyDAO {

    /** 日志对象 */
    protected static Log logger = LogFactory.getLog(ItemClassifyDAOImpl.class);
    private static List list = new ArrayList();
    
    public static void main(String[] args) {
    	//测试程序
    	//初始化连接对象
    	String driver = "com.mysql.jdbc.Driver";
    	String url = "jdbc:mysql://192.168.40.4:3306/classify?useUnicode=true&characterEncoding=UTF-8";
    	String username = "spider";
    	String password = "crawler";
    	
    	list.add("C000008");
    	list.add("C000009");
    	list.add("C000005");
    	list.add("C000011");
    	list.add("C000012");
    	list.add("C000016");
    	list.add("C000006");
    	list.add("C000024");
    	list.add("C000014");
    	list.add("C000010");
    	list.add("C000015");
    	list.add("C000018");
    	list.add("C000019");
    	list.add("C000021");
    	
    	
    	list.add("C000025");
    	list.add("C000026");
    	list.add("C000007");
    	list.add("C000020");
    	list.add("C000027");
    	list.add("C000028");
    	list.add("C000013");
    	list.add("C000022");

    	list.add("C000023");
    	list.add("C000029");

    	DBConnectionManager.buildDBConnectionManagerWithJDBC(driver, url, username, password);
//    	//
    	ItemClassifyService itemService = ServiceFactory.getItemClassifyService();
//    	//test
//    	ItemClassify it = new ItemClassify();
//    	it.setItemClassifyLink("中国");
//    	it.setKeyword("test");
//    	it.setRelatedKeyword("test1");
//    	itemService.save(it, 66);
//    	ItemClassify item = itemService.loadById(1, 66);
//    	System.out.println(item.getItemClassifyLink());
//    	System.out.println(item.getItemClassifyTitle());
//    	System.out.println(item.getRelatedItemClassify());
//    	System.out.println(item.getSimilarItemClassify());

    	
    	//建立数据库表
    	ItemClassifyDAOImpl test = new ItemClassifyDAOImpl();
    	
    	for (Iterator iter = list.iterator(); iter.hasNext();) {
			String element = (String) iter.next();
			test.createTable(element);
			
		}
//    	for(int i=0;i<101;i++){
//    		test.createTable(i);
//    	}
    	
    }
    
	protected Collection resultSetToCol(ResultSet rs) throws SQLException {
		Collection<ItemClassify> col = new ArrayList<ItemClassify>();
		while (rs.next()) {

			
			ItemClassify entity = new ItemClassify();
			//对象赋值
			entity.setId(rs.findColumn(FIELD_NAME_ID) == -1 ? -1 : rs.getLong(FIELD_NAME_ID));
			entity.setClazzInfo(rs.findColumn(FIELD_NAME_CLAZZ_INFO) == -1 ? "" : rs.getString(FIELD_NAME_CLAZZ_INFO));
			entity.setScore(rs.findColumn(FIELD_NAME_SCORE) == -1 ? null : rs.getFloat(FIELD_NAME_SCORE));
			entity.setTime(rs.findColumn(FIELD_NAME_TIME) == -1 ? "" : rs.getString(FIELD_NAME_TIME));
			entity.setItemId(rs.findColumn(FIELD_NAME_ITEM_ID) == -1 ? null : rs.getLong(FIELD_NAME_ITEM_ID));
			entity.setFeedId(rs.findColumn(FIELD_NAME_FEED_ID) == -1 ? null : rs.getLong(FIELD_NAME_FEED_ID));
			entity.setItemTitle(rs.findColumn(FIELD_NAME_ITEM_TITLE) == -1 ? "" : rs.getString(FIELD_NAME_ITEM_TITLE));
			entity.setItemLink(rs.findColumn(FIELD_NAME_ITEM_LINK) == -1 ? "" : rs.getString(FIELD_NAME_ITEM_LINK));
			entity.setClazzCode(rs.findColumn(FIELD_CLAZZ_CODE) == -1 ? "" : rs.getString(FIELD_CLAZZ_CODE));
			entity.setClazzChinese(rs.findColumn(FIELD_CLAZZ_CHINESE) == -1 ? "" : rs.getString(FIELD_CLAZZ_CHINESE));
		
			col.add(entity);
			entity = null;
		}
		return col;
	}

	
	

	public long insert(ItemClassify item,String str) {
		long id = 0;
		Connection conn = null;
		Statement stmt = null;
		ResultSet rs = null;
		try {
			String sqlStr = entityToSQL(item,str);
			conn  = DBConnectionManager.getConnection();
			stmt = conn.createStatement();
			stmt.executeUpdate(sqlStr);
			sqlStr = "select last_insert_ID()";
			rs = stmt.executeQuery(sqlStr);
			if (rs.next())
				id = rs.getLong(1);
            rs.close();
            rs = null;
            
            stmt.close();
            stmt = null;
            
            conn.close();
            conn = null;
        } catch (SQLException e) {
            logger.error(e);
            e.printStackTrace();
        } finally {
        	/*
        	* close any jdbc instances here that weren't
        	* explicitly closed during normal code path, so
        	* that we don't 'leak' resources...
        	*/
        	if(rs != null) {
        		try {
					rs.close();
				} catch (SQLException e) {
					//e.printStackTrace();
				}
        		rs = null;
        	}
        	if (stmt != null) {
	        	try {
	        		stmt.close();
	        	} catch (SQLException sqlex) {
	        		//ignore -- as we can't do anything about it here
	        	}
	        	stmt = null;
        	}
        	if (conn != null) {
	        	try {
	        	conn.close();
	        	} catch (SQLException sqlex) {
        			//ignore -- as we can't do anything about it here
	        	}
	        	conn = null;
        	}
        }
		return id;
	}

	public ItemClassify loadByID(long id,String str) {
		ItemClassify item = null;
		StringBuffer buf = new StringBuffer();
		buf.append("SELECT * FROM  ");
		buf.append(TABLE_NAME+str);
		buf.append(" WHERE ");
		buf.append(FIELD_NAME_ID + "=");
		buf.append(id);
		if ( logger.isInfoEnabled())
			logger.info(buf.toString());
		ArrayList list = (ArrayList) this.findBySQL(buf.toString());
		if (list.size() > 0)
			item = (ItemClassify) list.get(0);
		return item;
	}
	
	
	public int getCountByDay(String str,String minDay,String maxDay) 
	{
		String countStr = "select count(*) as total from item_classify" + str + " WHERE " + FIELD_NAME_TIME + " >='" + minDay + "'" + " and " + FIELD_NAME_TIME + " <='" + maxDay + "'";
		return getCountBySQL(countStr);
	}
	
//	public List loadByDay(long itemId,String str,String minDay,String maxDay) {
//		StringBuffer buf = new StringBuffer();
//		buf.append("SELECT count(*) FROM  ");
//		buf.append(TABLE_NAME+str);
//		buf.append(" WHERE ");
//		buf.append(FIELD_NAME_TIME + ">='" + minDay + "'" + " and " + FIELD_NAME_TIME + " <='" + maxDay + "'");
//		
//		if ( logger.isInfoEnabled())
//			logger.info(buf.toString());
//		ArrayList list = (ArrayList) this.findBySQL(buf.toString());
//		return list;
//	}
	
	
	public ItemClassify loadByItemId(long itemId,String str) {
		ItemClassify item = null;
		StringBuffer buf = new StringBuffer();
		buf.append("SELECT * FROM  ");
		buf.append(TABLE_NAME+str);
		buf.append(" WHERE ");
		buf.append(FIELD_NAME_ITEM_ID+ "=");
		buf.append(itemId);
		if ( logger.isInfoEnabled())
			logger.info(buf.toString());
		ArrayList list = (ArrayList) this.findBySQL(buf.toString());
		if (list.size() > 0)
			item = (ItemClassify) list.get(0);
		return item;
	}

	public boolean update(ItemClassify item,String str) {
		boolean isSuccess = false;
		//构建 SQL 语句
		StringBuffer sqlBuf = new StringBuffer();
		sqlBuf.append("UPDATE  " + (TABLE_NAME+str) + " SET ");
		sqlBuf.append(FIELD_NAME_CLAZZ_INFO + (item.getClazzInfo() == null ? "=''," : ("='" + StringUtils.toSqlStr(item.getClazzInfo()) + "',")));
		sqlBuf.append(FIELD_NAME_SCORE + (item.getScore() == null? "=0,": ("=" + item.getScore() + ",")));
		sqlBuf.append(FIELD_NAME_TIME + (item.getTime() == null ? "=''," : ("='" + StringUtils.toSqlStr(item.getTime()) + "',")));
		sqlBuf.append(FIELD_NAME_ITEM_ID + (item.getItemId() == null? "=0,": ("=" + item.getItemId() + ",")));
		sqlBuf.append(FIELD_NAME_FEED_ID + (item.getFeedId() == null ? "=0," : ("=" + item.getFeedId() + ",")));
		sqlBuf.append(FIELD_NAME_ITEM_TITLE+ (item.getItemTitle() == null ? "=''," : ("='" + StringUtils.toSqlStr(item.getItemTitle()) + "',")));
		sqlBuf.append(FIELD_NAME_ITEM_LINK + (item.getItemLink() == null ? "=''," : ("='" + StringUtils.toSqlStr(item.getItemLink()) + "',")));
		
		sqlBuf.append(FIELD_CLAZZ_CODE + (item.getClazzCode() == null ? "=''," : ("='" + StringUtils.toSqlStr(item.getClazzCode()) + "',")));
		sqlBuf.append(FIELD_CLAZZ_CHINESE + (item.getClazzChinese() == null ? "=''" : ("='" + StringUtils.toSqlStr(item.getClazzChinese()) + "'")));
	
		sqlBuf.append(" WHERE " + FIELD_NAME_ID + "=" + item.getId());
		//执行 SQL 	
		
		String sqlStr = sqlBuf.toString();
		//System.out.println(sqlStr);
		if ( logger.isInfoEnabled())
			logger.info(sqlStr);
		if (updateBySQL(sqlStr) > 0);
			isSuccess = true;
		return isSuccess;
	}
	
	public boolean deleteById(long id,String str) {
		boolean isSuccess = false;
	
		StringBuffer buf = new StringBuffer();
		buf.append("DELETE  FROM  ");
		buf.append(TABLE_NAME+str);
		buf.append(" WHERE ");
		buf.append(FIELD_NAME_ID + "=");
		buf.append(id);
		//执行 SQL 	
		
		String sqlStr = buf.toString();
		//System.out.println(sqlStr);
		if ( logger.isInfoEnabled())
			logger.info(sqlStr);
		if (updateBySQL(sqlStr) > 0);
			isSuccess = true;
		return isSuccess;
	}

	
	
	/**
	 * 实体对象转换成SQL语句
	 * @param item
	 * @return
	 */
	private String entityToSQL(ItemClassify item,String str) {
		//	构建 SQL 语句
		StringBuffer sqlBuf = new StringBuffer();
		sqlBuf.append("INSERT INTO ");
		sqlBuf.append(TABLE_NAME + str);
		sqlBuf.append(ALL_FEIELD_NAMES);
		sqlBuf.append("VALUES(");
		sqlBuf.append(item.getId() == null ? "0," : ("" + item.getId() + ","));
		sqlBuf.append(item.getClazzInfo() == null ? "''," : ("'" + StringUtils.toSqlStr(item.getClazzInfo()) + "',"));
		sqlBuf.append(item.getScore() == null ? "0," : ("" + item.getScore() + ","));
		sqlBuf.append(item.getTime() == null ? "''," : ("'" + StringUtils.toSqlStr(item.getTime()) + "',"));
		sqlBuf.append(item.getItemId() == null ? "0," : ("" + item.getItemId() + ","));
		sqlBuf.append(item.getFeedId() == null ? "0," : ("" + item.getFeedId() + ","));
		sqlBuf.append(item.getItemTitle() == null ? "''," : ("'" + StringUtils.toSqlStr(item.getItemTitle()) + "',"));
		sqlBuf.append(item.getItemLink() == null ? "''," : ("'" + StringUtils.toSqlStr(item.getItemLink()) + "',"));
		
		sqlBuf.append(item.getClazzCode() == null ? "''," : ("'" + StringUtils.toSqlStr(item.getClazzCode()) + "',"));
		sqlBuf.append(item.getClazzChinese() == null ? "''" : ("'" + StringUtils.toSqlStr(item.getClazzChinese()) + "'"));
		
		sqlBuf.append(")");
		return sqlBuf.toString();
	}
	
	public Collection findBySQL(String sqlStr) {
		return super.findBySQL(sqlStr);
    }
	
	public int getCountBySQL(String sqlStr) 
	{
		return super.getCountBySQL(sqlStr);
	}
	
	public int getCount(String str) 
	{
		String countStr = "select count(*) as total from item" + str ;
		return getCountBySQL(countStr);
	}
	
	public boolean createTable(String clazzCode){
		
			boolean isSuccess = true;
			Connection conn = null;
			Statement stmt = null;
			
			conn  = DBConnectionManager.getConnection();
			try {
//				DatabaseMetaData dbMetaData = conn.getMetaData();
//				
//				String[]   types=new   String[6];  
//				   
//                ResultSet   rs=dbMetaData.getTables(null,null,"%",null);  
//   
//                while(rs.next()){  
//                      for(int   i=1;i<=5;i++){  
//                            types[i]=rs.getString(i);  
//                      }//end   for  
//                      System.out.println("类型["+types[4]+"]名称["+types[3]+"]");  
//                      System.out.println("");  
//                }//end   while
//				
				
				  
				 
				
				
				StringBuffer sqlStr = new StringBuffer();
				sqlStr.append("CREATE TABLE `item_classify" + clazzCode+ "` (");
				sqlStr.append("`id` bigint(20) NOT NULL auto_increment,");
				sqlStr.append("`score` float(20)  NOT NULL default '0',");
				sqlStr.append("`time` varchar(255) NOT NULL,");
				sqlStr.append("`feedId` bigint(20)  NOT NULL default '0',");
				sqlStr.append("`itemId` bigint(20)  NOT NULL default '0',");
				sqlStr.append("`itemTitle` varchar(255) NOT NULL,");
				sqlStr.append("`clazzInfo` varchar(255) NOT NULL,");
				sqlStr.append("`itemLink` varchar(255) NOT NULL,");
				
				sqlStr.append("`clazzCode` varchar(255) NOT NULL,");
				sqlStr.append("`clazzChinese` varchar(255) NOT NULL,");
				
				sqlStr.append("PRIMARY KEY  (`id`)");
				
				
				sqlStr.append(") ENGINE=MyISAM DEFAULT CHARSET=utf8;");
	
			
				String str = sqlStr.toString();
			
				stmt = conn.createStatement();
				stmt.executeUpdate(str);
				
	            
	            stmt.close();
	            stmt = null;
	            
	            conn.close();
	            conn = null;
        } catch (SQLException e) {
        	isSuccess = false;
            logger.error(e);
           //e.printStackTrace();
            
        } finally {
        	
        	if (stmt != null) {
	        	try {
	        		stmt.close();
	        	} catch (SQLException sqlex) {
	        		//ignore -- as we can't do anything about it here
	        	}
	        	stmt = null;
        	}
        	if (conn != null) {
	        	try {
	        	conn.close();
	        	} catch (SQLException sqlex) {
        			//ignore -- as we can't do anything about it here
	        	}
	        	conn = null;
        	}
        }
        
        return isSuccess;
	}
	
}
