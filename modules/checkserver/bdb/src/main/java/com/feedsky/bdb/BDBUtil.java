package com.feedsky.bdb;

import com.sleepycat.je.Database;
import com.sleepycat.je.DatabaseConfig;
import com.sleepycat.je.Environment;

public class BDBUtil {
	public static Database openDB(Environment env, String dbName, boolean write)
		throws Exception {
		DatabaseConfig dbConf = new DatabaseConfig();
		if (write) {
			dbConf.setAllowCreate(true);
			dbConf.setSortedDuplicates(false);
		} else {
			dbConf.setAllowCreate(false);
			dbConf.setReadOnly(false);
		}
		dbConf.setDeferredWrite(true);
		return env.openDatabase(null, dbName, dbConf);
	}

	public static void closeDB(Database db) throws Exception {
		if (db != null) {
			db.sync();
			db.close();
		}
	}
}