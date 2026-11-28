package utils;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

public class JsonUtil {
    
    public static class JSONObject {
        private Map<String, Object> map = new HashMap<>();
        
        public void put(String key, Object value) {
            map.put(key, value);
        }
        
        public Object get(String key) {
            return map.get(key);
        }
        
        public String getString(String key) {
            Object value = map.get(key);
            return value != null ? value.toString() : null;
        }
        
        public Integer getInteger(String key) {
            Object value = map.get(key);
            if (value instanceof Number) {
                return ((Number) value).intValue();
            }
            return null;
        }
        
        public Boolean getBoolean(String key) {
            Object value = map.get(key);
            if (value instanceof Boolean) {
                return (Boolean) value;
            } else if (value instanceof String) {
                return "true".equalsIgnoreCase((String) value);
            } else if (value instanceof Number) {
                return ((Number) value).intValue() != 0;
            }
            return null;
        }
        
        public boolean containsKey(String key) {
            return map.containsKey(key);
        }
        
        @Override
        public String toString() {
            return toJSONString();
        }
        
        public String toJSONString() {
            StringBuilder sb = new StringBuilder();
            sb.append("{");
            boolean first = true;
            for (Map.Entry<String, Object> entry : map.entrySet()) {
                if (!first) {
                    sb.append(",");
                }
                sb.append("\"").append(entry.getKey()).append("\":");
                Object value = entry.getValue();
                if (value instanceof String) {
                    sb.append("\"").append(value).append("\"");
                } else if (value instanceof Boolean || value instanceof Number) {
                    sb.append(value);
                } else {
                    sb.append("\"").append(value).append("\"");
                }
                first = false;
            }
            sb.append("}");
            return sb.toString();
        }
    }
    
    public static class JSONArray {
        private List<Object> list = new ArrayList<>();
        
        public void add(Object value) {
            list.add(value);
        }
        
        public Object get(int index) {
            return list.get(index);
        }
        
        public int size() {
            return list.size();
        }
        
        @Override
        public String toString() {
            return toJSONString();
        }
        
        public String toJSONString() {
            StringBuilder sb = new StringBuilder();
            sb.append("[");
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) {
                    sb.append(",");
                }
                Object value = list.get(i);
                if (value instanceof String) {
                    sb.append("\"").append(value).append("\"");
                } else if (value instanceof Boolean || value instanceof Number) {
                    sb.append(value);
                } else {
                    sb.append("\"").append(value).append("\"");
                }
            }
            sb.append("]");
            return sb.toString();
        }
    }
    
    public static class JSONParser {
        public Object parse(String json) {
            json = json.trim();
            if (json.startsWith("{")) {
                return parseObject(json);
            } else if (json.startsWith("[")) {
                return parseArray(json);
            }
            return json;
        }
        
        private JSONObject parseObject(String json) {
            JSONObject obj = new JSONObject();
            json = json.substring(1, json.length() - 1).trim();
            
            if (json.isEmpty()) {
                return obj;
            }
            
            int depth = 0;
            StringBuilder key = new StringBuilder();
            StringBuilder value = new StringBuilder();
            boolean inKey = true;
            boolean inString = false;
            
            for (int i = 0; i < json.length(); i++) {
                char c = json.charAt(i);
                
                if (c == '"' && (i == 0 || json.charAt(i - 1) != '\\')) {
                    inString = !inString;
                    if (inString) {
                        if (inKey) {
                            key.setLength(0);
                        } else {
                            value.setLength(0);
                        }
                    }
                    continue;
                }
                
                if (!inString) {
                    if (c == '{' || c == '[') {
                        depth++;
                    } else if (c == '}' || c == ']') {
                        depth--;
                    } else if (c == ':' && depth == 0) {
                        inKey = false;
                        continue;
                    } else if (c == ',' && depth == 0) {
                        obj.put(key.toString().trim(), value.toString().trim());
                        inKey = true;
                        continue;
                    }
                }
                
                if (inKey) {
                    key.append(c);
                } else {
                    value.append(c);
                }
            }
            
            if (key.length() > 0) {
                obj.put(key.toString().trim(), value.toString().trim());
            }
            
            return obj;
        }
        
        private JSONArray parseArray(String json) {
            JSONArray arr = new JSONArray();
            json = json.substring(1, json.length() - 1).trim();
            
            if (json.isEmpty()) {
                return arr;
            }
            
            // Simple array parsing
            String[] items = json.split(",");
            for (String item : items) {
                item = item.trim();
                if (item.startsWith("\"") && item.endsWith("\"")) {
                    arr.add(item.substring(1, item.length() - 1));
                } else if ("true".equals(item) || "false".equals(item)) {
                    arr.add(Boolean.parseBoolean(item));
                } else {
                    try {
                        arr.add(Integer.parseInt(item));
                    } catch (NumberFormatException e) {
                        arr.add(item);
                    }
                }
            }
            
            return arr;
        }
    }
} 