#!/bin/sh
days='reader.days=2008-09-25'
servers='reader.servers=cache_bj184,cache_sh55,cache_sh56,cache_sh57,cache_sh58'
logdir ='reader.logdir=logdatas'
taskflagDir ='reader.taskflag.dir=logdatas/flag'

## #########################################
APP_HOME=./
APP_NAME=indexserver
mainClass=com.moviebox.baofeng.logcenter.controll.MainClient
args = $days $servers $logdir $taskflagDir
JAVA_OPTS="-Xmx500m -Xms128m"
cd $APP_HOME
#cd ..
CP=$CLASSPATH
CP=$CP:$APP_HOME/classes
CP=$CP:$APP_HOME/lib/concurrent-1.3.4.jar
CP=$CP:$APP_HOME/lib/Ice.jar
CP=$CP:$APP_HOME/lib/antlr-2.7.6rc1.jar   
CP=$CP:$APP_HOME/lib/commons-collections.jar        
CP=$CP:$APP_HOME/lib/commons-logging.jar   
CP=$CP:$APP_HOME/lib/hibernate-annotations.jar  
CP=$CP:$APP_HOME/lib/mysql-connector-java-5.0.3.jar
CP=$CP:$APP_HOME/lib/aopalliance-1.0.jar  
CP=$CP:$APP_HOME/lib/commons-configuration-1.1.jar  
CP=$CP:$APP_HOME/lib/commons-pool.jar      
CP=$CP:$APP_HOME/lib/hibernate-tools.jar        
CP=$CP:$APP_HOME/lib/spring.jar
CP=$CP:$APP_HOME/lib/asm-attrs.jar        
CP=$CP:$APP_HOME/lib/commons-dbcp.jar               
CP=$CP:$APP_HOME/lib/concurrent-1.3.4.jar  
CP=$CP:$APP_HOME/lib/je-3.3.69.jar              
CP=$CP:$APP_HOME/lib/struts2-core-2.0.11.1.jar
CP=$CP:$APP_HOME/lib/asm.jar              
CP=$CP:$APP_HOME/lib/commons-fileupload.jar         
CP=$CP:$APP_HOME/lib/dom4j-1.6.1.jar       
CP=$CP:$APP_HOME/lib/jta.jar                    
CP=$CP:$APP_HOME/lib/xwork-2.0.4.jar
CP=$CP:$APP_HOME/lib/c3p0-0.9.1.2.jar     
CP=$CP:$APP_HOME/lib/commons-io-1.1.jar             
CP=$CP:$APP_HOME/lib/cglib-2.1.3.jar      
CP=$CP:$APP_HOME/lib/commons-lang-2.1.jar           
CP=$CP:$APP_HOME/lib/hibernate3.jar        
CP=$CP:$APP_HOME/lib/log4j-1.2.9.jar

echo $CP
nohup $JAVA_HOME/bin/java $JAVA_OPTS -classpath $CP $mainClass $args >> $APP_NAME.crawler.out &
exit;

