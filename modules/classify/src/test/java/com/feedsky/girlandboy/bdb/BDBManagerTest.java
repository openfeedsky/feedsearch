package com.feedsky.girlandboy.bdb;

import java.io.UnsupportedEncodingException;

import junit.framework.TestCase;

import com.feedsky.girlandboy.bdb.BDBManager.DataEntry;
import com.feedsky.girlandboy.bdb.BDBManager.DbCursor;
import com.sleepycat.je.DatabaseException;

/**
 * @author tongxiaojun
 */
public class BDBManagerTest extends TestCase {
	private BDBManager dbManager;
	@Override
	protected void setUp() throws Exception {
		dbManager = new BDBManager();
		dbManager.init("D:/outrss/bdb");
	}

	public void testInit() {
		assertNotNull(dbManager.getMyDbEnvironment());
		assertNotNull(dbManager.getBoyDB());
		assertNotNull(dbManager.getGirlDB());
	}

	public void testWirter() {
		try {
			boolean success = dbManager.wirter("hello", "��ã�", dbManager.boyDBName,"gbk");
			String value = dbManager.get("hello", dbManager.boyDBName, "gbk");
			assertEquals(true,success);
			assertEquals(value,"��ã�");
			System.out.println(value);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	public void testget(){
		String value = null;
		try {
			value = dbManager.get("hello", dbManager.boyDBName, "gbk");
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		} catch (DatabaseException e) {
			e.printStackTrace();
		}
		assertEquals(value,"��ã�");
		System.out.println(value);
	}
	
	public void testgetCursor(){
		DbCursor cursor = null;
		try {
			cursor = dbManager.getCursor(dbManager.boyDBName, "gbk");
			DataEntry entry = cursor.next();
			assertNotNull(entry);
			if(entry!=null) System.out.println(entry.getKey()+" " +entry.getValue());
		} catch (Exception e) {
			e.printStackTrace();
		}finally{
			try {
				cursor.close();
			} catch (DatabaseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}
	
	public void testClose() {
		dbManager.close();
		assertNull(dbManager.getMyDbEnvironment());
	}

}
