package com.feedsky.rssinfo.store.jdbc;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import com.feedsky.indexserver.utils.DateUtil;
import com.feedsky.jdbc.dao.AbstractDAO;
import com.feedsky.jdbc.dao.DBConnectionManager;
import com.feedsky.jdbc.dao.StringUtils;
import com.feedsky.model.Rss;
import com.feedsky.rssinfo.store.RssInfoJdbcDAO;


public class RssInfoDAOImpl extends AbstractDAO implements RssInfoJdbcDAO{

	@Override
	protected Collection resultSetToCol(ResultSet rs) throws SQLException {
		Collection<Rss> col = new ArrayList<Rss>();
		while (rs.next()) {
			Rss entity = new Rss();
			//对象赋值			
			entity.setRssId(rs.findColumn(FIELD_RSS_ID) == -1 ? -1 : rs.getLong(FIELD_RSS_ID));
			entity.setTitle(rs.findColumn(FIELD_TITLE) == -1 ? "" : rs.getString(FIELD_TITLE));
			entity.setRssLink(rs.findColumn(FIELD_RSS_LINK) == -1 ? "" : rs.getString(FIELD_RSS_LINK));
			entity.setRssLinkMd5(rs.findColumn(FIELD_RSS_LINK_MD5) == -1 ? "" : rs.getString(FIELD_RSS_LINK_MD5));
			
			entity.setLink(rs.findColumn(FIELD_LINK) == -1 ? "" : rs.getString(FIELD_LINK));
			entity.setLinkMd5(rs.findColumn(FIELD_LINK_MD5) == -1 ? "" : rs.getString(FIELD_LINK_MD5));
			entity.setSite(rs.findColumn(FIELD_SITE) == -1 ? "" : rs.getString(FIELD_SITE));
			entity.setRssType(rs.findColumn(FIELD_RSS_TYPE) == -1 ? "" : rs.getString(FIELD_RSS_TYPE));
			
			entity.setCrawlerLevel(rs.findColumn(FIELD_CRAWLER_LEVEL) == -1 ? 0 : rs.getInt(FIELD_CRAWLER_LEVEL));
			entity.setDescription(rs.findColumn(FIELD_DESCRIPTION) == -1 ? "" : rs.getString(FIELD_DESCRIPTION));
			entity.setUpdates(rs.findColumn(FIELD_UPDATES) == -1 ? 0 : rs.getInt(FIELD_UPDATES));
			entity.setLang(rs.findColumn(FIELD_LANG) == -1 ? "" : rs.getString(FIELD_LANG));
			
			entity.setTags(rs.findColumn(FIELD_TAGS) == -1 ? "" : rs.getString(FIELD_TAGS));
			entity.setImg(rs.findColumn(FIELD_IMG) == -1 ? "" : rs.getString(FIELD_IMG));
			entity.setFriends(rs.findColumn(FIELD_FRIENDS) == -1 ? "" : rs.getString(FIELD_FRIENDS));
			entity.setClazz(rs.findColumn(FIELD_CLAZZ) == -1 ? "" : rs.getString(FIELD_CLAZZ));
			
			
			entity.setClazzs(rs.findColumn(FIELD_CLAZZS) == -1 ? "" : rs.getString(FIELD_CLAZZS));
			entity.setRssRank(rs.findColumn(FIELD_RSS_RANK) == -1 ? 0l : rs.getFloat(FIELD_RSS_RANK));
			entity.setPagerank(rs.findColumn(FIELD_PAGERANK) == -1 ? 0l : rs.getFloat(FIELD_PAGERANK));
			
			entity.setAge(rs.findColumn(FIELD_AGE) == -1 ? 0 : rs.getInt(FIELD_AGE));
			entity.setIsActive(rs.findColumn(FIELD_IS_ACTIVE) == -1 ? 1 : rs.getInt(FIELD_IS_ACTIVE));
			entity.setContact(rs.findColumn(FIELD_CONTACT) == -1 ? "" : rs.getString(FIELD_CONTACT));
			entity.setAddr(rs.findColumn(FIELD_ADDR) == -1 ? "" : rs.getString(FIELD_ADDR));
			
			entity.setUpdataTime(rs.findColumn(FIELD_UPDATE_TIME) == -1 ? "" : rs.getString(FIELD_UPDATE_TIME));
			entity.setCreateTime(rs.findColumn(FIELD_CREATE_TIME) == -1 ? "" : rs.getString(FIELD_CREATE_TIME));
			
			entity.setGender(rs.findColumn(FIELD_GENDER) == -1 ? "" : rs.getString(FIELD_GENDER));
			entity.setGirl(rs.findColumn(FIELD_GIRL) == -1 ? 0 : rs.getInt(FIELD_GIRL));
			entity.setBoy(rs.findColumn(FIELD_BOY) == -1 ? 0 : rs.getInt(FIELD_BOY));
			 
			col.add(entity);
			entity = null;
		}
		return col;
	}

