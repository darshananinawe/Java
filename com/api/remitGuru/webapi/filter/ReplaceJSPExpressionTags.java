package com.api.remitGuru.webapi.filter;
/**
 * Author Arfat Bk
 * Created at 10:00 23 Sep 2020
 */
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.HashMap;

public class ReplaceJSPExpressionTags {

	static StringBuilder builder = new StringBuilder();

	public static void main(String[] args) throws Exception {

//		checkRequestParametersAsExpressionInJSPPages("E:\\Arfat-workspace\\Test\\resources\\src",
//				"E:\\Arfat-workspace\\Test\\resources\\dest", "jsp");
		
		
		//checkRequestParametersAsExpressionInJSPPages("E:\\Remit_project\\UAT\\LastMile\\WebContent\\onlinetransfer\\secure\\admin",
		//		"E:\\Remit_project\\UAT\\clean jsp", "jsp");

		String reqData = "<script%3e aler t() </script%3e";
		String tmpReqData = reqData.toLowerCase().replaceAll("\\<.*?\\>","").replaceAll("%3c.*?%3e","").replaceAll("alert[ ]*\\(.*?\\)", "");
		//String tmpReqData = reqData.toLowerCase().replaceAll("\\<.*?\\>","").replaceAll("%3c.*?%3e","").replaceAll("\\<.*?%3e","").replaceAll("%3c.*?\\>","").replaceAll("alert[ ]*\\(.*?\\)", "");
		


	}

	public static void checkRequestParametersAsExpressionInJSPPages(String filedir, String destfiledir, String fileext)
			throws Exception {
		File file = new File(filedir);
		File files[] = file.listFiles((d, s) -> {
			return (s.toLowerCase().endsWith(fileext));
		});
		for (int i = 0; i < files.length; i++) {
			String str = null;
			StringBuffer buffer = new StringBuffer();
			boolean reqParamAsExpression = false;
			BufferedReader br = new BufferedReader(new FileReader(files[i]));
			HashMap<String, String> reqParams = new HashMap<String, String>();

			//Pattern pattern = Pattern.compile("(<%=)([a-zA-Z0-9]+)(%>)");
			//Pattern concatinated = Pattern.compile(regex)
			while ((str = br.readLine()) != null) {
				String tempstr = str;

				if (tempstr.indexOf("request.getParameter") >= 0 && tempstr.indexOf("=") > 0 && tempstr.toLowerCase().indexOf("remark") >= 0) {
					tempstr = tempstr.replaceAll("String", "").trim();
					String paramName = tempstr.substring(0, tempstr.indexOf("=")).trim();
					reqParams.put(paramName, "");
					reqParamAsExpression=true;

				} else {
//					
//					final Matcher matcher = pattern.matcher(str);
//					while (matcher.find()) {
//						// test<%=strOne1%>test :-> group0 = '<%=strOne1%>' , group1 = '<%=' , group2=
//						// 'strOne', group3= '%>'
//						final String group0 = matcher.group(0);
//						final String group2 = matcher.group(2);
//						if (reqParams.get(group2) != null) {
//							str = str.replaceAll(group0,
//									"<%=org.apache.commons.lang3.StringEscapeUtils.escapeHtml4(" + group2 + ")%>");
//							reqParamAsExpression=true;
//						}
//					}
				}
				buffer.append(str + "\n");
			}

			if (reqParamAsExpression) {
				PrintWriter out = new PrintWriter(new FileWriter(destfiledir + "/" + files[i].getName()));
				out.print(buffer.toString());
				out.close();
			}
			
			if(reqParamAsExpression)
			{
				System.out.print(files[i]);
				System.out.print("," + reqParamAsExpression + ",  " +   reqParams);
				System.out.println();
			}

			br.close();
		}
	}

}