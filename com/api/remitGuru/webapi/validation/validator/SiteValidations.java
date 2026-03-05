package com.api.remitGuru.webapi.validation.validator;

import javax.validation.ConstraintValidatorContext;
import org.apache.commons.lang3.StringEscapeUtils;
import com.api.remitGuru.component.util.EnvProperties;
import com.api.remitGuru.component.util.Logger;
import com.api.remitGuru.component.util.RGUtil;



public class SiteValidations {



	    private static String checkInputValue(String value) {
	        if (value == null || value.equals("null"))
	            value = "";
	        return value;
	    }
	    
	   
	    
	  
	 
	    
    public static boolean checkForXSSError(String reqData)
	{
		boolean isXSSCheckFlag = true;
		
		//,"@","end",   ";"  -- because of base 64 image  (\"data:image/png;base64,iV)   "sys"   "char", "cast", "open",
		String[] blackList = {"--",";--","/*","*/",   "nchar","varchar","nvarchar",        "alter","begin","cast(","create","cursor",        "declare","delete","drop","exec","execute",        "fetch","insert","kill%", "kill ","open ",        "select","sysadmin", "sys.","sysobjects","syscolumns",        "table","update"};//"@@", removed
		
		String[] htmlList = {"onunload","javascript","script","onerror","onabort" ,"onblur","onchange","onclick","ondblclick","onfocus","onkeydown","onkeypress","onkeyup","onload","onmousemove","onmousedown","onmouseout","onmouseover","onmouseup","onreset","onresize","onselect","onsubmit","onDragDrop","'","%27","%22","&#40","&#41","%3b","%3c","%3e","%3f","%60"};
		
		String tmpReqData = reqData.toLowerCase().replaceAll("\\<.*?\\>","").replaceAll("%3c.*?%3e","").replaceAll("\\<.*?%3e","").replaceAll("%3c.*?\\>","").replaceAll("alert[ ]*\\(.*?\\)", "");
		
		if(!tmpReqData.equals(reqData.toLowerCase()))
		{
			isXSSCheckFlag = false;
		
			Logger.log(StringEscapeUtils.escapeJava("XSS Error - Site Validation - c1 - " + new java.util.Date() + " requestData  : " + reqData), "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
			
			return isXSSCheckFlag;
		}
		
		String XSS_WHITE_LIST		= EnvProperties.getPropertyValue("XSS_WHITE_LIST") == null ? "" : EnvProperties.getPropertyValue("XSS_WHITE_LIST");

		String XSS_FULL_WORD_CHECK	= EnvProperties.getPropertyValue("XSS_FULL_WORD_CHECK") == null ? "FALSE" : EnvProperties.getPropertyValue("XSS_FULL_WORD_CHECK");

		for(int bCharLoop = 0; bCharLoop < blackList.length; bCharLoop++)
		{
			if(reqData.indexOf(blackList[bCharLoop]) > - 1)
			{
				isXSSCheckFlag = false;

				//Logger.log("XSS_WHITE_LIST :"+XSS_WHITE_LIST, "xssErrorPage.jsp", "xssError", null, Logger.DEBUG);

				String fullWord = RGUtil.getFullWord(reqData, blackList[bCharLoop]);
				
				Logger.log("fullWord :"+fullWord, "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
				
				if("TRUE".equals(XSS_FULL_WORD_CHECK))
				{
					if(!fullWord.equalsIgnoreCase(blackList[bCharLoop]))
					{
						isXSSCheckFlag = true;
						continue;
					}
					else
					{
						Logger.log(StringEscapeUtils.escapeJava("full word XSS Error - Site Validation - XSS_FULL_WORD_CHECK - " + new java.util.Date() + " blackList[bCharLoop]  : " +blackList[bCharLoop] + " full word found : " + fullWord), "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
					}
				}
				
				if((XSS_WHITE_LIST.toLowerCase()).indexOf(","+fullWord.toLowerCase()+",") > -1)
				{
					isXSSCheckFlag = true;
					Logger.log(StringEscapeUtils.escapeJava("white list XSS Error - Site Validation - c3 - " + new java.util.Date() + " requestData  : " + reqData + " whitelist word found : " + fullWord), "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
					continue;
				}
				
				Logger.log(StringEscapeUtils.escapeJava("XSS Error - Site Validation - c3 - " + new java.util.Date() + " requestData  : " + reqData + " word found : " + blackList[bCharLoop]), "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
				
				return isXSSCheckFlag;
			}
		}

		reqData = reqData.toLowerCase();
		
		for (String  j : htmlList) 
		{ 
			if(reqData.indexOf(j) > -1)
			{
				isXSSCheckFlag = false;
				
				//Logger.log("XSS_WHITE_LIST :"+XSS_WHITE_LIST, "xssErrorPage.jsp", "xssError", null, Logger.DEBUG);

				String fullWord = RGUtil.getFullWord(reqData, j);
				
				Logger.log("fullWord :"+fullWord, "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
				
				if("TRUE".equals(XSS_FULL_WORD_CHECK))
				{
					if(!fullWord.equalsIgnoreCase(j))
					{
						isXSSCheckFlag = true;
						continue;
					}
					else
					{
						Logger.log(StringEscapeUtils.escapeJava("full word XSS Error - Site Validation - XSS_FULL_WORD_CHECK - " + new java.util.Date() + " html j  : " +j+ " full word found : " + fullWord), "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
					}
				}
				
				if((XSS_WHITE_LIST.toLowerCase()).indexOf(","+fullWord.toLowerCase()+",") > -1)
				{
					isXSSCheckFlag = true;
					Logger.log(StringEscapeUtils.escapeJava("white list XSS Error - Site Validation - c3 - " + new java.util.Date() + " requestData  : " + reqData + " whitelist word found : " + fullWord), "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
					continue;
				}

				Logger.log("XSS Error  - Site Validation - " + new java.util.Date()  + " requestData  : " +reqData + " word found : " + j, "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
			
				return isXSSCheckFlag;
			}
		}	
				
		/*if(reqData.indexOf("onunload") > -1 || reqData.indexOf("javascript")  > -1 || reqData.indexOf("script")  > -1 || 
		reqData.indexOf("onerror")  > -1 || reqData.indexOf("onabort")  > -1 || 
		reqData.indexOf("onblur")  > -1 || reqData.indexOf("onchange")  > -1 || reqData.indexOf("onclick")  > -1 || 
		reqData.indexOf("ondblclick")  > -1 || reqData.indexOf("onfocus")  > -1 || reqData.indexOf("onkeydown")  > -1 || 
		reqData.indexOf("onkeypress")  > -1 || reqData.indexOf("onkeyup")  > -1 || reqData.indexOf("onload")  > -1 || 
		reqData.indexOf("onmousedown")  > -1 || reqData.indexOf("onmousemove")  > -1 || reqData.indexOf("onmouseout")  > -1 || 
		reqData.indexOf("onmouseover")  > -1 || reqData.indexOf("onmouseup")  > -1 || reqData.indexOf("onreset")  > -1 || 
		reqData.indexOf("onresize")  > -1 || reqData.indexOf("onselect")  > -1 || reqData.indexOf("onsubmit")  > -1 || 
		reqData.indexOf("ondragdrop")  > -1 || reqData.indexOf("ondblclick")  > -1 || reqData.indexOf("onsubmit")  > -1 || 
		reqData.indexOf("'")  > -1 || reqData.indexOf("%27")  > -1 || reqData.indexOf("%27")  > -1 || reqData.indexOf("%22")  > -1 || 
		reqData.indexOf("&#40")  > -1 || reqData.indexOf("&#41")  > -1 || reqData.indexOf("%3b")  > -1 || reqData.indexOf("%3c")  > -1 || 
		reqData.indexOf("%3e")  > -1 || reqData.indexOf("%3f")  > -1 || reqData.indexOf("%60")  > -1)
		{
			isXSSCheckFlag = false;

			Logger.log(StringEscapeUtils.escapeJava("XSS Error - Site Validation - c2 - " + new java.util.Date() + " requestData  : " + reqData), "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
			
			return isXSSCheckFlag;
		}*/
		
		return isXSSCheckFlag;
	}

    //removed single quote
    public static boolean checkForXSSError1(String reqData)
	{
		boolean isXSSCheckFlag = true;
		
		//,"@","end",   ";"  -- because of base 64 image  (\"data:image/png;base64,iV)   "sys" "char",
		String[] blackList = {"--",";--","/*","*/",   "nchar","varchar","nvarchar",        "alter","begin","cast","create","cursor",        "declare","delete","drop","exec","execute",        "fetch","insert","kill%", "kill ","open",        "select","sysadmin", "sys.","sysobjects","syscolumns",        "table","update"}; //"@@", removed
		
		String[] htmlList = {"onunload","javascript","script","onerror","onabort" ,"onblur","onchange","onclick","ondblclick","onfocus","onkeydown","onkeypress","onkeyup","onload","onmousemove","onmousedown","onmouseout","onmouseover","onmouseup","onreset","onresize","onselect","onsubmit","onDragDrop","%27","%22","&#40","&#41","%3b","%3c","%3e","%3f","%60"};
		
		String tmpReqData = reqData.toLowerCase().replaceAll("\\<.*?\\>","").replaceAll("%3c.*?%3e","").replaceAll("\\<.*?%3e","").replaceAll("%3c.*?\\>","").replaceAll("alert[ ]*\\(.*?\\)", "");
		
		if(!tmpReqData.equals(reqData.toLowerCase()))
		{
			isXSSCheckFlag = false;
		
			Logger.log(StringEscapeUtils.escapeJava("XSS Error - Site Validation - c1 - " + new java.util.Date() + " requestData  : " + reqData), "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
			
			return isXSSCheckFlag;
		}
		
		for(int bCharLoop = 0; bCharLoop < blackList.length; bCharLoop++)
		{
			if(reqData.indexOf(blackList[bCharLoop]) > - 1)
			{
				isXSSCheckFlag = false;

				String XSS_WHITE_LIST		= EnvProperties.getPropertyValue("XSS_WHITE_LIST") == null ? "" : EnvProperties.getPropertyValue("XSS_WHITE_LIST");

				//Logger.log("XSS_WHITE_LIST :"+XSS_WHITE_LIST, "xssErrorPage.jsp", "xssError", null, Logger.DEBUG);

				String fullWord = RGUtil.getFullWord(reqData, blackList[bCharLoop]);
				
				Logger.log("fullWord :"+fullWord, "xssErrorPage.jsp", "xssError", null, Logger.WARNING);

				
				if((XSS_WHITE_LIST.toLowerCase()).indexOf(","+fullWord.toLowerCase()+",") > -1)
				{
					isXSSCheckFlag = true;
					Logger.log(StringEscapeUtils.escapeJava("white list XSS Error - Site Validation - c3 - " + new java.util.Date() + " requestData  : " + reqData + " whitelist word found : " + fullWord), "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
					continue;
				}
				
				Logger.log(StringEscapeUtils.escapeJava("XSS Error - Site Validation - c3 - " + new java.util.Date() + " requestData  : " + reqData + " word found : " + blackList[bCharLoop]), "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
				
				return isXSSCheckFlag;
			}
		}

		reqData = reqData.toLowerCase();
		
		for (String  j : htmlList) 
		{ 
			if(reqData.indexOf(j) > -1)
			{
				isXSSCheckFlag = false;
				
				String XSS_WHITE_LIST		= EnvProperties.getPropertyValue("XSS_WHITE_LIST") == null ? "" : EnvProperties.getPropertyValue("XSS_WHITE_LIST");

				//Logger.log("XSS_WHITE_LIST :"+XSS_WHITE_LIST, "xssErrorPage.jsp", "xssError", null, Logger.DEBUG);

				String fullWord = RGUtil.getFullWord(reqData, j);
				
				Logger.log("fullWord :"+fullWord, "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
				
				if((XSS_WHITE_LIST.toLowerCase()).indexOf(","+fullWord.toLowerCase()+",") > -1)
				{
					isXSSCheckFlag = true;
					Logger.log(StringEscapeUtils.escapeJava("white list XSS Error - Site Validation - c3 - " + new java.util.Date() + " requestData  : " + reqData + " whitelist word found : " + fullWord), "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
					continue;
				}

				Logger.log("XSS Error  - Site Validation - " + new java.util.Date()  + " requestData  : " +reqData + " word found : " + j, "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
			
				return isXSSCheckFlag;
			}
		}	
				
		/*if(reqData.indexOf("onunload") > -1 || reqData.indexOf("javascript")  > -1 || reqData.indexOf("script")  > -1 || 
		reqData.indexOf("onerror")  > -1 || reqData.indexOf("onabort")  > -1 || 
		reqData.indexOf("onblur")  > -1 || reqData.indexOf("onchange")  > -1 || reqData.indexOf("onclick")  > -1 || 
		reqData.indexOf("ondblclick")  > -1 || reqData.indexOf("onfocus")  > -1 || reqData.indexOf("onkeydown")  > -1 || 
		reqData.indexOf("onkeypress")  > -1 || reqData.indexOf("onkeyup")  > -1 || reqData.indexOf("onload")  > -1 || 
		reqData.indexOf("onmousedown")  > -1 || reqData.indexOf("onmousemove")  > -1 || reqData.indexOf("onmouseout")  > -1 || 
		reqData.indexOf("onmouseover")  > -1 || reqData.indexOf("onmouseup")  > -1 || reqData.indexOf("onreset")  > -1 || 
		reqData.indexOf("onresize")  > -1 || reqData.indexOf("onselect")  > -1 || reqData.indexOf("onsubmit")  > -1 || 
		reqData.indexOf("ondragdrop")  > -1 || reqData.indexOf("ondblclick")  > -1 || reqData.indexOf("onsubmit")  > -1 || 
		reqData.indexOf("'")  > -1 || reqData.indexOf("%27")  > -1 || reqData.indexOf("%27")  > -1 || reqData.indexOf("%22")  > -1 || 
		reqData.indexOf("&#40")  > -1 || reqData.indexOf("&#41")  > -1 || reqData.indexOf("%3b")  > -1 || reqData.indexOf("%3c")  > -1 || 
		reqData.indexOf("%3e")  > -1 || reqData.indexOf("%3f")  > -1 || reqData.indexOf("%60")  > -1)
		{
			isXSSCheckFlag = false;

			Logger.log(StringEscapeUtils.escapeJava("XSS Error - Site Validation - c2 - " + new java.util.Date() + " requestData  : " + reqData), "xssErrorPage.jsp", "xssError", null, Logger.WARNING);
			
			return isXSSCheckFlag;
		}*/
		
		return isXSSCheckFlag;
	}
    
	public static boolean validateChannelId(String value, ConstraintValidatorContext context) {

		String validChannelIds		= EnvProperties.getPropertyValue("API_VALIDCHANNELIDS") == null ? "" : EnvProperties.getPropertyValue("API_VALIDCHANNELIDS");
		
		if((validChannelIds).indexOf(","+value.toUpperCase()+",") == -1)
		{
			Logger.log("Invalid Channel Id - " + value, "SiteValidation.java", "Validator", null, Logger.CRITICAL);
			return false;
		}
		
		return true;
	}
	
	
	
}
