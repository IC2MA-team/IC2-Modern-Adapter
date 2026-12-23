package com.shipovskijkorp.ic2modernadapter.resource;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.shipovskijkorp.ic2modernadapter.crop.CropKind;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/** Builds modern state geometry; the user's archive supplies all actual crop sprites. */
public final class CropVisuals {
    private static final Gson GSON=new Gson();
    private static final String BASE="ic2ma:block/ic2ma_generated/crop/";
    private static final String FILE="models/block/ic2ma_generated/crop/";
    private static void write(Map<String,byte[]> assets,String path,JsonObject json){assets.put(path,GSON.toJson(json).getBytes(StandardCharsets.UTF_8));}
    public static void compile(Map<String,byte[]> assets){
        write(assets,FILE+"stakes.json",stakes(false));
        write(assets,FILE+"crossed.json",stakes(true));
        JsonObject state=new JsonObject();JsonArray parts=new JsonArray();
        JsonObject ordinary=new JsonObject();ordinary.addProperty("crossed","false");parts.add(part(ordinary,"stakes"));
        JsonObject cross=new JsonObject();cross.addProperty("crossed","true");parts.add(part(cross,"crossed"));
        for(CropKind crop:CropKind.values()){
            if(crop==CropKind.EMPTY)continue;
            for(int age=1;age<=crop.stages;age++){
                String name=crop.id+"_"+age;
                JsonObject model=new JsonObject();model.addProperty("parent","minecraft:block/crop");
                model.addProperty("render_type","minecraft:cutout");
                JsonObject texture=new JsonObject();texture.addProperty("crop","ic2ma:block/crop/"+name);
                model.add("textures",texture);
                write(assets,FILE+name+".json",model);
                JsonObject conditions=new JsonObject();conditions.addProperty("kind",Integer.toString(crop.ordinal()));
                conditions.addProperty("age",Integer.toString(age));parts.add(part(conditions,name));
            }
        }
        state.add("multipart",parts);write(assets,"blockstates/crop.json",state);
    }
    private static JsonObject part(JsonObject when,String target){
        JsonObject part=new JsonObject(),apply=new JsonObject();apply.addProperty("model",BASE+target);
        part.add("when",when);part.add("apply",apply);return part;
    }
    private static JsonArray vector(double x,double y,double z){JsonArray a=new JsonArray();a.add(x);a.add(y);a.add(z);return a;}
    private static JsonObject stakes(boolean crossed){
        JsonObject model=new JsonObject(),textures=new JsonObject();model.addProperty("parent","minecraft:block/block");
        model.addProperty("render_type","minecraft:cutout");
        textures.addProperty("stick","ic2ma:block/crop/"+(crossed?"stick_upgraded":"stick"));
        textures.addProperty("particle","ic2ma:block/crop/stick");model.add("textures",textures);
        JsonArray elements=new JsonArray();
        for(int x:new int[]{1,14})for(int z:new int[]{1,14})elements.add(box(x,0,z,x+1,12,z+1));
        if(crossed){elements.add(box(1,7,1,15,8,2));elements.add(box(1,7,14,15,8,15));elements.add(box(1,7,2,2,8,14));elements.add(box(14,7,2,15,8,14));}
        model.add("elements",elements);return model;
    }
    private static JsonObject box(double x,double y,double z,double X,double Y,double Z){
        JsonObject result=new JsonObject();result.add("from",vector(x,y,z));result.add("to",vector(X,Y,Z));
        JsonObject faces=new JsonObject();
        for(String name:new String[]{"up","down","north","south","west","east"}){
            JsonObject face=new JsonObject();face.addProperty("texture","#stick");
            JsonArray uv=new JsonArray();uv.add(0);uv.add(0);uv.add(16);uv.add(16);face.add("uv",uv);faces.add(name,face);
        }result.add("faces",faces);return result;
    }
    private CropVisuals(){}
}
