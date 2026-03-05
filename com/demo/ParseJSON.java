package com.demo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class ParseJSON {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		
		String res = "[\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/EGP\",\r\n" + 
				"        \"competitor\": \"BFC\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 41.4938,\r\n" + 
				"        \"sell\": 36.1011\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/EGP\",\r\n" + 
				"        \"competitor\": \"BFC\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 41.4938,\r\n" + 
				"        \"sell\": 36.1011\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/INR\",\r\n" + 
				"        \"competitor\": \"BFC\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 209.38,\r\n" + 
				"        \"sell\": 193.573\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/INR\",\r\n" + 
				"        \"competitor\": \"BFC\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 209.38,\r\n" + 
				"        \"sell\": 193.573\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/PKR\",\r\n" + 
				"        \"competitor\": \"BFC\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 488.981,\r\n" + 
				"        \"sell\": 435.717\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/PKR\",\r\n" + 
				"        \"competitor\": \"BFC\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 488.981,\r\n" + 
				"        \"sell\": 435.717\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/QAR\",\r\n" + 
				"        \"competitor\": \"BFC\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 10.4156,\r\n" + 
				"        \"sell\": 9.5988\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/QAR\",\r\n" + 
				"        \"competitor\": \"BFC\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 10.4156,\r\n" + 
				"        \"sell\": 9.5988\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/SAR\",\r\n" + 
				"        \"competitor\": \"BFC\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 10.0,\r\n" + 
				"        \"sell\": 9.9394\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/SAR\",\r\n" + 
				"        \"competitor\": \"BFC\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 10.0,\r\n" + 
				"        \"sell\": 9.9394\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/BHD\",\r\n" + 
				"        \"competitor\": \"NAFEXBH\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.1025,\r\n" + 
				"        \"sell\": 0.1028\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/BHD\",\r\n" + 
				"        \"competitor\": \"NAFEXBH\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.1025,\r\n" + 
				"        \"sell\": 0.1028\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/EGP\",\r\n" + 
				"        \"competitor\": \"NAFEXBH\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 42.5532,\r\n" + 
				"        \"sell\": 37.037\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/EGP\",\r\n" + 
				"        \"competitor\": \"NAFEXBH\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 42.5532,\r\n" + 
				"        \"sell\": 37.037\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/INR\",\r\n" + 
				"        \"competitor\": \"NAFEXBH\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 188.679,\r\n" + 
				"        \"sell\": 176.991\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/INR\",\r\n" + 
				"        \"competitor\": \"NAFEXBH\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 188.679,\r\n" + 
				"        \"sell\": 176.991\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/PKR\",\r\n" + 
				"        \"competitor\": \"NAFEXBH\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 425.532,\r\n" + 
				"        \"sell\": 380.228\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/PKR\",\r\n" + 
				"        \"competitor\": \"NAFEXBH\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 425.532,\r\n" + 
				"        \"sell\": 380.228\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/SAR\",\r\n" + 
				"        \"competitor\": \"NAFEXBH\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 9.98004,\r\n" + 
				"        \"sell\": 9.93542\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/SAR\",\r\n" + 
				"        \"competitor\": \"NAFEXBH\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 9.98004,\r\n" + 
				"        \"sell\": 9.93542\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/BHD\",\r\n" + 
				"        \"competitor\": \"NAFEXBH\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.971,\r\n" + 
				"        \"sell\": 0.98\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/BHD\",\r\n" + 
				"        \"competitor\": \"NAFEXBH\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.971,\r\n" + 
				"        \"sell\": 0.98\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/BHD\",\r\n" + 
				"        \"competitor\": \"NAFEXBH\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.1002,\r\n" + 
				"        \"sell\": 0.10065\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/BHD\",\r\n" + 
				"        \"competitor\": \"NAFEXBH\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.1002,\r\n" + 
				"        \"sell\": 0.10065\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/EGP\",\r\n" + 
				"        \"competitor\": \"NEC\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 44.4444,\r\n" + 
				"        \"sell\": 35.461\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/EGP\",\r\n" + 
				"        \"competitor\": \"NEC\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 44.4444,\r\n" + 
				"        \"sell\": 35.461\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/INR\",\r\n" + 
				"        \"competitor\": \"NEC\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 209.38,\r\n" + 
				"        \"sell\": 193.573\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/INR\",\r\n" + 
				"        \"competitor\": \"NEC\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 209.38,\r\n" + 
				"        \"sell\": 193.573\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/PKR\",\r\n" + 
				"        \"competitor\": \"NEC\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 488.998,\r\n" + 
				"        \"sell\": 435.73\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/PKR\",\r\n" + 
				"        \"competitor\": \"NEC\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 488.998,\r\n" + 
				"        \"sell\": 435.73\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/QAR\",\r\n" + 
				"        \"competitor\": \"NEC\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.0,\r\n" + 
				"        \"sell\": 9.5997\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/QAR\",\r\n" + 
				"        \"competitor\": \"NEC\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.0,\r\n" + 
				"        \"sell\": 9.5997\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/SAR\",\r\n" + 
				"        \"competitor\": \"NEC\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 9.991,\r\n" + 
				"        \"sell\": 9.9384\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/SAR\",\r\n" + 
				"        \"competitor\": \"NEC\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 9.991,\r\n" + 
				"        \"sell\": 9.9384\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/EGP\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 4.2761,\r\n" + 
				"        \"sell\": 4.2761\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/EGP\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 4.2802,\r\n" + 
				"        \"sell\": 4.2802\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/INR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 20.4571,\r\n" + 
				"        \"sell\": 20.4571\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/INR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 20.4457,\r\n" + 
				"        \"sell\": 20.4457\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/PKR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 48.482,\r\n" + 
				"        \"sell\": 48.482\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/PKR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 48.48,\r\n" + 
				"        \"sell\": 48.48\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/EGP\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 41.681,\r\n" + 
				"        \"sell\": 41.681\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/EGP\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 41.678,\r\n" + 
				"        \"sell\": 41.678\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/INR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 199.417,\r\n" + 
				"        \"sell\": 199.417\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/INR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 199.085,\r\n" + 
				"        \"sell\": 199.085\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/PKR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 472.45,\r\n" + 
				"        \"sell\": 472.45\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/PKR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 472.06,\r\n" + 
				"        \"sell\": 472.06\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/QAR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 9.6564,\r\n" + 
				"        \"sell\": 9.6564\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/SAR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 9.9595,\r\n" + 
				"        \"sell\": 9.9595\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"KWD/EGP\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 51.912,\r\n" + 
				"        \"sell\": 51.912\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"KWD/EGP\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 51.925,\r\n" + 
				"        \"sell\": 51.925\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"KWD/INR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 248.35,\r\n" + 
				"        \"sell\": 248.35\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"KWD/INR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 248.037,\r\n" + 
				"        \"sell\": 248.037\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"KWD/PKR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 588.58,\r\n" + 
				"        \"sell\": 588.58\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"KWD/PKR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 588.13,\r\n" + 
				"        \"sell\": 588.13\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/AED\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 9.5369,\r\n" + 
				"        \"sell\": 9.5369\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/EGP\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 40.806,\r\n" + 
				"        \"sell\": 40.806\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/EGP\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 40.82,\r\n" + 
				"        \"sell\": 40.82\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/INR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 195.216,\r\n" + 
				"        \"sell\": 195.216\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/INR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 194.988,\r\n" + 
				"        \"sell\": 194.988\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/PKR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 462.65,\r\n" + 
				"        \"sell\": 462.65\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/PKR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 462.35,\r\n" + 
				"        \"sell\": 462.35\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/EGP\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 4.3153,\r\n" + 
				"        \"sell\": 4.3153\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/EGP\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 4.3203,\r\n" + 
				"        \"sell\": 4.3203\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/INR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 20.6443,\r\n" + 
				"        \"sell\": 20.6443\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/INR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 20.6371,\r\n" + 
				"        \"sell\": 20.6371\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/KWD\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.083126,\r\n" + 
				"        \"sell\": 0.083126\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/PKR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 48.926,\r\n" + 
				"        \"sell\": 48.926\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/PKR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 48.934,\r\n" + 
				"        \"sell\": 48.934\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/BHD\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.100449,\r\n" + 
				"        \"sell\": 0.100449\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/EGP\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 4.1851,\r\n" + 
				"        \"sell\": 4.1851\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/EGP\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 4.1872,\r\n" + 
				"        \"sell\": 4.1872\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/INR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 20.0054,\r\n" + 
				"        \"sell\": 20.0054\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/INR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 19.985,\r\n" + 
				"        \"sell\": 19.985\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/KWD\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.080617,\r\n" + 
				"        \"sell\": 0.080617\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/KWD\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.080636,\r\n" + 
				"        \"sell\": 0.080636\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/PKR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 47.437,\r\n" + 
				"        \"sell\": 47.437\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/PKR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 47.417,\r\n" + 
				"        \"sell\": 47.417\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/QAR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.96956,\r\n" + 
				"        \"sell\": 0.96956\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/QAR\",\r\n" + 
				"        \"competitor\": \"THEMONEYCONVERTER\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.96903,\r\n" + 
				"        \"sell\": 0.96903\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/BHD\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.102383,\r\n" + 
				"        \"sell\": 0.102383\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/BHD\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.102383,\r\n" + 
				"        \"sell\": 0.102383\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/EGP\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 4.27619,\r\n" + 
				"        \"sell\": 4.27619\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/EGP\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 4.27686,\r\n" + 
				"        \"sell\": 4.27686\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/INR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 20.4545,\r\n" + 
				"        \"sell\": 20.4545\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/INR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 20.4256,\r\n" + 
				"        \"sell\": 20.4256\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/KWD\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.0823763,\r\n" + 
				"        \"sell\": 0.0823763\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/KWD\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.0823833,\r\n" + 
				"        \"sell\": 0.0823833\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/PKR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 48.5707,\r\n" + 
				"        \"sell\": 48.5707\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/PKR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 48.6046,\r\n" + 
				"        \"sell\": 48.6046\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/QAR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.99115,\r\n" + 
				"        \"sell\": 0.99115\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/QAR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.99115,\r\n" + 
				"        \"sell\": 0.99115\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/SAR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 1.0211,\r\n" + 
				"        \"sell\": 1.0211\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/SAR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 1.0211,\r\n" + 
				"        \"sell\": 1.0211\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/EGP\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 2.34677,\r\n" + 
				"        \"sell\": 2.34677\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/EGP\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 41.7714,\r\n" + 
				"        \"sell\": 41.7714\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/INR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 199.881,\r\n" + 
				"        \"sell\": 199.881\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/INR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 199.512,\r\n" + 
				"        \"sell\": 199.512\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/PKR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 474.51,\r\n" + 
				"        \"sell\": 474.51\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/PKR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 474.697,\r\n" + 
				"        \"sell\": 474.697\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/QAR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 9.68085,\r\n" + 
				"        \"sell\": 9.68085\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/QAR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 9.68085,\r\n" + 
				"        \"sell\": 9.68085\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/SAR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 9.9734,\r\n" + 
				"        \"sell\": 9.9734\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/SAR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 9.9734,\r\n" + 
				"        \"sell\": 9.9734\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"EUR/USD\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 1.13289,\r\n" + 
				"        \"sell\": 1.13289\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"EUR/USD\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 1.13405,\r\n" + 
				"        \"sell\": 1.13405\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"KWD/EGP\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 51.9322,\r\n" + 
				"        \"sell\": 51.9322\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"KWD/EGP\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 51.9239,\r\n" + 
				"        \"sell\": 51.9239\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"KWD/INR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 248.156,\r\n" + 
				"        \"sell\": 248.156\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"KWD/INR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 247.943,\r\n" + 
				"        \"sell\": 247.943\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"KWD/PKR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 589.107,\r\n" + 
				"        \"sell\": 589.107\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"KWD/PKR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 589.85,\r\n" + 
				"        \"sell\": 589.85\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/AED\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 3.6725,\r\n" + 
				"        \"sell\": 3.6725\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/AED\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 9.55137,\r\n" + 
				"        \"sell\": 9.55137\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/BHD\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.977893,\r\n" + 
				"        \"sell\": 0.977893\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/BHD\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.977893,\r\n" + 
				"        \"sell\": 0.977893\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/EGP\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 40.8593,\r\n" + 
				"        \"sell\": 40.8593\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/EGP\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 40.8499,\r\n" + 
				"        \"sell\": 40.8499\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/INR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 195.369,\r\n" + 
				"        \"sell\": 195.369\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/INR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 195.106,\r\n" + 
				"        \"sell\": 195.106\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/KWD\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.78687,\r\n" + 
				"        \"sell\": 0.78687\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/KWD\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.787014,\r\n" + 
				"        \"sell\": 0.787014\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/PKR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 464.245,\r\n" + 
				"        \"sell\": 464.245\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/PKR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 464.234,\r\n" + 
				"        \"sell\": 464.234\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/QAR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 9.46684,\r\n" + 
				"        \"sell\": 9.46684\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/QAR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 9.46684,\r\n" + 
				"        \"sell\": 9.46684\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/SAR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 9.75293,\r\n" + 
				"        \"sell\": 9.75293\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/SAR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 9.75293,\r\n" + 
				"        \"sell\": 9.75293\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/EGP\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 4.31669,\r\n" + 
				"        \"sell\": 4.31669\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/EGP\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 15.7032,\r\n" + 
				"        \"sell\": 15.7032\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/INR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 20.6471,\r\n" + 
				"        \"sell\": 20.6471\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/INR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 20.6123,\r\n" + 
				"        \"sell\": 20.6123\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/KWD\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.0831454,\r\n" + 
				"        \"sell\": 0.0831454\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/KWD\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.0831208,\r\n" + 
				"        \"sell\": 0.0831208\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/PKR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 49.0022,\r\n" + 
				"        \"sell\": 49.0022\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/PKR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 49.0347,\r\n" + 
				"        \"sell\": 49.0347\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/BHD\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.100267,\r\n" + 
				"        \"sell\": 0.100267\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/BHD\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.100267,\r\n" + 
				"        \"sell\": 0.100267\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/EGP\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 4.18782,\r\n" + 
				"        \"sell\": 4.18782\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/EGP\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 4.18863,\r\n" + 
				"        \"sell\": 4.18863\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/INR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 20.0429,\r\n" + 
				"        \"sell\": 20.0429\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/INR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 20.0033,\r\n" + 
				"        \"sell\": 20.0033\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/KWD\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.0806738,\r\n" + 
				"        \"sell\": 0.0806738\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/KWD\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.080676,\r\n" + 
				"        \"sell\": 0.080676\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/PKR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 47.5592,\r\n" + 
				"        \"sell\": 47.5592\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/PKR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 47.5988,\r\n" + 
				"        \"sell\": 47.5988\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/QAR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.970667,\r\n" + 
				"        \"sell\": 0.970667\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/QAR\",\r\n" + 
				"        \"competitor\": \"XE\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.970667,\r\n" + 
				"        \"sell\": 0.970667\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/BHD\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.1027,\r\n" + 
				"        \"sell\": 0.1027\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/BHD\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.1027,\r\n" + 
				"        \"sell\": 0.1027\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/EGP\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 4.277,\r\n" + 
				"        \"sell\": 4.277\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/EGP\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 4.2767,\r\n" + 
				"        \"sell\": 4.2767\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/INR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 20.4303,\r\n" + 
				"        \"sell\": 20.4303\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/INR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 20.433,\r\n" + 
				"        \"sell\": 20.433\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/KWD\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.0824,\r\n" + 
				"        \"sell\": 0.0824\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/KWD\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.0824,\r\n" + 
				"        \"sell\": 0.0824\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/PKR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 48.5013,\r\n" + 
				"        \"sell\": 48.5013\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/PKR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 48.503,\r\n" + 
				"        \"sell\": 48.503\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/QAR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.9913,\r\n" + 
				"        \"sell\": 0.9913\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/QAR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.9913,\r\n" + 
				"        \"sell\": 0.9913\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/SAR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 1.0223,\r\n" + 
				"        \"sell\": 1.0223\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"AED/SAR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 1.0222,\r\n" + 
				"        \"sell\": 1.0222\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/EGP\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 41.6582,\r\n" + 
				"        \"sell\": 41.6582\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/EGP\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 41.6627,\r\n" + 
				"        \"sell\": 41.6627\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/INR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 199.194,\r\n" + 
				"        \"sell\": 199.194\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/INR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 199.03,\r\n" + 
				"        \"sell\": 199.03\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/PKR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 472.313,\r\n" + 
				"        \"sell\": 472.313\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/PKR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 472.494,\r\n" + 
				"        \"sell\": 472.494\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/QAR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 9.6566,\r\n" + 
				"        \"sell\": 9.6566\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/QAR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 9.6588,\r\n" + 
				"        \"sell\": 9.6588\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/SAR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 9.9591,\r\n" + 
				"        \"sell\": 9.9591\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/SAR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 9.9621,\r\n" + 
				"        \"sell\": 9.9621\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"EUR/USD\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 1.1326,\r\n" + 
				"        \"sell\": 1.1326\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"EUR/USD\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 1.1337,\r\n" + 
				"        \"sell\": 1.1337\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"KWD/EGP\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 51.904,\r\n" + 
				"        \"sell\": 51.904\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"KWD/EGP\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 51.9207,\r\n" + 
				"        \"sell\": 51.9207\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"KWD/INR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 248.153,\r\n" + 
				"        \"sell\": 248.153\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"KWD/INR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 248.033,\r\n" + 
				"        \"sell\": 248.033\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"KWD/PKR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 588.534,\r\n" + 
				"        \"sell\": 588.534\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"KWD/PKR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 588.828,\r\n" + 
				"        \"sell\": 588.828\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/AED\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 9.5416,\r\n" + 
				"        \"sell\": 9.5416\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/AED\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 9.541,\r\n" + 
				"        \"sell\": 9.541\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/BHD\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.9795,\r\n" + 
				"        \"sell\": 0.9795\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/BHD\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.9793,\r\n" + 
				"        \"sell\": 0.9793\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/EGP\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 40.804,\r\n" + 
				"        \"sell\": 40.804\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/EGP\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 40.8007,\r\n" + 
				"        \"sell\": 40.8007\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/INR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 194.913,\r\n" + 
				"        \"sell\": 194.913\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/INR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 194.939,\r\n" + 
				"        \"sell\": 194.939\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/KWD\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.786,\r\n" + 
				"        \"sell\": 0.786\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/KWD\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.7858,\r\n" + 
				"        \"sell\": 0.7858\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/PKR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 462.741,\r\n" + 
				"        \"sell\": 462.741\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/PKR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 462.718,\r\n" + 
				"        \"sell\": 462.718\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/QAR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 9.4575,\r\n" + 
				"        \"sell\": 9.4575\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/QAR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 9.4569,\r\n" + 
				"        \"sell\": 9.4569\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/SAR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 9.7545,\r\n" + 
				"        \"sell\": 9.7545\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/SAR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 9.7515,\r\n" + 
				"        \"sell\": 9.7515\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/EGP\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 4.314,\r\n" + 
				"        \"sell\": 4.314\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/EGP\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 4.3144,\r\n" + 
				"        \"sell\": 4.3144\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/INR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 20.625,\r\n" + 
				"        \"sell\": 20.625\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/INR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 20.6106,\r\n" + 
				"        \"sell\": 20.6106\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/KWD\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.0831,\r\n" + 
				"        \"sell\": 0.0831\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/KWD\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.0831,\r\n" + 
				"        \"sell\": 0.0831\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/PKR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 48.9154,\r\n" + 
				"        \"sell\": 48.9154\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/PKR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 48.9293,\r\n" + 
				"        \"sell\": 48.9293\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/BHD\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.1004,\r\n" + 
				"        \"sell\": 0.1004\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/BHD\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.1004,\r\n" + 
				"        \"sell\": 0.1004\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/EGP\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 4.1837,\r\n" + 
				"        \"sell\": 4.1837\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/EGP\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 4.1834,\r\n" + 
				"        \"sell\": 4.1834\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/INR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 19.9992,\r\n" + 
				"        \"sell\": 19.9992\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/INR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 19.9878,\r\n" + 
				"        \"sell\": 19.9878\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/KWD\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.0806,\r\n" + 
				"        \"sell\": 0.0806\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/KWD\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.0806,\r\n" + 
				"        \"sell\": 0.0806\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/PKR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 47.444,\r\n" + 
				"        \"sell\": 47.444\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/PKR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 47.4509,\r\n" + 
				"        \"sell\": 47.4509\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/QAR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.9696,\r\n" + 
				"        \"sell\": 0.9696\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/QAR\",\r\n" + 
				"        \"competitor\": \"EXCHANGERATE247\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.9696,\r\n" + 
				"        \"sell\": 0.9696\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/EGP\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 41.32,\r\n" + 
				"        \"sell\": 41.32\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/EGP\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 41.32,\r\n" + 
				"        \"sell\": 41.32\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/INR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 198.73,\r\n" + 
				"        \"sell\": 198.73\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/INR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 198.14,\r\n" + 
				"        \"sell\": 198.14\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/PKR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 467.07,\r\n" + 
				"        \"sell\": 467.07\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/PKR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 467.07,\r\n" + 
				"        \"sell\": 467.07\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/QAR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.0,\r\n" + 
				"        \"sell\": 9.63\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/QAR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.0,\r\n" + 
				"        \"sell\": 9.63\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/SAR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 9.92,\r\n" + 
				"        \"sell\": 9.92\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/SAR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 9.92,\r\n" + 
				"        \"sell\": 9.92\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"EUR/USD\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 2.65,\r\n" + 
				"        \"sell\": 2.65\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"EUR/USD\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 2.65,\r\n" + 
				"        \"sell\": 2.65\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"KWD/EGP\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 41.32,\r\n" + 
				"        \"sell\": 41.32\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"KWD/EGP\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 41.32,\r\n" + 
				"        \"sell\": 41.32\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"KWD/INR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 198.73,\r\n" + 
				"        \"sell\": 198.73\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"KWD/INR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 198.14,\r\n" + 
				"        \"sell\": 198.14\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"KWD/PKR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 467.07,\r\n" + 
				"        \"sell\": 467.07\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"KWD/PKR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 467.07,\r\n" + 
				"        \"sell\": 467.07\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/BHD\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.0,\r\n" + 
				"        \"sell\": 0.9858\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/BHD\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.0,\r\n" + 
				"        \"sell\": 0.9858\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/EGP\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 41.32,\r\n" + 
				"        \"sell\": 41.32\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/EGP\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 41.32,\r\n" + 
				"        \"sell\": 41.32\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/INR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 198.73,\r\n" + 
				"        \"sell\": 198.73\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/INR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 198.14,\r\n" + 
				"        \"sell\": 198.14\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/KWD\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.8,\r\n" + 
				"        \"sell\": 0.8\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/KWD\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.8,\r\n" + 
				"        \"sell\": 0.8\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/PKR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 467.07,\r\n" + 
				"        \"sell\": 467.07\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/PKR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 467.07,\r\n" + 
				"        \"sell\": 467.07\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/QAR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.0,\r\n" + 
				"        \"sell\": 9.63\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/QAR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.0,\r\n" + 
				"        \"sell\": 9.63\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/SAR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 9.92,\r\n" + 
				"        \"sell\": 9.92\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"OMR/SAR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 9.92,\r\n" + 
				"        \"sell\": 9.92\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/EGP\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 41.32,\r\n" + 
				"        \"sell\": 41.32\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/EGP\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 41.32,\r\n" + 
				"        \"sell\": 41.32\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/INR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 198.73,\r\n" + 
				"        \"sell\": 198.73\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/INR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 198.14,\r\n" + 
				"        \"sell\": 198.14\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/KWD\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.8,\r\n" + 
				"        \"sell\": 0.8\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/KWD\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.8,\r\n" + 
				"        \"sell\": 0.8\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/PKR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 467.07,\r\n" + 
				"        \"sell\": 467.07\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"QAR/PKR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 467.07,\r\n" + 
				"        \"sell\": 467.07\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/BHD\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.0,\r\n" + 
				"        \"sell\": 0.1005\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/BHD\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.0,\r\n" + 
				"        \"sell\": 0.1005\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/EGP\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 41.32,\r\n" + 
				"        \"sell\": 41.32\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/EGP\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 41.32,\r\n" + 
				"        \"sell\": 41.32\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/INR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 198.73,\r\n" + 
				"        \"sell\": 198.73\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/INR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 198.14,\r\n" + 
				"        \"sell\": 198.14\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/KWD\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.8,\r\n" + 
				"        \"sell\": 0.8\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/KWD\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.8,\r\n" + 
				"        \"sell\": 0.8\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/PKR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 467.07,\r\n" + 
				"        \"sell\": 467.07\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/PKR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 467.07,\r\n" + 
				"        \"sell\": 467.07\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/QAR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.0,\r\n" + 
				"        \"sell\": 9.63\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"SAR/QAR\",\r\n" + 
				"        \"competitor\": \"ZENJEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.0,\r\n" + 
				"        \"sell\": 9.63\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/EGP\",\r\n" + 
				"        \"competitor\": \"TRAVELEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.0,\r\n" + 
				"        \"sell\": 35.8533\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/EGP\",\r\n" + 
				"        \"competitor\": \"TRAVELEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.0,\r\n" + 
				"        \"sell\": 35.8372\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/INR\",\r\n" + 
				"        \"competitor\": \"TRAVELEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.0,\r\n" + 
				"        \"sell\": 180.493\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/INR\",\r\n" + 
				"        \"competitor\": \"TRAVELEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.0,\r\n" + 
				"        \"sell\": 179.258\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/PKR\",\r\n" + 
				"        \"competitor\": \"TRAVELEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.0,\r\n" + 
				"        \"sell\": 407.299\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/PKR\",\r\n" + 
				"        \"competitor\": \"TRAVELEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.0,\r\n" + 
				"        \"sell\": 407.189\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/QAR\",\r\n" + 
				"        \"competitor\": \"TRAVELEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.0,\r\n" + 
				"        \"sell\": 9.5992\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/QAR\",\r\n" + 
				"        \"competitor\": \"TRAVELEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.0,\r\n" + 
				"        \"sell\": 9.5999\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/SAR\",\r\n" + 
				"        \"competitor\": \"TRAVELEX\",\r\n" + 
				"        \"date\": \"2021-12-24 08:29:00\",\r\n" + 
				"        \"buy\": 0.0,\r\n" + 
				"        \"sell\": 9.9045\r\n" + 
				"    },\r\n" + 
				"    {\r\n" + 
				"        \"forex\": \"BHD/SAR\",\r\n" + 
				"        \"competitor\": \"TRAVELEX\",\r\n" + 
				"        \"date\": \"2021-12-24 14:29:00\",\r\n" + 
				"        \"buy\": 0.0,\r\n" + 
				"        \"sell\": 9.9045\r\n" + 
				"    }\r\n" + 
				"]";
		
		//
		
		String resjson = "{\r\n" + 
				"    \"debitFundsResponse\": {\r\n" + 
				"        \"status\": {\r\n" + 
				"            \"code\": \"B\",\r\n" + 
				"            \"description\": \"Open - All Transactions Allowed\"\r\n" + 
				"        },\r\n" + 
				"        \"cardPrgName\": \"WIREX TEST PROGRAM\",\r\n" + 
				"        \"outstandingSettlementBalance\": 0.00,\r\n" + 
				"        \"responseCode\": \"00\",\r\n" + 
				"        \"responseDesc\": \"Cash Withdrawal\",\r\n" + 
				"        \"transId\": \"F149231460\",\r\n" + 
				"        \"customerId\": \"110000001949310675\",\r\n" + 
				"        \"fee\": 0.00,\r\n" + 
				"        \"balance\": 599.60,\r\n" + 
				"        \"lastDepositAmount\": 0.00,\r\n" + 
				"        \"ledgerBalance\": 599.60\r\n" + 
				"    }\r\n" + 
				"}";
		
		//com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser trjsonp = new com.api.remitGuru.web.controller.transferWebServices.TransferRequestJSONParser();		
		
		ArrayList<String> reqData = new ArrayList<String>();
		
		reqData.add(resjson);
		
		Map<String,String> resultHM = readJSONRequestDataArr(reqData);	
		String debitFundsResponse =  resultHM.get("debitFundsResponse");
		
		if(null != debitFundsResponse  && !"".equals(debitFundsResponse))
		{
			reqData = new ArrayList<String>();
			reqData.add(debitFundsResponse);
			
			Map<String,String> extraParamHm = readJSONRequestDataArr(reqData);
			
			if(null != extraParamHm && extraParamHm.size() > 0)
				resultHM.putAll(extraParamHm);
		}
		System.out.println("responseCode :"+resultHM.get("responseCode"));
		/*Map<String,String> resultHM = readJSONRequestData(res);	
		
		ArrayList<Map<String,String>> cntList = new ArrayList<>();
		for(int i=0;i<resultHM.size();i++)
		{
			
			Map<String, String> countryList = new HashMap<String, String>();
			
			countryList.put("forex", resultHM.get("forex"+i));
			countryList.put("competitor", resultHM.get("competitor"+i));
			countryList.put("date", resultHM.get("date"+i));
			countryList.put("buy",String.valueOf(resultHM.get("buy"+i)));
			countryList.put("sell",String.valueOf(resultHM.get("sell"+i)));
			
			cntList.add(countryList);				
		}*/
		
		//System.out.println("cntList : "+cntList);
		String  res1 ="[{\"Status\":\"Transaction Received\",\"Amount\":\"100.00\",\"CorporateID\":\"SPRINT2FreshCorporateAPI\",\"TransactionUploadDate\":\"30/12/2022\",\"FCY\":\"USD\",\"StatusCode\":\"1001\",\"TransactionReferenceNumber\":\"965114633487262\"}]";
		JSONArray ary;
		try {
			ary = new JSONArray(res1);
			JSONObject jsonobject = ary.getJSONObject(0);
			
			System.out.println("json "+jsonobject.toString());
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
	}
	
	public static HashMap readJSONRequestDataArr(ArrayList reqData)
	{
		HashMap requestDataHm	= new HashMap();

		JSONObject jsonPacket =null;

	 	try
	 	{
	 		jsonPacket = new JSONObject((String)reqData.get(0));
	 		 	
			if(jsonPacket != null)
			{		
				java.util.Iterator itr = jsonPacket.keys();
				
				while(itr.hasNext())
				{
					String tmpKey = (String)itr.next();
					String jPacket= (String) jsonPacket.get(tmpKey).toString();
							
					requestDataHm.put(tmpKey, jPacket.replaceAll("\\s+", " ").trim());
				}
			}			
		}
	 	catch(Exception e)
		{
	 		e.printStackTrace();
	 		//Logger.log("Error in readJSONRequestData :" + jsonPacket, "TransferRequestJSONParser.java", "readJSONRequestData", e, Logger.CRITICAL, (String)reqData.get(4));
	 		//Logger.log("Error in readJSONRequestData :" + jsonPacket, "TransferRequestJSONParser.java", "readJSONRequestData", e, Logger.CRITICAL);
		}

		return requestDataHm;		
	}
	
	public static HashMap readJSONRequestData(String res)
	{
		HashMap requestDataHm	= new HashMap();
		
	 	try
	 	{
	 		JSONArray ary = new JSONArray(res);
	 		
			for (int i = 0; i < ary.length(); i++) 
			{
			    JSONObject jsonobject = ary.getJSONObject(i);
			    
			    requestDataHm.put("forex"+i, jsonobject.getString("forex"));
			    requestDataHm.put("competitor"+i, jsonobject.getString("competitor"));
			    requestDataHm.put("date"+i, jsonobject.getString("date"));
			    requestDataHm.put("buy"+i, jsonobject.getDouble("buy"));
			    requestDataHm.put("sell"+i, jsonobject.getDouble("sell"));
			   
			}			
		}
	 	catch(Exception e)
		{
	 		e.printStackTrace();
	 		//Logger.log("Error in readJSONRequestData :" + jsonPacket, "TransferRequestJSONParser.java", "readJSONRequestData", e, Logger.CRITICAL, (String)reqData.get(4));
	 		//Logger.log("Error in readJSONRequestData :" + jsonPacket, "TransferRequestJSONParser.java", "readJSONRequestData", e, Logger.CRITICAL);
		}

		return requestDataHm;		
	}

}
