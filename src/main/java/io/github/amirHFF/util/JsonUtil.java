package io.github.amirHFF.util;
/*
    Project : rest-Api
    Author  : a.FouladiFar
    Created : 09/02/2026
*/

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;

public class JsonUtil {
    private static ObjectMapper mapper;

    public static ObjectMapper getInstance(){
        if (mapper == null){
            mapper = JsonMapper.builder()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                .configure(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES, false)
                .configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false)
                .build();
            mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

        }

        return mapper;
    }
}