	public void batchInsert(List results) {
		// TODO Auto-generated method stub
		
	}

	public boolean deleteById(long id) {
		// TODO Auto-generated method stub
		return false;
	}

	public int getCount(long num) {
		// TODO Auto-generated method stub
		return 0;
	}

	private static String entityToSQL(Rss rss) {
		//	构建 SQL 语句
		StringBuffer sqlBuf = new StringBuffer();
		sqlBuf.append("INSERT INTO ");
		sqlBuf.append(TABLE_NAME);
		sqlBuf.append(ALL_FEIELD_NAMES);
		sqlBuf.append("VALUES(");
		
		sqlBuf.append(rss.getRssId() == null ? "''," : ("'" +rss.getRssId() + "',"));
		sqlBuf.append(rss.getCreateTime() == null ? "'"+DateUtil.formatHour(new Date())+"'" : ("'" + rss.getCreateTime()+"'"));
		sqlBuf.append(")");
		//sqlBuf.append(rss.getLink()  == null ? "''," : ("'" + StringUtils.toSqlStr(result.getItemTitle()) + "',"));
		return sqlBuf.toString();
	}
	
	public long insert(Rss result) {
		Connection conn = null;
		Statement stmt = null;
		String sql = entityToSQL(result);
		long id = 0 ;
			try {
				conn =  DBConnectionManager.getConnection();
				stmt = conn.prepareStatement("");
				stmt.execute(sql);
				
				String sqlStr = "select last_insert_ID()";
	            ResultSet rs = stmt.executeQuery(sqlStr);
	            if(rs.next())
	                id = rs.getLong(1);
	            rs.close();
				logger.info(new StringBuilder("sql: ").append(sql));
			} catch (SQLException e) {
				logger.error("insert rss error! "+e);
				logger.info(new StringBuilder("sql: ").append(sql));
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
		
		return id;
	}

	public Rss loadByID(long id) {
		Rss result = null;
		StringBuffer buf = new StringBuffer();
		buf.append("SELECT  * FROM " + (TABLE_NAME) + " ");
		buf.append("WHERE" +" "+(FIELD_RSS_ID) +"="+ id);
		buf.append(" LIMIT 1;");

		if ( logger.isInfoEnabled())
			logger.info(buf.toString());
		ArrayList list = (ArrayList) this.findBySQL(buf.toString());
		if (list!=null && list.size() > 0)
			result = (Rss) list.get(0);
		return result;
	}

	public boolean update(Rss result) {
		boolean isSuccess = false;
		//构建 SQL 语句
		StringBuffer sqlBuf = new StringBuffer();
		sqlBuf.append("UPDATE  " + (TABLE_NAME) + " SET ");
		
		if(result.getTitle()!=null)sqlBuf.append(FIELD_TITLE +(result.getTitle() == null ? "''," : ("='" + StringUtils.toSqlStr(result.getTitle()) + "',")));
		if(result.getRssLink()!=null)sqlBuf.append(FIELD_RSS_LINK +(result.getRssLink() == null ? "''," : ("='" +  result.getRssLink() + "',")));
		if(result.getRssLinkMd5()!=null)sqlBuf.append(FIELD_RSS_LINK_MD5 +(result.getRssLinkMd5() == null ? "''," : ("= '" + result.getRssLinkMd5() + "',")));
		if(result.getLink()!=null)sqlBuf.append(FIELD_LINK +(result.getLink() == null ? "''," : ("='" +  result.getLink() + "',")));
		if(result.getLinkMd5()!=null)sqlBuf.append(FIELD_LINK_MD5 +(result.getLinkMd5() == null ? "''," : ("='" + result.getLinkMd5() + "',")));
		
		if(result.getSite()!=null)sqlBuf.append(FIELD_SITE +(result.getSite() == null ? "''," : ("='" +  result.getSite() + "',")));
		if(result.getRssType()!=null)sqlBuf.append(FIELD_RSS_TYPE +(result.getRssType() == null ? "''," : ("='" +  result.getRssType() + "',")));
		if(result.getCrawlerLevel()!=null)sqlBuf.append(FIELD_CRAWLER_LEVEL +(result.getCrawlerLevel() == null ? "0," : ("=" + result.getCrawlerLevel() + ",")));
		if(result.getDescription()!=null)sqlBuf.append(FIELD_DESCRIPTION +(result.getDescription() == null ? "''," : ("='" +  StringUtils.toSqlStr(result.getDescription()) + "',")));
		if(result.getUpdates()!=null)sqlBuf.append(FIELD_UPDATES +(result.getUpdates() == null ? "0," : ("='" +result.getUpdates() + "',")));
		if(result.getLang()!=null)sqlBuf.append(FIELD_LANG +(result.getLang() == null ? "''," : ("='" +  result.getLang() + "',")));
		
		if(result.getTags()!=null)sqlBuf.append(FIELD_TAGS +(result.getTags() == null ? "''," : ("='" +  result.getTags() + "',")));
		if(result.getImg()!=null)sqlBuf.append(FIELD_IMG +(result.getImg() == null ? "''," : ("='" + result.getImg() + "',")));
		if(result.getFriends()!=null)sqlBuf.append(FIELD_FRIENDS +(result.getFriends() == null ? "''," : ("='" +  result.getFriends() + "',")));
		if(result.getClazz()!=null)sqlBuf.append(FIELD_CLAZZ +(result.getClazz() == null ? "''," : ("='" +result.getClazz() + "',")));
		if(result.getClazz()!=null)sqlBuf.append(FIELD_CLAZZS +(result.getClazzs() == null ? "''," : ("='" +result.getClazzs() + "',")));
		
		if(result.getRssRank()!=null)sqlBuf.append(FIELD_RSS_RANK +(result.getRssRank() == null ? "0," : ("=" + result.getRssRank() + ",")));
		if(result.getPagerank()!=null)sqlBuf.append(FIELD_PAGERANK +(result.getPagerank() == null ? "0," : ("=" +  result.getPagerank() + ",")));
		if(result.getAge()!=null)sqlBuf.append(FIELD_AGE +(result.getAge() == null ? "0," : ("=" +result.getAge() + ",")));
		if(result.getIsActive()!=null)sqlBuf.append(FIELD_IS_ACTIVE +(result.getIsActive() == null ? "1," : ("='" +result.getIsActive() + "',")));
		
		if(result.getContact()!=null)sqlBuf.append(FIELD_CONTACT +(result.getContact() == null ? "''," : ("='" +  result.getContact() + "',")));
		if(result.getAddr()!=null)sqlBuf.append(FIELD_ADDR +(result.getAddr() == null ? "''," : ("='" + result.getAddr() + "',")));
		if(result.getCreateTime()!=null)sqlBuf.append(FIELD_CREATE_TIME +(result.getCreateTime() == null ? "='"+StringUtils.toSqlStr(DateUtil.formatHour(new Date()))+"'," : ("='" +result.getCreateTime() + "',")));
		
		if(result.getState()!=null)sqlBuf.append(FIELD_STATE +(result.getState() == null ? "''," : ("='" +  result.getState() + "',")));
		
		if(result.getGender()!=null)sqlBuf.append(FIELD_GENDER +(result.getGender() == null ? "''," : ("='" +  result.getGender() + "',")));
		if(result.getGirl()!=null)sqlBuf.append(FIELD_GIRL +(result.getGirl() == null ? "0," : ("=" +result.getGirl() + ",")));
		if(result.getBoy()!=null)sqlBuf.append(FIELD_BOY +(result.getBoy() == null ? "0," : ("=" +result.getBoy() + "")));
		sqlBuf.append(FIELD_UPDATE_TIME +(result.getUpdataTime() == null ? "='"+StringUtils.toSqlStr(DateUtil.formatHour(new Date()))+"'" : ("='" +  result.getUpdataTime() + "'")));
				
		sqlBuf.append(" WHERE " + FIELD_RSS_ID + "=" + result.getRssId());
		//执行 SQL 	
		
		String sqlStr = sqlBuf.toString();
		//System.out.println(sqlStr);
		if ( logger.isInfoEnabled())
			logger.info(sqlStr);
		if (updateBySQL(sqlStr) > 0);
			isSuccess = true;
		return isSuccess;
	}

}
