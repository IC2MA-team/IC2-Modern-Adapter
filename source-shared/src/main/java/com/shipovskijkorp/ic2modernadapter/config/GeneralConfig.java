package com.shipovskijkorp.ic2modernadapter.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Logger;

/** Server-authoritative balance settings, compatible with the original section/key format. */
public final class GeneralConfig {
    private static volatile Map<String,String> values = Map.of();
    private static final Logger LOG=Logger.getLogger("ic2ma.config");
    private GeneralConfig() {}

    public static synchronized void load(Path configRoot) {
        Path file=configRoot.resolve("ic2ma").resolve("general.ini");
        try {
            Files.createDirectories(file.getParent());
            if(Files.notExists(file)) {
                try(var in=GeneralConfig.class.getResourceAsStream("/ic2ma/config/general.ini")) {
                    if(in==null)throw new IOException("Missing default general.ini");
                    Files.copy(in,file);
                }
            }
            values=parse(Files.readString(file,StandardCharsets.UTF_8));
        } catch(IOException e) {
            LOG.warning("Cannot read "+file+": "+e.getMessage());
        }
    }
    public static Map<String,String> parse(String text) {
        Map<String,String> result=new LinkedHashMap<>();
        String section="";
        for(String raw:text.split("\\R")) {
            String line=raw.split("[;#]",2)[0].trim();
            if(line.isEmpty())continue;
            if(line.startsWith("[")&&line.endsWith("]")) {section=line.substring(1,line.length()-1).trim();continue;}
            int eq=line.indexOf('=');
            if(eq<=0)continue;
            String key=line.substring(0,eq).trim();
            if(!key.isEmpty())result.put(section.isEmpty()?key:section+"/"+key,line.substring(eq+1).trim());
        }
        return Map.copyOf(result);
    }
    public static boolean bool(String key,boolean fallback) {
        String value=values.get(key);
        if(value==null)return fallback;
        return switch(value.toLowerCase(java.util.Locale.ROOT)) {case "true","yes","1"->true;case "false","no","0"->false;default->fallback;};
    }
    public static double number(String key,double fallback,double min,double max) {
        String value=values.get(key);
        if(value==null)return fallback;
        try {double d=Double.parseDouble(value);return Double.isFinite(d)?Math.max(min,Math.min(max,d)):fallback;}
        catch(NumberFormatException e){return fallback;}
    }
    public static double generator(String name) {return number("balance/energy/generator/"+name,1,0,100);}
    public static double kinetic(String name) {return number("balance/energy/kineticgenerator/"+name,1,0,100);}
    public static double heat(String name) {return number("balance/energy/heatgenerator/"+name,1,0,100);}
}
