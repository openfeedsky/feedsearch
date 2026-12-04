// **********************************************************************
//
// Copyright (c) 2006-2007 feedsky.com All rights reserved.
//
//
// **********************************************************************

#ifndef SRCSTORE_ICE
#define SRCSTORE_ICE

module com
{
	module feedsky
	{
		module source
		{
						//基本的错误信息
			exception ErrorBase {
				string reason;
			};
			//运行期间未知的信息
			exception RuntimeError extends ErrorBase {	
			};
			//数据库操作出错信息
			exception DatabaseError extends ErrorBase {
			};
		
		

		
		/* source feed defind */
			sequence<byte> FeedBytes;
		
			/* source feed define */
			struct SourceFeed {
				long srcId;
				string rawUrl;
				string content;
				string digest;
				string lastModified;
				string itemIdAndLinkString;
				string encoding;
				FeedBytes bytes;
				bool isPing;
				bool isFeedsky;
				bool isCsdn;
				bool isNull;
				bool isFeed;
			    int httpCode;
				
			};
			
			
			
			
			
			//
			interface SrcFeedDatabaseManager {
				
			    nonmutating SourceFeed loadById(long feedId) throws RuntimeError, DatabaseError;
			    nonmutating SourceFeed loadByUrl(string rawUrl) throws RuntimeError, DatabaseError;
			    nonmutating SourceFeed loadSourceFeed(long feedId,string rawUrl,int type) throws RuntimeError, DatabaseError;
 
			};
			
		
		};
	};
};

#endif
