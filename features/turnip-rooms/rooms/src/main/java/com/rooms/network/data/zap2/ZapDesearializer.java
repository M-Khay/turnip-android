package com.rooms.network.data.zap2;

import androidx.annotation.Keep;

import com.google.gson.Gson;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import java.lang.reflect.Type;

@Keep
public class ZapDesearializer implements JsonDeserializer<ZapDetails> {

    @Override
    public ZapDetails deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        JsonObject obj = json.getAsJsonObject();
        String type = obj.get("type").getAsString();
        ZapDetails data = null;
        if (type.equalsIgnoreCase("original")) {
            data = new Gson().fromJson(json, ParentZapDetails.class);
//            ((ZapDetails) data).contentType = "video";
//            ((ZapDetails) data).fileUrl = "https://www.learningcontainer.com/wp-content/uploads/2020/05/sample-mp4-file.mp4";

        } else {
            data = new Gson().fromJson(json, ZapBackDetails.class);
//            ZapBackDetails result = (ZapBackDetails) data;
//            ((ZapBackDetails) data).parentZapDetails.contentType = "video";
//            ((ZapBackDetails) data).parentZapDetails.fileUrl = "https://www.learningcontainer.com/wp-content/uploads/2020/05/sample-mp4-file.mp4";
//            data.contentType="video";
//            data.fileUrl = "https://www.learningcontainer.com/wp-content/uploads/2020/05/sample-mp4-file.mp4";
//            JsonObject parentZapObject = obj.get("parentZapDetails").getAsJsonObject();
//            if (result.parentZapDetails.type == "original") {
//                ((ZapBackDetails) data).parentZapDetails = new Gson().fromJson(parentZapObject, ParentZapDetails.class);
//            } else {
//                ((ZapBackDetails) data).parentZapDetails = new Gson().fromJson(parentZapObject, ZapBackDetails.class);
//            }
        }
        return data;
    }
}
