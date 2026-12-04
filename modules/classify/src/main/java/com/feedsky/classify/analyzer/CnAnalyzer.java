package com.feedsky.classify.analyzer;

import java.io.Reader;
import java.util.Set;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.LowerCaseFilter;
import org.apache.lucene.analysis.PorterStemFilter;
import org.apache.lucene.analysis.StopFilter;
import org.apache.lucene.analysis.TokenStream;

import com.lietu.seg.result.CnTokenizer;
import com.lietu.seg.result.PlaceFilter;


/**
* CnTokenizer Analyzer
 * @author tongxiaojun
*/

public class CnAnalyzer extends Analyzer {

    //~ Static fields/initializers --------------------------------------------- 
    /**
     * An array containing some common English words that are not usually
     * useful for searching. and some double-byte interpunctions.....
     */

    private static String[] stopWords = {
          "www","��","��","��","ʱ","��",
          "��","��","��","��","��","��",
          "��","��","Ϊ","��","��","��",
          "ȥ"};
    //~ Instance fields -------------------------------------------------------- 
    /** stop word list */
    //private Set stopSet; 
    //~ Constructors ----------------------------------------------------------- 
    /**
     * Builds an analyzer which removes words in STOP_WORDS.
     */

    public CnAnalyzer() {
          Set stopSet = StopFilter.makeStopSet(stopWords);
    } 
    
    /**
     * Builds an analyzer which removes words in the provided array.
     * @param stopWords stop word array
     */

    public CnAnalyzer(String[] stopWords) {
          Set stopSet = StopFilter.makeStopSet(stopWords);
    } 
    
    //~ Methods ---------------------------------------------------------------- 
    /**
     * get token stream from input
     * @param fieldName lucene field name
     * @param reader input reader
     * @return TokenStream
     */

    public final TokenStream tokenStream(String fieldName, Reader reader) {
          TokenStream result =  new CnTokenizer(reader);
          //CnTokenizer.segName=false;
          result = new LowerCaseFilter(result);
          result = new PorterStemFilter(result);
          result = new PlaceFilter(result);
          return result;
    } 


} 


