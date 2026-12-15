package se.fk.rimfrost.adapter.informationsregistrering.adapter;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.ws.rs.ext.ContextResolver;

class AdapterObjectMapperProvider implements ContextResolver<ObjectMapper>
{
   private final ObjectMapper objectMapper;

   public AdapterObjectMapperProvider()
   {
      objectMapper = createObjectMapper();
   }

   @Override
   public ObjectMapper getContext(Class<?> type)
   {
      return objectMapper;
   }

   private ObjectMapper createObjectMapper()
   {
      return JsonMapper.builder()
            .addModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            // Patch-anropen tolkar ett utelämnat fält som "lämna oförändrat", så null-fält får inte skickas.
            .serializationInclusion(JsonInclude.Include.NON_NULL)
            .build();
   }
}
