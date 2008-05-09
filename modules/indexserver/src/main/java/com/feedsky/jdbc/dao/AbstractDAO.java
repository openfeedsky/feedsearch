package com.feedsky.jdbc.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Date;

import org.apache.log4j.Logger;

/**
 * 所有数据访问对象DAO的父类
 */
public abstract class AbstractDAO {
    /** 日志对象 */
    protected static Logger logger = Logger.getLogger(AbstractDAO.class);
    
    /**
     * 执行SQL查询语句
     * @param sqlStr SQL查询语句
     * @return 相应实体对象的集合
     */
    protected Collection findBySQL(String sqlStr) {
		Collection result = null;
		Connection conn = null;
		Statement stmt = null;
		ResultSet rs = null;
        try {
			conn  = DBConnectionManager.getConnection();
			stmt = conn.createStatement();
			rs = stmt.executeQuery(sqlStr);
			logger.info(sqlStr);
			
			result = resultSetToCol(rs);
			
			rs.close();
			rs = null;
			
			stmt.close();
			stmt = null;
			
			conn.close();
			conn = null;
			
        } catch (SQLException e) {
            logger.error(e);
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
		return result;
    }

    /**
     * 将记录集转换成对象列表
     *
     * @param rs 查询后的结果集
     * @return 相应实体对象的集合
     */
    protected abstract Collection resultSetToCol(ResultSet rs) throws SQLException;

    /**
     * 执行更新的SQL语句
     *
     * @param sqlStr SQL语句
     */
    protected int updateBySQL(String sqlStr) {
		int rec = -1;
		Connection conn = null;
		Statement stmt = null;
        try {
        	conn  = DBConnectionManager.getConnection();
			stmt = conn.createStatement();
            rec = stmt.executeUpdate(sqlStr);
            if ( logger.isDebugEnabled())
            	logger.debug(sqlStr);
            //close stmt
            stmt.close();
            stmt = null;
            //
            conn.close();
            conn = null;
        } catch (SQLException e) {
        	e.printStackTrace();
            logger.error(e);
        } finally {
        	/*
        	* close any jdbc instances here that weren't
        	* explicitly closed during normal code path, so
        	* that we don't 'leak' resources...
        	*/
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
        return rec;
    }
    
    /**
     * 执行SQL查询语句
     *
     * @param sqlStr SQL查询语句
     * @return 访问量和点击量的数量
     */
    protected int getCountBySQL(String sqlStr) {

        int count = -1;
		Connection conn = null;
		Statement stmt = null;
		ResultSet rs = null;        
        try {
        	conn  = DBConnectionManager.getConnection();
			stmt = conn.createStatement();
			rs = stmt.executeQuery(sqlStr);
			if ( logger.isDebugEnabled())
				logger.debug(sqlStr);
            if(rs.next()){
                count = rs.getInt(1);
            }
            rs.close();
            rs = null;
            
            stmt.close();
            stmt = null;
            
            conn.close();
            conn = null;
        } catch (SQLException e) {
            logger.error(e);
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
		return count;
    }
    /**
     * 字符串从GBK到UTF-8
     * @param str 要转码的字符串
     * @return 转码后的字符串
     */
    public static String getGBKtoUTF(String str) {

        try {
            if ((str == null) || str.equals("")) {
                return "";
            }
            byte[] temp = str.getBytes("UTF-8");
            str = new String(temp, "UTF-8");
            return str;
        } catch (Exception e) {
        	e.printStackTrace();
            return "";
        }
    }
    
    /**
     * 字符串从GBK到UTF-8
     * @param str 要转码的字符串
     * @return 转码后的字符串
     */
    public static String getGBKtoUTF(byte[] str) {

        try {
            if ((str == null) || str.length<1) {
                return "";
            }
            String gbkStr = "";
            gbkStr = new String(str,"UTF-8");
            return gbkStr;
        } catch (Exception e) {
            return "";
        }
    }
    
	protected static String DateToString(Date date) {
		String dateStr = "";
		if ( date == null)
			date = new Date(); //如果取不到时间，就用当前时间
		try{
			SimpleDateFormat DF = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			dateStr = DF.format(date);
		} catch (Exception e) {
			//e.printStackTrace();
			logger.info(e);
		}
		return dateStr;
	}
}
