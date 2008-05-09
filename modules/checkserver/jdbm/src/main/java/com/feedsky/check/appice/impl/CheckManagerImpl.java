package com.feedsky.check.appice.impl;

import Ice.Current;

import com.feedsky.check.Checker;
import com.feedsky.check.DataManagerException;
import com.feedsky.check.appice.CheckException;
import com.feedsky.check.appice._CheckManagerDisp;

public class CheckManagerImpl extends _CheckManagerDisp {
	private Checker checker;
	
	public CheckManagerImpl(Checker checker) {
		super();
		this.checker = checker;
	}

	// is = true 为存在 flase 为不存在 检测并且保存
	public boolean checker(String content, Current __current)throws CheckException {
		boolean is = false;
		if(content==null) return true;
		
		try {
			is = checker.check(content,true);
		} catch (DataManagerException e) {
			 CheckException ex = new CheckException();
			 ex.message = "Error! check content"+ content +" "+e;
			throw ex;
		}
		return is;
	}
	
	// is = true 为存在 flase 为不存在  只检测不保存
	public boolean checkerNotSave(String content, Current __current)throws CheckException {
		boolean is = false;
		if(content==null) return true;
		
		try {
			is = checker.check(content,false);
		} catch (DataManagerException e) {
			 CheckException ex = new CheckException();
			 ex.message = "Error! check content"+ content +" "+e;
			throw ex;
		}
		return is;
	}
	
	public boolean delete(String content, Current __current)throws CheckException {
		boolean is = false;
		if(content==null) return true;
		
		try {
			is = checker.delete(content);
		} catch (DataManagerException e) {
			 CheckException ex = new CheckException();
			 ex.message = "Error! check content"+ content +" "+e;
			throw ex;
		}
		return is;
	}

}
