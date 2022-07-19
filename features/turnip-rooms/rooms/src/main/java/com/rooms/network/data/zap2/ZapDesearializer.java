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
            } else {
                data = new Gson().fromJson(json, ZapBackDetails.class);
            }
            return data;
        }
}
