package com.api.remitGuru.component.util;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class XmlParser {
	
	private String xmlString = "";
    private File xmlFile = null;
    private Document doc = null;

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) 
    {
        //String xmlString = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><user><kyc>123</kyc><address>test</address><resiFI>asds</resiFI></user>";
        String xmlString = "<ContextData><Field key=\"EBVSIDResult\">Pass</Field><Field key=\"EBVSIDErrorMessage\"/><Field key=\"EBVSIDRemarks\"><object><UserReference></UserReference><AMLBureau>U</AMLBureau><AMLDirserv>Y</AMLDirserv><BureauHit>Y</BureauHit><FraudFlag>Y</FraudFlag><LastName>Y</LastName><FirstName>Y</FirstName><MiddleName>X</MiddleName><Civic>Y</Civic><Street>Y</Street><Apt>Y</Apt><City>Y</City><Prov>Y</Prov><Postal>Y</Postal><Telephone>Y</Telephone><DOB>Y</DOB><SIN>M</SIN><AMLLastName></AMLLastName><AMLFirstName></AMLFirstName><AMLMiddleName></AMLMiddleName><AMLCity></AMLCity></object></Field><Field key=\"KeyNameN\">KeyValueN</Field></ContextData>";
    	//File file = new File("xml1.xml");
        XmlParser xmlParser = new XmlParser(xmlString);
        //xmlParser = new XmlParser(file);
        
        Map<String,Object> xmlMap = xmlParser.parseXML(xmlString);
        //print(xmlMap, 0);
    }
    
    public static void printMap(Map<String,Object> m)
    {
    	for(Map.Entry<String, Object> sMap : m.entrySet())
    	{
    		if(sMap.getValue() instanceof Map)
    		{
    			printMap(((Map<String,Object>)sMap.getValue()));
    		}
    		
    		if(sMap.getValue() instanceof List)
    		{
    			printList((List)sMap.getValue());
    		}
    	}
    }
    
    public static void printList(List l)
    {
    	for(int i=0;i< l.size(); i++)
    	{
    		if(l.get(i) instanceof Map)
    		{
    			printMap(((Map<String,Object>)l.get(i)));
    		}
    		
    		if(l.get(i) instanceof List)
    		{
    			printList((List)l.get(i));
    		}
    	}
    }
    
    public XmlParser(String xmlString) {
        this.xmlString = xmlString;
    }
    
    public XmlParser(File xmlFile) {
        this.xmlFile = xmlFile;
    }
    
    public XmlParser() {
    	
    }

    public HashMap<String,Object> parseXML(String xmlString) {
        try {
        	DocumentBuilderFactory dbf = RGUtil.getDocumentBuilderFactory();

            DocumentBuilder dBuilder = dbf.newDocumentBuilder();

            /*if (this.xmlFile != null) {
                doc = dBuilder.parse(this.xmlFile);
            }
            else {
                doc = dBuilder.parse( new ByteArrayInputStream(xmlString.getBytes()) );
            }*/
            
            doc = dBuilder.parse( new ByteArrayInputStream(xmlString.getBytes()) );

            doc.getDocumentElement().normalize();

            NodeList resultNode = doc.getChildNodes();

            HashMap result = new HashMap();
            XmlParser.MyNodeList tempNodeList = new XmlParser.MyNodeList();

            String emptyNodeName = null, emptyNodeValue = null;

            for(int index = 0; index < resultNode.getLength(); index ++) {
                Node tempNode = resultNode.item(index);
                if (tempNode.getNodeType() == Node.ELEMENT_NODE) {
                    tempNodeList.addNode(tempNode);
                }
                emptyNodeName = tempNode.getNodeName();
                emptyNodeValue = tempNode.getNodeValue();
            }

            if (tempNodeList.getLength() == 0 && emptyNodeName != null
                    && emptyNodeValue != null) {
                result.put(emptyNodeName, emptyNodeValue);
                return result;
            }

            this.parseXMLNode(tempNodeList, result);
            return result;
        } catch (Exception ex) {
			Logger.log("Error in parseXML() : ", "XmlParser.java", "XmlParser", ex, Logger.CRITICAL);
            return null;
        }
    }

    private void parseXMLNode(NodeList nList, HashMap result) {
        for (int temp = 0; temp < nList.getLength(); temp++) {
            Node nNode = nList.item(temp);
            if (nNode.getNodeType() == Node.ELEMENT_NODE
                    && nNode.hasChildNodes()
                    && nNode.getFirstChild() != null
                    && (nNode.getFirstChild().getNextSibling() != null
                    || nNode.getFirstChild().hasChildNodes())) {
                NodeList childNodes = nNode.getChildNodes();
                XmlParser.MyNodeList tempNodeList = new XmlParser.MyNodeList();
                for(int index = 0; index < childNodes.getLength(); index ++) {
                    Node tempNode = childNodes.item(index);
                    if (tempNode.getNodeType() == Node.ELEMENT_NODE) {
                        tempNodeList.addNode(tempNode);
                    }
                }
                HashMap dataHashMap = new HashMap();
                if (result.containsKey(nNode.getNodeName()) && result.get(nNode.getNodeName()) instanceof List) {
                    List mapExisting = (List) result.get(nNode.getNodeName());
                    mapExisting.add(dataHashMap);
                } else if(result.containsKey(nNode.getNodeName())) {
                    List counterList = new ArrayList();
                    counterList.add(result.get(nNode.getNodeName()));
                    counterList.add(dataHashMap);
                    result.put(nNode.getNodeName(), counterList);
                } else {
                    result.put(nNode.getNodeName(), dataHashMap);
                }
                if (nNode.getAttributes().getLength() > 0) {
                    Map attributeMap = new HashMap();
                    for(int attributeCounter = 0;
                        attributeCounter < nNode.getAttributes().getLength();
                        attributeCounter++) {
                        attributeMap.put(
                                nNode.getAttributes().item(attributeCounter).getNodeName(),
                                nNode.getAttributes().item(attributeCounter).getNodeValue()
                        );
                    }
                    dataHashMap.put("<<attributes>>", attributeMap);
                }
                this.parseXMLNode(tempNodeList, dataHashMap);
            } else if (nNode.getNodeType() == Node.ELEMENT_NODE
                    && nNode.hasChildNodes() && nNode.getFirstChild() != null
                    && nNode.getFirstChild().getNextSibling() == null) {
                this.putValue(result, nNode);
            } else if(nNode.getNodeType() == Node.ELEMENT_NODE) {
                this.putValue(result, nNode);
            }
        }
    }

    private void putValue(HashMap result, Node nNode) {
        HashMap attributeMap = new HashMap();
        Object nodeValue = null;
        if(nNode.getFirstChild() != null) {
            nodeValue = nNode.getFirstChild().getNodeValue();
            if(nodeValue != null) {
                //nodeValue = nodeValue.toString().trim();
                nodeValue = nodeValue.toString();
            }
        }
        HashMap nodeMap = new HashMap();
        nodeMap.put("<<value>>", nodeValue);
        Object putNode = nodeValue;
        if (nNode.getAttributes().getLength() > 0) {
            for(int attributeCounter = 0;
                attributeCounter < nNode.getAttributes().getLength();
                attributeCounter++) {
                attributeMap.put(
                        nNode.getAttributes().item(attributeCounter).getNodeName(),
                        nNode.getAttributes().item(attributeCounter).getNodeValue()
                );
            }
            nodeMap.put("<<attributes>>", attributeMap);
            putNode = nodeMap;
        }
        if (result.containsKey(nNode.getNodeName()) && result.get(nNode.getNodeName()) instanceof List) {
            List mapExisting = (List) result.get(nNode.getNodeName());
            mapExisting.add(putNode);
        } else if(result.containsKey(nNode.getNodeName())) {
            List counterList = new ArrayList();
            counterList.add(result.get(nNode.getNodeName()));
            counterList.add(putNode);
            result.put(nNode.getNodeName(), counterList);
        } else {
            result.put(nNode.getNodeName(), putNode);
        }
    }

    class MyNodeList implements NodeList {
        List<Node> nodes = new ArrayList<Node>();
        int length = 0;
        public MyNodeList() {}

        public void addNode(Node node) {
            nodes.add(node);
            length++;
        }

        @Override
        public Node item(int index) {
            try {
                return nodes.get(index);
            } catch (Exception ex) {
            	Logger.log("Error in public Node item(int index) ", "XMLParser.java", "XMLParser", ex, Logger.CRITICAL);
            }
            return null;
        }

        @Override
        public int getLength() {
            return length;
        }
    }
    
    private static void print(Map map, Integer tab) {
        Iterator it = map.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry pairs = (Map.Entry) it.next();
            String key = pairs.getKey().toString();
            Object value = pairs.getValue();
            if (value instanceof Map) {
                print((Map) value, tab + 1);
            }
            else if (value instanceof List) {
                print((List) value, tab + 1);
            }
            else {
            }
        }
    }

    private static void print(List list, Integer tab) {
        for (Integer index = 0; index < list.size(); index++) {
            Object value = list.get(index);
            if (value instanceof Map) {
                print((Map) value, tab + 1);
            }
            else if (value instanceof List) {
                print((List) value, tab + 1);
            }
            else {
            }
        }
    }

    public static String getTab(Integer tab) {
        String string = "";
        for (Integer index = 0; index < tab; index++) {
            string += "    ";
        }
        return string;
    }

    
    public HashMap<String,String> getFormulatedMap(HashMap<String, Object> xmlMap, String groupId)
    {
    	HashMap<String,String> formulatedMap = new HashMap<String,String>();
    	
    	try
    	{
    		//need to write logic to get single map
    	}
    	catch(Throwable t)
    	{
    		Logger.log("Error in getFormulatedMap for formulatedMap :"+formulatedMap+":", "XMLParser.java", "XMLParser", t, Logger.CRITICAL, groupId);
    	}
    	
    	return formulatedMap;
    }
}
